package com.example.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.AmberWarningContainer
import com.example.ui.theme.CobaltContainer
import com.example.ui.theme.CobaltDark
import com.example.ui.theme.CobaltPrimary
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.EmeraldGreenContainer
import com.example.ui.theme.InfoBlue
import com.example.ui.theme.InkOutline
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.TechCyanContainer
import com.example.ui.theme.TechCyanSecondary
import com.example.ui.theme.WhatsAppGreen
import com.example.ui.theme.WorkshopBackground
import com.example.ui.theme.WorkshopSurface
import kotlinx.coroutines.launch

data class OnboardingStep(
    val stepNumber: Int,
    val badge: String,
    val title: String,
    val description: String,
    val highlights: List<String>,
    val icon: ImageVector,
    val accentColor: Color,
    val softContainer: Color
)

object OnboardingContent {
    val steps: List<OnboardingStep> = listOf(
        OnboardingStep(
            stepNumber = 1,
            badge = "Paso 1 · Órdenes",
            title = "Bienvenida y Órdenes",
            description = "Gestiona tu taller en un solo lugar. Crea órdenes de reparación con código único, datos del cliente, fecha de entrega y precio.",
            highlights = listOf("Código automático ORD-XXXX", "Autocompletado de clientes", "Control de seña y saldo"),
            icon = Icons.Filled.Build,
            accentColor = CobaltPrimary,
            softContainer = CobaltContainer
        ),
        OnboardingStep(
            stepNumber = 2,
            badge = "Paso 2 · Recepción",
            title = "Chequeo de Recepción",
            description = "Evita reclamos marcando el estado de pantalla, carga, cámaras y audio al recibir el equipo, además de guardar el PIN o patrón de desbloqueo.",
            highlights = listOf("Checklist de 8 puntos", "PIN y patrón táctil 3x3", "Fotos del estado físico"),
            icon = Icons.Filled.Checklist,
            accentColor = TechCyanSecondary,
            softContainer = TechCyanContainer
        ),
        OnboardingStep(
            stepNumber = 3,
            badge = "Paso 3 · Comunicación",
            title = "Comprobantes y WhatsApp",
            description = "Envía comprobantes y avisos de estado por WhatsApp en un toque (con formato automático para Argentina) o genera etiquetas para el banco de trabajo.",
            highlights = listOf("Formato automático +549", "Comprobantes PDF y térmicos", "Garantía automática 30 días"),
            icon = Icons.AutoMirrored.Filled.Chat,
            accentColor = WhatsAppGreen,
            softContainer = EmeraldGreenContainer
        ),
        OnboardingStep(
            stepNumber = 4,
            badge = "Paso 4 · Herramientas",
            title = "Inventario, Cotizador y Diagnóstico",
            description = "Controla tu stock de repuestos, compara precios entre proveedores web y consulta guías técnicas paso a paso para cada falla.",
            highlights = listOf("Alerta de stock bajo", "Comparador de tiendas", "16 guías técnicas offline"),
            icon = Icons.Filled.Inventory2,
            accentColor = AmberWarning,
            softContainer = AmberWarningContainer
        ),
        OnboardingStep(
            stepNumber = 5,
            badge = "Paso 5 · Administración",
            title = "Caja, Reportes y Respaldo",
            description = "Lleva el control de tu ganancia neta, gastos diarios y exporta copias de seguridad (.json) desde Ajustes para nunca perder tus datos.",
            highlights = listOf("Saldo real en caja", "Reportes mensuales PDF", "Respaldo .json compatible"),
            icon = Icons.Filled.Assessment,
            accentColor = EmeraldGreen,
            softContainer = EmeraldGreenContainer
        ),
        OnboardingStep(
            stepNumber = 6,
            badge = "Paso 6 · iPhone y Android",
            title = "Instalar y Actualizar TallerFix",
            description = "Lleva tu taller a todos lados. En iPhone (Safari), toca Compartir → Agregar a inicio para usarlo sin internet, y en Android actualiza desde el botón superior.",
            highlights = listOf(
                "iPhone Safari: toca Compartir → Agregar a inicio",
                "Android: usa el botón superior de actualización",
                "Tus datos se sincronizan vía respaldo .json"
            ),
            icon = Icons.Filled.SystemUpdate,
            accentColor = CobaltPrimary,
            softContainer = CobaltContainer
        )
    )
}

@Composable
fun OnboardingTutorialDialog(
    onCompleteOrSkip: () -> Unit
) {
    val steps = OnboardingContent.steps
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { steps.size })
    val scope = rememberCoroutineScope()
    val currentStep = steps[pagerState.currentPage]
    val isLastPage = pagerState.currentPage == steps.lastIndex

    Dialog(
        onDismissRequest = onCompleteOrSkip,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = true,
            dismissOnClickOutside = false
        )
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = WorkshopSurface),
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, InkOutline),
            elevation = CardDefaults.cardElevation(defaultElevation = 10.dp),
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .widthIn(max = 520.dp)
                .testTag("onboarding_tutorial_dialog")
        ) {
            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                // Header with Step Counter + Prominent Top-Right "Omitir tutorial"
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(CobaltDark, currentStep.accentColor)
                            )
                        )
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Surface(
                            color = Color.White.copy(alpha = 0.18f),
                            shape = RoundedCornerShape(999.dp)
                        ) {
                            Text(
                                text = "Paso ${pagerState.currentPage + 1} de ${steps.size}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }

                        TextButton(
                            onClick = onCompleteOrSkip,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier
                                .heightIn(min = 40.dp)
                                .testTag("onboarding_skip_button")
                        ) {
                            Text(
                                text = "Omitir tutorial",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }

                // Swipeable 5-Step Pager
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxWidth()
                ) { pageIndex ->
                    val step = steps[pageIndex]
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 20.dp, vertical = 18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Surface(
                            color = step.softContainer,
                            shape = CircleShape,
                            border = BorderStroke(2.dp, step.accentColor.copy(alpha = 0.35f)),
                            modifier = Modifier.size(76.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = step.icon,
                                    contentDescription = step.title,
                                    tint = step.accentColor,
                                    modifier = Modifier.size(38.dp)
                                )
                            }
                        }

                        Surface(
                            color = step.softContainer,
                            shape = RoundedCornerShape(999.dp)
                        ) {
                            Text(
                                text = step.badge,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = step.accentColor,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                            )
                        }

                        Text(
                            text = step.title,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = InkPrimary,
                            textAlign = TextAlign.Center
                        )

                        Text(
                            text = step.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkSecondary,
                            textAlign = TextAlign.Center,
                            lineHeight = 22.sp
                        )

                        Surface(
                            color = WorkshopBackground,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, InkOutline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                step.highlights.forEach { bullet ->
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.CheckCircle,
                                            contentDescription = null,
                                            tint = step.accentColor,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = bullet,
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = InkPrimary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Animated Progress Dots
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    steps.indices.forEach { index ->
                        val isSelected = pagerState.currentPage == index
                        val dotWidth by animateDpAsState(
                            targetValue = if (isSelected) 24.dp else 8.dp,
                            animationSpec = spring(),
                            label = "dotWidth"
                        )
                        val dotColor by animateColorAsState(
                            targetValue = if (isSelected) currentStep.accentColor else InkOutline,
                            label = "dotColor"
                        )
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 4.dp)
                                .height(8.dp)
                                .width(dotWidth)
                                .clip(CircleShape)
                                .background(dotColor)
                                .clickable {
                                    scope.launch {
                                        pagerState.animateScrollToPage(index)
                                    }
                                }
                        )
                    }
                }

                // Navigation Buttons ("Anterior" / "Siguiente" / "¡Empezar a usar TallerFix!")
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(WorkshopBackground)
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (pagerState.currentPage > 0) {
                        OutlinedButton(
                            onClick = {
                                scope.launch {
                                    pagerState.animateScrollToPage(pagerState.currentPage - 1)
                                }
                            },
                            border = BorderStroke(1.dp, InfoBlue),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("onboarding_prev_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = null,
                                tint = InfoBlue,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Anterior",
                                fontWeight = FontWeight.Bold,
                                color = InfoBlue,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    if (!isLastPage) {
                        Button(
                            onClick = {
                                scope.launch {
                                    pagerState.animateScrollToPage(pagerState.currentPage + 1)
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = currentStep.accentColor,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                            modifier = Modifier
                                .weight(if (pagerState.currentPage > 0) 1.3f else 1f)
                                .heightIn(min = 48.dp)
                                .testTag("onboarding_next_button")
                        ) {
                            Text(
                                text = "Siguiente",
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                maxLines = 1
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    } else {
                        Button(
                            onClick = onCompleteOrSkip,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = EmeraldGreen,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                            modifier = Modifier
                                .weight(1.6f)
                                .heightIn(min = 48.dp)
                                .testTag("onboarding_finish_button")
                        ) {
                            Text(
                                text = "¡Empezar a usar TallerFix!",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}
