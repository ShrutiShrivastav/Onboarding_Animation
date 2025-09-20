package com.example.dev_assignment_onboarding_animation.ui.data

import com.google.gson.JsonObject
import retrofit2.http.GET


interface ApiService {
    @GET("_assets/shared/education-metadata.json")
    suspend fun fetchOnboardingMetadata(): JsonObject
}