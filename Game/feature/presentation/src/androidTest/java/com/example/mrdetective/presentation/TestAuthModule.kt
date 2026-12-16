package com.example.mrdetective.presentation

import com.example.mrdetective.domain.models.DomainError
import com.example.mrdetective.domain.repositories.AuthRepository
import com.example.mrdetective.domain.repositories.CaseRepository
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

/** Собирает зависимости для сценариев запуска, входа и списка дел. */
@Singleton
@Component(modules = [TestAuthModule::class, TestCasesModule::class])
interface StartupTestComponent {
    fun authRepository(): AuthRepository

    fun fakeAuth(): FakeAuthRepository

    fun casesRepository(): CaseRepository

    fun fakeCases(): FakeCaseRepository
}

/** Имитирует проверку сессии и вход с тестовыми данными. */
@Singleton
class FakeAuthRepository
    @Inject
    constructor() : AuthRepository {
        private val sessionCheck = CompletableDeferred<String?>()

        fun finishSessionCheck(userId: String? = null) {
            sessionCheck.complete(userId)
        }

        fun failSessionCheck() {
            sessionCheck.completeExceptionally(DomainError.Network())
        }

        override suspend fun currentUser(): String? = sessionCheck.await()

        override suspend fun signIn(
            email: String,
            password: String,
        ): Result<String> =
            if (email == "player@example.com" && password == "correct-password") {
                Result.success("player-1")
            } else {
                Result.failure(DomainError.Unauthorized())
            }

        override suspend fun signUp(
            email: String,
            password: String,
            nickname: String,
        ): Result<String> = error("Регистрация не входит в эти сценарии")

        override suspend fun signOut() = Unit
    }
