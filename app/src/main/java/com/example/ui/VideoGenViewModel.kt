package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Screen navigation state in the app.
 */
enum class AppState {
    DASHBOARD,
    PHOTO_FLOW,
    VIDEO_FLOW,
    TEXT_FLOW,
    PLAYER_FLOW
}

/**
 * Main ViewModel to orchestrate user interactions, database persistence, and AI simulation.
 */
class VideoGenViewModel(application: Application) : AndroidViewModel(application) {
    
    // Database reference
    private val db = AppDatabase.getDatabase(application)
    private val repository = VideoRepository(db.videoCreationDao())

    // All persisted creations from Room
    val creations = repository.allCreations

    // Current navigation state
    private val _currentScreen = MutableStateFlow(AppState.DASHBOARD)
    val currentScreen: StateFlow<AppState> = _currentScreen.asStateFlow()

    // Active wizard parameters
    val photoUri = MutableStateFlow<Uri?>(null)
    val videoUri = MutableStateFlow<Uri?>(null)
    val textPrompt = MutableStateFlow("")
    val selectedStyle = MutableStateFlow("Cyberpunk")
    val selectedAnimationStyle = MutableStateFlow("Zoom In")

    // General loading metadata during simulation
    private val _isGenerating = MutableStateFlow(false)
    val isGenerating: StateFlow<Boolean> = _isGenerating.asStateFlow()

    private val _generationProgress = MutableStateFlow(0f)
    val generationProgress: StateFlow<Float> = _generationProgress.asStateFlow()

    private val _generationStepMessage = MutableStateFlow("")
    val generationStepMessage: StateFlow<String> = _generationStepMessage.asStateFlow()

    // Generated target results
    private val _activeResult = MutableStateFlow<AIModelResult?>(null)
    val activeResult: StateFlow<AIModelResult?> = _activeResult.asStateFlow()

    private val _activePlayerCreation = MutableStateFlow<VideoCreation?>(null)
    val activePlayerCreation: StateFlow<VideoCreation?> = _activePlayerCreation.asStateFlow()

    // Style presets for Photo, Video, and Text
    val stylePresets = listOf("Cyberpunk", "Anime", "3D Render", "VHS Retro", "Cinematic")
    val motionPresets = listOf("Zoom In", "Slow Pan Left", "Hyper Zoom Out", "Retro VHS Scanline", "Bounce Frame")

    fun navigateTo(screen: AppState) {
        _currentScreen.value = screen
        // Clean fields if navigating back to dashboard
        if (screen == AppState.DASHBOARD) {
            photoUri.value = null
            videoUri.value = null
            textPrompt.value = ""
            _activeResult.value = null
        }
    }

    /**
     * Start the Photo to Video rendering flow.
     */
    fun generatePhotoVideo(customCaption: String) {
        viewModelScope.launch {
            _isGenerating.value = true
            _generationProgress.value = 0f
            
            val steps = listOf(
                "Ingezonden foto analyseren..." to 0.15f,
                "Dieptemap berekenen..." to 0.35f,
                "AI-kenmerken $selectedStyle toepassen..." to 0.60f,
                "Frames interpoleren naar 60fps..." to 0.85f,
                "Cinematografische video coderen..." to 1.0f
            )

            for ((stepMsg, targetProgress) in steps) {
                _generationStepMessage.value = stepMsg
                while (_generationProgress.value < targetProgress) {
                    _generationProgress.value += 0.05f
                    delay(120)
                }
            }

            // Create storyboard metrics
            val defaultPromptMsg = if (customCaption.isNotBlank()) customCaption else "Prachtige foto met motion-zoom"
            val result = GeminiService.processCreativeFlow(defaultPromptMsg, selectedStyle.value)
            _activeResult.value = result

            val textToSave = if (customCaption.isNotBlank()) customCaption else "Foto Animatie"
            val newCreation = VideoCreation(
                type = "PHOTO",
                sourceUri = photoUri.value?.toString(),
                prompt = textToSave,
                chosenStyle = selectedStyle.value,
                animationStyle = selectedAnimationStyle.value
            )

            // Save inside Room Database
            repository.insert(newCreation)
            
            _activePlayerCreation.value = newCreation
            _isGenerating.value = false
            _currentScreen.value = AppState.PLAYER_FLOW
        }
    }

    /**
     * Start the Video to Video enhancement flow.
     */
    fun processVideoVideo(captionOverlay: String) {
        viewModelScope.launch {
            _isGenerating.value = true
            _generationProgress.value = 0f

            val steps = listOf(
                "Ingezonden video splitsen..." to 0.20f,
                "Ruisfilters filteren..." to 0.45f,
                "AI Style-glorie '${selectedStyle.value}' integreren..." to 0.70f,
                "Ondertitels: '$captionOverlay' toevoegen..." to 0.90f,
                "Exporteren met H.264 render..." to 1.0f
            )

            for ((stepMsg, targetProgress) in steps) {
                _generationStepMessage.value = stepMsg
                while (_generationProgress.value < targetProgress) {
                    _generationProgress.value += 0.05f
                    delay(100)
                }
            }

            val defaultPromptMsg = if (captionOverlay.isNotBlank()) captionOverlay else "Video bewerkt met filters"
            val result = GeminiService.processCreativeFlow(defaultPromptMsg, selectedStyle.value)
            _activeResult.value = result

            val newCreation = VideoCreation(
                type = "VIDEO",
                sourceUri = videoUri.value?.toString(),
                prompt = defaultPromptMsg,
                chosenStyle = selectedStyle.value,
                animationStyle = "Styling Overlay Filters"
            )

            repository.insert(newCreation)
            _activePlayerCreation.value = newCreation
            _isGenerating.value = false
            _currentScreen.value = AppState.PLAYER_FLOW
        }
    }

    /**
     * Start the Text to Video generator flow utilizing Gemini prompting.
     */
    fun generateTextVideo() {
        if (textPrompt.value.isBlank()) return

        viewModelScope.launch {
            _isGenerating.value = true
            _generationProgress.value = 0f

            _generationStepMessage.value = "Gemini API aanroepen om scènestoryboard te maken..."
            val creativeResult = GeminiService.processCreativeFlow(textPrompt.value, selectedStyle.value)
            _activeResult.value = creativeResult
            _generationProgress.value = 0.25f
            delay(500)

            val steps = listOf(
                "Sleuteltermen '${textPrompt.value}' parsen..." to 0.40f,
                "Ruisveld initialiseren op canvas..." to 0.60f,
                "Vectorbeweging genereren..." to 0.80f,
                "Eindmontage van frames voltooien..." to 1.0f
            )

            for ((stepMsg, targetProgress) in steps) {
                _generationStepMessage.value = stepMsg
                while (_generationProgress.value < targetProgress) {
                    _generationProgress.value += 0.05f
                    delay(110)
                }
            }

            val newCreation = VideoCreation(
                type = "TEXT",
                sourceUri = null,
                prompt = textPrompt.value,
                chosenStyle = selectedStyle.value,
                animationStyle = "Symmetrische Deeltjesstroom"
            )

            repository.insert(newCreation)
            _activePlayerCreation.value = newCreation
            _isGenerating.value = false
            _currentScreen.value = AppState.PLAYER_FLOW
        }
    }

    /**
     * Play a previously generated creation from history.
     */
    fun playCreation(creation: VideoCreation) {
        viewModelScope.launch {
            _activePlayerCreation.value = creation
            _isGenerating.value = true
            _generationStepMessage.value = "Afspeel-cache laden..."
            _generationProgress.value = 0f
            
            // Rapid transition
            while (_generationProgress.value < 1.0f) {
                _generationProgress.value += 0.20f
                delay(60)
            }

            // Load static storyboard content
            _activeResult.value = GeminiService.processCreativeFlow(creation.prompt, creation.chosenStyle)
            _isGenerating.value = false
            _currentScreen.value = AppState.PLAYER_FLOW
        }
    }

    /**
     * Deletes a historic creation.
     */
    fun deleteCreation(id: Int) {
        viewModelScope.launch {
            repository.deleteById(id)
        }
    }

    /**
     * Clears all history.
     */
    fun clearAllCreations() {
        viewModelScope.launch {
            repository.clearAll()
        }
    }
}
