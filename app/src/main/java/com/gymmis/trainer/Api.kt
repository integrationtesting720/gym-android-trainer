package com.gymmis.trainer

import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit

data class Envelope<T>(val statusCode: Int, val message: String, val payload: T?)
data class RegisterRequest(val fullName: String, val email: String, val password: String)
data class RegisterResult(val requestId: String)
data class VerifyRequest(val requestId: String, val otp: String)
data class TimeOption(val value: String, val label: String)
data class Metadata(
    val SPECIALTIES: List<String>,
    val TRAINING_DAYS: List<String>,
    val START_TIMES: List<TimeOption>,
    val SESSION_LENGTHS: List<Int>
)
data class Profile(
    val specialties: List<String> = emptyList(),
    val trainingDays: List<String> = emptyList(),
    val startTimes: List<String> = emptyList(),
    val sessionLength: Int? = null,
    val ratePerSession: Int? = null,
    val currency: String? = null,
    val gym: String? = null
)
data class OnboardingState(val isOnboardingDone: Boolean, val onboarding: Profile, val metadata: Metadata)
data class Verified(
    val token: String,
    val coachId: Int,
    val isOnboardingDone: Boolean,
    val onboarding: Profile,
    val metadata: Metadata
)
data class OnboardingRequest(
    val specialties: List<String>,
    val trainingDays: List<String>,
    val startTimes: List<String>,
    val sessionLength: Int,
    val ratePerSession: Int,
    val gym: String
)
data class SavedCoach(
    val fullName: String,
    val specialties: List<String>,
    val trainingDays: List<String>,
    val startTimes: List<String>,
    val sessionLength: Int?,
    val ratePerSession: Int?,
    val currency: String?,
    val gym: String?
)
data class SavedResult(val coach: SavedCoach)

interface CoachApi {
    @POST("v1/gym/coach/register")
    suspend fun register(@Body request: RegisterRequest): Response<Envelope<RegisterResult>>

    @POST("v1/gym/coach/verify-otp")
    suspend fun verify(@Body request: VerifyRequest): Response<Envelope<Verified>>

    @GET("v1/gym/coach/onboarding/metadata")
    suspend fun metadata(@Header("Authorization") authorization: String): Response<Envelope<OnboardingState>>

    @POST("v1/gym/coach/onboarding")
    suspend fun onboard(
        @Header("Authorization") authorization: String,
        @Body request: OnboardingRequest
    ): Response<Envelope<SavedResult>>
}

object ApiClient {
    fun create(baseUrl: String): CoachApi {
        val client = OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .build()
        return Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(CoachApi::class.java)
    }
    val api: CoachApi by lazy { create(BuildConfig.API_URL) }
}
