package com.example.dev_assignment_onboarding_animation.ui.data

import com.google.gson.JsonObject


class Repository(private val apiService: ApiService) {
    suspend fun getMetadata(): Result<JsonObject> {
        return try {
            val json = apiService.fetchOnboardingMetadata()
            Result.success(json)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}