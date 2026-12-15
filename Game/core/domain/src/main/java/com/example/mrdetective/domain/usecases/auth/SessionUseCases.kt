package com.example.mrdetective.domain.usecases.auth

import com.example.mrdetective.domain.repositories.AuthRepository
import javax.inject.Inject

/**
 * Читает идентификатор текущего игрока.
 *
 * @param repository Источник данных для операции.
 */
class GetCurrentUserUseCase
    @Inject
    constructor(private val repository: AuthRepository) {
        /**
         * Читает идентификатор текущего игрока.
         *
         * @return Идентификатор игрока или `null`, если сессии нет.
         */
        suspend operator fun invoke(): String? = repository.currentUser()
    }

/**
 * Завершает текущую сессию.
 *
 * @param repository Источник данных для операции.
 */
class SignOutUseCase
    @Inject
    constructor(private val repository: AuthRepository) {
        /**
         * Завершает текущую сессию.
         */
        suspend operator fun invoke() = repository.signOut()
    }
