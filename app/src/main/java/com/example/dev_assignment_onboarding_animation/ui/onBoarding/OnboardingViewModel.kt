package com.example.dev_assignment_onboarding_animation.ui.onBoarding

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dev_assignment_onboarding_animation.ui.data.Repository
import com.example.dev_assignment_onboarding_animation.ui.di.NetworkModule
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay

class OnboardingViewModel(
    private val repository: Repository = Repository(NetworkModule.apiService)
) : ViewModel() {

    var uiState by mutableStateOf(OnboardingUiState())
        private set
    var phase by mutableStateOf(OnboardingPhase.WELCOME)
    var visiblePages by mutableStateOf<List<OnboardingPage>>(emptyList())
        private set
    var animationCompleted by mutableStateOf(false)
        private set
    val expandedMapForPhased = mutableStateMapOf<Int, Boolean>()
    val tiltMap = mutableStateMapOf<Int, Float>()

    init {
        loadMetadata()
    }

    private fun loadMetadata() {
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, error = null)

            val result = repository.getMetadata()
            if (result.isSuccess) {
                try {
                    val json = result.getOrNull()
                    val data = json?.getAsJsonObject("data")
                    val manualBuyEducationData = data?.getAsJsonObject("manualBuyEducationData")
                    val cards = manualBuyEducationData?.getAsJsonArray("educationCardList")

                    val pages = cards?.map { element ->
                        val obj = element.asJsonObject
                        OnboardingPage(
                            collapsedText = obj["collapsedStateText"]?.asString ?: "",
                            expandedText = obj["expandStateText"]?.asString ?: "",
                            imageUrl = obj["image"]?.asString ?: "",
                            backgroundColor = obj["backGroundColor"]?.asString ?: "#000000",
                            strokeStartColor = obj["strokeStartColor"]?.asString ?: "#00000000",
                            strokeEndColor = obj["strokeEndColor"]?.asString ?: "#00000000",
                            startGradient = obj["startGradient"]?.asString ?: "#000000",
                            endGradient = obj["endGradient"]?.asString ?: "#000000"
                        )
                    } ?: emptyList()

                    uiState = uiState.copy(isLoading = false, pages = pages)

                    startPhasedAnimation(pages)

                } catch (e: Exception) {
                    uiState = uiState.copy(
                        isLoading = false,
                        error = "Parsing error: ${e.message}"
                    )
                }
            } else {
                uiState = uiState.copy(
                    isLoading = false,
                    error = result.exceptionOrNull()?.message ?: "Unknown error"
                )
            }
        }
    }

    private fun startPhasedAnimation(allPages: List<OnboardingPage>) {
        if (animationCompleted) return

        viewModelScope.launch {
            delay(2000L)
            phase = OnboardingPhase.ANIMATION
            visiblePages = emptyList()
            animationCompleted = false

            for ((index, page) in allPages.withIndex()) {
                visiblePages = visiblePages + page
                tiltMap[index] = if (index % 2 == 0) 10f else -10f

                delay(1600L)

                expandedMapForPhased[index] = false

                // Reset tilt after 1 second
                delay(1000L)
                tiltMap[index] = 0f
            }

            animationCompleted = true
            delay(2500L)
            phase = OnboardingPhase.LANDING
        }
    }
}

enum class OnboardingPhase {
    WELCOME,
    ANIMATION,
    LANDING
}

data class OnboardingPage(
    val collapsedText: String,
    val expandedText: String,
    val imageUrl: String,
    val backgroundColor: String,
    val strokeStartColor: String,
    val strokeEndColor: String,
    val startGradient: String,
    val endGradient: String
)

data class OnboardingUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val pages: List<OnboardingPage> = emptyList()
)
