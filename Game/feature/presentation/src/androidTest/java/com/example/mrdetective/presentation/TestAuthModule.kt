package com.example.mrdetective.presentation

import com.example.mrdetective.domain.models.DomainError
import com.example.mrdetective.domain.repositories.AuthRepository
import dagger.Binds
import dagger.Component
import dagger.Module
import dagger.hilt.migration.DisableInstallInCheck
import kotlinx.coroutines.CompletableDeferred
import javax.inject.Inject
import javax.inject.Singleton

/** Подменяет авторизацию в UI-тестах. */
@Module
@DisableInstallInCheck
abstract class TestAuthModule {
    @Binds
    abstract fun bindAuthRepository(fake: FakeAuthRepository): AuthRepository
}

/** Собирает зависимости только для сценариев запуска и входа. */
@Singleton
@Component(modules = [TestAuthModule::class])
interface StartupTestComponent {
    fun authRepository(): AuthRepository

    fun fakeAuth(): FakeAuthRepository
}

/** Позволяет тесту управлять завершением проверки сессии и имитирует отказ во входе. */
@Singleton
class FakeAuthRepository
    @Inject
    constructor() : AuthRepository {
        private val sessionCheck = CompletableDeferred<Unit>()

        fun finishSessionCheck() {
            sessionCheck.complete(Unit)
        }

        override suspend fun currentUser(): String? {
            sessionCheck.await()
            return null
        }

        override suspend fun signIn(
            email: String,
            password: String,
        ): Result<String> = Result.failure(DomainError.Unauthorized())

        override suspend fun signUp(
            email: String,
            password: String,
        ): Result<String> = error("Регистрация не входит в эти сценарии")

        override suspend fun signOut() = Unit
    }
