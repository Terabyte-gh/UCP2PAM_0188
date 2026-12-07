package com.example.ucp2pam_0188.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ucp2pam_0188.data.model.ApiResult
import com.example.ucp2pam_0188.data.repository.AuthRepository
import com.example.ucp2pam_0188.ui.components.BannerTone
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val passwordVisible: Boolean = false,
    val emailError: String? = null,
    val passwordError: String? = null,
    val errorMessage: String? = null,
    val noticeMessage: String? = null,
    val noticeTone: BannerTone = BannerTone.Info,
    val isLoading: Boolean = false
)

data class RegisterUiState(
    val username: String = "",
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val passwordVisible: Boolean = false,
    val confirmPasswordVisible: Boolean = false,
    val usernameError: String? = null,
    val emailError: String? = null,
    val passwordError: String? = null,
    val confirmPasswordError: String? = null,
    val errorMessage: String? = null,
    val isLoading: Boolean = false,
    val registerSuccess: Boolean = false
)

object AuthValidator {
    private val emailRegex = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

    fun validateUsername(value: String): String? {
        val trimmed = value.trim()
        return when {
            trimmed.isEmpty() -> "Username wajib diisi"
            trimmed.length < 3 -> "Username minimal 3 karakter"
            trimmed.any { it.isWhitespace() } -> "Username tidak boleh mengandung spasi"
            else -> null
        }
    }

    fun validateEmail(value: String): String? {
        val trimmed = value.trim()
        return when {
            trimmed.isEmpty() -> "Email wajib diisi"
            !emailRegex.matches(trimmed) -> "Format email tidak valid"
            else -> null
        }
    }

    fun validateLoginPassword(value: String): String? =
        if (value.isEmpty()) "Password wajib diisi" else null

    fun validateRegisterPassword(value: String): String? =
        when {
            value.isEmpty() -> "Password wajib diisi"
            value.length < 8 -> "Password minimal 8 karakter"
            else -> null
        }

    fun validateConfirmPassword(password: String, confirm: String): String? =
        when {
            confirm.isEmpty() -> "Konfirmasi password wajib diisi"
            confirm != password -> "Konfirmasi password tidak cocok"
            else -> null
        }
}

class AuthViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _loginState = MutableStateFlow(LoginUiState())
    val loginState: StateFlow<LoginUiState> = _loginState.asStateFlow()

    private val _registerState = MutableStateFlow(RegisterUiState())
    val registerState: StateFlow<RegisterUiState> = _registerState.asStateFlow()

    fun onLoginEmailChange(value: String) {
        _loginState.update { it.copy(email = value, emailError = null, errorMessage = null) }
    }

    fun onLoginPasswordChange(value: String) {
        _loginState.update { it.copy(password = value, passwordError = null, errorMessage = null) }
    }

    fun toggleLoginPasswordVisibility() {
        _loginState.update { it.copy(passwordVisible = !it.passwordVisible) }
    }

    fun showSessionExpiredNotice() {
        _loginState.update {
            it.copy(
                errorMessage = null,
                noticeMessage = "Sesi Anda telah berakhir. Silakan masuk kembali.",
                noticeTone = BannerTone.Info
            )
        }
    }

    fun submitLogin() {
        val current = _loginState.value
        if (current.isLoading) return

        val emailErr = AuthValidator.validateEmail(current.email)
        val passErr = AuthValidator.validateLoginPassword(current.password)
        if (emailErr != null || passErr != null) {
            _loginState.update {
                it.copy(emailError = emailErr, passwordError = passErr, errorMessage = null)
            }
            return
        }

        _loginState.update {
            it.copy(isLoading = true, errorMessage = null, noticeMessage = null)
        }

        viewModelScope.launch {
            when (val result = authRepository.login(current.email, current.password)) {
                is ApiResult.Success -> {
                    _loginState.update {
                        LoginUiState(email = result.data.email)
                    }
                }
                is ApiResult.Error -> {
                    _loginState.update {
                        it.copy(isLoading = false, errorMessage = result.message)
                    }
                }
            }
        }
    }

    fun onRegisterUsernameChange(value: String) {
        _registerState.update { it.copy(username = value, usernameError = null, errorMessage = null) }
    }

    fun onRegisterEmailChange(value: String) {
        _registerState.update { it.copy(email = value, emailError = null, errorMessage = null) }
    }

    fun onRegisterPasswordChange(value: String) {
        _registerState.update {
            it.copy(
                password = value,
                passwordError = null,
                confirmPasswordError = if (it.confirmPassword.isNotEmpty() && it.confirmPassword != value) {
                    "Konfirmasi password tidak cocok"
                } else {
                    null
                },
                errorMessage = null
            )
        }
    }

    fun onRegisterConfirmPasswordChange(value: String) {
        _registerState.update {
            it.copy(confirmPassword = value, confirmPasswordError = null, errorMessage = null)
        }
    }

    fun toggleRegisterPasswordVisibility() {
        _registerState.update { it.copy(passwordVisible = !it.passwordVisible) }
    }

    fun toggleRegisterConfirmPasswordVisibility() {
        _registerState.update { it.copy(confirmPasswordVisible = !it.confirmPasswordVisible) }
    }

    fun submitRegister() {
        val current = _registerState.value
        if (current.isLoading) return

        val usernameErr = AuthValidator.validateUsername(current.username)
        val emailErr = AuthValidator.validateEmail(current.email)
        val passErr = AuthValidator.validateRegisterPassword(current.password)
        val confirmErr = AuthValidator.validateConfirmPassword(current.password, current.confirmPassword)

        if (usernameErr != null || emailErr != null || passErr != null || confirmErr != null) {
            _registerState.update {
                it.copy(
                    usernameError = usernameErr,
                    emailError = emailErr,
                    passwordError = passErr,
                    confirmPasswordError = confirmErr,
                    errorMessage = null
                )
            }
            return
        }

        _registerState.update { it.copy(isLoading = true, errorMessage = null) }

        viewModelScope.launch {
            val cleanEmail = current.email.trim()
            when (val result = authRepository.register(current.username, cleanEmail, current.password)) {
                is ApiResult.Success -> {
                    _loginState.value = LoginUiState(
                        email = result.data.email ?: cleanEmail,
                        noticeMessage = "Registrasi berhasil. Silakan masuk dengan akun baru Anda.",
                        noticeTone = BannerTone.Success
                    )
                    _registerState.value = RegisterUiState(registerSuccess = true)
                }
                is ApiResult.Error -> {
                    _registerState.update {
                        it.copy(isLoading = false, errorMessage = result.message)
                    }
                }
            }
        }
    }

    fun consumeRegisterSuccess() {
        _registerState.update { it.copy(registerSuccess = false) }
    }

    fun clearRegisterErrors() {
        _registerState.update {
            it.copy(
                usernameError = null,
                emailError = null,
                passwordError = null,
                confirmPasswordError = null,
                errorMessage = null
            )
        }
    }

    companion object {
        fun factory(authRepository: AuthRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T =
                    AuthViewModel(authRepository) as T
            }
    }
}
