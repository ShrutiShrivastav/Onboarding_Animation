package com.example.dev_assignment_onboarding_animation

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.Surface
import com.example.dev_assignment_onboarding_animation.ui.onBoarding.OnboardingScreen
import com.example.dev_assignment_onboarding_animation.ui.theme.Dev_Assignment_Onboarding_AnimationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Dev_Assignment_Onboarding_AnimationTheme {
                Surface {
                    OnboardingScreen()
                }
            }
        }
    }
}