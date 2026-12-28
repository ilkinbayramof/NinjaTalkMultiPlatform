package com.ilkinbayramov.psst.presentation.auth

import androidx.lifecycle.viewModelScope
import com.ilkinbayramov.psst.core.mvi.MviViewModel
import com.ilkinbayramov.psst.data.TokenManager
import com.ilkinbayramov.psst.data.repository.AuthRepository
import com.ilkinbayramov.psst.utils.AgeRule
import com.ilkinbayramov.psst.utils.today
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate

class RegisterViewModel(private val authRepository: AuthRepository) :
        MviViewModel<RegisterUiEvent, RegisterUiState, RegisterUiEffect>(
                initialState = RegisterUiState()
        ) {

    private val tokenManager = TokenManager()

    init {
        viewModelScope.launch {
            val blockedUntil = tokenManager.getSignUpBlockedUntil()?.let(LocalDate::parse)
            if (blockedUntil != null && today() < blockedUntil) {
                setState { copy(isUnderage = true) }
            }
        }
    }

    override fun onEvent(event: RegisterUiEvent) {
        when (event) {
            // Email
            is RegisterUiEvent.EmailChanged -> {
                setState { copy(email = event.value, emailError = null) }
            }

            // Password
            is RegisterUiEvent.PasswordChanged -> {
                setState { copy(password = event.value, passwordError = null) }
            }

            // Username
            is RegisterUiEvent.UsernameChanged -> {
                setState { copy(username = event.value, usernameError = null) }
            }

            // Gender
            is RegisterUiEvent.GenderSelected -> {
                setState { copy(gender = event.gender, genderError = null) }
            }

            // Birth Date
            is RegisterUiEvent.BirthDateSelected -> {
                setState {
                    copy(
                            birthDate = event.date,
                            birthDateError = null,
                            isBirthDateNotBelievable = false
                    )
                 }
            }

            // Terms of use
            is RegisterUiEvent.TermsAcceptedChanged -> {
                setState { copy(termsAccepted = event.accepted, showTermsError = false) }
            }

            // Password visibility
            RegisterUiEvent.TogglePasswordVisibility -> {
                setState { copy(isPasswordVisible = !isPasswordVisible) }
            }

            // Open date picker
            RegisterUiEvent.BirthDateClick -> {
                sendEffect { RegisterUiEffect.OpenDatePicker }
            }

            // Register
            RegisterUiEvent.RegisterClick -> {
                validateAndRegister()
            }

            // Navigate to login
            RegisterUiEvent.LoginClick -> {
                sendEffect { RegisterUiEffect.NavigateToLogin }
            }
        }
    }

    private fun validateAndRegister() {
        val state = uiState.value
        if (state.isUnderage) return
        var hasError = false

        // Email validation
        when {
            state.email.isBlank() -> {
                setState { copy(emailError = "E-posta zorunludur") }
                hasError = true
            }
            !isValidEmail(state.email) -> {
                setState { copy(emailError = "Geçerli bir e-posta girin") }
                hasError = true
            }
        }

        // Password validation
        if (state.password.length < 6) {
            setState { copy(passwordError = "Şifre en az 6 karakter olmalıdır") }
            hasError = true
        }

        // Username validation - must match the server's own limits
        val username = state.username.trim()
        if (username.length !in USERNAME_MIN_LENGTH..USERNAME_MAX_LENGTH) {
            setState {
                copy(
                        usernameError =
                                "Kullanıcı adı $USERNAME_MIN_LENGTH-$USERNAME_MAX_LENGTH karakter olmalıdır"
                )
            }
            hasError = true
        }

        // Gender validation
        if (state.gender == null) {
            setState { copy(genderError = "Cinsiyet seçin") }
            hasError = true
        }

        // Birth Date validation
        if (state.birthDate == null) {
            setState { copy(birthDateError = "Doğum tarihi seçin") }
            hasError = true
        } else {
            when (AgeRule.check(state.birthDate, today())) {
                AgeRule.Result.ADULT -> Unit
                AgeRule.Result.NOT_BELIEVABLE -> {
                    setState { copy(isBirthDateNotBelievable = true) }
                    hasError = true
                }
                AgeRule.Result.UNDERAGE -> {
                    // Remembered, so picking an older date right away does not get them in
                    setState { copy(isUnderage = true) }
                    viewModelScope.launch {
                        tokenManager.saveSignUpBlockedUntil(
                                AgeRule.adultOn(state.birthDate).toString()
                        )
                    }
                    return
                }
            }
        }

        // Terms of use
        if (!state.termsAccepted) {
            setState { copy(showTermsError = true) }
            hasError = true
        }

        if (hasError) return

        // API call
        viewModelScope.launch {
            setState { copy(isLoading = true) }

            val birthDateString = state.birthDate!!.toString() // ISO format
            val genderString = state.gender!!.name // "MALE" or "FEMALE"

            authRepository
                    .register(
                            email = state.email,
                            password = state.password,
                            username = username,
                            gender = genderString,
                            birthDate = birthDateString
                    )
                    .onSuccess { response ->
                        tokenManager.saveToken(response.token)
                        com.ilkinbayramov.psst.utils.TokenManager.setUserId(
                                response.userId
                        ) // Already suspend
                        setState { copy(isLoading = false) }
                        sendEffect { RegisterUiEffect.NavigateToHome }
                    }
                    .onFailure { error ->
                        setState { copy(isLoading = false) }
                        sendEffect {
                            RegisterUiEffect.ShowErrorMessage(
                                    error.message ?: "Kayıt başarısız oldu"
                            )
                        }
                    }
        }
    }

    companion object {
        const val USERNAME_MIN_LENGTH = 2
        const val USERNAME_MAX_LENGTH = 20
    }

    private fun isValidEmail(email: String): Boolean {
        return email.matches(Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"))
    }
}
