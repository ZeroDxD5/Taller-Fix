package com.example.updater

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import com.example.BuildConfig
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class GitHubAssetDto(
    val name: String = "",
    val url: String = "",
    @Json(name = "browser_download_url") val browserDownloadUrl: String = "",
    val size: Long = 0L,
    @Json(name = "content_type") val contentType: String = ""
)

@JsonClass(generateAdapter = true)
data class GitHubReleaseDto(
    @Json(name = "tag_name") val tagName: String = "",
    val name: String = "",
    val body: String? = null,
    val assets: List<GitHubAssetDto> = emptyList()
)

data class ReleaseAsset(
    val name: String,
    val url: String,
    val browserDownloadUrl: String,
    val sizeBytes: Long
)

data class ReleaseInfo(
    val tagName: String,
    val versionName: String,
    val title: String,
    val body: String,
    val apkAsset: ReleaseAsset?
)

sealed interface UpdateState {
    data object Idle : UpdateState
    data object Checking : UpdateState
    data class UpToDate(val currentVersion: String) : UpdateState
    data class UpdateAvailable(val release: ReleaseInfo) : UpdateState
    data class Downloading(
        val release: ReleaseInfo,
        val progressPercent: Int,
        val downloadedBytes: Long,
        val totalBytes: Long
    ) : UpdateState
    data class ReadyToInstall(val release: ReleaseInfo, val apkFile: File) : UpdateState
    data class PermissionRequired(val release: ReleaseInfo, val apkFile: File) : UpdateState
    data class Error(val message: String) : UpdateState
}

object VersionComparator {
    fun normalize(version: String): List<Int> {
        val cleaned = version.trim()
            .removePrefix("v")
            .removePrefix("V")
            .substringBefore("-")
            .substringBefore("+")
        if (cleaned.isBlank()) return listOf(0)
        return cleaned.split(".").map { part ->
            part.filter { it.isDigit() }.toIntOrNull() ?: 0
        }
    }

    fun isNewerVersion(remoteVersion: String, installedVersion: String): Boolean {
        val remote = normalize(remoteVersion)
        val installed = normalize(installedVersion)
        val maxSize = maxOf(remote.size, installed.size)
        for (i in 0 until maxSize) {
            val r = remote.getOrElse(i) { 0 }
            val c = installed.getOrElse(i) { 0 }
            if (r > c) return true
            if (r < c) return false
        }
        return false
    }
}

class GitHubUpdater(
    private val client: OkHttpClient = defaultOkHttpClient()
) {
    private val moshi: Moshi = Moshi.Builder().build()
    private val releaseAdapter = moshi.adapter(GitHubReleaseDto::class.java)
    private val releaseListAdapter = moshi.adapter<List<GitHubReleaseDto>>(
        Types.newParameterizedType(List::class.java, GitHubReleaseDto::class.java)
    )

    companion object {
        private const val USER_AGENT = "TallerFix-Android"
        private const val GITHUB_API_VERSION = "2022-11-28"
        const val OFFICIAL_RELEASE_URL =
            "https://api.github.com/repos/ZeroDxD5/Taller-Fix/releases/latest"
        private const val PLACEHOLDER_TOKEN = "YOUR_GITHUB_TOKEN"

        fun resolveReleaseUrl(
            includePreReleases: Boolean,
            baseUrl: String = BuildConfig.APP_RELEASE_URL
        ): String {
            val cleanBase = baseUrl.trim().ifBlank { OFFICIAL_RELEASE_URL }
            return if (includePreReleases) {
                cleanBase.replace("/releases/latest", "/releases?per_page=1")
            } else {
                cleanBase
            }
        }

        fun defaultOkHttpClient(): OkHttpClient = OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .followRedirects(true)
            .build()
    }

    internal fun buildMetadataRequest(releaseUrl: String, token: String): Request {
        val builder = Request.Builder()
            .url(releaseUrl)
            .header("Accept", "application/vnd.github+json")
            .header("X-GitHub-Api-Version", GITHUB_API_VERSION)
            .header("User-Agent", USER_AGENT)

        val trimmedToken = token.trim()
        if (trimmedToken.isNotBlank() && trimmedToken != PLACEHOLDER_TOKEN) {
            builder.header("Authorization", "Bearer $trimmedToken")
        }
        return builder.build()
    }

    internal fun buildAssetDownloadRequest(assetUrl: String, token: String): Request {
        val builder = Request.Builder()
            .url(assetUrl)
            .header("Accept", "application/octet-stream")
            .header("X-GitHub-Api-Version", GITHUB_API_VERSION)
            .header("User-Agent", USER_AGENT)

        val trimmedToken = token.trim()
        if (trimmedToken.isNotBlank() && trimmedToken != PLACEHOLDER_TOKEN) {
            builder.header("Authorization", "Bearer $trimmedToken")
        }
        return builder.build()
    }

    suspend fun checkForUpdate(
        token: String = BuildConfig.APP_UPDATE_TOKEN,
        installedVersion: String = BuildConfig.VERSION_NAME,
        includePreReleases: Boolean = false,
        baseReleaseUrl: String = BuildConfig.APP_RELEASE_URL
    ): UpdateState = withContext(Dispatchers.IO) {
        val releaseUrl = resolveReleaseUrl(
            includePreReleases = includePreReleases,
            baseUrl = baseReleaseUrl
        )
        val metadataRequest = buildMetadataRequest(releaseUrl = releaseUrl, token = token)

        try {
            client.newCall(metadataRequest).execute().use { response ->
                if (response.code != 200) {
                    val detail = when (response.code) {
                        401, 403 -> "Acceso denegado. Verifica APP_UPDATE_TOKEN en Secrets."
                        404 -> "No se encontró un release publicado."
                        406 -> "El servidor rechazó el encabezado Accept."
                        else -> "Error en la respuesta del servidor."
                    }
                    return@withContext UpdateState.Error(
                        "HTTP ${response.code} al consultar $releaseUrl. $detail"
                    )
                }

                val jsonString = response.body?.string().orEmpty()
                if (jsonString.isBlank()) {
                    return@withContext UpdateState.Error(
                        "Respuesta vacía del servidor al consultar $releaseUrl."
                    )
                }

                val release = parseReleaseJson(
                    rawJson = jsonString,
                    isArrayResponse = includePreReleases
                )
                if (!VersionComparator.isNewerVersion(release.versionName, installedVersion)) {
                    return@withContext UpdateState.UpToDate(installedVersion)
                }

                if (release.apkAsset == null) {
                    return@withContext UpdateState.Error(
                        "Hay una versión nueva (${release.tagName}), pero el release no contiene ningún archivo .apk adjunto."
                    )
                }

                UpdateState.UpdateAvailable(release)
            }
        } catch (e: Exception) {
            UpdateState.Error(
                "No se pudo conectar a $releaseUrl: ${e.localizedMessage ?: "Error de red"}"
            )
        }
    }

    suspend fun downloadApk(
        context: Context,
        release: ReleaseInfo,
        token: String = BuildConfig.APP_UPDATE_TOKEN,
        onProgress: (progressPercent: Int, downloadedBytes: Long, totalBytes: Long) -> Unit
    ): Result<File> = withContext(Dispatchers.IO) {
        val asset = release.apkAsset
            ?: return@withContext Result.failure(IllegalStateException("El release no incluye archivo .apk"))

        val downloadUrl = asset.url.ifBlank { asset.browserDownloadUrl }
        if (downloadUrl.isBlank()) {
            return@withContext Result.failure(IllegalStateException("URL de descarga del APK vacía"))
        }

        val updatesDir = File(context.cacheDir, "updates").apply { mkdirs() }
        val tempFile = File(updatesDir, "TallerFix-update.apk.tmp")
        val finalFile = File(updatesDir, "TallerFix-${release.versionName.replace("/", "_")}.apk")

        val downloadRequest = buildAssetDownloadRequest(assetUrl = downloadUrl, token = token)

        try {
            client.newCall(downloadRequest).execute().use { response ->
                if (!response.isSuccessful) {
                    return@withContext Result.failure(
                        IllegalStateException("HTTP ${response.code} al descargar el APK desde $downloadUrl.")
                    )
                }

                val body = response.body
                    ?: return@withContext Result.failure(IllegalStateException("Cuerpo de descarga vacío."))

                val totalBytes = body.contentLength().takeIf { it > 0 } ?: asset.sizeBytes
                var downloaded = 0L

                body.byteStream().use { input ->
                    FileOutputStream(tempFile).use { output ->
                        val buffer = ByteArray(8 * 1024)
                        var read: Int
                        var lastReportedPercent = -1
                        while (input.read(buffer).also { read = it } != -1) {
                            output.write(buffer, 0, read)
                            downloaded += read
                            val percent = if (totalBytes > 0) {
                                ((downloaded * 100L) / totalBytes).toInt().coerceIn(0, 100)
                            } else {
                                -1
                            }
                            if (percent != lastReportedPercent) {
                                lastReportedPercent = percent
                                onProgress(percent, downloaded, totalBytes)
                            }
                        }
                        output.flush()
                    }
                }

                if (downloaded <= 0L) {
                    tempFile.delete()
                    return@withContext Result.failure(IllegalStateException("El archivo APK descargado está vacío."))
                }

                if (finalFile.exists()) finalFile.delete()
                if (!tempFile.renameTo(finalFile)) {
                    tempFile.copyTo(finalFile, overwrite = true)
                    tempFile.delete()
                }
                Result.success(finalFile)
            }
        } catch (e: Exception) {
            tempFile.delete()
            Result.failure(
                IllegalStateException("Error durante la descarga: ${e.localizedMessage ?: "Error de red"}")
            )
        }
    }

    fun parseReleaseJson(
        rawJson: String,
        isArrayResponse: Boolean = false
    ): ReleaseInfo {
        val trimmed = rawJson.trimStart()
        val dto = if (isArrayResponse || trimmed.startsWith("[")) {
            releaseListAdapter.fromJson(trimmed)?.firstOrNull()
                ?: throw IllegalStateException("No se encontró un release publicado.")
        } else {
            releaseAdapter.fromJson(trimmed)
                ?: throw IllegalStateException("Formato JSON de release inválido.")
        }
        val tagName = dto.tagName
        val versionName = tagName.trim().removePrefix("v").removePrefix("V")
        val title = dto.name.ifBlank { tagName }
        val body = dto.body.orEmpty()

        val apkAsset = dto.assets.firstOrNull { asset ->
            asset.name.endsWith(".apk", ignoreCase = true) ||
                asset.contentType.equals("application/vnd.android.package-archive", ignoreCase = true)
        }?.let { asset ->
            ReleaseAsset(
                name = asset.name,
                url = asset.url,
                browserDownloadUrl = asset.browserDownloadUrl,
                sizeBytes = asset.size
            )
        }

        return ReleaseInfo(
            tagName = tagName,
            versionName = versionName,
            title = title,
            body = body,
            apkAsset = apkAsset
        )
    }

    fun canRequestPackageInstalls(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.packageManager.canRequestPackageInstalls()
        } else {
            true
        }
    }

    fun createUnknownSourcesSettingsIntent(context: Context): Intent {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${context.packageName}")
            )
        } else {
            Intent(Settings.ACTION_SECURITY_SETTINGS)
        }
    }

    fun createInstallApkIntent(context: Context, apkFile: File): Intent {
        val apkUri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            apkFile
        )
        return Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(apkUri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }
}
