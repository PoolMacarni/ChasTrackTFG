package com.example.cashtrack

import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query


interface ApiService {
    // --- AUTENTICACIÓN ---
    @POST("/register")
    suspend fun registerUser(@Body request: RegisterRequest): Response<RegisterResponse>

    @POST("/login")
    suspend fun loginUser(@Body request: LoginRequest): Response<LoginResponse>

    // --- CONFIGURACIÓN Y ONBOARDING ---
    @POST("/settings/onboarding")
    suspend fun setupOnboarding(@Body request: SettingsOnboardingRequest): Response<OnboardingResponse>

    // --- CATEGORÍAS ---
    @GET("/categories")
    suspend fun getCategories(
        @Query("tipo") tipo: String? = null
    ): Response<List<Category>>

    // --- TRANSACCIONES ---
    @POST("/transactions")
    suspend fun createTransaction(@Body request: TransactionRequest): Response<TransactionResponse>

    // --- DASHBOARD ---
    @GET("/dashboard/{user_id}")
    suspend fun getDashboard(
        @Path("user_id") userId: String,
        @Query("filtro") filtro: String
    ): Response<DashboardResponse>

    @GET("/settings/{user_id}")
    suspend fun getSettings(@Path("user_id") userId: String): Response<SettingsResponse>

    @POST("/settings/premium")
    suspend fun updatePremiumStatus(@Body request: PremiumRequest): Response<Map<String, String>>

    @GET("settings/{user_id}")
    suspend fun getUserSettings(
        @Path("user_id") userId: String
    ): Response<SettingsResponse>
}


object RetrofitClient {
    private const val BASE_URL = "https://urchin-app-k7k29.ondigitalocean.app/"

    val apiService: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}