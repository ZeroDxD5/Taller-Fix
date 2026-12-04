package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.ui.theme.CobaltContainer
import com.example.ui.theme.CobaltPrimary
import com.example.ui.theme.CrimsonRed
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.InkOutline
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.OnCobaltContainer
import com.example.ui.theme.SlateNeutral
import com.example.ui.theme.WorkshopBackground
import com.example.ui.theme.WorkshopSurface
import java.io.File
import kotlin.math.hypot

@Composable
fun PatternLockGrid(
    pattern: List<Int>,
    isReadOnly: Boolean,
    onPatternChange: (List<Int>) -> Unit,
    modifier: Modifier = Modifier
) {
    val latestPattern by rememberUpdatedState(pattern)
    var dragPosition by remember { mutableStateOf<Offset?>(null) }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Surface(
            color = WorkshopBackground,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, InkOutline),
            modifier = Modifier.size(230.dp)
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
                    .then(
                        if (!isReadOnly) {
                            Modifier
                                .pointerInput(Unit) {
                                    detectTapGestures { offset ->
                                        val hit = findHitNode(
                                            offset = offset,
                                            width = size.width.toFloat(),
                                            height = size.height.toFloat()
                                        )
                                        if (hit != null && hit !in latestPattern) {
                                            onPatternChange(latestPattern + hit)
                                        }
                                    }
                                }
                                .pointerInput(Unit) {
                                    detectDragGestures(
                                        onDragStart = { startOffset ->
                                            dragPosition = startOffset
                                            val hit = findHitNode(
                                                offset = startOffset,
                                                width = size.width.toFloat(),
                                                height = size.height.toFloat()
                                            )
                                            if (hit != null) {
                                                onPatternChange(listOf(hit))
                                            } else {
                                                onPatternChange(emptyList())
                                            }
                                        },
                                        onDrag = { change, _ ->
                                            change.consume()
                                            val pos = change.position
                                            dragPosition = pos
                                            val hit = findHitNode(
                                                offset = pos,
                                                width = size.width.toFloat(),
                                                height = size.height.toFloat()
                                            )
                                            if (hit != null && hit !in latestPattern) {
                                                onPatternChange(latestPattern + hit)
                                            }
                                        },
                                        onDragEnd = { dragPosition = null },
                                        onDragCancel = { dragPosition = null }
                                    )
                                }
                        } else {
                            Modifier
                        }
                    )
                    .testTag("pattern_lock_canvas")
            ) {
                val centers = computeNodeCenters(size.width, size.height)
                val nodeRadius = size.minDimension * 0.11f

                // Draw connecting lines for selected sequence
                for (i in 0 until pattern.size - 1) {
                    val start = centers[pattern[i]]
                    val end = centers[pattern[i + 1]]
                    drawLine(
                        color = CobaltPrimary,
                        start = start,
                        end = end,
                        strokeWidth = 9f,
                        cap = StrokeCap.Round
                    )
                }

                // Live trailing line while dragging
                val activeDrag = dragPosition
                if (!isReadOnly && activeDrag != null && pattern.isNotEmpty()) {
                    drawLine(
                        color = CobaltPrimary.copy(alpha = 0.45f),
                        start = centers[pattern.last()],
                        end = activeDrag,
                        strokeWidth = 7f,
                        cap = StrokeCap.Round
                    )
                }

                // Draw the 9 nodes
                centers.forEachIndexed { index, center ->
                    val orderIndex = pattern.indexOf(index)
                    val isSelected = orderIndex >= 0
                    val isStartNode = orderIndex == 0

                    drawCircle(
                        color = when {
                            isStartNode -> EmeraldGreen.copy(alpha = 0.18f)
                            isSelected -> CobaltPrimary.copy(alpha = 0.16f)
                            else -> Color.White
                        },
                        radius = nodeRadius,
                        center = center
                    )

                    drawCircle(
                        color = when {
                            isStartNode -> EmeraldGreen
                            isSelected -> CobaltPrimary
                            else -> SlateNeutral.copy(alpha = 0.55f)
                        },
                        radius = nodeRadius,
                        center = center,
                        style = Stroke(width = if (isSelected) 5f else 3f)
                    )

                    drawCircle(
                        color = when {
                            isStartNode -> EmeraldGreen
                            isSelected -> CobaltPrimary
                            else -> SlateNeutral.copy(alpha = 0.6f)
                        },
                        radius = if (isSelected) nodeRadius * 0.42f else nodeRadius * 0.28f,
                        center = center
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val patternLabel = if (pattern.isEmpty()) {
                if (isReadOnly) "Sin patrón registrado" else "Desliza o toca los puntos (verde = inicio)"
            } else {
                "Secuencia: ${pattern.joinToString(" → ") { (it + 1).toString() }}"
            }
            Text(
                text = patternLabel,
                fontFamily = if (pattern.isNotEmpty()) JetBrainsMonoFontFamily else null,
                style = MaterialTheme.typography.labelMedium,
                color = if (pattern.isNotEmpty()) OnCobaltContainer else InkSecondary,
                modifier = Modifier.weight(1f)
            )
            if (!isReadOnly && pattern.isNotEmpty()) {
                OutlinedButton(
                    onClick = { onPatternChange(emptyList()) },
                    border = BorderStroke(1.dp, InkOutline),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.testTag("clear_pattern_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Refresh,
                        contentDescription = "Limpiar patrón",
                        tint = InkPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Limpiar", color = InkPrimary, style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}

private fun computeNodeCenters(width: Float, height: Float): List<Offset> {
    val padding = minOf(width, height) * 0.15f
    val usableW = (width - padding * 2f).coerceAtLeast(1f)
    val usableH = (height - padding * 2f).coerceAtLeast(1f)
    return buildList(9) {
        for (row in 0..2) {
            for (col in 0..2) {
                val x = padding + col * (usableW / 2f)
                val y = padding + row * (usableH / 2f)
                add(Offset(x, y))
            }
        }
    }
}

private fun findHitNode(offset: Offset, width: Float, height: Float): Int? {
    val centers = computeNodeCenters(width, height)
    val hitRadius = minOf(width, height) * 0.16f
    centers.forEachIndexed { index, center ->
        if (hypot(offset.x - center.x, offset.y - center.y) <= hitRadius) {
            return index
        }
    }
    return null
}

@Composable
fun DevicePhotosRow(
    photoPaths: List<String>,
    canRemove: Boolean,
    onRemovePhoto: (String) -> Unit,
    onPhotoClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    if (photoPaths.isEmpty()) return

    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        photoPaths.forEachIndexed { index, path ->
            Box(
                modifier = Modifier
                    .size(92.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(CobaltContainer)
                    .clickable { onPhotoClick(path) }
                    .testTag("device_photo_thumb_$index")
            ) {
                AsyncImage(
                    model = File(path),
                    contentDescription = "Foto del equipo ${index + 1}",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                if (canRemove) {
                    Surface(
                        color = CrimsonRed,
                        shape = CircleShape,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(4.dp)
                            .size(24.dp)
                            .clip(CircleShape)
                            .clickable { onRemovePhoto(path) }
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Quitar foto",
                            tint = Color.White,
                            modifier = Modifier.padding(4.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun FullScreenPhotoDialog(
    photoPath: String,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = WorkshopSurface,
        title = {
            Text(
                text = "Foto del equipo",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = InkPrimary
            )
        },
        text = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(340.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(WorkshopBackground)
            ) {
                AsyncImage(
                    model = File(photoPath),
                    contentDescription = "Vista ampliada de foto del equipo",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(
                    containerColor = CobaltPrimary,
                    contentColor = Color.White
                )
            ) {
                Text("Cerrar", color = Color.White)
            }
        }
    )
}
