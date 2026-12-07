package com.example.ui

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Pin
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.model.FrequentClient
import com.example.model.FrpRecoveryGuide
import com.example.model.FrpRecoveryStep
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
import com.example.ui.theme.WhatsAppGreen
import com.example.ui.theme.WorkshopBackground
import com.example.ui.theme.WorkshopSurface
import com.example.util.WhatsAppHelper

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FrpRecoveryAssistantSection(
    initialPhone: String = "",
    initialClientName: String = "",
    initialDeviceModel: String = "",
    frequentClients: List<FrequentClient> = emptyList(),
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val steps = FrpRecoveryGuide.steps
    var activeStepIndex by remember { mutableIntStateOf(0) }
    var completedSteps by remember { mutableStateOf(emptySet<Int>()) }
    var phoneInput by remember(initialPhone) { mutableStateOf(initialPhone) }
    var clientNameInput by remember(initialClientName) { mutableStateOf(initialClientName) }

    LaunchedEffect(initialPhone, initialClientName) {
        if (initialPhone.isNotBlank()) phoneInput = initialPhone
        if (initialClientName.isNotBlank()) clientNameInput = initialClientName
    }

    val activeStep = steps[activeStepIndex.coerceIn(0, steps.lastIndex)]
    val progress = if (steps.isNotEmpty()) completedSteps.size.toFloat() / steps.size else 0f

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header Card
        Card(
            colors = CardDefaults.cardColors(containerColor = CobaltContainer),
            border = BorderStroke(1.dp, CobaltPrimary.copy(alpha = 0.45f)),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("frp_assistant_header_card")
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        color = CobaltPrimary,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.Security,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Recuperación de Cuenta Google / iCloud (FRP)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = OnCobaltContainer
                        )
                        Text(
                            text = "Guía interactiva de 4 pasos legítimos junto al cliente para bloqueos post-formateo.",
                            style = MaterialTheme.typography.bodySmall,
                            color = OnCobaltContainer.copy(alpha = 0.88f)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${completedSteps.size} de ${steps.size} pasos completados",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = OnCobaltContainer
                    )
                    Text(
                        text = "Paso ${activeStep.stepNumber} de ${steps.size}",
                        fontFamily = JetBrainsMonoFontFamily,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = CobaltPrimary
                    )
                }

                LinearProgressIndicator(
                    progress = { progress },
                    color = EmeraldGreen,
                    trackColor = WorkshopSurface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                )
            }
        }

        // Interactive 4-Step Selector Row
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            steps.forEachIndexed { index, step ->
                val isSelected = index == activeStepIndex
                val isDone = step.stepNumber in completedSteps
                val shape = RoundedCornerShape(12.dp)
                Surface(
                    color = when {
                        isSelected -> CobaltPrimary
                        isDone -> EmeraldGreenContainer
                        else -> WorkshopSurface
                    },
                    shape = shape,
                    border = BorderStroke(
                        width = if (isSelected) 1.5.dp else 1.dp,
                        color = when {
                            isSelected -> CobaltPrimary
                            isDone -> EmeraldGreen
                            else -> InkOutline
                        }
                    ),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .clip(shape)
                        .clickable { activeStepIndex = index }
                        .testTag("frp_step_pill_${step.stepNumber}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = if (isDone) Icons.Filled.Check else stepIcon(step.stepNumber),
                            contentDescription = null,
                            tint = when {
                                isSelected -> Color.White
                                isDone -> EmeraldGreen
                                else -> CobaltPrimary
                            },
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "${step.stepNumber}. ${step.shortTitle}",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = when {
                                isSelected -> Color.White
                                isDone -> OnEmeraldContainer
                                else -> InkPrimary
                            }
                        )
                    }
                }
            }
        }

        // Active Step Card
        FrpActiveStepCard(
            step = activeStep,
            isCompleted = activeStep.stepNumber in completedSteps,
            onToggleCompleted = { checked ->
                completedSteps = if (checked) {
                    completedSteps + activeStep.stepNumber
                } else {
                    completedSteps - activeStep.stepNumber
                }
            },
            phoneInput = phoneInput,
            onPhoneChange = { phoneInput = it },
            clientNameInput = clientNameInput,
            frequentClients = frequentClients,
            onPickFrequentClient = { picked ->
                phoneInput = picked.clientPhone
                clientNameInput = picked.clientName
            },
            onOpenGoogleRecovery = {
                runCatching {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(FrpRecoveryGuide.GOOGLE_RECOVERY_URL))
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    context.startActivity(intent)
                }.onFailure {
                    Toast.makeText(
                        context,
                        "No se pudo abrir el navegador en este dispositivo.",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            },
            onSendRecoveryWhatsApp = {
                WhatsAppHelper.openWhatsAppRecoveryLink(
                    context = context,
                    rawPhone = phoneInput,
                    clientName = clientNameInput,
                    deviceModel = initialDeviceModel
                ).onFailure { err ->
                    Toast.makeText(
                        context,
                        err.localizedMessage ?: "No se pudo abrir WhatsApp.",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        )

        // Prev / Next Step Controls
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (activeStepIndex > 0) {
                OutlinedButton(
                    onClick = { activeStepIndex -= 1 },
                    border = BorderStroke(1.dp, InkOutline),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("frp_prev_step_button")
                ) {
                    Text(
                        text = "← Anterior",
                        fontWeight = FontWeight.Bold,
                        color = InkPrimary
                    )
                }
            }

            if (activeStepIndex < steps.lastIndex) {
                Button(
                    onClick = {
                        completedSteps = completedSteps + activeStep.stepNumber
                        activeStepIndex += 1
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CobaltPrimary,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1.3f)
                        .heightIn(min = 48.dp)
                        .testTag("frp_next_step_button")
                ) {
                    Text(
                        text = "Siguiente paso →",
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            } else {
                Button(
                    onClick = {
                        completedSteps = completedSteps + activeStep.stepNumber
                        Toast.makeText(
                            context,
                            "Guía de recuperación FRP revisada por completo.",
                            Toast.LENGTH_SHORT
                        ).show()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EmeraldGreen,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1.3f)
                        .heightIn(min = 48.dp)
                        .testTag("frp_finish_guide_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Completar guía",
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FrpActiveStepCard(
    step: FrpRecoveryStep,
    isCompleted: Boolean,
    onToggleCompleted: (Boolean) -> Unit,
    phoneInput: String,
    onPhoneChange: (String) -> Unit,
    clientNameInput: String,
    frequentClients: List<FrequentClient>,
    onPickFrequentClient: (FrequentClient) -> Unit,
    onOpenGoogleRecovery: () -> Unit,
    onSendRecoveryWhatsApp: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = WorkshopSurface),
        border = BorderStroke(1.dp, InkOutline),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("frp_active_step_card_${step.stepNumber}")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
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
                        text = step.badge,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = OnCobaltContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onToggleCompleted(!isCompleted) }
                        .padding(horizontal = 6.dp, vertical = 4.dp)
                        .testTag("frp_step_complete_toggle_${step.stepNumber}")
                ) {
                    Checkbox(
                        checked = isCompleted,
                        onCheckedChange = onToggleCompleted,
                        colors = CheckboxDefaults.colors(
                            checkedColor = EmeraldGreen,
                            uncheckedColor = InkSecondary,
                            checkmarkColor = Color.White
                        ),
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isCompleted) "Revisado" else "Marcar listo",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (isCompleted) EmeraldGreen else InkSecondary
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    color = CobaltPrimary,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.size(38.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = stepIcon(step.stepNumber),
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Text(
                    text = step.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = InkPrimary
                )
            }

            Text(
                text = step.summary,
                style = MaterialTheme.typography.bodyMedium,
                color = InkSecondary
            )

            if (!step.highlightWarning.isNullOrBlank()) {
                Surface(
                    color = AmberWarningContainer,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.5.dp, AmberWarning),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("frp_24h_warning_banner")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Warning,
                            contentDescription = "Alerta 24 horas",
                            tint = CrimsonRed,
                            modifier = Modifier.size(24.dp)
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "ESPERA OBLIGATORIA DE 24 HORAS",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = OnCrimsonContainer
                            )
                            Text(
                                text = step.highlightWarning,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = OnAmberContainer
                            )
                        }
                    }
                }
            }

            HorizontalDivider(color = InkOutline.copy(alpha = 0.6f))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                step.details.forEachIndexed { idx, line ->
                    Surface(
                        color = WorkshopBackground,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, InkOutline.copy(alpha = 0.7f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(11.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Surface(
                                color = CobaltPrimary,
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = "${idx + 1}",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                )
                            }
                            Text(
                                text = line,
                                style = MaterialTheme.typography.bodyMedium,
                                color = InkPrimary
                            )
                        }
                    }
                }
            }

            if (step.hasGoogleRecoveryActions) {
                HorizontalDivider(color = InkOutline.copy(alpha = 0.6f))

                Button(
                    onClick = onOpenGoogleRecovery,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CobaltPrimary,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("open_google_recovery_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Abrir Recuperación de Google",
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }

                Surface(
                    color = WorkshopBackground,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, InkOutline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Enviar enlace al cliente por WhatsApp",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = InkPrimary
                        )
                        OutlinedTextField(
                            value = phoneInput,
                            onValueChange = onPhoneChange,
                            singleLine = true,
                            label = { Text("WhatsApp del cliente (opcional)") },
                            placeholder = { Text("Ej. 11 2753-7869 (o elige un contacto al abrir)") },
                            leadingIcon = {
                                Icon(Icons.Filled.Phone, contentDescription = null, tint = WhatsAppGreen)
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            colors = workshopTextFieldColors(),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("frp_whatsapp_phone_input")
                        )

                        if (frequentClients.isNotEmpty() && phoneInput.isBlank()) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                frequentClients.take(4).forEach { client ->
                                    Surface(
                                        color = CobaltContainer,
                                        shape = RoundedCornerShape(999.dp),
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(999.dp))
                                            .clickable { onPickFrequentClient(client) }
                                    ) {
                                        Text(
                                            text = "${client.clientName} (${client.clientPhone})",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = OnCobaltContainer,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }
                        }

                        Button(
                            onClick = onSendRecoveryWhatsApp,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = WhatsAppGreen,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("send_recovery_whatsapp_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Send,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (clientNameInput.isNotBlank()) {
                                    "Enviar enlace de recuperación por WhatsApp a $clientNameInput"
                                } else {
                                    "Enviar enlace de recuperación por WhatsApp al cliente"
                                },
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
            }

            if (step.brandSupportItems.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    step.brandSupportItems.forEachIndexed { idx, item ->
                        val isMandatory = idx == 0
                        Surface(
                            color = if (isMandatory) CobaltContainer.copy(alpha = 0.7f) else WorkshopBackground,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(
                                1.dp,
                                if (isMandatory) CobaltPrimary.copy(alpha = 0.5f) else InkOutline
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(11.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = item.brand,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isMandatory) OnCobaltContainer else CobaltPrimary
                                )
                                Text(
                                    text = item.detail,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (isMandatory) OnCobaltContainer else InkPrimary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun stepIcon(stepNumber: Int): ImageVector = when (stepNumber) {
    1 -> Icons.Filled.Pin
    2 -> Icons.Filled.LockOpen
    3 -> Icons.Filled.AccessTime
    4 -> Icons.Filled.Storefront
    else -> Icons.Filled.SupportAgent
}
