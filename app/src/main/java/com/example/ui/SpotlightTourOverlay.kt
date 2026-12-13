package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateRectAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.GuidedTourMode
import com.example.model.SpotlightTargetId
import com.example.model.SpotlightTourStep
import com.example.ui.theme.CobaltContainer
import com.example.ui.theme.CobaltDark
import com.example.ui.theme.CobaltPrimary
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.EmeraldGreenContainer
import com.example.ui.theme.InfoBlue
import com.example.ui.theme.InkOutline
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.OnCobaltContainer
import com.example.ui.theme.OnEmeraldContainer
import com.example.ui.theme.WorkshopBackground
import com.example.ui.theme.WorkshopSurface
import kotlin.math.roundToInt

class SpotlightRegistry {
    private val targets = mutableStateMapOf<SpotlightTargetId, Rect>()

    fun register(id: SpotlightTargetId, rect: Rect) {
        if (rect.width <= 0f || rect.height <= 0f) return
        val previous = targets[id]
        if (previous == null ||
            kotlin.math.abs(previous.left - rect.left) > 1f ||
            kotlin.math.abs(previous.top - rect.top) > 1f ||
            kotlin.math.abs(previous.right - rect.right) > 1f ||
            kotlin.math.abs(previous.bottom - rect.bottom) > 1f
        ) {
            targets[id] = rect
        }
    }

    fun unregister(id: SpotlightTargetId) {
        targets.remove(id)
    }

    fun rectFor(id: SpotlightTargetId): Rect? = targets[id]
}

val LocalSpotlightRegistry = compositionLocalOf<SpotlightRegistry?> { null }

fun Modifier.spotlightTarget(id: SpotlightTargetId?): Modifier = if (id == null) {
    this
} else {
    composed {
        val registry = LocalSpotlightRegistry.current
        DisposableEffect(registry, id) {
            onDispose {
                registry?.unregister(id)
            }
        }
        this.onGloballyPositioned { coords ->
            if (coords.isAttached) {
                registry?.register(id, coords.boundsInRoot())
            }
        }
    }
}

@Composable
fun SpotlightTourOverlay(
    mode: GuidedTourMode,
    steps: List<SpotlightTourStep>,
    currentIndex: Int,
    registry: SpotlightRegistry,
    onSelectStep: (Int) -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onSkip: () -> Unit
) {
    if (steps.isEmpty()) return
    val safeIndex = currentIndex.coerceIn(0, steps.lastIndex)
    val step = steps[safeIndex]
    val isLastStep = safeIndex == steps.lastIndex

    BackHandler(enabled = true) {
        onSkip()
    }

    val density = LocalDensity.current
    val safeInsets = WindowInsets.safeDrawing
    val topInsetPx = safeInsets.getTop(density).toFloat()
    val bottomInsetPx = safeInsets.getBottom(density).toFloat()
    val leftInsetPx = safeInsets.getLeft(density, androidx.compose.ui.unit.LayoutDirection.Ltr).toFloat()
    val rightInsetPx = safeInsets.getRight(density, androidx.compose.ui.unit.LayoutDirection.Ltr).toFloat()

    val infiniteTransition = rememberInfiniteTransition(label = "spotlightPulse")
    val pulseProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200),
            repeatMode = RepeatMode.Reverse
        ),
        label = "spotlightPulseValue"
    )

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(step.id) {
                detectTapGestures { /* Block taps behind the spotlight overlay */ }
            }
            .testTag("spotlight_tour_overlay")
    ) {
        val containerWidthPx = with(density) { maxWidth.toPx() }
        val containerHeightPx = with(density) { maxHeight.toPx() }
        val padPx = with(density) { 8.dp.toPx() }
        val cornerRadiusPx = with(density) { 18.dp.toPx() }
        val gapPx = with(density) { 14.dp.toPx() }
        val horizontalMarginPx = with(density) { 12.dp.toPx() }

        val rawRect = registry.rectFor(step.spotlightTarget)
        val hasTargetRect = rawRect != null && rawRect.width > 1f && rawRect.height > 1f

        val paddedTargetRect = if (hasTargetRect && rawRect != null) {
            Rect(
                left = (rawRect.left - padPx).coerceIn(leftInsetPx + 4f, containerWidthPx - rightInsetPx - 24f),
                top = (rawRect.top - padPx).coerceIn(topInsetPx + 4f, containerHeightPx - bottomInsetPx - 24f),
                right = (rawRect.right + padPx).coerceIn(leftInsetPx + 24f, containerWidthPx - rightInsetPx - 4f),
                bottom = (rawRect.bottom + padPx).coerceIn(topInsetPx + 24f, containerHeightPx - bottomInsetPx - 4f)
            )
        } else {
            // Neutral center-top fallback cutout if target is temporarily off-screen
            val fallbackW = (containerWidthPx * 0.45f).coerceAtLeast(120f)
            val fallbackH = with(density) { 56.dp.toPx() }
            val left = (containerWidthPx - fallbackW) / 2f
            val top = topInsetPx + with(density) { 72.dp.toPx() }
            Rect(left, top, left + fallbackW, top + fallbackH)
        }

        val animatedRect by animateRectAsState(
            targetValue = paddedTargetRect,
            animationSpec = spring(stiffness = 380f, dampingRatio = 0.85f),
            label = "spotlightRectAnim"
        )

        // Dimmed backdrop + luminous cutout
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
        ) {
            drawRect(color = Color(0xFF0B1220).copy(alpha = 0.80f))

            if (hasTargetRect) {
                drawRoundRect(
                    color = Color.Transparent,
                    topLeft = Offset(animatedRect.left, animatedRect.top),
                    size = Size(animatedRect.width, animatedRect.height),
                    cornerRadius = CornerRadius(cornerRadiusPx, cornerRadiusPx),
                    blendMode = BlendMode.Clear
                )

                val glowExpand = with(density) { (3f + pulseProgress * 5f).dp.toPx() }
                drawRoundRect(
                    color = Color(0xFF38BDF8).copy(alpha = 0.30f + pulseProgress * 0.25f),
                    topLeft = Offset(animatedRect.left - glowExpand, animatedRect.top - glowExpand),
                    size = Size(
                        animatedRect.width + glowExpand * 2f,
                        animatedRect.height + glowExpand * 2f
                    ),
                    cornerRadius = CornerRadius(cornerRadiusPx + glowExpand, cornerRadiusPx + glowExpand),
                    style = Stroke(width = with(density) { 4.dp.toPx() })
                )

                drawRoundRect(
                    color = Color(0xFF38BDF8),
                    topLeft = Offset(animatedRect.left, animatedRect.top),
                    size = Size(animatedRect.width, animatedRect.height),
                    cornerRadius = CornerRadius(cornerRadiusPx, cornerRadiusPx),
                    style = Stroke(width = with(density) { 2.5.dp.toPx() })
                )
            }
        }

        var cardHeightPx by remember { mutableIntStateOf(0) }
        var cardWidthPx by remember { mutableIntStateOf(0) }

        val minY = topInsetPx + gapPx
        val maxY = (containerHeightPx - bottomInsetPx - gapPx - cardHeightPx.toFloat()).coerceAtLeast(minY)

        val spaceBelow = (containerHeightPx - bottomInsetPx - gapPx) - animatedRect.bottom
        val spaceAbove = animatedRect.top - (topInsetPx + gapPx)

        val cardTopPx = if (!hasTargetRect) {
            ((containerHeightPx - cardHeightPx) / 2f).coerceIn(minY, maxY)
        } else if (spaceBelow >= cardHeightPx || spaceBelow >= spaceAbove) {
            (animatedRect.bottom + gapPx).coerceIn(minY, maxY)
        } else {
            (animatedRect.top - gapPx - cardHeightPx).coerceIn(minY, maxY)
        }

        val cardLeftPx = ((containerWidthPx - cardWidthPx) / 2f)
            .coerceIn(leftInsetPx + horizontalMarginPx, (containerWidthPx - rightInsetPx - horizontalMarginPx).coerceAtLeast(leftInsetPx + horizontalMarginPx))

        Card(
            colors = CardDefaults.cardColors(containerColor = WorkshopSurface),
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.5.dp, Color(0xFF38BDF8).copy(alpha = 0.75f)),
            elevation = CardDefaults.cardElevation(defaultElevation = 14.dp),
            modifier = Modifier
                .widthIn(max = 460.dp)
                .fillMaxWidth()
                .padding(horizontal = 12.dp)
                .onSizeChanged { size ->
                    cardHeightPx = size.height
                    cardWidthPx = size.width
                }
                .offset { IntOffset(0, cardTopPx.roundToInt()) }
                .align(Alignment.TopCenter)
                .testTag("spotlight_coach_card")
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Header strip
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    CobaltDark,
                                    if (mode == GuidedTourMode.WHATS_NEW) EmeraldGreen else CobaltPrimary
                                )
                            )
                        )
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Paso ${safeIndex + 1} de ${steps.size}",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                modifier = Modifier.testTag("spotlight_step_counter")
                            )
                        }

                        TextButton(
                            onClick = onSkip,
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier
                                .heightIn(min = 40.dp)
                                .testTag("spotlight_skip_button")
                        ) {
                            Text(
                                text = "Omitir tour",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }

                // Body
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        color = if (mode == GuidedTourMode.WHATS_NEW) EmeraldGreenContainer else CobaltContainer,
                        shape = RoundedCornerShape(999.dp)
                    ) {
                        Text(
                            text = step.badge,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (mode == GuidedTourMode.WHATS_NEW) OnEmeraldContainer else OnCobaltContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }

                    Text(
                        text = step.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = InkPrimary
                    )

                    Text(
                        text = step.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkSecondary,
                        lineHeight = 20.sp
                    )
                }

                // Dots
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    steps.indices.forEach { idx ->
                        val selected = idx == safeIndex
                        val dotWidth by animateDpAsState(
                            targetValue = if (selected) 20.dp else 7.dp,
                            animationSpec = spring(),
                            label = "spotDotWidth"
                        )
                        val dotColor by animateColorAsState(
                            targetValue = if (selected) CobaltPrimary else InkOutline,
                            label = "spotDotColor"
                        )
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 3.dp)
                                .height(7.dp)
                                .width(dotWidth)
                                .clip(CircleShape)
                                .background(dotColor)
                                .clickable { onSelectStep(idx) }
                        )
                    }
                }

                // Footer controls
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(WorkshopBackground)
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (safeIndex > 0) {
                        OutlinedButton(
                            onClick = onPrevious,
                            border = BorderStroke(1.dp, InfoBlue),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("spotlight_prev_button")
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

                    Button(
                        onClick = onNext,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isLastStep) EmeraldGreen else CobaltPrimary,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier
                            .weight(if (safeIndex > 0) 1.35f else 1f)
                            .heightIn(min = 48.dp)
                            .testTag("spotlight_next_button")
                    ) {
                        Text(
                            text = if (isLastStep) "¡Finalizar!" else "Siguiente",
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = if (isLastStep) Icons.Filled.Check else Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}
