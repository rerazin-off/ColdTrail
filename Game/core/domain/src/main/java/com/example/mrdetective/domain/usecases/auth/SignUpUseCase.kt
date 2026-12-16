package com.example.mrdetective.domain.usecases.auth

import com.example.mrdetective.domain.models.DomainError
import com.example.mrdetective.domain.repositories.AuthRepository
import javax.inject.Inject

/**
 * Проверяет поля регистрации перед созданием аккаунта.
 *
 * @param repository Репозиторий для обращения к сервису авторизации.
 */
class SignUpUseCase
    @Inject
    constructor(
        private val repository: AuthRepository,
    ) {
        /**
         * Проверяет данные регистрации перед вызовом репозитория авторизации.
         *
         * @param email Электронная почта пользователя.
         * @param password Пароль пользователя. Передаётся без изменений.
         * @param passwordConfirmation Повторно введённый пароль.
         * @param nickname Имя, которое отображается в профиле.
         * @return Идентификатор зарегистрированного пользователя или ошибка регистрации.
         */
        suspend operator fun invoke(
            email: String,
            password: String,
            passwordConfirmation: String,
            nickname: String,
        ): Result<String> {
            val error =
                validateAuthCredentials(email, password, register = true)
                    ?: validateRegistrationFields(password, passwordConfirmation, nickname)
            error?.let {
                return Result.failure(DomainError.Validation(it))
            }

            return repository.signUp(email.trim(), password, nickname.trim())
        }
    }
