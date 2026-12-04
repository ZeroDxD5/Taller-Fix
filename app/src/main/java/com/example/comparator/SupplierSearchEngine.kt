package com.example.comparator

import android.annotation.SuppressLint
import android.content.Context
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import com.example.model.ComparedPartResult
import com.example.model.SupplierProvider
import com.example.model.SupplierSearchStatus
import com.squareup.moshi.Moshi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resume

data class SupplierSearchAggregate(
    val results: List<ComparedPartResult>,
    val statuses: List<SupplierSearchStatus>
)

class SupplierSearchEngine(
    private val httpClient: OkHttpClient = defaultHttpClient()
) {
    suspend fun searchAllSuppliers(
        suppliers: List<SupplierProvider>,
        query: String,
        context: Context? = null
    ): SupplierSearchAggregate {
        val activeSuppliers = suppliers.filter { it.isEnabled }
        if (activeSuppliers.isEmpty() || query.isBlank()) {
            return SupplierSearchAggregate(emptyList(), emptyList())
        }

        val perSupplierResults = coroutineScope {
            activeSuppliers.map { supplier ->
                async(Dispatchers.IO) {
                    searchSingleSupplier(supplier, query, context)
                }
            }.awaitAll()
        }

        val allItems = perSupplierResults.flatMap { it.first }
        val statuses = perSupplierResults.map { it.second }
        return SupplierSearchAggregate(
            results = allItems,
            statuses = statuses
        )
    }

    private suspend fun searchSingleSupplier(
        supplier: SupplierProvider,
        query: String,
        context: Context?
    ): Pair<List<ComparedPartResult>, SupplierSearchStatus> {
        val searchUrl = TiendaNubeParser.buildSearchUrl(supplier.searchUrlTemplate, query)

        // 1. Fast parallel Jsoup + OkHttp fetch with mobile browser headers
        val httpOutcome = runCatching { fetchHtmlWithOkHttp(searchUrl) }
        val httpHtml = httpOutcome.getOrNull()

        if (!httpHtml.isNullOrBlank()) {
            val parsed = TiendaNubeParser.parseSearchHtml(httpHtml, searchUrl, supplier)
            if (parsed.isNotEmpty() || !looksLikeDynamicOrBlockedPage(httpHtml)) {
                return parsed to SupplierSearchStatus(
                    supplierId = supplier.id,
                    supplierName = supplier.name,
                    resultCount = parsed.size
                )
            }
        }

        // 2. Fallback to background WebView with JavaScript enabled if page is dynamic/protected
        if (context != null) {
            val webViewHtml = runCatching {
                fetchHtmlWithBackgroundWebView(context.applicationContext, searchUrl)
            }.getOrNull()

            if (!webViewHtml.isNullOrBlank()) {
                val parsedFromWebView = TiendaNubeParser.parseSearchHtml(
                    html = webViewHtml,
                    searchUrl = searchUrl,
                    supplier = supplier
                )
                return parsedFromWebView to SupplierSearchStatus(
                    supplierId = supplier.id,
                    supplierName = supplier.name,
                    resultCount = parsedFromWebView.size
                )
            }
        }

        val errorMsg = httpOutcome.exceptionOrNull()?.let { err ->
            err.localizedMessage ?: "No se pudo conectar"
        }
        return emptyList<ComparedPartResult>() to SupplierSearchStatus(
            supplierId = supplier.id,
            supplierName = supplier.name,
            resultCount = 0,
            errorMessage = errorMsg
        )
    }

    private fun fetchHtmlWithOkHttp(url: String): String {
        val request = Request.Builder()
            .url(url)
            .header("User-Agent", MOBILE_USER_AGENT)
            .header(
                "Accept",
                "text/html,application/xhtml+xml,application/xml;q=0.9,image/webp,*/*;q=0.8"
            )
            .header("Accept-Language", "es-AR,es;q=0.9,en;q=0.8")
            .get()
            .build()

        httpClient.newCall(request).execute().use { response ->
            val body = response.body?.string().orEmpty()
            if (!response.isSuccessful) {
                throw IllegalStateException("HTTP ${response.code}")
            }
            return body
        }
    }

    private fun looksLikeDynamicOrBlockedPage(html: String): Boolean {
        val lower = html.lowercase()
        val hasCards = lower.contains("js-item-product")
        if (hasCards) return false
        return lower.contains("cf-browser-verification") ||
            lower.contains("just a moment") ||
            lower.contains("enable javascript") ||
            lower.contains("window.__") ||
            html.length < 2500
    }

    @SuppressLint("SetJavaScriptEnabled")
    private suspend fun fetchHtmlWithBackgroundWebView(
        appContext: Context,
        url: String
    ): String? = withContext(Dispatchers.Main) {
        withTimeoutOrNull(14_000L) {
            suspendCancellableCoroutine { continuation ->
                val webView = WebView(appContext)
                var completed = false

                fun finish(html: String?) {
                    if (!completed) {
                        completed = true
                        webView.stopLoading()
                        webView.destroy()
                        if (continuation.isActive) {
                            continuation.resume(html)
                        }
                    }
                }

                webView.settings.apply {
                    javaScriptEnabled = true
                    domStorageEnabled = true
                    userAgentString = MOBILE_USER_AGENT
                    loadsImagesAutomatically = false
                    blockNetworkImage = true
                }

                webView.webViewClient = object : WebViewClient() {
                    override fun onPageFinished(view: WebView?, finishedUrl: String?) {
                        super.onPageFinished(view, finishedUrl)
                        if (completed || view == null) return
                        view.postDelayed({
                            if (completed) return@postDelayed
                            view.evaluateJavascript(
                                "(function(){ return document.documentElement ? document.documentElement.outerHTML : ''; })();"
                            ) { rawResult ->
                                val unescaped = decodeEvaluateJavascriptString(rawResult)
                                finish(unescaped)
                            }
                        }, 900L)
                    }

                    override fun onReceivedError(
                        view: WebView?,
                        request: WebResourceRequest?,
                        error: WebResourceError?
                    ) {
                        super.onReceivedError(view, request, error)
                        if (request?.isForMainFrame == true) {
                            finish(null)
                        }
                    }
                }

                continuation.invokeOnCancellation {
                    webView.stopLoading()
                    webView.destroy()
                }

                webView.loadUrl(url)
            }
        }
    }

    companion object {
        const val MOBILE_USER_AGENT =
            "Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Mobile Safari/537.36"

        fun defaultHttpClient(): OkHttpClient = OkHttpClient.Builder()
            .connectTimeout(12, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .followRedirects(true)
            .followSslRedirects(true)
            .build()

        private val moshiStringAdapter = Moshi.Builder().build().adapter(String::class.java)

        internal fun decodeEvaluateJavascriptString(raw: String?): String {
            if (raw.isNullOrBlank() || raw == "null") return ""
            return runCatching { moshiStringAdapter.fromJson(raw) }.getOrNull().orEmpty()
        }
    }
}
