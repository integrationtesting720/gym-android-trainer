package com.gymmis.trainer

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.gson.JsonParser
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.Response
import java.io.IOException

enum class Screen { WELCOME, DETAILS, OTP, SPECIALTIES, SCHEDULE, GYM, COMPLETE, HOME }

data class TrainerState(
    val screen: Screen = Screen.WELCOME,
    val busy: Boolean = false,
    val error: String? = null,
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val otp: String = "",
    val requestId: String = "",
    val otpExpiresAt: Long = 0,
    val metadata: Metadata? = null,
    val specialties: Set<String> = emptySet(),
    val days: Set<String> = emptySet(),
    val times: Set<String> = emptySet(),
    val length: Int? = null,
    val rate: String = "",
    val gym: String = "",
    val editing: Boolean = false
)

object FormRules {
    fun name(value: String) = value.trim().length in 2..20
    fun email(value: String) = Regex("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$").matches(value.trim())
    fun password(value: String) = value.length >= 5
    fun rate(value: String) = value.toIntOrNull()?.let { it in 1..999999 } == true
    fun gym(value: String) = value.trim().length in 2..120
}

class TrainerViewModel(application: Application) : AndroidViewModel(application) {
    private val store = SessionStore(application)
    private val api = ApiClient.api
    private val mutable = MutableStateFlow(TrainerState())
    val state = mutable.asStateFlow()
    private var token: String? = store.token()
    private var beforeEdit: TrainerState? = null
    fun hasSession() = token != null
    fun forgetSession() {
        store.clear()
        token = null
        mutable.value = TrainerState()
    }

    init {
        if (token != null) {
            mutable.update { it.copy(name = store.name()) }
            restore()
        }
    }

    fun change(transform: (TrainerState) -> TrainerState) { mutable.update(transform) }
    fun go(screen: Screen) { mutable.update { it.copy(screen = screen, error = null) } }
    fun back() {
        val s = state.value
        if (s.busy) return
        when (s.screen) {
            Screen.DETAILS -> go(Screen.WELCOME)
            Screen.OTP -> go(Screen.DETAILS)
            Screen.SPECIALTIES -> if (s.editing) {
                beforeEdit?.let { mutable.value = it }
                beforeEdit = null
            }
            Screen.SCHEDULE -> go(Screen.SPECIALTIES)
            Screen.GYM -> go(Screen.SCHEDULE)
            Screen.COMPLETE -> go(Screen.HOME)
            else -> Unit
        }
    }

    private fun message(message: String) { mutable.update { it.copy(error = message) } }
    private suspend fun <T> call(protected: Boolean = false, action: suspend () -> Response<Envelope<T>>, success: (T) -> Unit) {
        if (state.value.busy) return
        mutable.update { it.copy(busy = true, error = null) }
        try {
            val response = action()
            val payload = response.body()?.payload
            if (response.isSuccessful && payload != null) {
                success(payload)
            } else if (protected && response.code() == 401) {
                store.clear()
                token = null
                mutable.value = TrainerState(error = "Your session has expired. Please register again or contact your administrator.")
            } else {
                val error = try {
                    JsonParser.parseString(response.errorBody()?.string()).asJsonObject.get("message")?.asString
                } catch (_: Exception) { null }
                message(error ?: "Unable to complete the request. Please try again.")
            }
        } catch (_: IOException) {
            message("Cannot connect to the server. Check your connection and retry.")
        } catch (_: Exception) {
            message("The server response could not be processed. Please retry.")
        } finally {
            mutable.update { it.copy(busy = false) }
        }
    }

    fun register() {
        val s = state.value
        if (!FormRules.name(s.name) || !FormRules.email(s.email) || !FormRules.password(s.password)) {
            message("Check your name, email and password before continuing.")
            return
        }
        if (s.requestId.isNotEmpty() && System.currentTimeMillis() < s.otpExpiresAt) {
            go(Screen.OTP)
            return
        }
        viewModelScope.launch {
            call(action = { api.register(RegisterRequest(s.name.trim(), s.email.trim(), s.password)) }) {
                mutable.update { old -> old.copy(requestId = it.requestId, otp = "", otpExpiresAt = System.currentTimeMillis() + 300000, screen = Screen.OTP) }
            }
        }
    }

    fun verify() {
        val s = state.value
        if (s.otp.length != 6) { message("Enter the six digit code."); return }
        if (System.currentTimeMillis() >= s.otpExpiresAt) {
            message("This code has expired. Go back to register again.")
            return
        }
        viewModelScope.launch {
            call(action = { api.verify(VerifyRequest(s.requestId, s.otp)) }) { result ->
                store.save(result.token, s.name.trim())
                token = result.token
                applyProfile(result.onboarding, result.metadata, if (result.isOnboardingDone) Screen.HOME else Screen.SPECIALTIES)
                mutable.update { it.copy(password = "", otp = "", requestId = "") }
            }
        }
    }

    private fun applyProfile(p: Profile, m: Metadata, screen: Screen) {
        mutable.update {
            it.copy(screen = screen, metadata = m, specialties = p.specialties.toSet(),
                days = p.trainingDays.toSet(), times = p.startTimes.toSet(), length = p.sessionLength,
                rate = p.ratePerSession?.toString().orEmpty(), gym = p.gym.orEmpty(), error = null)
        }
    }

    fun restore() {
        val current = token ?: return
        viewModelScope.launch {
            call(protected = true, action = { api.metadata("Bearer " + current) }) {
                applyProfile(it.onboarding, it.metadata, if (it.isOnboardingDone) Screen.HOME else Screen.SPECIALTIES)
            }
        }
    }

    fun next() {
        val s = state.value
        when (s.screen) {
            Screen.SPECIALTIES -> if (s.specialties.isEmpty()) message("Select at least one specialty.") else go(Screen.SCHEDULE)
            Screen.SCHEDULE -> if (s.days.isEmpty() || s.times.isEmpty() || s.length == null || !FormRules.rate(s.rate))
                message("Select days, times and duration, and enter a rate from 1 to 999999.")
            else go(Screen.GYM)
            else -> Unit
        }
    }

    fun selectSection(target: Screen) {
        val s = state.value
        if (s.busy || target !in setOf(Screen.SPECIALTIES, Screen.SCHEDULE, Screen.GYM)) return
        if (target != Screen.SPECIALTIES && s.specialties.isEmpty()) {
            mutable.update { it.copy(screen = Screen.SPECIALTIES, error = "Select at least one specialty.") }
            return
        }
        if (target == Screen.GYM && (s.days.isEmpty() || s.times.isEmpty() || s.length == null || !FormRules.rate(s.rate))) {
            mutable.update { it.copy(screen = Screen.SCHEDULE, error = "Select days, times and duration, and enter a valid rate.") }
            return
        }
        go(target)
    }

    fun save() {
        val s = state.value
        val current = token ?: return
        if (s.specialties.isEmpty() || s.days.isEmpty() || s.times.isEmpty() || s.length == null || !FormRules.rate(s.rate)) {
            selectSection(Screen.GYM)
            return
        }
        if (!FormRules.gym(s.gym)) { message("Enter a gym name between 2 and 120 characters."); return }
        val length = s.length ?: return
        val rate = s.rate.toIntOrNull() ?: return
        val request = OnboardingRequest(s.specialties.toList(), s.days.toList(), s.times.toList(), length, rate, s.gym.trim())
        viewModelScope.launch {
            call(protected = true, action = { api.onboard("Bearer " + current, request) }) { result ->
                store.save(current, result.coach.fullName)
                mutable.update { it.copy(name = result.coach.fullName, gym = result.coach.gym.orEmpty(),
                    screen = if (it.editing) Screen.HOME else Screen.COMPLETE, editing = false) }
            }
        }
    }

    fun edit() {
        beforeEdit = state.value
        mutable.update { it.copy(screen = Screen.SPECIALTIES, editing = true, error = null) }
    }
}
