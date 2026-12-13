package com.example.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Dialpad
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.ImeiValidationStatus
import com.example.model.ImeiValidator
import com.example.model.RepairOrder
import com.example.model.SecretCodeBrand
import com.example.model.SecretCodeSearchHelper
import com.example.model.SecretWorkshopCode
import com.example.model.SpotlightTargetId
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.AmberWarningContainer
import com.example.ui.theme.CobaltContainer
import com.example.ui.theme.CobaltPrimary
import com.example.ui.theme.CrimsonRed
import com.example.ui.theme.CrimsonRedContainer
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.EmeraldGreenContainer
import com.example.ui.theme.InkOutline
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.OnAmberContainer
import com.example.ui.theme.OnCobaltContainer
import com.example.ui.theme.OnCrimsonContainer
import com.example.ui.theme.OnEmeraldContainer
import com.example.ui.theme.WorkshopBackground
import com.example.ui.theme.WorkshopSurface

enum class CodesAndImeiInnerTab {
    SECRET_CODES,
    IMEI_ENACOM
}

@Composable
fun SecretCodesAndImeiSection(
    orders: List<RepairOrder> = emptyList(),
    initialInnerTab: CodesAndImeiInnerTab = CodesAndImeiInnerTab.SECRET_CODES
) {
    val context = LocalContext.current
    var activeInnerTab by remember(initialInnerTab) { mutableStateOf(initialInnerTab) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedBrand by remember { mutableStateOf<SecretCodeBrand?>(null) }
    var imeiInput by remember { mutableStateOf("") }
    var showOrderImeiPicker by remember { mutableStateOf(false) }

    val filteredCodes = remember(searchQuery, selectedBrand) {
        SecretCodeSearchHelper.filter(query = searchQuery, brandFilter = selectedBrand)
    }
    val imeiValidation = remember(imeiInput) {
        ImeiValidator.validate(imeiInput)
    }

    val orderImeiCandidates = remember(orders) {
        orders.mapNotNull { order ->
            val combined = "${order.deviceModel} ${order.reportedIssue} ${order.repairNotes}"
            val imeis = ImeiValidator.extractImeisFromText(combined)
            if (imeis.isEmpty()) null else order to imeis
        }
    }

    if (showOrderImeiPicker) {
        OrderImeiPickerDialog(
            candidates = orderImeiCandidates,
            onSelectImei = { imei ->
                imeiInput = imei
                showOrderImeiPicker = false
            },
            onDismiss = { showOrderImeiPicker = false }
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Header + Spotlight Target Card
        Card(
            colors = CardDefaults.cardColors(containerColor = CobaltContainer),
            border = BorderStroke(1.dp, CobaltPrimary.copy(alpha = 0.45f)),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .spotlightTarget(SpotlightTargetId.DIAGNOSTIC_CODES_IMEI_SECTION)
                .testTag("codes_imei_hero_card")
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        color = CobaltPrimary,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.size(42.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.Dialpad,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Códigos Secretos e IMEI",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = OnCobaltContainer
                        )
                        Text(
                            text = "Directorio técnico por marca + verificador Luhn y consulta oficial ENACOM Argentina.",
                            style = MaterialTheme.typography.bodySmall,
                            color = OnCobaltContainer.copy(alpha = 0.9f)
                        )
                    }
                }

                Surface(
                    color = WorkshopSurface,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, InkOutline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val codesSelected = activeInnerTab == CodesAndImeiInnerTab.SECRET_CODES
                        Surface(
                            color = if (codesSelected) CobaltPrimary else Color.Transparent,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { activeInnerTab = CodesAndImeiInnerTab.SECRET_CODES }
                                .testTag("codes_inner_tab_secret")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Dialpad,
                                    contentDescription = null,
                                    tint = if (codesSelected) Color.White else CobaltPrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Códigos Secretos",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = if (codesSelected) Color.White else InkPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        val imeiSelected = activeInnerTab == CodesAndImeiInnerTab.IMEI_ENACOM
                        Surface(
                            color = if (imeiSelected) CobaltPrimary else Color.Transparent,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { activeInnerTab = CodesAndImeiInnerTab.IMEI_ENACOM }
                                .testTag("codes_inner_tab_imei")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.VerifiedUser,
                                    contentDescription = null,
                                    tint = if (imeiSelected) Color.White else CobaltPrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "IMEI (ENACOM)",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = if (imeiSelected) Color.White else InkPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        if (activeInnerTab == CodesAndImeiInnerTab.SECRET_CODES) {
            // 1) Buscador de Códigos Secretos de Taller
            Card(
                colors = CardDefaults.cardColors(containerColor = WorkshopSurface),
                border = BorderStroke(1.dp, InkOutline),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        singleLine = true,
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Filled.Search,
                                contentDescription = "Buscar código",
                                tint = CobaltPrimary
                            )
                        },
                        label = { Text("Buscar por marca o función") },
                        placeholder = {
                            Text(
                                "Ej. test hardware, IMEI, batería, versión software...",
                                color = InkSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        colors = workshopTextFieldColors(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("secret_codes_search_input")
                    )

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item {
                            val allSelected = selectedBrand == null
                            FilterChip(
                                selected = allSelected,
                                onClick = { selectedBrand = null },
                                label = {
                                    Text(
                                        text = "Todas (${SecretCodeSearchHelper.filter(searchQuery, null).size})",
                                        fontWeight = FontWeight.Bold
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = WorkshopBackground,
                                    selectedContainerColor = CobaltPrimary,
                                    labelColor = InkPrimary,
                                    selectedLabelColor = Color.White
                                ),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("secret_brand_chip_ALL")
                            )
                        }
                        items(SecretCodeBrand.entries, key = { it.name }) { brand ->
                            val selected = selectedBrand == brand
                            FilterChip(
                                selected = selected,
                                onClick = { selectedBrand = if (selected) null else brand },
                                label = {
                                    Text(
                                        text = brand.label,
                                        fontWeight = FontWeight.Bold
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = WorkshopBackground,
                                    selectedContainerColor = CobaltPrimary,
                                    labelColor = InkPrimary,
                                    selectedLabelColor = Color.White
                                ),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("secret_brand_chip_${brand.name}")
                            )
                        }
                    }

                    Text(
                        text = "${filteredCodes.size} código(s) encontrado(s)",
                        style = MaterialTheme.typography.labelMedium,
                        color = InkSecondary
                    )
                }
            }

            if (filteredCodes.isEmpty()) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = WorkshopSurface),
                    border = BorderStroke(1.dp, InkOutline),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = null,
                            tint = InkSecondary,
                            modifier = Modifier.size(28.dp)
                        )
                        Text(
                            text = "Sin resultados para \"$searchQuery\"",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = InkPrimary
                        )
                        Text(
                            text = "Prueba buscando \"hardware\", \"batería\", \"IMEI\" o \"ingeniero\".",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSecondary
                        )
                    }
                }
            } else {
                filteredCodes.forEach { entry ->
                    SecretCodeItemCard(
                        entry = entry,
                        onCopy = { code ->
                            copyPlainTextToClipboard(
                                context = context,
                                label = "Código secreto TallerFix",
                                text = code,
                                toastMessage = "Código $code copiado al portapapeles"
                            )
                        },
                        onDial = { code ->
                            val dialUri = Uri.parse("tel:" + Uri.encode(code))
                            val dialIntent = Intent(Intent.ACTION_DIAL, dialUri)
                            runCatching {
                                context.startActivity(dialIntent)
                            }.onFailure {
                                Toast.makeText(
                                    context,
                                    "No se encontró la app de Teléfono. Código copiado al portapapeles.",
                                    Toast.LENGTH_SHORT
                                ).show()
                                copyPlainTextToClipboard(
                                    context = context,
                                    label = "Código secreto TallerFix",
                                    text = code,
                                    toastMessage = null
                                )
                            }
                        }
                    )
                }
            }
        } else {
            // 2) Verificador Rápido de IMEI (ENACOM Argentina)
            Card(
                colors = CardDefaults.cardColors(containerColor = WorkshopSurface),
                border = BorderStroke(1.dp, InkOutline),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.VerifiedUser,
                            contentDescription = null,
                            tint = CobaltPrimary,
                            modifier = Modifier.size(22.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Verificador Rápido de IMEI (ENACOM)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = InkPrimary
                            )
                            Text(
                                text = "Valida el dígito verificador con algoritmo de Luhn antes de consultar en ENACOM.",
                                style = MaterialTheme.typography.bodySmall,
                                color = InkSecondary
                            )
                        }
                    }

                    OutlinedTextField(
                        value = imeiInput,
                        onValueChange = { raw ->
                            imeiInput = ImeiValidator.sanitizeDigits(raw).take(15)
                        },
                        singleLine = true,
                        label = { Text("Número IMEI (15 dígitos)") },
                        placeholder = { Text("Ej. 356938035643809", color = InkSecondary) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        trailingIcon = {
                            IconButtonPasteFromClipboard(
                                onPaste = { pasted ->
                                    val clean = ImeiValidator.sanitizeDigits(pasted).take(15)
                                    if (clean.isNotEmpty()) {
                                        imeiInput = clean
                                    } else {
                                        Toast.makeText(
                                            context,
                                            "No hay dígitos de IMEI en el portapapeles.",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                }
                            )
                        },
                        colors = workshopTextFieldColors(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("imei_enacom_input")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { showOrderImeiPicker = true },
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, CobaltPrimary.copy(alpha = 0.5f)),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("imei_pick_from_order_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ReceiptLong,
                                contentDescription = null,
                                tint = CobaltPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Pegar desde orden",
                                color = CobaltPrimary,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        if (imeiInput.isNotEmpty()) {
                            OutlinedButton(
                                onClick = { imeiInput = "" },
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, InkOutline),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("imei_clear_button")
                            ) {
                                Text(
                                    text = "Limpiar",
                                    color = InkSecondary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }

                    // Live Luhn validation result card
                    val (bgColor, borderColor, contentColor, icon) = when (imeiValidation.status) {
                        ImeiValidationStatus.VALID -> QuadStyle(
                            EmeraldGreenContainer,
                            EmeraldGreen,
                            OnEmeraldContainer,
                            Icons.Filled.CheckCircle
                        )
                        ImeiValidationStatus.INVALID_CHECKSUM,
                        ImeiValidationStatus.TOO_LONG -> QuadStyle(
                            CrimsonRedContainer,
                            CrimsonRed,
                            OnCrimsonContainer,
                            Icons.Filled.Error
                        )
                        ImeiValidationStatus.INCOMPLETE -> QuadStyle(
                            AmberWarningContainer,
                            AmberWarning,
                            OnAmberContainer,
                            Icons.Filled.Warning
                        )
                        ImeiValidationStatus.EMPTY -> QuadStyle(
                            WorkshopBackground,
                            InkOutline,
                            InkSecondary,
                            Icons.Filled.Info
                        )
                    }

                    Surface(
                        color = bgColor,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, borderColor.copy(alpha = 0.7f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("imei_luhn_status_card")
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = borderColor,
                                modifier = Modifier.size(22.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = when (imeiValidation.status) {
                                        ImeiValidationStatus.VALID -> "IMEI válido (Luhn OK · 15/15)"
                                        ImeiValidationStatus.INVALID_CHECKSUM -> "IMEI inválido (error de Luhn)"
                                        ImeiValidationStatus.INCOMPLETE -> "IMEI incompleto (${imeiValidation.sanitizedDigits.length}/15 dígitos)"
                                        ImeiValidationStatus.TOO_LONG -> "Excede 15 dígitos"
                                        ImeiValidationStatus.EMPTY -> "Esperando IMEI (0/15)"
                                    },
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = contentColor
                                )
                                Text(
                                    text = imeiValidation.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = contentColor
                                )
                            }
                        }
                    }

                    Button(
                        onClick = {
                            if (imeiValidation.sanitizedDigits.isNotEmpty()) {
                                copyPlainTextToClipboard(
                                    context = context,
                                    label = "IMEI ENACOM",
                                    text = imeiValidation.sanitizedDigits,
                                    toastMessage = "IMEI copiado (${imeiValidation.sanitizedDigits}). Abriendo ENACOM..."
                                )
                            } else {
                                Toast.makeText(
                                    context,
                                    "Abriendo portal oficial de ENACOM...",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                            runCatching {
                                context.startActivity(
                                    Intent(Intent.ACTION_VIEW, Uri.parse(ImeiValidator.ENACOM_OFFICIAL_URL))
                                )
                            }.onFailure {
                                Toast.makeText(
                                    context,
                                    "No se pudo abrir el navegador en este dispositivo.",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CobaltPrimary,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 50.dp)
                            .testTag("imei_open_enacom_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.OpenInBrowser,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Consultar en ENACOM Oficial",
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }

                    Text(
                        text = "Al tocar el botón se copia el IMEI al portapapeles y se abre ${ImeiValidator.ENACOM_OFFICIAL_URL} para pegar y verificar si el equipo está habilitado o en banda negativa.",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun SecretCodeItemCard(
    entry: SecretWorkshopCode,
    onCopy: (String) -> Unit,
    onDial: (String) -> Unit
) {
    val isDestructive = entry.risk.isDestructive
    Card(
        colors = CardDefaults.cardColors(containerColor = WorkshopSurface),
        border = BorderStroke(
            width = if (isDestructive) 1.5.dp else 1.dp,
            color = if (isDestructive) CrimsonRed.copy(alpha = 0.6f) else InkOutline
        ),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("secret_code_card_${entry.id}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = CobaltContainer,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = entry.brand.label,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = OnCobaltContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                Surface(
                    color = if (isDestructive) CrimsonRedContainer else EmeraldGreenContainer,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = if (isDestructive) Icons.Filled.Warning else Icons.Filled.CheckCircle,
                            contentDescription = null,
                            tint = if (isDestructive) CrimsonRed else EmeraldGreen,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = entry.risk.label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (isDestructive) OnCrimsonContainer else OnEmeraldContainer
                        )
                    }
                }
            }

            Surface(
                color = WorkshopBackground,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, InkOutline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = entry.code,
                    fontFamily = JetBrainsMonoFontFamily,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (isDestructive) CrimsonRed else CobaltPrimary,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }

            Text(
                text = entry.title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = InkPrimary
            )
            Text(
                text = entry.description,
                style = MaterialTheme.typography.bodySmall,
                color = InkSecondary
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = { onCopy(entry.code) },
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, CobaltPrimary.copy(alpha = 0.55f)),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("copy_secret_code_${entry.id}")
                ) {
                    Icon(
                        imageVector = Icons.Filled.ContentCopy,
                        contentDescription = null,
                        tint = CobaltPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Copiar código",
                        color = CobaltPrimary,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Button(
                    onClick = { onDial(entry.code) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isDestructive) CrimsonRed else CobaltPrimary,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("dial_secret_code_${entry.id}")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Phone,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Marcar en teléfono",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun IconButtonPasteFromClipboard(onPaste: (String) -> Unit) {
    val context = LocalContext.current
    androidx.compose.material3.IconButton(
        onClick = {
            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
            val clipText = cm?.primaryClip?.getItemAt(0)?.coerceToText(context)?.toString().orEmpty()
            onPaste(clipText)
        },
        modifier = Modifier.testTag("imei_paste_clipboard_button")
    ) {
        Icon(
            imageVector = Icons.Filled.ContentPaste,
            contentDescription = "Pegar IMEI del portapapeles",
            tint = CobaltPrimary
        )
    }
}

@Composable
private fun OrderImeiPickerDialog(
    candidates: List<Pair<RepairOrder, List<String>>>,
    onSelectImei: (String) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = WorkshopSurface,
        title = {
            Text(
                text = "IMEIs encontrados en órdenes",
                color = InkPrimary,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            if (candidates.isEmpty()) {
                Text(
                    text = "No se encontraron números de 15 dígitos dentro de las órdenes actuales. Puedes escribir el IMEI o pegarlo desde el portapapeles.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkSecondary
                )
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 360.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    candidates.forEach { (order, imeis) ->
                        imeis.forEach { imei ->
                            Surface(
                                color = WorkshopBackground,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, InkOutline),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { onSelectImei(imei) }
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Text(
                                        text = imei,
                                        fontFamily = JetBrainsMonoFontFamily,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = CobaltPrimary
                                    )
                                    Text(
                                        text = "${order.orderCode} • ${order.deviceModel} (${order.clientName})",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = InkSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Cerrar", color = CobaltPrimary, fontWeight = FontWeight.Bold)
            }
        }
    )
}

private data class QuadStyle(
    val background: Color,
    val accent: Color,
    val content: Color,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
)

private fun copyPlainTextToClipboard(
    context: Context,
    label: String,
    text: String,
    toastMessage: String?
) {
    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    cm?.setPrimaryClip(ClipData.newPlainText(label, text))
    if (!toastMessage.isNullOrBlank()) {
        Toast.makeText(context, toastMessage, Toast.LENGTH_SHORT).show()
    }
}
