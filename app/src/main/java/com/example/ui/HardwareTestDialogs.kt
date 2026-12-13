package com.example.ui

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.AudioTrack
import android.media.MediaRecorder
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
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
import com.example.ui.theme.OnCrimsonContainer
import com.example.ui.theme.OnEmeraldContainer
import com.example.ui.theme.OnInfoBlueContainer
import com.example.ui.theme.WorkshopBackground
import com.example.ui.theme.WorkshopSurface
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext
import kotlin.math.PI
import kotlin.math.log10
import kotlin.math.sin
import kotlin.math.sqrt

enum class HardwareTestType {
    PIXEL_SCREEN,
    TOUCH_GRID,
    VIBRATION_AUDIO,
    MICROPHONE
}

@Composable
fun HardwareTestHubDialog(
    onDismiss: () -> Unit
) {
    var activeTest by remember { mutableStateOf<HardwareTestType?>(null) }

    when (activeTest) {
        HardwareTestType.PIXEL_SCREEN -> {
            PixelScreenTestOverlay(onExit = { activeTest = null })
            return
        }
        HardwareTestType.TOUCH_GRID -> {
            TouchGridTestOverlay(onExit = { activeTest = null })
            return
        }
        HardwareTestType.VIBRATION_AUDIO -> {
            VibrationAndSpeakerDialog(onDismiss = { activeTest = null })
            return
        }
        HardwareTestType.MICROPHONE -> {
            MicrophoneTestDialog(onDismiss = { activeTest = null })
            return
        }
        null -> Unit
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = WorkshopSurface,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Test de Hardware",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = InkPrimary
                )
                Text(
                    text = "Pruebas rápidas integradas para validar el equipo en mostrador o entrega.",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSecondary
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                HardwareTestOptionCard(
                    title = "1. Pantalla y Píxeles",
                    description = "Colores sólidos (Rojo, Verde, Azul, Blanco, Negro) a pantalla completa para detectar manchas o píxeles muertos.",
                    icon = Icons.Filled.Palette,
                    accent = CobaltPrimary,
                    container = CobaltContainer,
                    testTag = "hw_hub_pixel_button",
                    onClick = { activeTest = HardwareTestType.PIXEL_SCREEN }
                )
                HardwareTestOptionCard(
                    title = "2. Táctil (Grilla Touch)",
                    description = "Cuadrícula interactiva en pantalla completa. Desliza por bordes y esquinas para verificar toda la zona táctil.",
                    icon = Icons.Filled.TouchApp,
                    accent = EmeraldGreen,
                    container = EmeraldGreenContainer,
                    testTag = "hw_hub_touch_button",
                    onClick = { activeTest = HardwareTestType.TOUCH_GRID }
                )
                HardwareTestOptionCard(
                    title = "3. Vibración y Parlantes",
                    description = "Botones rápidos para probar pulsos de vibración y reproducir un tono limpio de 1 kHz.",
                    icon = Icons.AutoMirrored.Filled.VolumeUp,
                    accent = InfoBlue,
                    container = InfoBlueContainer,
                    testTag = "hw_hub_vib_audio_button",
                    onClick = { activeTest = HardwareTestType.VIBRATION_AUDIO }
                )
                HardwareTestOptionCard(
                    title = "4. Micrófono en vivo",
                    description = "Medidor visual de nivel y decibeles en tiempo real sin grabar ni guardar archivos de audio.",
                    icon = Icons.Filled.Mic,
                    accent = AmberWarning,
                    container = AmberWarningContainer,
                    testTag = "hw_hub_mic_button",
                    onClick = { activeTest = HardwareTestType.MICROPHONE }
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("hw_hub_close_button")
            ) {
                Text("Cerrar", color = CobaltPrimary, fontWeight = FontWeight.Bold)
            }
        }
    )
}

@Composable
private fun HardwareTestOptionCard(
    title: String,
    description: String,
    icon: ImageVector,
    accent: Color,
    container: Color,
    testTag: String,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(14.dp)
    Card(
        colors = CardDefaults.cardColors(containerColor = WorkshopBackground),
        border = BorderStroke(1.dp, InkOutline),
        shape = shape,
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                color = container,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.size(46.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = InkPrimary
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSecondary
                )
            }
        }
    }
}

private data class PixelTestColor(
    val name: String,
    val color: Color
)

@Composable
private fun PixelScreenTestOverlay(
    onExit: () -> Unit
) {
    val palette = remember {
        listOf(
            PixelTestColor("Rojo", Color(0xFFFF0000)),
            PixelTestColor("Verde", Color(0xFF00FF00)),
            PixelTestColor("Azul", Color(0xFF0000FF)),
            PixelTestColor("Blanco", Color(0xFFFFFFFF)),
            PixelTestColor("Negro", Color(0xFF000000))
        )
    }
    var index by remember { mutableIntStateOf(0) }
    val current = palette[index]

    Dialog(
        onDismissRequest = onExit,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(current.color)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {
                    index = (index + 1) % palette.size
                }
                .testTag("hw_pixel_fullscreen_surface")
        ) {
            Surface(
                color = Color.Black.copy(alpha = 0.68f),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column {
                        Text(
                            text = "${current.name} (${index + 1}/${palette.size})",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "Toca cualquier zona para cambiar color",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                    }
                    Button(
                        onClick = onExit,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White,
                            contentColor = Color.Black
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("hw_pixel_exit_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Salir",
                            tint = Color.Black,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Salir", fontWeight = FontWeight.Bold, color = Color.Black)
                    }
                }
            }
        }
    }
}

@OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)
@Composable
private fun TouchGridTestOverlay(
    onExit: () -> Unit
) {
    val cols = 6
    val rows = 10
    val totalCells = cols * rows
    var touchedCells by remember { mutableStateOf(setOf<Int>()) }
    val percent = if (totalCells > 0) (touchedCells.size * 100) / totalCells else 0

    Dialog(
        onDismissRequest = onExit,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF0F172A))
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(cols, rows) {
                        awaitPointerEventScope {
                            while (true) {
                                val event = awaitPointerEvent()
                                val w = size.width.toFloat().coerceAtLeast(1f)
                                val h = size.height.toFloat().coerceAtLeast(1f)
                                val newlyTouched = mutableSetOf<Int>()
                                event.changes.forEach { change ->
                                    if (change.pressed) {
                                        val pos = change.position
                                        val col = ((pos.x / w) * cols).toInt().coerceIn(0, cols - 1)
                                        val row = ((pos.y / h) * rows).toInt().coerceIn(0, rows - 1)
                                        newlyTouched.add(row * cols + col)
                                        change.historical.forEach { hist ->
                                            val hc = ((hist.position.x / w) * cols).toInt().coerceIn(0, cols - 1)
                                            val hr = ((hist.position.y / h) * rows).toInt().coerceIn(0, rows - 1)
                                            newlyTouched.add(hr * cols + hc)
                                        }
                                        change.consume()
                                    }
                                }
                                if (newlyTouched.isNotEmpty()) {
                                    touchedCells = touchedCells + newlyTouched
                                }
                            }
                        }
                    }
                    .testTag("hw_touch_grid_canvas")
            ) {
                val cellWidth = size.width / cols
                val cellHeight = size.height / rows
                val gap = 3.dp.toPx()

                for (r in 0 until rows) {
                    for (c in 0 until cols) {
                        val idx = r * cols + c
                        val isHit = idx in touchedCells
                        val topLeft = Offset(c * cellWidth + gap / 2f, r * cellHeight + gap / 2f)
                        val cellSize = Size(
                            (cellWidth - gap).coerceAtLeast(1f),
                            (cellHeight - gap).coerceAtLeast(1f)
                        )
                        drawRoundRect(
                            color = if (isHit) EmeraldGreen else Color(0xFF1E293B),
                            topLeft = topLeft,
                            size = cellSize,
                            cornerRadius = CornerRadius(6.dp.toPx())
                        )
                        drawRoundRect(
                            color = if (isHit) Color(0xFF6EE7B7) else Color(0xFF475569),
                            topLeft = topLeft,
                            size = cellSize,
                            cornerRadius = CornerRadius(6.dp.toPx()),
                            style = Stroke(width = 1.dp.toPx())
                        )
                    }
                }
            }

            Surface(
                color = Color(0xFF0F172A).copy(alpha = 0.88f),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.3f)),
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(16.dp)
                    .widthIn(max = 360.dp)
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.GridOn,
                            contentDescription = null,
                            tint = EmeraldGreen,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Cobertura táctil: ${touchedCells.size}/$totalCells ($percent%)",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { touchedCells = emptySet() },
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.5f)),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("hw_touch_clear_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Refresh,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Limpiar", color = Color.White, fontWeight = FontWeight.SemiBold)
                        }
                        Button(
                            onClick = onExit,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CobaltPrimary,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("hw_touch_exit_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Salir",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Salir", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VibrationAndSpeakerDialog(
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val vibrator = remember(context) { resolveVibrator(context) }
    val hasVibrator = remember(vibrator) { vibrator?.hasVibrator() == true }
    var vibrationStatus by remember {
        mutableStateOf(
            if (hasVibrator) "Listo para probar el motor vibrador."
            else "Este equipo no reporta motor vibrador disponible."
        )
    }
    var isPlayingTone by remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        onDispose {
            runCatching { vibrator?.cancel() }
        }
    }

    LaunchedEffect(isPlayingTone) {
        if (!isPlayingTone) return@LaunchedEffect
        playOneKhzToneUntilCancelled()
    }

    AlertDialog(
        onDismissRequest = {
            isPlayingTone = false
            onDismiss()
        },
        containerColor = WorkshopSurface,
        title = {
            Text(
                text = "Vibración y Parlantes",
                fontWeight = FontWeight.Bold,
                color = InkPrimary
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    color = WorkshopBackground,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, InkOutline),
                    modifier = Modifier.fillMaxWidth()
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
                                imageVector = Icons.Filled.Vibration,
                                contentDescription = null,
                                tint = CobaltPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "Motor de Vibración",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = InkPrimary
                            )
                        }
                        Text(
                            text = vibrationStatus,
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSecondary
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    triggerDeviceVibration(vibrator, pattern = false)
                                    vibrationStatus = if (hasVibrator) {
                                        "Pulso único enviado (300 ms)."
                                    } else {
                                        "No se detectó vibrador en este dispositivo."
                                    }
                                },
                                enabled = hasVibrator,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = CobaltPrimary,
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("hw_vib_short_button")
                            ) {
                                Text("Pulso corto", fontWeight = FontWeight.Bold, maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = {
                                    triggerDeviceVibration(vibrator, pattern = true)
                                    vibrationStatus = if (hasVibrator) {
                                        "Patrón triple enviado."
                                    } else {
                                        "No se detectó vibrador en este dispositivo."
                                    }
                                },
                                enabled = hasVibrator,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, CobaltPrimary),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("hw_vib_pattern_button")
                            ) {
                                Text("Patrón triple", color = CobaltPrimary, fontWeight = FontWeight.Bold, maxLines = 1)
                            }
                        }
                    }
                }

                Surface(
                    color = WorkshopBackground,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, InkOutline),
                    modifier = Modifier.fillMaxWidth()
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
                                imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = null,
                                tint = InfoBlue,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "Parlante (Tono de prueba 1 kHz)",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = InkPrimary
                            )
                        }
                        Text(
                            text = if (isPlayingTone) {
                                "Reproduciendo tono puro de 1 kHz... Escucha si hay distorsión o chicharreo en el altavoz."
                            } else {
                                "Sube el volumen multimedia del equipo y presiona para probar claridad y potencia."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isPlayingTone) OnInfoBlueContainer else InkSecondary
                        )
                        Button(
                            onClick = { isPlayingTone = !isPlayingTone },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isPlayingTone) CrimsonRed else EmeraldGreen,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("hw_speaker_toggle_button")
                        ) {
                            Icon(
                                imageVector = if (isPlayingTone) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isPlayingTone) "Detener tono 1 kHz" else "Reproducir tono 1 kHz",
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    isPlayingTone = false
                    onDismiss()
                },
                modifier = Modifier.testTag("hw_vib_audio_close_button")
            ) {
                Text("Volver", color = CobaltPrimary, fontWeight = FontWeight.Bold)
            }
        }
    )
}

@Composable
private fun MicrophoneTestDialog(
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var hasPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
        )
    }
    var permissionDeniedOnce by remember { mutableStateOf(false) }
    var isListening by remember(hasPermission) { mutableStateOf(hasPermission) }
    var levelNormalized by remember { mutableFloatStateOf(0f) }
    var peakNormalized by remember { mutableFloatStateOf(0f) }
    var decibelReadout by remember { mutableFloatStateOf(-60f) }
    var micError by remember { mutableStateOf<String?>(null) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasPermission = granted
        isListening = granted
        if (!granted) {
            permissionDeniedOnce = true
        }
    }

    LaunchedEffect(hasPermission) {
        if (!hasPermission && !permissionDeniedOnce) {
            permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    LaunchedEffect(hasPermission, isListening) {
        if (!hasPermission || !isListening) {
            levelNormalized = 0f
            return@LaunchedEffect
        }
        micError = null
        streamMicrophoneLevels(
            onLevel = { norm, db ->
                levelNormalized = norm
                decibelReadout = db
                if (norm > peakNormalized) {
                    peakNormalized = norm
                }
            },
            onError = { message ->
                micError = message
                isListening = false
            }
        )
    }

    val animatedLevel by animateFloatAsState(
        targetValue = levelNormalized,
        label = "micLevel"
    )

    AlertDialog(
        onDismissRequest = {
            isListening = false
            onDismiss()
        },
        containerColor = WorkshopSurface,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Mic,
                    contentDescription = null,
                    tint = CobaltPrimary,
                    modifier = Modifier.size(22.dp)
                )
                Text(
                    text = "Test de Micrófono",
                    fontWeight = FontWeight.Bold,
                    color = InkPrimary
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (!hasPermission) {
                    Surface(
                        color = AmberWarningContainer,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, AmberWarning.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Se requiere permiso de micrófono para medir el nivel de entrada en vivo.",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = OnAmberContainer
                            )
                            Text(
                                text = "TallerFix no graba ni almacena ningún audio: solo muestra las barras de volumen en tiempo real.",
                                style = MaterialTheme.typography.bodySmall,
                                color = OnAmberContainer
                            )
                            Button(
                                onClick = { permissionLauncher.launch(Manifest.permission.RECORD_AUDIO) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = CobaltPrimary,
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("hw_mic_permission_button")
                            ) {
                                Text("Conceder permiso de micrófono", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                } else {
                    if (micError != null) {
                        Surface(
                            color = CrimsonRedContainer,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = micError!!,
                                style = MaterialTheme.typography.bodySmall,
                                color = OnCrimsonContainer,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }

                    Surface(
                        color = WorkshopBackground,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, InkOutline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (isListening) "Escuchando en vivo..." else "Pausado",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isListening) EmeraldGreen else InkSecondary
                                )
                                Text(
                                    text = "${decibelReadout.toInt()} dBFS",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = InkPrimary
                                )
                            }

                            LinearProgressIndicator(
                                progress = { animatedLevel },
                                color = when {
                                    animatedLevel > 0.78f -> CrimsonRed
                                    animatedLevel > 0.35f -> EmeraldGreen
                                    else -> CobaltPrimary
                                },
                                trackColor = WorkshopSurface,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(16.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .testTag("hw_mic_level_bar")
                            )

                            val signalActive = levelNormalized > 0.08f
                            Surface(
                                color = if (signalActive) EmeraldGreenContainer else WorkshopSurface,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = if (signalActive) {
                                        "Señal captada correctamente. Habla o sopla suavemente cerca del micrófono."
                                    } else {
                                        "Habla cerca del micrófono principal o superior para ver subir la barra."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (signalActive) OnEmeraldContainer else InkSecondary,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = { isListening = !isListening },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (isListening) AmberWarning else EmeraldGreen,
                                        contentColor = Color.White
                                    ),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("hw_mic_toggle_button")
                                ) {
                                    Text(
                                        text = if (isListening) "Pausar" else "Reanudar",
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                OutlinedButton(
                                    onClick = { peakNormalized = 0f },
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, InkOutline),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("hw_mic_reset_peak_button")
                                ) {
                                    Text(
                                        text = "Pico ${(peakNormalized * 100).toInt()}%",
                                        color = InkPrimary,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    isListening = false
                    onDismiss()
                },
                modifier = Modifier.testTag("hw_mic_close_button")
            ) {
                Text("Volver", color = CobaltPrimary, fontWeight = FontWeight.Bold)
            }
        }
    )
}

private fun resolveVibrator(context: Context): Vibrator? {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
        manager?.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }
}

private fun triggerDeviceVibration(vibrator: Vibrator?, pattern: Boolean) {
    if (vibrator == null || !vibrator.hasVibrator()) return
    runCatching {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val effect = if (pattern) {
                VibrationEffect.createWaveform(
                    longArrayOf(0L, 180L, 110L, 180L, 110L, 260L),
                    -1
                )
            } else {
                VibrationEffect.createOneShot(300L, VibrationEffect.DEFAULT_AMPLITUDE)
            }
            vibrator.vibrate(effect)
        } else {
            @Suppress("DEPRECATION")
            if (pattern) {
                vibrator.vibrate(longArrayOf(0L, 180L, 110L, 180L, 110L, 260L), -1)
            } else {
                vibrator.vibrate(300L)
            }
        }
    }
}

private suspend fun playOneKhzToneUntilCancelled() = withContext(Dispatchers.IO) {
    val sampleRate = 44100
    val frequencyHz = 1000.0
    val chunkSamples = sampleRate / 10 // 100 ms chunks
    val buffer = ShortArray(chunkSamples)
    val minBufBytes = AudioTrack.getMinBufferSize(
        sampleRate,
        AudioFormat.CHANNEL_OUT_MONO,
        AudioFormat.ENCODING_PCM_16BIT
    ).coerceAtLeast(chunkSamples * 2)

    val audioTrack = runCatching {
        AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(sampleRate)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setTransferMode(AudioTrack.MODE_STREAM)
            .setBufferSizeInBytes(minBufBytes)
            .build()
    }.getOrNull() ?: return@withContext

    var phase = 0.0
    val phaseIncrement = 2.0 * PI * frequencyHz / sampleRate
    try {
        audioTrack.play()
        while (isActive) {
            for (i in 0 until chunkSamples) {
                buffer[i] = (sin(phase) * (Short.MAX_VALUE * 0.45)).toInt().toShort()
                phase += phaseIncrement
                if (phase >= 2.0 * PI) phase -= 2.0 * PI
            }
            audioTrack.write(buffer, 0, buffer.size)
        }
    } finally {
        runCatching { audioTrack.pause() }
        runCatching { audioTrack.flush() }
        runCatching { audioTrack.stop() }
        runCatching { audioTrack.release() }
    }
}

private suspend fun streamMicrophoneLevels(
    onLevel: (normalized: Float, db: Float) -> Unit,
    onError: (String) -> Unit
) = withContext(Dispatchers.IO) {
    val sampleRate = 16000
    val minBufferBytes = AudioRecord.getMinBufferSize(
        sampleRate,
        AudioFormat.CHANNEL_IN_MONO,
        AudioFormat.ENCODING_PCM_16BIT
    )
    if (minBufferBytes <= 0) {
        withContext(Dispatchers.Main) {
            onError("No se pudo inicializar el búfer de audio del micrófono.")
        }
        return@withContext
    }

    val bufferSizeSamples = (minBufferBytes / 2).coerceAtLeast(1024)
    val shortBuffer = ShortArray(bufferSizeSamples)
    val recorder = try {
        AudioRecord(
            MediaRecorder.AudioSource.MIC,
            sampleRate,
            AudioFormat.CHANNEL_IN_MONO,
            AudioFormat.ENCODING_PCM_16BIT,
            minBufferBytes * 2
        )
    } catch (e: SecurityException) {
        withContext(Dispatchers.Main) {
            onError("Permiso de micrófono denegado.")
        }
        return@withContext
    } catch (e: Exception) {
        withContext(Dispatchers.Main) {
            onError("Error al abrir el micrófono: ${e.message ?: "desconocido"}")
        }
        return@withContext
    }

    if (recorder.state != AudioRecord.STATE_INITIALIZED) {
        runCatching { recorder.release() }
        withContext(Dispatchers.Main) {
            onError("El micrófono está ocupado por otra aplicación.")
        }
        return@withContext
    }

    try {
        recorder.startRecording()
        while (isActive) {
            val read = recorder.read(shortBuffer, 0, shortBuffer.size)
            if (read > 0) {
                var sumSquares = 0.0
                for (i in 0 until read) {
                    val sample = shortBuffer[i].toDouble()
                    sumSquares += sample * sample
                }
                val rms = sqrt(sumSquares / read)
                val db = if (rms > 1.0) (20.0 * log10(rms / 32767.0)).toFloat() else -60f
                val normalized = ((db + 55f) / 50f).coerceIn(0f, 1f)
                withContext(Dispatchers.Main) {
                    onLevel(normalized, db.coerceIn(-60f, 0f))
                }
            }
            delay(50L)
        }
    } catch (e: Exception) {
        withContext(Dispatchers.Main) {
            onError("Lectura interrumpida: ${e.message ?: "error de audio"}")
        }
    } finally {
        runCatching { recorder.stop() }
        runCatching { recorder.release() }
    }
}
