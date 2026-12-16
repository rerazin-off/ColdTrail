package com.example.mrdetective.presentation.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mrdetective.domain.models.DomainError
import com.example.mrdetective.domain.usecases.auth.GetCurrentUserUseCase
import com.example.mrdetective.domain.usecases.auth.SignInUseCase
import com.example.mrdetective.domain.usecases.auth.SignOutUseCase
import com.example.mrdetective.domain.usecases.auth.SignUpUseCase
import com.example.mrdetective.domain.usecases.auth.validateAuthCredentials
import com.example.mrdetective.domain.usecases.auth.validateRegistrationFields
import com.example.mrdetective.presentation.R
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException

/**
 * Хранит режим формы авторизации, состояние отправки и обратную связь.
 *
 * @property checkingSession Выполняется ли проверка сохранённой сессии при запуске.
 * @property signedIn Есть ли у игрока активная сессия.
 * @property busy Выполняется ли сейчас операция авторизации.
 * @property message Сообщение о результате или ошибке авторизации.
 * @property confirmationRequired Нужно ли игроку подтвердить адрес электронной почты.
 */
data class AuthUiState(
    val checkingSession: Boolean = true,
    val signedIn: Boolean = false,
    val busy: Boolean = false,
    val message: String? = null,
    val confirmationRequired: Boolean = false,
)

/**
 * Проверяет и отправляет формы авторизации, предоставляет текущее состояние сессии.
 *
 * @param strings Локализованные строки для сообщений и состояний экрана.
 * @param currentUser Читает текущую сессию.
 * @param signOutSession Завершает текущую сессию.
 * @param signIn Сценарий проверки данных и входа в аккаунт.
 * @param signUp Сценарий проверки данных и регистрации аккаунта.
 */
@HiltViewModel
class AuthViewModel
    @Inject
    constructor(
        private val strings: UiStrings,
        private val currentUser: GetCurrentUserUseCase,
        private val signOutSession: SignOutUseCase,
        private val signIn: SignInUseCase,
        private val signUp: SignUpUseCase,
    ) : ViewModel() {
        private val mutableState = MutableStateFlow(AuthUiState())
        val state = mutableState.asStateFlow()

        init {
            viewModelScope.launch {
                val restored =
                    try {
                        AuthUiState(checkingSession = false, signedIn = currentUser() != null)
                    } catch (error: CancellationException) {
                        throw error
                    } catch (_: Exception) {
                        AuthUiState(checkingSession = false, message = strings.get(R.string.session_restore_error))
                    }
                delay(650)
                mutableState.value = restored
            }
        }

        /** Сбрасывает сообщение о текущей попытке авторизации. */
        fun clearMessage() {
            if (!state.value.busy) {
                mutableState.value = state.value.copy(message = null, confirmationRequired = false)
            }
        }

        /** Отправляет активную форму входа или регистрации. */
        fun submit(
            email: String,
            password: String,
            register: Boolean,
            passwordConfirmation: String = "",
            nickname: String = "",
        ) {
            if (state.value.busy || state.value.signedIn || state.value.checkingSession) return
            val address = email.trim()
            val validationError =
                validateAuthCredentials(address, password, register)
                    ?: if (register) validateRegistrationFields(password, passwordConfirmation, nickname) else null
            if (validationError != null) {
                mutableState.value =
                    state.value.copy(
                        message = strings.domainMessage(validationError, strings.get(R.string.credentials_error)),
                        confirmationRequired = false,
                    )
                return
            }
            mutableState.value = state.value.copy(busy = true, message = null, confirmationRequired = false)
            viewModelScope.launch {
                mutableState.value =
                    try {
                        val result = if (register) signUp(address, password, passwordConfirmation, nickname) else signIn(address, password)
                        result.getOrThrow()
                        val hasSession = !register || currentUser() != null
                        AuthUiState(checkingSession = false, signedIn = hasSession, confirmationRequired = !hasSession)
                    } catch (error: CancellationException) {
                        throw error
                    } catch (error: Exception) {
                        val message =
                            when {
                                error is DomainError.Network -> error.uiMessage(strings, strings.get(R.string.sign_in_error))
                                error is DomainError.Validation || error is DomainError.Unauthorized ->
                                    if (register) {
                                        strings.get(R.string.sign_up_error)
                                    } else {
                                        strings.get(R.string.credentials_error)
                                    }
                                else -> error.uiMessage(strings, strings.get(R.string.request_error))
                            }
                        AuthUiState(checkingSession = false, message = message)
                    }
            }
        }

        /** Завершает сессию текущего аккаунта в игре. */
        fun signOut() {
            if (state.value.busy || !state.value.signedIn) return
            mutableState.value = state.value.copy(busy = true, message = null)
            viewModelScope.launch {
                mutableState.value =
                    try {
                        signOutSession()
                        AuthUiState(checkingSession = false)
                    } catch (error: CancellationException) {
                        throw error
                    } catch (_: Exception) {
                        AuthUiState(checkingSession = false, signedIn = true, message = strings.get(R.string.sign_out_error))
                    }
            }
        }
    }
