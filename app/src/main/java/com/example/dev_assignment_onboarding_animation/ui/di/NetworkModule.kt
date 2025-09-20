package com.example.dev_assignment_onboarding_animation.ui.di

import com.example.dev_assignment_onboarding_animation.ui.data.ApiService
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory


object NetworkModule {
    private const val BASE_URL = "https://myjar.app/"


    private val gson: Gson = GsonBuilder().create()


    private val client = OkHttpClient.Builder()
        .build()


    private val retrofit: Retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(client)
        .addConverterFactory(GsonConverterFactory.create(gson))
        .build()


    val apiService: ApiService = retrofit.create(ApiService::class.java)
}