package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.FileOpen
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SimCard
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.sync.AdminAccessGate
import com.example.notifications.AlertSettings
import com.example.data.RestoreMode
import com.example.model.CheckItemKey
import com.example.model.CheckStatus
import com.example.model.OrderStatus
import com.example.model.RepairOrder
import com.example.model.SparePart
import com.example.model.OWNERSHIP_FRP_DISCLAIMER_TEXT
import com.example.model.WARRANTY_CONDITIONS_TEXT
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.AmberWarningContainer
import com.example.ui.theme.CobaltContainer
import com.example.ui.theme.CobaltPrimary
import com.example.ui.theme.CrimsonRed
import com.example.ui.theme.CrimsonRedContainer
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.EmeraldGreenContainer
import com.example.ui.theme.InfoBlue
import com.example.ui.theme.InfoBlueContainer
import com.example.ui.theme.InkOutline
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.OnAmberContainer
import com.example.ui.theme.OnCobaltContainer
import com.example.ui.theme.OnCrimsonContainer
import com.example.ui.theme.OnEmeraldContainer
import com.example.ui.theme.OnInfoBlueContainer
import com.example.ui.theme.OnSlateNeutralContainer
import com.example.ui.theme.SlateNeutral
import com.example.ui.theme.SlateNeutralContainer
import com.example.ui.theme.TechCyanSecondary
import com.example.ui.theme.WorkshopSurface
import com.example.sync.AdminLicenseGenUiState
import com.example.sync.AdminLicenseGenerator
import com.example.sync.AdminLicensePlanType
import com.example.sync.CloudSyncConfig
import com.example.sync.CloudSyncUiState
import com.example.sync.ProLockedFeature
import com.example.sync.SupabaseAuthSession
import com.example.sync.VipLicenseState
import com.example.sync.VipTrialState
import com.example.updater.ReleaseInfo
import com.example.updater.UpdateState
import com.example.util.Formatters
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import com.example.model.FeedbackCategory
import com.example.model.GeminiModelIdentifierPrompt
import com.example.model.UrgentReportWhatsAppHelper
import com.example.sync.ReportSubmitUiState
import com.example.ui.theme.WhatsAppGreen
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.VpnKey
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.ui.platform.LocalContext
import java.io.File

@Composable
fun OrderStatusBadge(
    status: OrderStatus,
    modifier: Modifier = Modifier
) {
    val (containerColor, contentColor, borderColor) = when (status) {
        OrderStatus.RECIBIDO -> Triple(InfoBlueContainer, OnInfoBlueContainer, InfoBlue.copy(alpha = 0.35f))
        OrderStatus.EN_DIAGNOSTICO -> Triple(CobaltContainer, OnCobaltContainer, CobaltPrimary.copy(alpha = 0.35f))
        OrderStatus.ESPERANDO_REPUESTO -> Triple(CrimsonRedContainer, OnCrimsonContainer, CrimsonRed.copy(alpha = 0.35f))
        OrderStatus.EN_REPARACION -> Triple(AmberWarningContainer, OnAmberContainer, AmberWarning.copy(alpha = 0.4f))
        OrderStatus.LISTO_PARA_ENTREGAR -> Triple(EmeraldGreenContainer, OnEmeraldContainer, EmeraldGreen.copy(alpha = 0.4f))
        OrderStatus.ENTREGADO -> Triple(SlateNeutralContainer, OnSlateNeutralContainer, SlateNeutral.copy(alpha = 0.35f))
    }
    Surface(
        color = containerColor,
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, borderColor),
        modifier = modifier
    ) {
        Text(
            text = status.label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = contentColor,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun OrderCodeChip(
    orderCode: String,
    modifier: Modifier = Modifier
) {
    Surface(
        color = CobaltPrimary,
        shape = RoundedCornerShape(8.dp),
        modifier = modifier
    ) {
        Text(
            text = orderCode,
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.labelLarge,
            color = Color.White,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
        )
    }
}

@Composable
fun ReceptionCheckGrid(
    statuses: Map<CheckItemKey, CheckStatus>,
    isLocked: Boolean,
    onToggleItem: (CheckItemKey) -> Unit,
    modifier: Modifier = Modifier
) {
    val items = CheckItemKey.entries
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LegendDot(color = EmeraldGreen, label = "Funciona")
            LegendDot(color = CrimsonRed, label = "No funciona")
            LegendDot(color = SlateNeutral, label = "Sin probar")
        }

        items.chunked(2).forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                rowItems.forEach { item ->
                    val status = statuses[item] ?: CheckStatus.SIN_PROBAR
                    ReceptionCheckItemCard(
                        item = item,
                        status = status,
                        isLocked = isLocked,
                        onClick = { onToggleItem(item) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = InkSecondary
        )
    }
}

@Composable
private fun ReceptionCheckItemCard(
    item: CheckItemKey,
    status: CheckStatus,
    isLocked: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val (solidAccent, softBg, textOnSoft) = when (status) {
        CheckStatus.FUNCIONA -> Triple(EmeraldGreen, EmeraldGreenContainer, OnEmeraldContainer)
        CheckStatus.NO_FUNCIONA -> Triple(CrimsonRed, CrimsonRedContainer, OnCrimsonContainer)
        CheckStatus.SIN_PROBAR -> Triple(SlateNeutral, SlateNeutralContainer, OnSlateNeutralContainer)
    }

    val statusIcon = when (status) {
        CheckStatus.FUNCIONA -> Icons.Filled.CheckCircle
        CheckStatus.NO_FUNCIONA -> Icons.Filled.Error
        CheckStatus.SIN_PROBAR -> Icons.AutoMirrored.Filled.HelpOutline
    }

    val shape = RoundedCornerShape(12.dp)
    Surface(
        color = softBg,
        shape = shape,
        border = BorderStroke(1.5.dp, solidAccent.copy(alpha = 0.65f)),
        modifier = modifier
            .heightIn(min = 74.dp)
            .clip(shape)
            .then(
                if (!isLocked) {
                    Modifier.clickable(onClick = onClick)
                } else {
                    Modifier
                }
            )
            .testTag("check_item_${item.storageKey}")
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = item.icon(),
                        contentDescription = null,
                        tint = textOnSoft,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = item.label,
                        style = MaterialTheme.typography.titleSmall,
                        color = InkPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (isLocked) {
                    Icon(
                        imageVector = Icons.Filled.Lock,
                        contentDescription = "Bloqueado",
                        tint = InkSecondary,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Surface(
                color = solidAccent,
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = statusIcon,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = status.label,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

private fun CheckItemKey.icon(): ImageVector = when (this) {
    CheckItemKey.ENCIENDE -> Icons.Filled.PowerSettingsNew
    CheckItemKey.PANTALLA -> Icons.Filled.Smartphone
    CheckItemKey.TACTIL -> Icons.Filled.TouchApp
    CheckItemKey.SENAL_SIM -> Icons.Filled.SimCard
    CheckItemKey.CARGA -> Icons.Filled.BatteryChargingFull
    CheckItemKey.ALTAVOZ -> Icons.AutoMirrored.Filled.VolumeUp
    CheckItemKey.MICROFONO -> Icons.Filled.Mic
    CheckItemKey.CAMARAS -> Icons.Filled.PhotoCamera
}

@Composable
fun WarrantyConditionsCard(modifier: Modifier = Modifier) {
    Card(
        colors = CardDefaults.cardColors(containerColor = AmberWarningContainer),
        border = BorderStroke(1.dp, AmberWarning.copy(alpha = 0.5f)),
        shape = RoundedCornerShape(14.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.VerifiedUser,
                contentDescription = "Garantía",
                tint = OnAmberContainer,
                modifier = Modifier.size(22.dp)
            )
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Garantía y Condiciones",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = OnAmberContainer
                )
                Text(
                    text = WARRANTY_CONDITIONS_TEXT,
                    style = MaterialTheme.typography.bodyMedium,
                    color = OnAmberContainer
                )
                Text(
                    text = OWNERSHIP_FRP_DISCLAIMER_TEXT,
                    style = MaterialTheme.typography.bodySmall,
                    color = OnAmberContainer.copy(alpha = 0.9f)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsDialog(
    totalOrdersCount: Int,
    alertSettings: AlertSettings,
    hasNotificationPermission: Boolean,
    alertTestFeedback: String?,
    cloudSyncConfig: CloudSyncConfig = CloudSyncConfig(),
    cloudSyncState: CloudSyncUiState = CloudSyncUiState.Idle,
    authSession: SupabaseAuthSession = SupabaseAuthSession(),
    vipLicense: VipLicenseState = VipLicenseState(),
    vipTrial: VipTrialState = VipTrialState(),
    isTesterBetaMode: Boolean = false,
    deviceId: String = "",
    adminLicenseGenState: AdminLicenseGenUiState = AdminLicenseGenUiState.Idle,
    onGenerateAdminLicense: (AdminLicensePlanType, String, String, String) -> Unit = { _, _, _, _ -> },
    onResetAdminLicenseGenState: () -> Unit = {},
    onOpenAccountVip: (AccountVipTab, ProLockedFeature?) -> Unit = { _, _ -> },
    onSaveVipPurchaseUrl: (String) -> Unit = {},
    onSaveCloudConfig: (String, String, String) -> Unit = { _, _, _ -> },
    onTestAndSyncNow: (String, String, String) -> Unit = { _, _, _ -> },
    onToggleTesterBetaMode: (Boolean) -> Unit = {},
    onToggleAlertsEnabled: (Boolean) -> Unit,
    onChangeAlertTime: (Int, Int) -> Unit,
    onRequestNotificationPermission: () -> Unit,
    onTestAlertNow: () -> Unit,
    onDismiss: () -> Unit,
    onExportBackup: () -> Unit,
    onRestoreBackup: () -> Unit,
    onOpenTutorial: () -> Unit = {},
    onOpenWhatsNew: () -> Unit = {},
    reportSubmitState: ReportSubmitUiState = ReportSubmitUiState.Idle,
    onSubmitProblemReport: (String, String, String, String, String) -> Unit = { _, _, _, _, _ -> },
    onResetReportSubmitState: () -> Unit = {},
    onOpenAdminUserReports: (String, String, String) -> Unit = { _, _, _ -> },
    geminiPhotoApiKey: String = "",
    onSaveGeminiPhotoApiKey: (String) -> Unit = {},
    onCheckUpdates: () -> Unit
) {
    val context = LocalContext.current
    var showTimePicker by remember { mutableStateOf(false) }
    var adminUnlocked by remember { mutableStateOf(false) }
    var showAdminPinDialog by remember { mutableStateOf(false) }
    var adminPinInput by remember { mutableStateOf("") }
    var adminPinError by remember { mutableStateOf<String?>(null) }
    var selectedFeedbackCategory by remember { mutableStateOf(FeedbackCategory.ERROR_TECNICO) }
    var feedbackMessageInput by remember { mutableStateOf("") }
    var localFeedbackError by remember { mutableStateOf<String?>(null) }

    var supabaseUrlInput by remember(cloudSyncConfig.supabaseUrl) {
        mutableStateOf(cloudSyncConfig.supabaseUrl)
    }
    var supabaseKeyInput by remember(cloudSyncConfig.supabaseAnonKey) {
        mutableStateOf(cloudSyncConfig.supabaseAnonKey)
    }
    var tallerIdInput by remember(cloudSyncConfig.tallerId) {
        mutableStateOf(cloudSyncConfig.tallerId)
    }
    var vipPurchaseUrlInput by remember(cloudSyncConfig.vipPurchaseUrl) {
        mutableStateOf(cloudSyncConfig.vipPurchaseUrl)
    }
    var geminiApiKeyInput by remember(geminiPhotoApiKey) {
        mutableStateOf(geminiPhotoApiKey)
    }
    var geminiKeySavedFeedback by remember { mutableStateOf<String?>(null) }
    val hasValidLicense = vipLicense.isCurrentlyActive()
    val hasActiveTrial = !hasValidLicense && vipTrial.isCurrentlyActive()
    val isVipActive = hasValidLicense || hasActiveTrial || isTesterBetaMode

    androidx.compose.runtime.LaunchedEffect(reportSubmitState) {
        if (reportSubmitState is ReportSubmitUiState.Success) {
            feedbackMessageInput = ""
            localFeedbackError = null
        }
    }

    if (showAdminPinDialog) {
        AlertDialog(
            onDismissRequest = {
                showAdminPinDialog = false
                adminPinInput = ""
                adminPinError = null
            },
            containerColor = WorkshopSurface,
            icon = {
                Icon(
                    imageVector = Icons.Filled.Lock,
                    contentDescription = null,
                    tint = CobaltPrimary,
                    modifier = Modifier.size(28.dp)
                )
            },
            title = {
                Text(
                    text = "Acceso Administrador",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = InkPrimary
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Ingresa el PIN maestro para ver la configuración técnica y el generador de licencias.",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSecondary
                    )
                    OutlinedTextField(
                        value = adminPinInput,
                        onValueChange = {
                            adminPinInput = it.filter { ch -> ch.isDigit() }.take(10)
                            adminPinError = null
                        },
                        label = { Text("PIN maestro") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        isError = adminPinError != null,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_pin_input")
                    )
                    if (adminPinError != null) {
                        Text(
                            text = adminPinError.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = CrimsonRed
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (AdminAccessGate.verifyPin(adminPinInput)) {
                            adminUnlocked = true
                            showAdminPinDialog = false
                            adminPinInput = ""
                            adminPinError = null
                        } else {
                            adminPinError = "PIN incorrecto."
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CobaltPrimary,
                        contentColor = Color.White
                    ),
                    modifier = Modifier.testTag("admin_pin_confirm_button")
                ) {
                    Text("Desbloquear", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showAdminPinDialog = false
                        adminPinInput = ""
                        adminPinError = null
                    }
                ) {
                    Text("Cancelar", color = InkSecondary)
                }
            }
        )
    }

    if (showTimePicker) {
        val timePickerState = rememberTimePickerState(
            initialHour = alertSettings.hour,
            initialMinute = alertSettings.minute,
            is24Hour = true
        )
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            containerColor = WorkshopSurface,
            title = {
                Text(
                    text = "Hora del recordatorio diario",
                    style = MaterialTheme.typography.titleLarge,
                    color = InkPrimary
                )
            },
            text = {
                TimePicker(state = timePickerState)
            },
            confirmButton = {
                Button(
                    onClick = {
                        onChangeAlertTime(timePickerState.hour, timePickerState.minute)
                        showTimePicker = false
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CobaltPrimary,
                        contentColor = Color.White
                    )
                ) {
                    Text("Guardar hora", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) {
                    Text("Cancelar", color = InkSecondary)
                }
            }
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = WorkshopSurface,
        icon = {
            Icon(
                imageVector = Icons.Filled.Settings,
                contentDescription = null,
                tint = CobaltPrimary,
                modifier = Modifier.size(30.dp)
            )
        },
        title = {
            Text(
                text = "Ajustes y Respaldo",
                style = MaterialTheme.typography.titleLarge,
                color = InkPrimary
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    color = if (isVipActive) EmeraldGreenContainer.copy(alpha = 0.7f) else CobaltContainer.copy(alpha = 0.55f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, if (isVipActive) EmeraldGreen else CobaltPrimary.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AccountCircle,
                                    contentDescription = null,
                                    tint = CobaltPrimary,
                                    modifier = Modifier.size(22.dp)
                                )
                                Column {
                                    Text(
                                        text = "Mi Cuenta TallerFix (Respaldo en la Nube)",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = InkPrimary
                                    )
                                    Text(
                                        text = if (authSession.isLoggedIn) authSession.email else "Recupera tus datos y licencia al reinstalar",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = InkSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            ProBadgePill(label = if (isVipActive) "VIP ✓" else "PRO")
                        }

                        val statusHeadline = when {
                            hasValidLicense || isTesterBetaMode -> "TallerFix VIP Activo ✓"
                            hasActiveTrial -> "Prueba Gratuita VIP Activa ✓"
                            else -> vipLicense.statusHeadline()
                        }
                        val statusDetail = when {
                            hasValidLicense -> vipLicense.statusDetail()
                            isTesterBetaMode -> "Modo Tester Beta activo"
                            hasActiveTrial -> vipTrial.activeBannerText()
                            vipTrial.isExpired() -> "Prueba gratuita vencida el ${Formatters.formatDate(vipTrial.endsAtMillis)}"
                            else -> vipLicense.statusDetail()
                        }
                        Text(
                            text = "$statusHeadline • $statusDetail",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (isVipActive) OnEmeraldContainer else OnCobaltContainer
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    if (adminUnlocked) {
                                        onSaveCloudConfig(supabaseUrlInput, supabaseKeyInput, tallerIdInput)
                                        onSaveVipPurchaseUrl(vipPurchaseUrlInput)
                                    }
                                    onDismiss()
                                    onOpenAccountVip(AccountVipTab.ACCOUNT, null)
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = CobaltPrimary,
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                                    .testTag("settings_open_account_button")
                            ) {
                                Text(
                                    text = if (authSession.isLoggedIn) "Mi Cuenta" else "Iniciar sesión",
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            OutlinedButton(
                                onClick = {
                                    if (adminUnlocked) {
                                        onSaveCloudConfig(supabaseUrlInput, supabaseKeyInput, tallerIdInput)
                                        onSaveVipPurchaseUrl(vipPurchaseUrlInput)
                                    }
                                    onDismiss()
                                    onOpenAccountVip(AccountVipTab.VIP, null)
                                },
                                border = BorderStroke(1.dp, CobaltPrimary),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                                    .testTag("settings_open_vip_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Star,
                                    contentDescription = null,
                                    tint = CobaltPrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (isVipActive) "Estado VIP" else "Activar VIP",
                                    fontWeight = FontWeight.Bold,
                                    color = CobaltPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(color = InkOutline.copy(alpha = 0.6f))

                Surface(
                    color = SlateNeutralContainer,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, InkOutline.copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.NotificationsActive,
                                    contentDescription = null,
                                    tint = CobaltPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Column {
                                    Text(
                                        text = "Recordatorios de entrega",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = InkPrimary
                                    )
                                    Text(
                                        text = "Aviso diario de entregas y equipos +24 h",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = InkSecondary
                                    )
                                }
                            }
                            Switch(
                                checked = alertSettings.enabled,
                                onCheckedChange = onToggleAlertsEnabled,
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = EmeraldGreen
                                ),
                                modifier = Modifier.testTag("daily_alerts_switch")
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AccessTime,
                                    contentDescription = null,
                                    tint = InkSecondary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Hora diaria: ${alertSettings.formattedTime()} hs",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = InkPrimary
                                )
                            }
                            TextButton(
                                onClick = { showTimePicker = true },
                                modifier = Modifier.testTag("change_alert_time_button")
                            ) {
                                Text(
                                    text = "Cambiar hora",
                                    fontWeight = FontWeight.Bold,
                                    color = CobaltPrimary
                                )
                            }
                        }

                        if (!hasNotificationPermission) {
                            Surface(
                                color = AmberWarningContainer,
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, AmberWarning.copy(alpha = 0.45f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "Permiso de notificaciones pendiente",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = OnAmberContainer,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Button(
                                        onClick = onRequestNotificationPermission,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = AmberWarning,
                                            contentColor = Color.White
                                        ),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.height(36.dp)
                                    ) {
                                        Text(
                                            text = "Permitir",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                        }

                        Button(
                            onClick = onTestAlertNow,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = EmeraldGreen,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("test_alerts_now_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.NotificationsActive,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Probar alerta ahora",
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }

                        if (!alertTestFeedback.isNullOrBlank()) {
                            Surface(
                                color = InfoBlueContainer,
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, InfoBlue.copy(alpha = 0.4f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = alertTestFeedback,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Medium,
                                    color = OnInfoBlueContainer,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(color = InkOutline.copy(alpha = 0.6f))

                Text(
                    text = "Respalda o restaura todas tus órdenes locales ($totalOrdersCount guardadas) en formato JSON.",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSecondary
                )

                Button(
                    onClick = onExportBackup,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CobaltPrimary,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("export_backup_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.CloudUpload,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Exportar respaldo (Backup)",
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }

                Button(
                    onClick = onRestoreBackup,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = TechCyanSecondary,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("restore_backup_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.FileOpen,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Restaurar respaldo",
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }

                HorizontalDivider(color = InkOutline.copy(alpha = 0.6f))

                OutlinedButton(
                    onClick = onOpenWhatsNew,
                    border = BorderStroke(1.dp, EmeraldGreen),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("settings_open_whats_new_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = null,
                        tint = EmeraldGreen,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Ver novedades de esta versión",
                        fontWeight = FontWeight.Bold,
                        color = EmeraldGreen,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                OutlinedButton(
                    onClick = onOpenTutorial,
                    border = BorderStroke(1.dp, TechCyanSecondary),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("settings_open_tutorial_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.HelpOutline,
                        contentDescription = null,
                        tint = TechCyanSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Iniciar Tour Guiado Completo",
                        fontWeight = FontWeight.SemiBold,
                        color = TechCyanSecondary
                    )
                }

                OutlinedButton(
                    onClick = onCheckUpdates,
                    border = BorderStroke(1.dp, CobaltPrimary),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("settings_check_updates_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.SystemUpdate,
                        contentDescription = null,
                        tint = CobaltPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Buscar actualizaciones (v${BuildConfig.VERSION_NAME})",
                        fontWeight = FontWeight.SemiBold,
                        color = CobaltPrimary
                    )
                }

                HorizontalDivider(color = InkOutline.copy(alpha = 0.6f))

                Surface(
                    color = SlateNeutralContainer,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, InkOutline.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_gemini_api_card")
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = null,
                                tint = CobaltPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "API Key Gemini (Identificador por Foto)",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = InkPrimary
                                )
                                Text(
                                    text = "Opcional: habilita la identificación visual de modelos con IA (Gemini 2.5 Flash).",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkSecondary
                                )
                            }
                        }

                        OutlinedTextField(
                            value = geminiApiKeyInput,
                            onValueChange = {
                                geminiApiKeyInput = it
                                geminiKeySavedFeedback = null
                            },
                            label = { Text("API Key Gemini (Identificador por Foto)") },
                            placeholder = { Text("AIzaSy...") },
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("settings_gemini_api_key_input")
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    onSaveGeminiPhotoApiKey(geminiApiKeyInput.trim())
                                    geminiKeySavedFeedback = if (geminiApiKeyInput.trim().isBlank()) {
                                        "API Key eliminada."
                                    } else {
                                        "API Key guardada en este dispositivo ✓"
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = CobaltPrimary,
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("settings_save_gemini_key_btn")
                            ) {
                                Text("Guardar clave", fontWeight = FontWeight.Bold, color = Color.White)
                            }

                            OutlinedButton(
                                onClick = {
                                    runCatching {
                                        context.startActivity(
                                            Intent(
                                                Intent.ACTION_VIEW,
                                                Uri.parse(GeminiModelIdentifierPrompt.GOOGLE_AI_STUDIO_APIKEY_URL)
                                            )
                                        )
                                    }.onFailure {
                                        Toast.makeText(
                                            context,
                                            "No se pudo abrir Google AI Studio",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                },
                                border = BorderStroke(1.dp, CobaltPrimary),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("settings_open_aistudio_link_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.OpenInBrowser,
                                    contentDescription = null,
                                    tint = CobaltPrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Google AI Studio", fontWeight = FontWeight.Bold, color = CobaltPrimary)
                            }
                        }

                        if (!geminiKeySavedFeedback.isNullOrBlank()) {
                            Text(
                                text = geminiKeySavedFeedback.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = EmeraldGreen
                            )
                        }
                    }
                }

                HorizontalDivider(color = InkOutline.copy(alpha = 0.6f))

                Surface(
                    color = SlateNeutralContainer,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, InkOutline.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_feedback_card")
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.BugReport,
                                contentDescription = null,
                                tint = CobaltPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                            Column {
                                Text(
                                    text = "Reportar un problema o sugerencia",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = InkPrimary
                                )
                                Text(
                                    text = "Envía tu comentario directo al desarrollador.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkSecondary
                                )
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            FeedbackCategory.entries.forEach { category ->
                                val isSelected = selectedFeedbackCategory == category
                                FilterChip(
                                    selected = isSelected,
                                    onClick = {
                                        selectedFeedbackCategory = category
                                        localFeedbackError = null
                                    },
                                    label = {
                                        Text(
                                            text = category.label,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = CobaltContainer,
                                        selectedLabelColor = OnCobaltContainer
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }

                        OutlinedTextField(
                            value = feedbackMessageInput,
                            onValueChange = {
                                feedbackMessageInput = it
                                localFeedbackError = null
                            },
                            label = { Text("Escribe tu comentario o detalle") },
                            placeholder = { Text("Qué ocurrió, en qué pantalla estabas o qué sugerís...") },
                            minLines = 3,
                            maxLines = 5,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("settings_report_message_input")
                        )

                        if (localFeedbackError != null) {
                            Text(
                                text = localFeedbackError.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                color = CrimsonRed
                            )
                        }

                        val isSendingReport = reportSubmitState is ReportSubmitUiState.Loading
                        Button(
                            onClick = {
                                if (feedbackMessageInput.trim().isBlank()) {
                                    localFeedbackError = "Escribe un comentario antes de enviar."
                                } else {
                                    onSubmitProblemReport(
                                        selectedFeedbackCategory.label,
                                        feedbackMessageInput,
                                        supabaseUrlInput,
                                        supabaseKeyInput,
                                        tallerIdInput
                                    )
                                }
                            },
                            enabled = !isSendingReport,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CobaltPrimary,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("settings_submit_report_button")
                        ) {
                            if (isSendingReport) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    color = Color.White,
                                    strokeWidth = 2.dp
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Enviando reporte...", color = Color.White, fontWeight = FontWeight.Bold)
                            } else {
                                Text("Enviar reporte", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }

                        if (reportSubmitState is ReportSubmitUiState.Success) {
                            Surface(
                                color = EmeraldGreenContainer,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, EmeraldGreen),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("settings_report_success_banner")
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = reportSubmitState.message,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Bold,
                                        color = OnEmeraldContainer
                                    )
                                    Button(
                                        onClick = {
                                            val waUrl = UrgentReportWhatsAppHelper.buildUrl(
                                                categoria = reportSubmitState.category,
                                                mensaje = reportSubmitState.submittedText,
                                                versionApp = BuildConfig.VERSION_NAME,
                                                emailUsuario = authSession.email.ifBlank { "Invitado" },
                                                configuredVipTarget = vipPurchaseUrlInput
                                            )
                                            runCatching {
                                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(waUrl)))
                                            }.onFailure {
                                                Toast.makeText(
                                                    context,
                                                    "No se pudo abrir WhatsApp en este dispositivo",
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = WhatsAppGreen,
                                            contentColor = Color.White
                                        ),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 48.dp)
                                            .testTag("settings_report_urgent_whatsapp_btn")
                                    ) {
                                        Text(
                                            text = "Avisar urgente por WhatsApp",
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        } else if (reportSubmitState is ReportSubmitUiState.Error) {
                            Surface(
                                color = CrimsonRedContainer,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, CrimsonRed.copy(alpha = 0.45f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = reportSubmitState.message,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = OnCrimsonContainer
                                    )
                                    OutlinedButton(
                                        onClick = {
                                            val waUrl = UrgentReportWhatsAppHelper.buildUrl(
                                                categoria = reportSubmitState.category,
                                                mensaje = reportSubmitState.attemptedText,
                                                versionApp = BuildConfig.VERSION_NAME,
                                                emailUsuario = authSession.email.ifBlank { "Invitado" },
                                                configuredVipTarget = vipPurchaseUrlInput
                                            )
                                            runCatching {
                                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(waUrl)))
                                            }
                                        },
                                        border = BorderStroke(1.dp, WhatsAppGreen),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 48.dp)
                                    ) {
                                        Text(
                                            text = "Avisar urgente por WhatsApp",
                                            color = WhatsAppGreen,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                HorizontalDivider(color = InkOutline.copy(alpha = 0.4f))

                if (adminUnlocked) {
                    Surface(
                        color = InfoBlueContainer.copy(alpha = 0.45f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, CobaltPrimary.copy(alpha = 0.4f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_unlocked_panel")
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.CloudSync,
                                        contentDescription = null,
                                        tint = CobaltPrimary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Column {
                                        Text(
                                            text = "Panel Administrador",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = InkPrimary
                                        )
                                        Text(
                                            text = "Configuración técnica Supabase y licencias VIP",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = InkSecondary
                                        )
                                    }
                                }
                                TextButton(onClick = { adminUnlocked = false }) {
                                    Text("Ocultar", color = InkSecondary)
                                }
                            }

                            if (deviceId.isNotBlank()) {
                                Text(
                                    text = "Device ID: $deviceId",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = InkSecondary
                                )
                            }

                            val fieldColors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = CobaltPrimary,
                                unfocusedBorderColor = InkOutline,
                                focusedLabelColor = CobaltPrimary,
                                unfocusedLabelColor = InkSecondary,
                                focusedTextColor = InkPrimary,
                                unfocusedTextColor = InkPrimary
                            )

                            OutlinedTextField(
                                value = supabaseUrlInput,
                                onValueChange = { supabaseUrlInput = it },
                                label = { Text("Supabase URL") },
                                singleLine = true,
                                colors = fieldColors,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("cloud_supabase_url_input")
                            )

                            OutlinedTextField(
                                value = supabaseKeyInput,
                                onValueChange = { supabaseKeyInput = it },
                                label = { Text("Supabase Anon Key") },
                                placeholder = { Text("sb_publishable_...") },
                                singleLine = true,
                                colors = fieldColors,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("cloud_supabase_key_input")
                            )

                            OutlinedTextField(
                                value = tallerIdInput,
                                onValueChange = { tallerIdInput = it },
                                label = { Text("ID de Taller") },
                                singleLine = true,
                                colors = fieldColors,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("cloud_taller_id_input")
                            )

                            OutlinedTextField(
                                value = vipPurchaseUrlInput,
                                onValueChange = { vipPurchaseUrlInput = it },
                                label = { Text("Enlace de pago o WhatsApp VIP (opcional)") },
                                placeholder = { Text("Por defecto: +5491154703299 o link https://...") },
                                singleLine = true,
                                colors = fieldColors,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("vip_purchase_url_input")
                            )

                            val isSyncing = cloudSyncState is CloudSyncUiState.Syncing
                            Button(
                                onClick = {
                                    onSaveCloudConfig(supabaseUrlInput, supabaseKeyInput, tallerIdInput)
                                    onSaveVipPurchaseUrl(vipPurchaseUrlInput)
                                    if (isVipActive) {
                                        onTestAndSyncNow(supabaseUrlInput, supabaseKeyInput, tallerIdInput)
                                    } else {
                                        onDismiss()
                                        onOpenAccountVip(AccountVipTab.VIP, ProLockedFeature.CLOUD_AUTO_SYNC)
                                    }
                                },
                                enabled = !isSyncing,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = CobaltPrimary,
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("cloud_sync_now_button")
                            ) {
                                if (isSyncing) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        color = Color.White,
                                        strokeWidth = 2.dp
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Sincronizando...",
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Filled.CloudDone,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Probar conexión y Sincronizar ahora",
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            when (cloudSyncState) {
                                is CloudSyncUiState.Success -> {
                                    Surface(
                                        color = EmeraldGreenContainer,
                                        shape = RoundedCornerShape(8.dp),
                                        border = BorderStroke(1.dp, EmeraldGreen.copy(alpha = 0.45f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = "${cloudSyncState.message} (${Formatters.formatDateTime(cloudSyncState.syncedAtMillis)})",
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.Bold,
                                            color = OnEmeraldContainer,
                                            modifier = Modifier.padding(10.dp)
                                        )
                                    }
                                }
                                is CloudSyncUiState.Error -> {
                                    Surface(
                                        color = CrimsonRedContainer,
                                        shape = RoundedCornerShape(8.dp),
                                        border = BorderStroke(1.dp, CrimsonRed.copy(alpha = 0.45f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = cloudSyncState.message,
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = OnCrimsonContainer,
                                            modifier = Modifier.padding(10.dp)
                                        )
                                    }
                                }
                                else -> {
                                    if (cloudSyncConfig.lastSyncMillis > 0L) {
                                        Text(
                                            text = "Última sincronización: ${Formatters.formatDateTime(cloudSyncConfig.lastSyncMillis)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = InkSecondary
                                        )
                                    }
                                }
                            }

                            HorizontalDivider(color = InkOutline.copy(alpha = 0.45f))

                            Surface(
                                color = WorkshopSurface,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, InkOutline.copy(alpha = 0.65f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("admin_license_generator_section")
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.VpnKey,
                                            contentDescription = null,
                                            tint = CobaltPrimary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Column {
                                            Text(
                                                text = "Generador Rápido de Licencias",
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = InkPrimary
                                            )
                                            Text(
                                                text = "Genera un código aleatorio y lo inserta en Supabase al instante.",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = InkSecondary
                                            )
                                        }
                                    }

                                    val isGenerating = adminLicenseGenState is AdminLicenseGenUiState.Loading
                                    Button(
                                        onClick = {
                                            onSaveCloudConfig(supabaseUrlInput, supabaseKeyInput, tallerIdInput)
                                            onGenerateAdminLicense(
                                                AdminLicensePlanType.MENSUAL,
                                                supabaseUrlInput,
                                                supabaseKeyInput,
                                                tallerIdInput
                                            )
                                        },
                                        enabled = !isGenerating,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = CobaltPrimary,
                                            contentColor = Color.White
                                        ),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                            .testTag("admin_gen_monthly_license_btn")
                                    ) {
                                        if (isGenerating) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(16.dp),
                                                color = Color.White,
                                                strokeWidth = 2.dp
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text("Creando en Supabase...", color = Color.White, fontWeight = FontWeight.Bold)
                                        } else {
                                            Text(
                                                text = "Crear Código Mensual (30 días)",
                                                color = Color.White,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }

                                    Button(
                                        onClick = {
                                            onSaveCloudConfig(supabaseUrlInput, supabaseKeyInput, tallerIdInput)
                                            onGenerateAdminLicense(
                                                AdminLicensePlanType.VITALICIA,
                                                supabaseUrlInput,
                                                supabaseKeyInput,
                                                tallerIdInput
                                            )
                                        },
                                        enabled = !isGenerating,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = AmberWarning,
                                            contentColor = Color.White
                                        ),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                            .testTag("admin_gen_lifetime_license_btn")
                                    ) {
                                        Text(
                                            text = if (isGenerating) "Creando en Supabase..." else "Crear Código Vitalicio",
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }

                                    when (adminLicenseGenState) {
                                        is AdminLicenseGenUiState.Success -> {
                                            Surface(
                                                color = EmeraldGreenContainer,
                                                shape = RoundedCornerShape(10.dp),
                                                border = BorderStroke(1.dp, EmeraldGreen),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .testTag("admin_generated_license_card")
                                            ) {
                                                Column(
                                                    modifier = Modifier.padding(12.dp),
                                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.SpaceBetween,
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Column {
                                                            Text(
                                                                text = "Código listo y activo en Supabase",
                                                                style = MaterialTheme.typography.labelSmall,
                                                                color = OnEmeraldContainer
                                                            )
                                                            Text(
                                                                text = adminLicenseGenState.codigo,
                                                                fontFamily = JetBrainsMonoFontFamily,
                                                                style = MaterialTheme.typography.titleMedium,
                                                                fontWeight = FontWeight.ExtraBold,
                                                                color = OnEmeraldContainer
                                                            )
                                                        }
                                                        ProBadgePill(
                                                            label = if (adminLicenseGenState.planType == AdminLicensePlanType.VITALICIA) "VITALICIA" else "MENSUAL"
                                                        )
                                                    }

                                                    Text(
                                                        text = if (adminLicenseGenState.fechaVencimientoMillis != null) {
                                                            "Vence el ${Formatters.formatDate(adminLicenseGenState.fechaVencimientoMillis)}"
                                                        } else {
                                                            "Sin vencimiento (De por vida)"
                                                        },
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = OnEmeraldContainer
                                                    )

                                                    Button(
                                                        onClick = {
                                                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                                            clipboard?.setPrimaryClip(
                                                                ClipData.newPlainText(
                                                                    "Codigo VIP TallerFix",
                                                                    adminLicenseGenState.codigo
                                                                )
                                                            )
                                                            Toast.makeText(
                                                                context,
                                                                "Código ${adminLicenseGenState.codigo} copiado",
                                                                Toast.LENGTH_SHORT
                                                            ).show()
                                                            val waUrl = AdminLicenseGenerator.buildWhatsAppShareUrl(
                                                                codigo = adminLicenseGenState.codigo,
                                                                planType = adminLicenseGenState.planType,
                                                                fechaVencimientoMillis = adminLicenseGenState.fechaVencimientoMillis
                                                            )
                                                            runCatching {
                                                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(waUrl)))
                                                            }.onFailure {
                                                                Toast.makeText(
                                                                    context,
                                                                    "No se pudo abrir WhatsApp en este dispositivo",
                                                                    Toast.LENGTH_SHORT
                                                                ).show()
                                                            }
                                                        },
                                                        colors = ButtonDefaults.buttonColors(
                                                            containerColor = EmeraldGreen,
                                                            contentColor = Color.White
                                                        ),
                                                        shape = RoundedCornerShape(10.dp),
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .height(48.dp)
                                                            .testTag("admin_copy_whatsapp_license_btn")
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Filled.ContentCopy,
                                                            contentDescription = null,
                                                            tint = Color.White,
                                                            modifier = Modifier.size(16.dp)
                                                        )
                                                        Spacer(modifier = Modifier.width(8.dp))
                                                        Text(
                                                            text = "Copiar y enviar por WhatsApp",
                                                            color = Color.White,
                                                            fontWeight = FontWeight.Bold,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                        is AdminLicenseGenUiState.Error -> {
                                            Surface(
                                                color = CrimsonRedContainer,
                                                shape = RoundedCornerShape(8.dp),
                                                border = BorderStroke(1.dp, CrimsonRed.copy(alpha = 0.45f)),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Text(
                                                    text = adminLicenseGenState.message,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = OnCrimsonContainer,
                                                    modifier = Modifier.padding(10.dp)
                                                )
                                            }
                                        }
                                        else -> Unit
                                    }
                                }
                            }

                            HorizontalDivider(color = InkOutline.copy(alpha = 0.45f))

                            OutlinedButton(
                                onClick = {
                                    onSaveCloudConfig(supabaseUrlInput, supabaseKeyInput, tallerIdInput)
                                    onOpenAdminUserReports(supabaseUrlInput, supabaseKeyInput, tallerIdInput)
                                },
                                border = BorderStroke(1.dp, CobaltPrimary),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("admin_view_user_reports_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.BugReport,
                                    contentDescription = null,
                                    tint = CobaltPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Ver reportes de usuarios",
                                    color = CobaltPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                } else {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        TextButton(
                            onClick = { showAdminPinDialog = true },
                            modifier = Modifier.testTag("settings_admin_access_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Lock,
                                contentDescription = null,
                                tint = InkSecondary.copy(alpha = 0.7f),
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Acceso Administrador",
                                style = MaterialTheme.typography.labelMedium,
                                color = InkSecondary.copy(alpha = 0.75f)
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (adminUnlocked) {
                        onSaveCloudConfig(supabaseUrlInput, supabaseKeyInput, tallerIdInput)
                        onSaveVipPurchaseUrl(vipPurchaseUrlInput)
                    }
                    onResetAdminLicenseGenState()
                    onResetReportSubmitState()
                    onDismiss()
                }
            ) {
                Text("Cerrar", color = InkSecondary)
            }
        }
    )
}

@Composable
fun BackupStatusDialog(
    backupState: BackupUiState,
    onDismiss: () -> Unit,
    onShareExportedFile: (android.net.Uri) -> Unit,
    onConfirmRestore: (List<RepairOrder>, List<SparePart>, RestoreMode) -> Unit
) {
    if (backupState is BackupUiState.Idle) return

    AlertDialog(
        onDismissRequest = {
            if (backupState !is BackupUiState.Processing) onDismiss()
        },
        containerColor = WorkshopSurface,
        title = {
            Text(
                text = when (backupState) {
                    is BackupUiState.Processing -> "Procesando respaldo"
                    is BackupUiState.ExportSuccess -> "Respaldo exportado"
                    is BackupUiState.RestoreConfirmPending -> "Restaurar respaldo JSON"
                    is BackupUiState.RestoreSuccess -> "Restauración completada"
                    is BackupUiState.Error -> "Error en respaldo"
                    is BackupUiState.Idle -> ""
                },
                style = MaterialTheme.typography.titleLarge,
                color = InkPrimary
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                when (backupState) {
                    is BackupUiState.Processing -> {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                color = CobaltPrimary,
                                strokeWidth = 2.5.dp
                            )
                            Text(
                                text = backupState.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = InkPrimary
                            )
                        }
                    }

                    is BackupUiState.ExportSuccess -> {
                        Surface(
                            color = EmeraldGreenContainer,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, EmeraldGreen.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = null,
                                    tint = EmeraldGreen
                                )
                                Text(
                                    text = "Se guardaron ${backupState.exportedCount} órdenes en el archivo JSON.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = OnEmeraldContainer
                                )
                            }
                        }
                        Text(
                            text = "También puedes compartir este respaldo por WhatsApp o Google Drive ahora mismo.",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSecondary
                        )
                    }

                    is BackupUiState.RestoreConfirmPending -> {
                        val partsCountText = if (backupState.spareParts.isNotEmpty()) {
                            " y ${backupState.spareParts.size} repuesto(s)"
                        } else {
                            ""
                        }
                        Text(
                            text = "Se encontraron ${backupState.orders.size} órdenes$partsCountText en el archivo seleccionado.",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = InkPrimary
                        )
                        if (backupState.duplicateCount > 0) {
                            Surface(
                                color = AmberWarningContainer,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "${backupState.duplicateCount} código(s) de orden ya existen en tu historial actual.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = OnAmberContainer,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }
                        Text(
                            text = "¿Cómo deseas importar el respaldo?",
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkSecondary
                        )

                        Button(
                            onClick = {
                                onConfirmRestore(
                                    backupState.orders,
                                    backupState.spareParts,
                                    RestoreMode.MERGE_SKIP_DUPLICATES
                                )
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CobaltPrimary,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("restore_merge_button")
                        ) {
                            Text(
                                text = "Fusionar (omitir duplicados)",
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }

                        Button(
                            onClick = {
                                onConfirmRestore(
                                    backupState.orders,
                                    backupState.spareParts,
                                    RestoreMode.REPLACE_ALL
                                )
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CrimsonRed,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("restore_replace_button")
                        ) {
                            Text(
                                text = "Reemplazar historial completo",
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }

                    is BackupUiState.RestoreSuccess -> {
                        val s = backupState.summary
                        Surface(
                            color = EmeraldGreenContainer,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, EmeraldGreen.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = if (s.mode == RestoreMode.REPLACE_ALL) {
                                        "Historial reemplazado: ${s.importedCount} órdenes restauradas."
                                    } else {
                                        "Órdenes importadas: ${s.importedCount}"
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = OnEmeraldContainer
                                )
                                if (s.importedSparePartsCount > 0) {
                                    Text(
                                        text = "Repuestos restaurados: ${s.importedSparePartsCount}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = OnEmeraldContainer
                                    )
                                }
                                if (s.skippedDuplicatesCount > 0) {
                                    Text(
                                        text = "Duplicados omitidos: ${s.skippedDuplicatesCount}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = OnEmeraldContainer
                                    )
                                }
                            }
                        }
                    }

                    is BackupUiState.Error -> {
                        Surface(
                            color = CrimsonRedContainer,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, CrimsonRed.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = backupState.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = OnCrimsonContainer,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    is BackupUiState.Idle -> Unit
                }
            }
        },
        confirmButton = {
            when (backupState) {
                is BackupUiState.ExportSuccess -> {
                    Button(
                        onClick = { onShareExportedFile(backupState.fileUri) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EmeraldGreen,
                            contentColor = Color.White
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Share,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Compartir", color = Color.White)
                    }
                }

                is BackupUiState.RestoreSuccess,
                is BackupUiState.Error -> {
                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CobaltPrimary,
                            contentColor = Color.White
                        )
                    ) {
                        Text("Aceptar", color = Color.White)
                    }
                }

                else -> Unit
            }
        },
        dismissButton = {
            if (backupState !is BackupUiState.Processing &&
                backupState !is BackupUiState.RestoreSuccess &&
                backupState !is BackupUiState.Error
            ) {
                TextButton(onClick = onDismiss) {
                    Text(
                        text = if (backupState is BackupUiState.RestoreConfirmPending) "Cancelar" else "Cerrar",
                        color = InkSecondary
                    )
                }
            }
        }
    )
}

@Composable
fun UpdateDialog(
    updateState: UpdateState,
    onDismiss: () -> Unit,
    onCheckUpdates: () -> Unit,
    onDownloadUpdate: (ReleaseInfo) -> Unit,
    onRequestInstallPermission: () -> Unit,
    onInstallApk: (File) -> Unit
) {
    AlertDialog(
        onDismissRequest = {
            if (updateState !is UpdateState.Downloading) onDismiss()
        },
        containerColor = WorkshopSurface,
        icon = {
            Icon(
                imageVector = Icons.Filled.SystemUpdate,
                contentDescription = null,
                tint = CobaltPrimary,
                modifier = Modifier.size(30.dp)
            )
        },
        title = {
            Text(
                text = "Actualizaciones de TallerFix",
                style = MaterialTheme.typography.titleLarge,
                color = InkPrimary
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Surface(
                    color = SlateNeutralContainer,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Versión instalada",
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkSecondary
                        )
                        Text(
                            text = "v${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.labelLarge,
                            color = InkPrimary
                        )
                    }
                }

                when (updateState) {
                    is UpdateState.Idle -> {
                        Text(
                            text = "Consulta GitHub Releases para verificar si existe una nueva versión disponible.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkSecondary
                        )
                    }

                    is UpdateState.Checking -> {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                color = CobaltPrimary,
                                strokeWidth = 2.5.dp
                            )
                            Text(
                                text = "Consultando última versión en GitHub...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = InkPrimary
                            )
                        }
                    }

                    is UpdateState.UpToDate -> {
                        Surface(
                            color = EmeraldGreenContainer,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, EmeraldGreen.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = null,
                                    tint = EmeraldGreen
                                )
                                Text(
                                    text = "Ya tienes la versión más reciente (v${updateState.currentVersion}).",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = OnEmeraldContainer
                                )
                            }
                        }
                    }

                    is UpdateState.UpdateAvailable -> {
                        val release = updateState.release
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(
                                color = InfoBlueContainer,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = "Nueva versión disponible: ${release.tagName}",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = OnInfoBlueContainer
                                    )
                                    if (release.apkAsset != null) {
                                        val sizeMb = release.apkAsset.sizeBytes / (1024.0 * 1024.0)
                                        Text(
                                            text = if (sizeMb > 0.05) {
                                                "${release.apkAsset.name} (${String.format("%.1f", sizeMb)} MB)"
                                            } else {
                                                release.apkAsset.name
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = OnInfoBlueContainer
                                        )
                                    }
                                }
                            }
                            if (release.body.isNotBlank()) {
                                Text(
                                    text = release.body.take(320),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkSecondary
                                )
                            }
                        }
                    }

                    is UpdateState.Downloading -> {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "Descargando ${updateState.release.tagName}...",
                                style = MaterialTheme.typography.titleSmall,
                                color = InkPrimary
                            )
                            if (updateState.progressPercent in 0..100) {
                                LinearProgressIndicator(
                                    progress = { updateState.progressPercent / 100f },
                                    modifier = Modifier.fillMaxWidth(),
                                    color = CobaltPrimary,
                                    trackColor = SlateNeutralContainer
                                )
                                Text(
                                    text = "${updateState.progressPercent}% completado",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = InkSecondary
                                )
                            } else {
                                LinearProgressIndicator(
                                    modifier = Modifier.fillMaxWidth(),
                                    color = CobaltPrimary,
                                    trackColor = SlateNeutralContainer
                                )
                            }
                        }
                    }

                    is UpdateState.PermissionRequired -> {
                        Surface(
                            color = AmberWarningContainer,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Security,
                                    contentDescription = null,
                                    tint = OnAmberContainer
                                )
                                Text(
                                    text = "APK descargado. Para instalarlo, autoriza el permiso \"Instalar apps desconocidas\" para TallerFix en Ajustes.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = OnAmberContainer
                                )
                            }
                        }
                    }

                    is UpdateState.ReadyToInstall -> {
                        Surface(
                            color = EmeraldGreenContainer,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = null,
                                    tint = EmeraldGreen
                                )
                                Text(
                                    text = "Actualización ${updateState.release.tagName} lista para instalar.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = OnEmeraldContainer
                                )
                            }
                        }
                    }

                    is UpdateState.Error -> {
                        Surface(
                            color = CrimsonRedContainer,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, CrimsonRed.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Error,
                                    contentDescription = null,
                                    tint = CrimsonRed
                                )
                                Text(
                                    text = updateState.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = OnCrimsonContainer
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            when (updateState) {
                is UpdateState.Idle,
                is UpdateState.UpToDate,
                is UpdateState.Error -> {
                    Button(
                        onClick = onCheckUpdates,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CobaltPrimary,
                            contentColor = Color.White
                        ),
                        modifier = Modifier.testTag("check_updates_confirm_button")
                    ) {
                        Text(
                            text = if (updateState is UpdateState.Error) "Reintentar" else "Buscar ahora",
                            color = Color.White
                        )
                    }
                }

                is UpdateState.UpdateAvailable -> {
                    Button(
                        onClick = { onDownloadUpdate(updateState.release) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EmeraldGreen,
                            contentColor = Color.White
                        ),
                        modifier = Modifier.testTag("download_update_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Download,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Descargar e instalar", color = Color.White)
                    }
                }

                is UpdateState.PermissionRequired -> {
                    Button(
                        onClick = onRequestInstallPermission,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AmberWarning,
                            contentColor = Color.White
                        ),
                        modifier = Modifier.testTag("grant_install_permission_button")
                    ) {
                        Text("Abrir Ajustes", color = Color.White)
                    }
                }

                is UpdateState.ReadyToInstall -> {
                    Button(
                        onClick = { onInstallApk(updateState.apkFile) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EmeraldGreen,
                            contentColor = Color.White
                        ),
                        modifier = Modifier.testTag("install_apk_button")
                    ) {
                        Text("Instalar APK", color = Color.White)
                    }
                }

                is UpdateState.Checking,
                is UpdateState.Downloading -> Unit
            }
        },
        dismissButton = {
            if (updateState !is UpdateState.Downloading) {
                TextButton(onClick = onDismiss) {
                    Text("Cerrar", color = InkSecondary)
                }
            }
        }
    )
}
