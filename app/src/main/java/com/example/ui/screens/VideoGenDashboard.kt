package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.data.VideoCreation
import com.example.ui.AppState
import com.example.ui.VideoGenViewModel
import com.example.ui.components.VideoPlayerSimulation
import java.text.SimpleDateFormat
import java.util.*

/**
 * Root compose layout orchestrating Dashboard, Wizard Flows, Processing Indicators, and the Simulation Player.
 * Uses the light, elegant Professional Polish design aesthetic.
 */
@Composable
fun VideoGenDashboard(
    viewModel: VideoGenViewModel,
    modifier: Modifier = Modifier
) {
    val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()
    val isGenerating by viewModel.isGenerating.collectAsStateWithLifecycle()
    val generationProgress by viewModel.generationProgress.collectAsStateWithLifecycle()
    val generationMessage by viewModel.generationStepMessage.collectAsStateWithLifecycle()
    val activeResult by viewModel.activeResult.collectAsStateWithLifecycle()
    val playerCreation by viewModel.activePlayerCreation.collectAsStateWithLifecycle()

    Scaffold(
        bottomBar = {
            if (currentScreen == AppState.DASHBOARD) {
                // Professional bottom navigation matching mock html
                NavigationBar(
                    containerColor = Color(0xFFF3F4F9),
                    modifier = Modifier
                        .height(80.dp)
                        .border(width = 1.dp, color = Color(0xFFDEE2E9)),
                    windowInsets = WindowInsets.navigationBars
                ) {
                    NavigationBarItem(
                        selected = true,
                        onClick = { viewModel.navigateTo(AppState.DASHBOARD) },
                        icon = {
                            Icon(
                                imageVector = Icons.Default.Home,
                                contentDescription = "Home",
                                tint = Color(0xFF001D35)
                            )
                        },
                        label = {
                            Text(
                                text = "Home",
                                color = Color(0xFF001D35),
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            indicatorColor = Color(0xFFD3E2FF)
                        )
                    )
                    NavigationBarItem(
                        selected = false,
                        onClick = { },
                        icon = {
                            Icon(
                                imageVector = Icons.Default.Folder,
                                contentDescription = "Projecten",
                                tint = Color(0xFF44474E)
                            )
                        },
                        label = {
                            Text(
                                text = "Projecten",
                                color = Color(0xFF44474E),
                                fontWeight = FontWeight.Medium,
                                fontSize = 10.sp
                            )
                        }
                    )
                    NavigationBarItem(
                        selected = false,
                        onClick = { },
                        icon = {
                            Icon(
                                imageVector = Icons.Default.Settings,
                                contentDescription = "Instellingen",
                                tint = Color(0xFF44474E)
                            )
                        },
                        label = {
                            Text(
                                text = "Instellingen",
                                color = Color(0xFF44474E),
                                fontWeight = FontWeight.Medium,
                                fontSize = 10.sp
                            )
                        }
                    )
                }
            }
        },
        containerColor = Color(0xFFFDFBFF)
    ) { innerPadding ->
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(Color(0xFFFDFBFF))
                .padding(innerPadding)
        ) {
            // CONTENT ROUTER
            Crossfade(targetState = currentScreen, label = "screen_routing") { screen ->
                when (screen) {
                    AppState.DASHBOARD -> DashboardHome(viewModel = viewModel)
                    AppState.PHOTO_FLOW -> PhotoToVideoWizard(viewModel = viewModel)
                    AppState.VIDEO_FLOW -> VideoToVideoWizard(viewModel = viewModel)
                    AppState.TEXT_FLOW -> TextToVideoWizard(viewModel = viewModel)
                    AppState.PLAYER_FLOW -> {
                        if (playerCreation != null) {
                            VideoPlayerSimulation(
                                creation = playerCreation!!,
                                result = activeResult,
                                onBack = { viewModel.navigateTo(AppState.DASHBOARD) }
                            )
                        }
                    }
                }
            }

            // IMMERSIVE GENERATING METADATA PROGRESS HUD
            if (isGenerating) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.88f))
                        .clickable(enabled = false) {}, // Intercept clicks to block UI interactiveness
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(32.dp)
                    ) {
                        CircularProgressIndicator(
                            color = Color(0xFF2E61ED),
                            strokeWidth = 6.dp,
                            modifier = Modifier
                                .size(75.dp)
                                .testTag("ai_loading_spinner")
                        )

                        Spacer(modifier = Modifier.height(28.dp))

                        Text(
                            text = "AI GENERATOR ACTIEF",
                            color = Color(0xFF001D35),
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            fontFamily = FontFamily.Monospace,
                            letterSpacing = 2.sp
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = generationMessage,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 18.sp,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        Text(
                            text = "${(generationProgress * 100).toInt()}%",
                            color = Color(0xFF2E61ED),
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 24.sp
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.8f)
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(Color.White.copy(alpha = 0.1f))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(fraction = generationProgress)
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(Color(0xFF2E61ED), Color(0xFFD3E2FF))
                                        )
                                    )
                            )
                        }
                    }
                }
            }
        }
    }
}

// --- MODULE 1: MAIN DASHBOARD HOME ---

@Composable
fun DashboardHome(viewModel: VideoGenViewModel) {
    val creationsList by viewModel.creations.collectAsStateWithLifecycle(initialValue = emptyList())

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 24.dp, bottom = 48.dp)
    ) {
        // Elegant brand crown
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "VideoGen Easy",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF1A1C1E),
                        letterSpacing = (-0.5).sp
                    )
                    Text(
                        text = "Simpele AI Video Studio",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF44474E)
                    )
                }

                // JD User badge
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color(0xFFD3E2FF)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "JD",
                        color = Color(0xFF001D35),
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }
            }
            Spacer(modifier = Modifier.height(20.dp))
        }

        // Options Grid/List
        item {
            // OPTION 1: Photo to Video (Popular)
            WizardOptionCard(
                title = "Foto naar Video",
                description = "Breng je stilstaande foto's tot leven met AI animatie.",
                icon = Icons.Default.Image,
                backgroundColor = Color(0xFFD3E2FF),
                textColor = Color(0xFF001D35),
                badgeText = "POPULAIR",
                testTag = "photo_mode_card",
                onClick = { viewModel.navigateTo(AppState.PHOTO_FLOW) }
            )

            Spacer(modifier = Modifier.height(14.dp))

            // OPTION 2: Video editing
            WizardOptionCard(
                title = "Video Bewerken",
                description = "Pas filters, tekst en transities toe op je clips.",
                icon = Icons.Default.Videocam,
                backgroundColor = Color(0xFFF8D8FF),
                textColor = Color(0xFF2B1233),
                testTag = "video_mode_card",
                onClick = { viewModel.navigateTo(AppState.VIDEO_FLOW) }
            )

            Spacer(modifier = Modifier.height(14.dp))

            // OPTION 3: Text to Video
            WizardOptionCard(
                title = "Tekst naar Video",
                description = "Genereer een complete video op basis van een prompt.",
                icon = Icons.Default.TextFields,
                backgroundColor = Color(0xFFDAE5E1),
                textColor = Color(0xFF052019),
                testTag = "text_mode_card",
                onClick = { viewModel.navigateTo(AppState.TEXT_FLOW) }
            )

            Spacer(modifier = Modifier.height(32.dp))
        }

        // Past generations history title
        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "MIJN CREATIES",
                    color = Color(0xFF44474E),
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace
                )
                if (creationsList.isNotEmpty()) {
                    TextButton(
                        onClick = { viewModel.clearAllCreations() },
                        modifier = Modifier.testTag("clear_all_creations_btn")
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.DeleteForever,
                                contentDescription = "Wissen",
                                tint = Color(0xFFBA1A1A),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Alles wissen", color = Color(0xFFBA1A1A), fontSize = 12.sp)
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        // Empty state placeholder or custom history list
        if (creationsList.isEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFF3F4F9), RoundedCornerShape(20.dp))
                        .border(1.dp, Color(0xFFDEE2E9), RoundedCornerShape(20.dp))
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.CloudQueue,
                        contentDescription = "Geen geschiedenis",
                        tint = Color(0xFF44474E).copy(alpha = 0.4f),
                        modifier = Modifier.size(54.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Nog geen video's gegenereerd",
                        color = Color(0xFF1A1C1E),
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Kies hierboven een optie om direct je eerste filmische compositie op te zetten en lokaal op te slaan.",
                        color = Color(0xFF44474E),
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center,
                        lineHeight = 16.sp
                    )
                }
            }
        } else {
            items(creationsList, key = { it.id }) { creation ->
                CreationHistoryItem(
                    item = creation,
                    onPlay = { viewModel.playCreation(creation) },
                    onDelete = { viewModel.deleteCreation(creation.id) }
                )
                Spacer(modifier = Modifier.height(10.dp))
            }
        }
    }
}

@Composable
fun WizardOptionCard(
    title: String,
    description: String,
    icon: ImageVector,
    backgroundColor: Color,
    textColor: Color,
    badgeText: String? = null,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag),
        shape = RoundedCornerShape(28.dp),
        color = backgroundColor,
        tonalElevation = 0.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(Color.White.copy(alpha = 0.5f), RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = textColor,
                        modifier = Modifier.size(24.dp)
                    )
                }

                if (badgeText != null) {
                    Surface(
                        color = Color.White.copy(alpha = 0.6f),
                        shape = RoundedCornerShape(100.dp)
                    ) {
                        Text(
                            text = badgeText,
                            color = textColor.copy(alpha = 0.7f),
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                            letterSpacing = 1.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = title,
                color = textColor,
                fontWeight = FontWeight.Medium,
                fontSize = 24.sp,
                letterSpacing = (-0.5).sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = description,
                color = textColor.copy(alpha = 0.8f),
                fontSize = 14.sp,
                lineHeight = 18.sp
            )
        }
    }
}

@Composable
fun CreationHistoryItem(
    item: VideoCreation,
    onPlay: () -> Unit,
    onDelete: () -> Unit
) {
    val formatter = remember { SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault()) }
    val formattedDate = formatter.format(Date(item.timestamp))

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFFF3F4F9),
        border = BorderStroke(1.dp, Color(0xFFDEE2E9))
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(
                        when (item.type) {
                            "PHOTO" -> Color(0xFFD3E2FF)
                            "VIDEO" -> Color(0xFFF8D8FF)
                            else -> Color(0xFFDAE5E1)
                        },
                        RoundedCornerShape(12.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = when (item.type) {
                        "PHOTO" -> Icons.Default.Image
                        "VIDEO" -> Icons.Default.Videocam
                        else -> Icons.Default.TextFields
                    },
                    contentDescription = null,
                    tint = when (item.type) {
                        "PHOTO" -> Color(0xFF001D35)
                        "VIDEO" -> Color(0xFF2B1233)
                        else -> Color(0xFF052019)
                    },
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (item.prompt.length > 35) item.prompt.take(35) + "..." else item.prompt,
                    color = Color(0xFF1A1C1E),
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "${item.chosenStyle} • $formattedDate",
                        color = Color(0xFF44474E),
                        fontSize = 12.sp
                    )
                }
            }
            IconButton(
                onClick = onPlay,
                modifier = Modifier.testTag("play_creation_${item.id}")
            ) {
                Icon(
                    imageVector = Icons.Default.PlayCircleOutline,
                    contentDescription = "Afspelen",
                    tint = Color(0xFF001D35)
                )
            }
            IconButton(
                onClick = onDelete,
                modifier = Modifier.testTag("delete_creation_${item.id}")
            ) {
                Icon(
                    imageVector = Icons.Default.DeleteOutline,
                    contentDescription = "Wissen",
                    tint = Color(0xFFBA1A1A).copy(alpha = 0.8f)
                )
            }
        }
    }
}

// --- MODULE 2: WIZARD FLOW FOTO NAAR VIDEO ---

@Composable
fun PhotoToVideoWizard(viewModel: VideoGenViewModel) {
    val context = LocalContext.current
    var customCaption by remember { mutableStateOf("") }
    val selStyle by viewModel.selectedStyle.collectAsStateWithLifecycle()
    val selAnim by viewModel.selectedAnimationStyle.collectAsStateWithLifecycle()
    val selectedPhoto by viewModel.photoUri.collectAsStateWithLifecycle()

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            viewModel.photoUri.value = uri
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
            .verticalScroll(rememberScrollState())
    ) {
        // Wizard Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { viewModel.navigateTo(AppState.DASHBOARD) }) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Terug",
                    tint = Color(0xFF1A1C1E)
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Van Foto naar Video",
                color = Color(0xFF1A1C1E),
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Large Canvas Image Picker Slot
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFFF3F4F9))
                .border(1.dp, Color(0xFFDEE2E9), RoundedCornerShape(16.dp))
                .clickable { galleryLauncher.launch("image/*") }
                .testTag("photo_select_canvas"),
            contentAlignment = Alignment.Center
        ) {
            if (selectedPhoto != null) {
                AsyncImage(
                    model = selectedPhoto,
                    contentDescription = "Gekozen foto",
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.3f)),
                    contentAlignment = Alignment.BottomEnd
                ) {
                    Text(
                        text = "Klik om te wijzigen",
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.AddPhotoAlternate,
                        contentDescription = "Kies foto",
                        tint = Color(0xFF2E61ED),
                        modifier = Modifier.size(44.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Upload een Foto uit de Galerij",
                        color = Color(0xFF1A1C1E),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "of gebruik de sfeervolle AI Nebula demo indien leeg",
                        color = Color(0xFF44474E),
                        fontSize = 11.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // AI Style Settings Section
        Text(
            text = "AI GENERATIE STIJL",
            color = Color(0xFF44474E),
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            fontFamily = FontFamily.Monospace,
            modifier = Modifier.padding(bottom = 10.dp)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            viewModel.stylePresets.take(3).forEach { style ->
                FilterChip(
                    selected = (selStyle == style),
                    onClick = { viewModel.selectedStyle.value = style },
                    label = { Text(style) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Color(0xFFD3E2FF),
                        selectedLabelColor = Color(0xFF001D35)
                    ),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Motion setting
        Text(
            text = "BEWEGINGS INTENSITEIT",
            color = Color(0xFF44474E),
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            fontFamily = FontFamily.Monospace,
            modifier = Modifier.padding(bottom = 10.dp)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            viewModel.motionPresets.take(3).forEach { motion ->
                FilterChip(
                    selected = (selAnim == motion),
                    onClick = { viewModel.selectedAnimationStyle.value = motion },
                    label = { Text(motion, fontSize = 11.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Color(0xFFDAE5E1),
                        selectedLabelColor = Color(0xFF052019)
                    ),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Custom Overlay Caption Input Field
        Text(
            text = "ONDERTITELING OF BIJSCHRIFT OVERLAY",
            color = Color(0xFF44474E),
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            fontFamily = FontFamily.Monospace,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        OutlinedTextField(
            value = customCaption,
            onValueChange = { customCaption = it },
            placeholder = { Text("Voer optionele tekst in die op video verschijnt...", color = Color.Gray, fontSize = 13.sp) },
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color(0xFF1A1C1E),
                unfocusedTextColor = Color(0xFF1A1C1E),
                focusedBorderColor = Color(0xFF2E61ED),
                unfocusedBorderColor = Color(0xFFDEE2E9),
                unfocusedContainerColor = Color(0xFFF3F4F9),
                focusedContainerColor = Color(0xFFF3F4F9)
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("caption_input_field")
        )

        Spacer(modifier = Modifier.height(30.dp))

        // Generate photo-to-video CTA Button
        Button(
            onClick = { viewModel.generatePhotoVideo(customCaption) },
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E61ED)),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("photo_generate_btn"),
            shape = RoundedCornerShape(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = null, tint = Color.White)
                Spacer(modifier = Modifier.width(10.dp))
                Text("Genereer Video-Animatie", fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
        }

        Spacer(modifier = Modifier.height(36.dp))
    }
}

// --- MODULE 3: WIZARD FLOW VIDEO BEWERKEN ---

@Composable
fun VideoToVideoWizard(viewModel: VideoGenViewModel) {
    var captionOverlay by remember { mutableStateOf("") }
    val selStyle by viewModel.selectedStyle.collectAsStateWithLifecycle()
    val selectedVideo by viewModel.videoUri.collectAsStateWithLifecycle()

    val videoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            viewModel.videoUri.value = uri
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
            .verticalScroll(rememberScrollState())
    ) {
        // Wizard Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { viewModel.navigateTo(AppState.DASHBOARD) }) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Terug",
                    tint = Color(0xFF1A1C1E)
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Bestaande Video Bewerken",
                color = Color(0xFF1A1C1E),
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Large Block Video Selector Slot
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFFF3F4F9))
                .border(1.dp, Color(0xFFDEE2E9), RoundedCornerShape(16.dp))
                .clickable { videoLauncher.launch("video/*") }
                .testTag("video_select_canvas"),
            contentAlignment = Alignment.Center
        ) {
            if (selectedVideo != null) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Geselecteerd",
                        tint = Color(0xFF0B6D55),
                        modifier = Modifier.size(40.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Video succesvol gekoppeld!",
                        color = Color(0xFF1A1C1E),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Klik om een andere video te kiezen",
                        color = Color(0xFF44474E),
                        fontSize = 11.sp,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.VideoCall,
                        contentDescription = "Kies video",
                        tint = Color(0xFF9E00FF),
                        modifier = Modifier.size(44.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Kies een Video uit de Galerij",
                        color = Color(0xFF1A1C1E),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "indien leeg simuleren we een vloeiend deeltjesnetwerk",
                        color = Color(0xFF44474E),
                        fontSize = 11.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // AI Multi Style Settings
        Text(
            text = "SELECTEER AI TOON-/STIJLFILTER",
            color = Color(0xFF44474E),
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            fontFamily = FontFamily.Monospace,
            modifier = Modifier.padding(bottom = 10.dp)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("Cyberpunk", "Cinematic", "VHS Retro").forEach { style ->
                FilterChip(
                    selected = (selStyle == style),
                    onClick = { viewModel.selectedStyle.value = style },
                    label = { Text(style) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Color(0xFFF8D8FF),
                        selectedLabelColor = Color(0xFF2B1233)
                    ),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Custom Overlay Caption text input
        Text(
            text = "ONDERTITELING TOEVOEGEN (CAPTION)",
            color = Color(0xFF44474E),
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            fontFamily = FontFamily.Monospace,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        OutlinedTextField(
            value = captionOverlay,
            onValueChange = { captionOverlay = it },
            placeholder = { Text("Typ hier de ondertiteling die op de clip verschijnt...", color = Color.Gray, fontSize = 13.sp) },
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color(0xFF1A1C1E),
                unfocusedTextColor = Color(0xFF1A1C1E),
                focusedBorderColor = Color(0xFF9E00FF),
                unfocusedBorderColor = Color(0xFFDEE2E9),
                unfocusedContainerColor = Color(0xFFF3F4F9),
                focusedContainerColor = Color(0xFFF3F4F9)
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("video_caption_field")
        )

        Spacer(modifier = Modifier.height(30.dp))

        // Video verification CTA Button
        Button(
            onClick = { viewModel.processVideoVideo(captionOverlay) },
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF9E00FF)),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("video_process_btn"),
            shape = RoundedCornerShape(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(imageVector = Icons.Default.FilterFrames, contentDescription = null, tint = Color.White)
                Spacer(modifier = Modifier.width(10.dp))
                Text("Verwerk AI Filter-Video", fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
        }

        Spacer(modifier = Modifier.height(36.dp))
    }
}

// --- MODULE 4: WIZARD FLOW TEKST NAAR VIDEO (TEXT-TO-VIDEO) ---

@Composable
fun TextToVideoWizard(viewModel: VideoGenViewModel) {
    val prompt by viewModel.textPrompt.collectAsStateWithLifecycle()
    val selStyle by viewModel.selectedStyle.collectAsStateWithLifecycle()
    val focusManager = LocalFocusManager.current

    val suggestionPrompts = listOf(
        "Neon dolfijn zweeft door universum",
        "Cyberpunk stad gehuld in mist",
        "Handgetekende dromerige anime zonsondergang",
        "Realistische 3D roterende goud-kristal"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
            .verticalScroll(rememberScrollState())
    ) {
        // Wizard Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { viewModel.navigateTo(AppState.DASHBOARD) }) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Terug",
                    tint = Color(0xFF1A1C1E)
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "AI Tekst naar Video (Veo)",
                color = Color(0xFF1A1C1E),
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Visual design label description of AI text capabilities
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFFF3F4F9)),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().border(1.dp, Color(0xFFDEE2E9), RoundedCornerShape(14.dp))
        ) {
            Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.BubbleChart,
                    contentDescription = "Info",
                    tint = Color(0xFF2E61ED),
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Vloeiende Generatieve Kunst",
                        color = Color(0xFF1A1C1E),
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                    Text(
                        text = "Schrijf een gedetailleerde prompt. Onze server integreert Gemini-concepten en bouwt een vloeiend 60fps deeltjesveld.",
                        color = Color(0xFF44474E),
                        fontSize = 11.sp,
                        lineHeight = 15.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Prompt input field text block
        Text(
            text = "BESCHRIJF DE AI SCÈNE (PROMPT)",
            color = Color(0xFF44474E),
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            fontFamily = FontFamily.Monospace,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        OutlinedTextField(
            value = prompt,
            onValueChange = { viewModel.textPrompt.value = it },
            placeholder = { Text("Bijv. Een dolfijn die over neon ringen van Saturnus springt...", color = Color.Gray, fontSize = 13.sp) },
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color(0xFF1A1C1E),
                unfocusedTextColor = Color(0xFF1A1C1E),
                focusedBorderColor = Color(0xFF2E61ED),
                unfocusedBorderColor = Color(0xFFDEE2E9),
                unfocusedContainerColor = Color(0xFFF3F4F9),
                focusedContainerColor = Color(0xFFF3F4F9)
            ),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("text_prompt_input_field")
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Rapid Clickable suggestions tag cloud list
        Text(
            text = "SNELLE IDEEËN:",
            color = Color(0xFF44474E),
            fontWeight = FontWeight.Bold,
            fontSize = 10.sp,
            fontFamily = FontFamily.Monospace,
            modifier = Modifier.padding(bottom = 6.dp)
        )

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            suggestionPrompts.forEach { suggest ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewModel.textPrompt.value = suggest }
                        .border(
                            1.dp,
                            if (prompt == suggest) Color(0xFF001D35) else Color(0xFFDEE2E9),
                            RoundedCornerShape(8.dp)
                        )
                        .background(
                            if (prompt == suggest) Color(0xFFD3E2FF) else Color(0xFFF3F4F9),
                            RoundedCornerShape(8.dp)
                        )
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Lightbulb,
                            contentDescription = "Tip",
                            tint = if (prompt == suggest) Color(0xFF001D35) else Color(0xFF44474E),
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = suggest,
                            color = if (prompt == suggest) Color(0xFF001D35) else Color(0xFF44474E),
                            fontSize = 11.sp,
                            fontWeight = if (prompt == suggest) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Select fine-tuned rendering styles
        Text(
            text = "AI KUNST STIJL CLOUD",
            color = Color(0xFF44474E),
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            fontFamily = FontFamily.Monospace,
            modifier = Modifier.padding(bottom = 10.dp)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("Cyberpunk", "Anime", "3D Render").forEach { style ->
                FilterChip(
                    selected = (selStyle == style),
                    onClick = { viewModel.selectedStyle.value = style },
                    label = { Text(style) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Color(0xFFD3E2FF),
                        selectedLabelColor = Color(0xFF001D35)
                    ),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(modifier = Modifier.height(30.dp))

        // Submit generation CTA Button
        Button(
            onClick = { viewModel.generateTextVideo() },
            enabled = prompt.isNotBlank(),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF001D35),
                disabledContainerColor = Color(0xFF001D35).copy(alpha = 0.2f)
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("text_generate_btn"),
            shape = RoundedCornerShape(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(imageVector = Icons.Default.MovieFilter, contentDescription = null, tint = if (prompt.isNotBlank()) Color.White else Color.Gray)
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Genereer AI Video (Veo)",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = if (prompt.isNotBlank()) Color.White else Color.Gray
                )
            }
        }

        Spacer(modifier = Modifier.height(36.dp))
    }
}
