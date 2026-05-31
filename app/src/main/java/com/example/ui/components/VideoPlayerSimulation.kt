package com.example.ui.components

import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.AIModelResult
import com.example.data.VideoCreation
import kotlin.math.cos
import kotlin.math.sin

/**
 * Renders an advanced dynamic, on-device simulated video playback.
 * Combines image transformations, customized paint canvas shaders, CRT filters, and timeline controls.
 */
@Composable
fun VideoPlayerSimulation(
    creation: VideoCreation,
    result: AIModelResult?,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var isPlaying by remember { mutableStateOf(true) }
    
    // Core animation clock driving the canvas rendering at 60fps
    val infiniteTransition = rememberInfiniteTransition(label = "player_clock")
    val timeState = infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(6000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "time_offset"
    )

    val timeValue = if (isPlaying) timeState.value else 0.5f

    // Parse URI for photo if available
    var loadedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    LaunchedEffect(creation.sourceUri) {
        if (!creation.sourceUri.isNullOrEmpty() && creation.type == "PHOTO") {
            try {
                val uri = Uri.parse(creation.sourceUri)
                loadedBitmap = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    val source = ImageDecoder.createSource(context.contentResolver, uri)
                    ImageDecoder.decodeBitmap(source) { decoder, _, _ ->
                        decoder.isMutableRequired = true
                    }
                } else {
                    @Suppress("DEPRECATION")
                    MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
                }
            } catch (e: Exception) {
                // Squelch and display beautiful colored background fallback
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFFDFBFF))
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Player Title with Tag
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "AI Studio Speler",
                    color = Color(0xFF2E61ED),
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    fontFamily = FontFamily.Monospace
                )
                Text(
                    text = if (creation.type == "PHOTO") "Van Foto naar Video" else if (creation.type == "VIDEO") "Video Bewerking" else "Tekst-naar-Video",
                    color = Color(0xFF1A1C1E),
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 20.sp
                )
            }
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .background(Color(0xFFF3F4F9), shape = RoundedCornerShape(12.dp))
                    .border(width = 1.dp, color = Color(0xFFDEE2E9), shape = RoundedCornerShape(12.dp))
                    .testTag("close_player_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Sluit Speler",
                    tint = Color(0xFF1A1C1E)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Large Premium Screen Container with realistic aspect ratio (16:9 vertical frame)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(300.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(Color.Black)
                .testTag("video_screener_canvas")
        ) {
            // RENDER CORE SCREEN DYNAMIC TEXTURE
            if (creation.type == "PHOTO") {
                // Photo-to-Video Ken Burns panning and zoom simulation
                Box(modifier = Modifier.fillMaxSize()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer(
                                scaleX = 1f + (timeValue * 0.18f),
                                scaleY = 1f + (timeValue * 0.18f),
                                translationX = sin(timeValue * Math.PI.toFloat()) * 30f,
                                translationY = cos(timeValue * Math.PI.toFloat()) * 20f,
                                rotationZ = (timeValue * 3f)
                            )
                    ) {
                        if (loadedBitmap != null) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                drawImage(loadedBitmap!!.asImageBitmap())
                            }
                        } else {
                            // Beautiful Stock Art Vector Nebula background when custom image isn't loaded
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                drawNebulaPreset(this, timeValue, creation.simulatedVideoSeed)
                            }
                        }
                    }

                    // Apply Overlay filter layers based on style
                    StyleFilterOverlay(style = creation.chosenStyle, time = timeValue)
                }
            } else {
                // Video and Text procedural synthesizer engine rendering 60fps vector fluid loops
                Canvas(modifier = Modifier.fillMaxSize()) {
                    clipRect {
                        val strokeWidth = 3f
                        when (creation.chosenStyle.lowercase()) {
                            "cyberpunk" -> drawNeonCyberGrid(this, timeValue, strokeWidth, creation.simulatedVideoSeed)
                            "anime" -> drawAnimePastelSunset(this, timeValue, strokeWidth, creation.simulatedVideoSeed)
                            "3d render" -> drawGeometricWireframe3D(this, timeValue, strokeWidth, creation.simulatedVideoSeed)
                            "vhs retro" -> drawRetroVhsGrid(this, timeValue, strokeWidth, creation.simulatedVideoSeed)
                            else -> drawCinematicWaves(this, timeValue, strokeWidth, creation.simulatedVideoSeed)
                        }
                    }
                }

                // Subtitle HUD caption layer overlaying user captions
                if (creation.prompt.isNotBlank()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.BottomCenter)
                            .padding(start = 12.dp, top = 0.dp, end = 12.dp, bottom = 24.dp)
                            .background(Color.Black.copy(alpha = 0.65f), shape = RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = creation.prompt,
                            color = Color.Yellow,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.SansSerif,
                            fontWeight = FontWeight.Medium,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            // Interactive HUD watermark overlay
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopStart)
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Badge(containerColor = Color.Red, contentColor = Color.White) {
                    Text(
                        text = if (isPlaying) "AI LIVE RENDERING" else "AI GEPAUSEERD",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(2.dp)
                    )
                }
                Text(
                    text = "Seed: #${creation.simulatedVideoSeed}",
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace
                )
            }

            // Real Time Elapsed Indicator
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(8.dp)
                    .background(Color.Black.copy(alpha = 0.5f), RoundedCornerShape(4.dp))
                    .padding(4.dp)
            ) {
                val currentSeconds = (timeValue * 6f)
                Text(
                    text = String.format("%.1fs / 6.0s", currentSeconds),
                    color = Color.White,
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Playback Timeline Controls
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFFF3F4F9), RoundedCornerShape(16.dp))
                .border(width = 1.dp, color = Color(0xFFDEE2E9), shape = RoundedCornerShape(16.dp))
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            IconButton(onClick = { isPlaying = !isPlaying }) {
                Icon(
                    imageVector = if (isPlaying) Icons.Default.Refresh else Icons.Default.PlayArrow,
                    contentDescription = if (isPlaying) "Pauzeer" else "Speel af",
                    tint = Color(0xFF1A1C1E),
                    modifier = Modifier.size(28.dp)
                )
            }

            // Custom Styled Linear Progress Slider
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(6.dp)
                    .padding(horizontal = 16.dp)
                    .background(Color(0xFF1A1C1E).copy(alpha = 0.1f), RoundedCornerShape(3.dp))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(fraction = timeValue)
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFF2E61ED), Color(0xFFD3E2FF))
                            ),
                            RoundedCornerShape(3.dp)
                        )
                )
            }

            IconButton(onClick = { isPlaying = true }) {
                Icon(
                    imageVector = Icons.Default.SkipNext,
                    contentDescription = "Volgende loop",
                    tint = Color(0xFF1A1C1E)
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // AI Metadata details & Storyboard Timeline Grid generated by Gemini
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFFF3F4F9), RoundedCornerShape(20.dp))
                .border(width = 1.dp, color = Color(0xFFDEE2E9), shape = RoundedCornerShape(20.dp))
                .padding(16.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                text = "AI GENERATIE METADATA",
                color = Color(0xFF001D35),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            // Music details
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.MusicNote,
                    contentDescription = "Muziek",
                    tint = Color(0xFF2E61ED),
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Aanbevolen muziek: ",
                    color = Color(0xFF1A1C1E).copy(alpha = 0.7f),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = result?.backgroundMusicSuggestion ?: "Ambient Drone Synthesizer",
                    color = Color(0xFF1A1C1E),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            // Enhanced prompt description
            Row(
                verticalAlignment = Alignment.Top,
                modifier = Modifier.padding(bottom = 16.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = "Details",
                    tint = Color(0xFF2E61ED),
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "Verrijkt AI Prompt:",
                        color = Color(0xFF1A1C1E).copy(alpha = 0.7f),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = result?.enhancedPrompt ?: "Een vloeiende loop van '${creation.prompt}' in de stijl van ${creation.chosenStyle}.",
                        color = Color(0xFF1A1C1E),
                        fontSize = 12.sp,
                        lineHeight = 16.sp
                    )
                }
            }

            Divider(color = Color(0xFFDEE2E9), modifier = Modifier.padding(vertical = 8.dp))

            // AI Storyboard Timeline Panels Grid
            Text(
                text = "SYNTHETISCH DIRECTORS-STORYBOARD",
                color = Color(0xFF2B1233),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                modifier = Modifier.padding(vertical = 8.dp)
            )

            if (result != null) {
                result.storyboards.forEach { panel ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp)
                            .background(Color.White, RoundedCornerShape(8.dp))
                            .border(width = 1.dp, color = Color(0xFFDEE2E9), shape = RoundedCornerShape(8.dp))
                            .padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .width(65.dp)
                                .background(Color(0xFFF3F4F9), RoundedCornerShape(6.dp))
                                .padding(vertical = 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = panel.timeLabel,
                                color = Color(0xFF2E61ED),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = panel.description,
                            color = Color(0xFF1A1C1E),
                            fontSize = 12.sp,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            } else {
                Text(
                    text = "Storyboard laadt... Een intelligent op-tijdverloop beschreven storyboard wordt berekend.",
                    color = Color(0xFF44474E),
                    fontSize = 12.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

// --- Dynamic procedurally generated Vector Visualizations inside Canvas ---

private fun drawNebulaPreset(drawScope: DrawScope, time: Float, seed: Int) {
    val size = drawScope.size
    val centerWidth = size.width / 2
    val centerHeight = size.height / 2

    // Background cosmic gradient
    drawScope.drawRect(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFF130E26), Color(0xFF07040C)),
            center = drawScope.center
        )
    )

    // Nebula dust waves using circles
    for (i in 0..6) {
        val radius = (120f + i * 40f) * (1f + sin(time * Math.PI.toFloat() + i) * 0.12f)
        val phaseX = cos(time * 2f * Math.PI.toFloat() + i) * 15f
        val phaseY = sin(time * 2f * Math.PI.toFloat() + i) * 15f
        
        drawScope.drawCircle(
            color = when (i % 3) {
                0 -> Color(0xFF2E61ED).copy(alpha = 0.08f)
                1 -> Color(0xFF9E00FF).copy(alpha = 0.08f)
                else -> Color(0xFF00F0FF).copy(alpha = 0.06f)
            },
            radius = radius,
            center = androidx.compose.ui.geometry.Offset(centerWidth + phaseX, centerHeight + phaseY)
        )
    }

    // Stellar central flares
    drawScope.drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFE2EAFC).copy(alpha = 0.61f), Color.Transparent),
            center = drawScope.center,
            radius = 60f + sin(time * 12f) * 10f
        ),
        radius = 80f,
        center = drawScope.center
    )
}

@Composable
fun StyleFilterOverlay(style: String, time: Float) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        when (style.lowercase()) {
            "cyberpunk" -> {
                // Glow vignette with chromatic neon aberration
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.Transparent, Color(0xFF9E00FF).copy(alpha = 0.2f)),
                        center = center
                    )
                )
                // Diagonal scanlines
                val lineGap = 40f
                var yPos = 0f
                while (yPos < size.height) {
                    drawLine(
                        color = Color(0xFF00F0FF).copy(alpha = 0.04f),
                        start = androidx.compose.ui.geometry.Offset(0f, yPos + (time * lineGap)),
                        end = androidx.compose.ui.geometry.Offset(size.width, yPos + (time * lineGap) - 100f),
                        strokeWidth = 2f
                    )
                    yPos += lineGap
                }
            }
            "vhs retro" -> {
                // Heavy analog scanlines, glitch layers, play overlay
                val lineGap = 16f
                var yPos = 0f
                while (yPos < size.height) {
                    drawLine(
                        color = Color.White.copy(alpha = 0.06f),
                        start = androidx.compose.ui.geometry.Offset(0f, yPos),
                        end = androidx.compose.ui.geometry.Offset(size.width, yPos),
                        strokeWidth = 1f
                    )
                    yPos += lineGap
                }
                // Simulating shifting tracking bar
                drawLine(
                    color = Color.LightGray.copy(alpha = 0.2f),
                    start = androidx.compose.ui.geometry.Offset(0f, size.height * time),
                    end = androidx.compose.ui.geometry.Offset(size.width, size.height * time),
                    strokeWidth = 12f
                )
            }
            "anime" -> {
                // Prism flares and dromerig lens bloom
                drawCircle(
                    color = Color(0xFFFFD54F).copy(alpha = 0.12f),
                    radius = 180f,
                    center = androidx.compose.ui.geometry.Offset(size.width * 0.2f, size.height * 0.2f)
                )
            }
            "3d render" -> {
                // Raytracing light rays radiating from center
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.White.copy(alpha = 0.08f), Color.Transparent),
                        center = center,
                        radius = size.width * 0.6f
                    ),
                    radius = size.width * 0.6f,
                    center = center
                )
            }
        }
    }
}

private fun drawNeonCyberGrid(drawScope: DrawScope, time: Float, strokeWidth: Float, seed: Int) {
    val size = drawScope.size
    val width = size.width
    val height = size.height

    // Radial dark glow back layer
    drawScope.drawRect(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFF131526), Color(0xFF04060F)),
            center = drawScope.center
        )
    )

    // Flowing grid horizon
    val horizonY = height * 0.45f
    val verticalLines = 14
    val stepX = width / (verticalLines - 1)

    // Draw perspective receding columns
    for (i in 0 until verticalLines) {
        val startX = i * stepX
        drawScope.drawLine(
            color = Color(0xFF00F0FF).copy(alpha = 0.35f),
            start = androidx.compose.ui.geometry.Offset(startX, height),
            end = androidx.compose.ui.geometry.Offset(width / 2 + (startX - width / 2) * 0.08f, horizonY),
            strokeWidth = strokeWidth
        )
    }

    // Draw forward moving grid floors
    val horizontalLines = 9
    for (i in 0 until horizontalLines) {
        // Logarithmic spacing + flow offset from time
        val rawFraction = (i.toFloat() / horizontalLines)
        val fraction = (rawFraction + (time / horizontalLines)) % 1f
        val y = horizonY + (height - horizonY) * fraction * fraction
        
        drawScope.drawLine(
            color = Color(0xFF9E00FF).copy(alpha = 0.45f * (fraction * fraction)),
            start = androidx.compose.ui.geometry.Offset(0f, y),
            end = androidx.compose.ui.geometry.Offset(width, y),
            strokeWidth = strokeWidth
        )
    }

    // Draw glowing sun at the horizon
    drawScope.drawCircle(
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFFE20074), Color(0xFFFF8500), Color.Transparent),
            startY = horizonY - 140f,
            endY = horizonY
        ),
        radius = 90f,
        center = androidx.compose.ui.geometry.Offset(width / 2, horizonY)
    )
}

private fun drawAnimePastelSunset(drawScope: DrawScope, time: Float, strokeWidth: Float, seed: Int) {
    val size = drawScope.size
    val width = size.width
    val height = size.height

    // Sky gradient
    drawScope.drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFFB19FFB), Color(0xFFFABEE6), Color(0xFFFFDCAE))
        )
    )

    // Draw golden dromerig sun
    val sunY = height * (0.4f + sin(time * Math.PI.toFloat()) * 0.04f)
    drawScope.drawCircle(
        color = Color(0xFFFFF275).copy(alpha = 0.72f),
        radius = 70f,
        center = androidx.compose.ui.geometry.Offset(width * 0.75f, sunY)
    )

    // Soft clouds sliding left
    val cloudColor = Color.White.copy(alpha = 0.45f)
    val cloudOffset = (time * width) % (width + 300f) - 150f
    
    // Cloud cluster 1
    drawScope.drawCircle(cloudColor, 60f, androidx.compose.ui.geometry.Offset(cloudOffset, height * 0.3f))
    drawScope.drawCircle(cloudColor, 80f, androidx.compose.ui.geometry.Offset(cloudOffset + 60f, height * 0.32f))
    drawScope.drawCircle(cloudColor, 50f, androidx.compose.ui.geometry.Offset(cloudOffset + 120f, height * 0.33f))

    // Wave/ocean reflections
    val horizonY = height * 0.65f
    drawScope.drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFF7551D9), Color(0xFF4522A1)),
            startY = horizonY,
            endY = height
        ),
        topLeft = androidx.compose.ui.geometry.Offset(0f, horizonY),
        size = androidx.compose.ui.geometry.Size(width, height - horizonY)
    )

    // Sparkling golden sea reflections
    for (i in 0..12) {
        val y = horizonY + i * 15f
        val w = (80f - i * 4f).coerceAtLeast(10f)
        val x = (width * 0.75f) + sin(time * 5f + i) * 30f
        drawScope.drawLine(
            color = Color(0xFFFFEB3B).copy(alpha = (0.9f - (i * 0.06f)).coerceIn(0f, 1f)),
            start = androidx.compose.ui.geometry.Offset(x - w, y),
            end = androidx.compose.ui.geometry.Offset(x + w, y),
            strokeWidth = 3f
        )
    }
}

private fun drawGeometricWireframe3D(drawScope: DrawScope, time: Float, strokeWidth: Float, seed: Int) {
    val size = drawScope.size
    val width = size.width
    val height = size.height

    // Deep tech black background
    drawScope.drawRect(Color(0xFF030712))

    // Floating matrix particles
    for (i in 0..15) {
        val px = (seed * i * 110f) % width
        val py = ((seed * 70f) + (time * height) + i * 50f) % height
        drawScope.drawCircle(
            color = Color(0xFF00FFCC).copy(alpha = 0.25f),
            radius = (3f + (i % 3)),
            center = androidx.compose.ui.geometry.Offset(px, py)
        )
    }

    // Centered rotating 3D Hyper-Dodecahedron wireframe lines
    val centerX = width / 2
    val centerY = height / 2
    val angle = time * Math.PI.toFloat() * 2f
    val radius = 95f

    // Points projected
    val points = mutableListOf<androidx.compose.ui.geometry.Offset>()
    val numNodes = 8
    for (i in 0 until numNodes) {
        val nodeAngle = i * (Math.PI / 4)
        val tilt = if (i % 2 == 0) 1.2f else 0.6f
        val rotX = (radius * tilt) * cos(nodeAngle + angle).toFloat()
        val rotY = (radius / tilt) * sin(nodeAngle + angle).toFloat()
        points.add(androidx.compose.ui.geometry.Offset(centerX + rotX, centerY + rotY))
    }

    // Connect node meshes with glowing colors
    for (i in 0 until numNodes) {
        val next = (i + 1) % numNodes
        drawScope.drawLine(
            color = Color(0xFF2E61ED),
            start = points[i],
            end = points[next],
            strokeWidth = 4f
        )
        // Cross webbing
        val across = (i + 4) % numNodes
        drawScope.drawLine(
            color = Color(0xFF00F0FF).copy(alpha = 0.65f),
            start = points[i],
            end = points[across],
            strokeWidth = 2f
        )
    }

    // Holographic surrounding light rings
    drawScope.drawCircle(
        color = Color(0xFF9E00FF).copy(alpha = 0.25f),
        radius = radius * 1.4f + sin(time * 10f) * 8f,
        center = androidx.compose.ui.geometry.Offset(centerX, centerY),
        style = Stroke(width = 2f)
    )
}

private fun drawRetroVhsGrid(drawScope: DrawScope, time: Float, strokeWidth: Float, seed: Int) {
    val size = drawScope.size
    val width = size.width
    val height = size.height

    // Synthwave Sunset grid atmosphere
    drawScope.drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFF210936), Color(0xFF05010A))
        )
    )

    // Pulsing Synth Horizon lines
    val horizonY = height * 0.5f

    // Draw horizontal grid lines receding downwards
    for (i in 0..10) {
        val rawFraction = i.toFloat() / 10
        val flowingFraction = (rawFraction + (time / 10)) % 1f
        val y = horizonY + (height - horizonY) * flowingFraction
        drawScope.drawLine(
            color = Color(0xFFFF0055).copy(alpha = (1f - flowingFraction)),
            start = androidx.compose.ui.geometry.Offset(0f, y),
            end = androidx.compose.ui.geometry.Offset(width, y),
            strokeWidth = 2f
        )
    }

    // Big Retro Sunset block slices
    val sunRadius = 75f
    val sunCenterX = width / 2
    val sunCenterY = horizonY - 12f
    
    drawScope.drawCircle(
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFFFF0077), Color(0xFFFFCC00))
        ),
        radius = sunRadius,
        center = androidx.compose.ui.geometry.Offset(sunCenterX, sunCenterY)
    )

    // Sunset black slit bands simulating classic retro landscape vector art
    for (i in 1..4) {
        val slitY = horizonY - 45f + i * 16f
        val slitH = 3.5f * i
        drawScope.drawRect(
            color = Color(0xFF210936),
            topLeft = androidx.compose.ui.geometry.Offset(sunCenterX - sunRadius - 10f, slitY),
            size = androidx.compose.ui.geometry.Size(sunRadius * 2 + 20f, slitH)
        )
    }

    // VHS noise static pixel lines
    for (i in 0..4) {
        val rndY = ((seed * i * 33f) % (height - 30f)) + 15f
        drawScope.drawLine(
            color = Color.White.copy(alpha = 0.15f),
            start = androidx.compose.ui.geometry.Offset(0f, rndY),
            end = androidx.compose.ui.geometry.Offset(width, rndY),
            strokeWidth = 1f
        )
    }
}

private fun drawCinematicWaves(drawScope: DrawScope, time: Float, strokeWidth: Float, seed: Int) {
    val size = drawScope.size
    val width = size.width
    val height = size.height

    // Elegant deep blue slate radial
    drawScope.drawRect(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFF151D2A), Color(0xFF040608)),
            center = drawScope.center
        )
    )

    // Flowing layered sine wave curves representing cinematography fluid movement
    val p1 = Path()
    val p2 = Path()

    p1.moveTo(0f, height * 0.5f)
    p2.moveTo(0f, height * 0.55f)

    val wavesRange = 10
    val step = width / wavesRange
    for (i in 0..wavesRange) {
        val x = i * step
        
        // Dynamic wave coordinates using math offsets
        val phase1 = time * Math.PI.toFloat() * 2f + i * 0.8f
        val phase2 = time * Math.PI.toFloat() * 2.5f + i * 0.5f
        
        val y1 = height * 0.5f + sin(phase1) * 45f
        val y2 = height * 0.55f + cos(phase2) * 55f

        p1.lineTo(x, y1)
        p2.lineTo(x, y2)
    }

    drawScope.drawPath(
        path = p1,
        color = Color(0xFF00F0FF).copy(alpha = 0.51f),
        style = Stroke(width = 4f)
    )

    drawScope.drawPath(
        path = p2,
        color = Color(0xFF2E61ED).copy(alpha = 0.42f),
        style = Stroke(width = 3f)
    )

    // Intersecting particle dots
    for (i in 0..11) {
        val px = (width * 0.12f + i * (width * 0.08f) + (time * 40f)) % width
        val py = height * 0.5f + sin(time * 3f + i) * 35f
        drawScope.drawCircle(
            color = Color.White.copy(alpha = 0.7f),
            radius = 4f,
            center = androidx.compose.ui.geometry.Offset(px, py)
        )
    }
}
