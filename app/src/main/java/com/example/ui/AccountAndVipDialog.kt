package com.example.ui

import android.content.Intent
import android.net.Uri
import android.widget.Toast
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sync.AuthUiState
import com.example.sync.CloudSyncConfig
import com.example.sync.CloudSyncUiState
import com.example.sync.LicenseUiState
import com.example.sync.PlanLimits
import com.example.sync.ProLockedFeature
import com.example.sync.SupabaseAuthSession
import com.example.sync.VipLicenseState
import com.example.sync.VipPurchaseLinkHelper
import com.example.sync.VipTrialState
import com.example.util.Formatters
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
import com.example.ui.theme.WorkshopBackground
import com.example.ui.theme.WorkshopSurface

enum class AccountVipTab {
    ACCOUNT,
    VIP
}

private val GoldAccent = Color(0xFFD97706)
private val GoldBright = Color(0xFFF59E0B)
private val GoldSoft = Color(0xFFFEF3C7)
private val GoldDeepText = Color(0xFF78350F)

@Composable
fun ProBadgePill(
    label: String = "PRO",
    modifier: Modifier = Modifier
) {
    Surface(
        color = GoldSoft,
        shape = RoundedCornerShape(999.dp),
        border = BorderStroke(1.dp, GoldBright),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Star,
                contentDescription = null,
                tint = GoldAccent,
                modifier = Modifier.size(11.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontSize = 10.sp,
                fontWeight = FontWeight.ExtraBold,
                color = GoldDeepText,
                maxLines = 1
            )
        }
    }
}

@Composable
fun AccountVipTopBarPill(
    isLoggedIn: Boolean,
    isVipActive: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = if (isVipActive) GoldSoft else Color.White.copy(alpha = 0.16f),
        shape = RoundedCornerShape(999.dp),
        border = BorderStroke(
            width = 1.dp,
            color = if (isVipActive) GoldBright else Color.White.copy(alpha = 0.45f)
        ),
        modifier = modifier
            .heightIn(min = 36.dp)
            .clip(RoundedCornerShape(999.dp))
            .clickable(onClick = onClick)
            .spotlightTarget(com.example.model.SpotlightTargetId.TOPBAR_ACCOUNT_VIP_PILL)
            .testTag("topbar_account_vip_button")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = if (isVipActive) Icons.Filled.Star else Icons.Filled.AccountCircle,
                contentDescription = if (isVipActive) "TallerFix VIP Activo" else "Mi Cuenta y PRO",
                tint = if (isVipActive) GoldAccent else Color.White,
                modifier = Modifier.size(15.dp)
            )
            Text(
                text = when {
                    isVipActive -> "VIP ✓"
                    isLoggedIn -> "PRO"
                    else -> "Cuenta"
                },
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = if (isVipActive) GoldDeepText else Color.White,
                maxLines = 1
            )
        }
    }
}

@Composable
fun ProFeatureLockCard(
    featureTitle: String,
    featureDescription: String,
    onUnlockClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = WorkshopSurface),
        border = BorderStroke(1.5.dp, GoldBright.copy(alpha = 0.85f)),
        shape = RoundedCornerShape(18.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(GoldSoft.copy(alpha = 0.45f), WorkshopSurface)
                    )
                )
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(GoldSoft),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Lock,
                        contentDescription = null,
                        tint = GoldAccent,
                        modifier = Modifier.size(24.dp)
                    )
                }
                ProBadgePill(label = "PRO")
            }

            Text(
                text = featureTitle,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = InkPrimary
            )

            Text(
                text = featureDescription,
                style = MaterialTheme.typography.bodyMedium,
                color = InkSecondary
            )

            Button(
                onClick = onUnlockClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = GoldAccent,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("unlock_pro_feature_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.Star,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Activar TallerFix PRO / VIP",
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
    }
}

@Composable
fun AccountAndVipDialog(
    initialTab: AccountVipTab,
    lockedFeaturePrompt: ProLockedFeature?,
    activeOrdersCount: Int,
    cloudSyncConfig: CloudSyncConfig,
    authSession: SupabaseAuthSession,
    vipLicense: VipLicenseState,
    vipTrial: VipTrialState = VipTrialState(),
    isTesterBetaMode: Boolean = false,
    authUiState: AuthUiState,
    licenseUiState: LicenseUiState,
    cloudSyncState: CloudSyncUiState,
    onSignUp: (email: String, password: String, anonKeyOverride: String?) -> Unit,
    onSignIn: (email: String, password: String, anonKeyOverride: String?) -> Unit,
    onSignOut: () -> Unit,
    onSyncNow: () -> Unit,
    onActivateLicense: (code: String, anonKeyOverride: String?) -> Unit,
    onRefreshLinkedLicense: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var activeTab by remember(initialTab) { mutableStateOf(initialTab) }
    var isRegisterMode by remember { mutableStateOf(false) }
    var emailInput by remember(authSession.email) { mutableStateOf(authSession.email) }
    var passwordInput by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var licenseCodeInput by remember(vipLicense.codigo) { mutableStateOf(vipLicense.codigo) }

    val hasValidLicense = vipLicense.isCurrentlyActive()
    val hasActiveTrial = !hasValidLicense && vipTrial.isCurrentlyActive()
    val isVipActive = hasValidLicense || hasActiveTrial || isTesterBetaMode
    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = CobaltPrimary,
        unfocusedBorderColor = InkOutline,
        focusedLabelColor = CobaltPrimary,
        unfocusedLabelColor = InkSecondary,
        focusedTextColor = InkPrimary,
        unfocusedTextColor = InkPrimary
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = WorkshopSurface,
        icon = {
            Icon(
                imageVector = if (activeTab == AccountVipTab.VIP) Icons.Filled.Star else Icons.Filled.AccountCircle,
                contentDescription = null,
                tint = if (activeTab == AccountVipTab.VIP) GoldAccent else CobaltPrimary,
                modifier = Modifier.size(30.dp)
            )
        },
        title = {
            Text(
                text = if (activeTab == AccountVipTab.VIP) "TallerFix PRO / VIP" else "Mi Cuenta TallerFix",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = InkPrimary
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Segmented tab selector
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AccountVipTabChip(
                        label = "Mi Cuenta",
                        selected = activeTab == AccountVipTab.ACCOUNT,
                        isGold = false,
                        onClick = { activeTab = AccountVipTab.ACCOUNT },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("dialog_tab_account")
                    )
                    AccountVipTabChip(
                        label = "PRO / VIP",
                        selected = activeTab == AccountVipTab.VIP,
                        isGold = true,
                        onClick = { activeTab = AccountVipTab.VIP },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("dialog_tab_vip")
                    )
                }

                if (lockedFeaturePrompt != null && !isVipActive) {
                    Surface(
                        color = GoldSoft,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, GoldBright),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = "Función PRO: ${lockedFeaturePrompt.title}",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = GoldDeepText
                            )
                            Text(
                                text = lockedFeaturePrompt.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = GoldDeepText
                            )
                        }
                    }
                }

                if (!cloudSyncConfig.hasValidKey) {
                    Surface(
                        color = AmberWarningContainer,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, AmberWarning.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "La conexión en la nube aún no está configurada. Un administrador puede habilitarla en Ajustes → Acceso Administrador.",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium,
                            color = OnAmberContainer,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }

                if (activeTab == AccountVipTab.ACCOUNT) {
                    Text(
                        text = "Respalda tu taller en la nube y recupera tus órdenes, repuestos y licencia VIP al reinstalar o cambiar de equipo.",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSecondary
                    )

                    if (authSession.isLoggedIn) {
                        Surface(
                            color = EmeraldGreenContainer,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, EmeraldGreen.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Verified,
                                        contentDescription = null,
                                        tint = EmeraldGreen,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = "Sesión conectada",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = OnEmeraldContainer
                                    )
                                }
                                Text(
                                    text = authSession.email,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = OnEmeraldContainer
                                )
                                Text(
                                    text = "ID: ${authSession.userId.take(12)}...",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = OnEmeraldContainer.copy(alpha = 0.85f)
                                )
                            }
                        }

                        Button(
                            onClick = {
                                if (isVipActive) {
                                    onSyncNow()
                                } else {
                                    onRefreshLinkedLicense()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CobaltPrimary,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("account_recover_sync_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CloudDownload,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isVipActive) "Sincronizar con la nube ahora" else "Verificar licencia VIP vinculada",
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }

                        OutlinedButton(
                            onClick = { activeTab = AccountVipTab.VIP },
                            border = BorderStroke(1.dp, GoldBright),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Star,
                                contentDescription = null,
                                tint = GoldAccent,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isVipActive) "Ver mi Licencia VIP ✓" else "Activar Código TallerFix PRO / VIP",
                                fontWeight = FontWeight.Bold,
                                color = GoldDeepText
                            )
                        }

                        TextButton(
                            onClick = onSignOut,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("account_sign_out_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Logout,
                                contentDescription = null,
                                tint = CrimsonRed,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Cerrar sesión",
                                fontWeight = FontWeight.Bold,
                                color = CrimsonRed
                            )
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            AccountVipTabChip(
                                label = "Iniciar sesión",
                                selected = !isRegisterMode,
                                isGold = false,
                                onClick = { isRegisterMode = false },
                                modifier = Modifier.weight(1f)
                            )
                            AccountVipTabChip(
                                label = "Crear cuenta",
                                selected = isRegisterMode,
                                isGold = false,
                                onClick = { isRegisterMode = true },
                                modifier = Modifier.weight(1f)
                            )
                        }

                        OutlinedTextField(
                            value = emailInput,
                            onValueChange = { emailInput = it },
                            label = { Text("Email") },
                            placeholder = { Text("taller@ejemplo.com") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            colors = fieldColors,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("auth_email_input")
                        )

                        OutlinedTextField(
                            value = passwordInput,
                            onValueChange = { passwordInput = it },
                            label = { Text("Contraseña") },
                            placeholder = { Text("Mínimo 6 caracteres") },
                            singleLine = true,
                            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            trailingIcon = {
                                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                    Icon(
                                        imageVector = if (passwordVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                        contentDescription = "Mostrar contraseña",
                                        tint = InkSecondary
                                    )
                                }
                            },
                            colors = fieldColors,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("auth_password_input")
                        )

                        val isLoadingAuth = authUiState is AuthUiState.Loading
                        Button(
                            onClick = {
                                if (isRegisterMode) {
                                    onSignUp(emailInput, passwordInput, null)
                                } else {
                                    onSignIn(emailInput, passwordInput, null)
                                }
                            },
                            enabled = !isLoadingAuth,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CobaltPrimary,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("auth_submit_button")
                        ) {
                            if (isLoadingAuth) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    color = Color.White,
                                    strokeWidth = 2.dp
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (isRegisterMode) "Creando cuenta..." else "Recuperando datos...",
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            } else {
                                Text(
                                    text = if (isRegisterMode) "Crear cuenta en la nube" else "Iniciar sesión y Recuperar",
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                    }

                    when (authUiState) {
                        is AuthUiState.Success -> {
                            StatusFeedbackBanner(
                                text = authUiState.message,
                                isSuccess = true
                            )
                        }
                        is AuthUiState.Error -> {
                            StatusFeedbackBanner(
                                text = authUiState.message,
                                isSuccess = false
                            )
                        }
                        else -> Unit
                    }

                    if (cloudSyncState is CloudSyncUiState.Success && authSession.isLoggedIn) {
                        StatusFeedbackBanner(
                            text = cloudSyncState.message,
                            isSuccess = true
                        )
                    } else if (cloudSyncState is CloudSyncUiState.Error && authSession.isLoggedIn) {
                        StatusFeedbackBanner(
                            text = cloudSyncState.message,
                            isSuccess = false
                        )
                    }
                } else {
                    // VIP TAB
                    Surface(
                        color = if (isVipActive) EmeraldGreenContainer else WorkshopBackground,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(
                            1.5.dp,
                            if (isVipActive) EmeraldGreen else GoldBright.copy(alpha = 0.7f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = when {
                                        hasValidLicense || isTesterBetaMode -> "TallerFix VIP Activo ✓"
                                        hasActiveTrial -> "Prueba Gratuita VIP Activa ✓"
                                        else -> vipLicense.statusHeadline()
                                    },
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (isVipActive) OnEmeraldContainer else InkPrimary
                                )
                                ProBadgePill(
                                    label = when {
                                        hasValidLicense || isTesterBetaMode -> "VIP"
                                        hasActiveTrial -> "PRUEBA VIP"
                                        else -> "GRATIS"
                                    }
                                )
                            }
                            Text(
                                text = when {
                                    hasValidLicense -> vipLicense.statusDetail()
                                    isTesterBetaMode -> "Modo Tester Beta activo"
                                    hasActiveTrial -> vipTrial.activeBannerText()
                                    vipTrial.isExpired() ->
                                        "Tu prueba gratuita de 15 días venció el ${Formatters.formatDate(vipTrial.endsAtMillis)} • Órdenes activas: $activeOrdersCount / ${PlanLimits.FREE_ACTIVE_ORDERS_LIMIT} gratis"
                                    else -> "Órdenes activas: $activeOrdersCount / ${PlanLimits.FREE_ACTIVE_ORDERS_LIMIT} gratis"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isVipActive) OnEmeraldContainer else InkSecondary,
                                modifier = Modifier.testTag("vip_status_detail_text")
                            )
                            if (hasActiveTrial && vipTrial.endsAtMillis > 0L) {
                                Text(
                                    text = "Acceso VIP completo hasta el ${Formatters.formatDate(vipTrial.endsAtMillis)}. Activa un código Mensual o Vitalicio cuando quieras.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = OnEmeraldContainer.copy(alpha = 0.9f)
                                )
                            }
                            if (hasValidLicense && vipLicense.codigo.isNotBlank()) {
                                Text(
                                    text = "Código: ${vipLicense.codigo}",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = OnEmeraldContainer
                                )
                            }
                        }
                    }

                    if (!isVipActive) {
                        Surface(
                            color = InfoBlueContainer.copy(alpha = 0.4f),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, InfoBlue.copy(alpha = 0.3f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "Incluye TallerFix PRO / VIP:",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = OnInfoBlueContainer
                                )
                                ProLockedFeature.entries.forEach { feat ->
                                    Text(
                                        text = "★ ${feat.title}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = InkPrimary
                                    )
                                }
                            }
                        }
                    }

                    if (!authSession.isLoggedIn) {
                        Surface(
                            color = AmberWarningContainer,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, AmberWarning.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Inicia sesión en Mi Cuenta para vincular tu licencia.",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = OnAmberContainer,
                                    modifier = Modifier.weight(1f)
                                )
                                TextButton(onClick = { activeTab = AccountVipTab.ACCOUNT }) {
                                    Text("Ir a Cuenta", fontWeight = FontWeight.Bold, color = CobaltPrimary)
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = licenseCodeInput,
                        onValueChange = { licenseCodeInput = it.uppercase() },
                        label = { Text("Código de Activación") },
                        placeholder = { Text("TALLER-VIP-2026") },
                        singleLine = true,
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Filled.Key,
                                contentDescription = null,
                                tint = GoldAccent
                            )
                        },
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                        colors = fieldColors,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("vip_license_code_input")
                    )

                    val isActivating = licenseUiState is LicenseUiState.Loading
                    Button(
                        onClick = {
                            onActivateLicense(licenseCodeInput, null)
                        },
                        enabled = !isActivating,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CobaltPrimary,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("activate_license_button")
                    ) {
                        if (isActivating) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Verificando licencia...", fontWeight = FontWeight.Bold, color = Color.White)
                        } else {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Activar Licencia", fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }

                    when (licenseUiState) {
                        is LicenseUiState.Success -> {
                            StatusFeedbackBanner(text = licenseUiState.message, isSuccess = true)
                        }
                        is LicenseUiState.Error -> {
                            StatusFeedbackBanner(text = licenseUiState.message, isSuccess = false)
                        }
                        else -> Unit
                    }

                    HorizontalDivider(color = InkOutline.copy(alpha = 0.6f))

                    OutlinedButton(
                        onClick = {
                            val targetUrl = VipPurchaseLinkHelper.buildTargetUrl(cloudSyncConfig.vipPurchaseUrl)
                            runCatching {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(targetUrl)))
                            }.onFailure {
                                Toast.makeText(
                                    context,
                                    "No se pudo abrir WhatsApp o el enlace de pago.",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        },
                        border = BorderStroke(1.dp, GoldBright),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("get_vip_license_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ShoppingCart,
                            contentDescription = null,
                            tint = GoldAccent,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Obtener Licencia VIP",
                            fontWeight = FontWeight.Bold,
                            color = GoldDeepText
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Cerrar", fontWeight = FontWeight.Bold, color = CobaltPrimary)
            }
        }
    )
}

@Composable
private fun AccountVipTabChip(
    label: String,
    selected: Boolean,
    isGold: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeBg = if (isGold) GoldAccent else CobaltPrimary
    val borderCol = when {
        selected -> activeBg
        isGold -> GoldBright
        else -> InkOutline
    }
    Surface(
        color = if (selected) activeBg else WorkshopBackground,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, borderCol),
        modifier = modifier
            .heightIn(min = 42.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = if (selected) Color.White else if (isGold) GoldDeepText else InkPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun StatusFeedbackBanner(
    text: String,
    isSuccess: Boolean
) {
    Surface(
        color = if (isSuccess) EmeraldGreenContainer else CrimsonRedContainer,
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(
            1.dp,
            (if (isSuccess) EmeraldGreen else CrimsonRed).copy(alpha = 0.45f)
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold,
            color = if (isSuccess) OnEmeraldContainer else OnCrimsonContainer,
            modifier = Modifier.padding(10.dp)
        )
    }
}
