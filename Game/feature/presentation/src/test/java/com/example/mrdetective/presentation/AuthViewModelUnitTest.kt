package com.example.mrdetective.presentation

import com.example.mrdetective.domain.models.DomainError
import com.example.mrdetective.domain.repositories.AuthRepository
import com.example.mrdetective.domain.usecases.auth.GetCurrentUserUseCase
import com.example.mrdetective.domain.usecases.auth.SignInUseCase
import com.example.mrdetective.domain.usecases.auth.SignOutUseCase
import com.example.mrdetective.domain.usecases.auth.SignUpUseCase
import com.example.mrdetective.presentation.ui.AuthViewModel
import com.example.mrdetective.presentation.ui.UiStrings
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AuthViewModelUnitTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = mockk<AuthRepository>()
    private val strings = mockk<UiStrings>()

    @Test
    fun `сохранённая сессия восстанавливается`() =
        runTest {
            coEvery { repository.currentUser() } returns "player-1"
            val viewModel = createViewModel()

            advanceUntilIdle()

            assertFalse(viewModel.state.value.checkingSession)
            assertTrue(viewModel.state.value.signedIn)
        }

    @Test
    fun `с правильным паролем игрок входит в аккаунт`() =
        runTest {
            coEvery { repository.currentUser() } returns null
            coEvery { repository.signIn("player@example.com", "password123") } returns Result.success("player-1")
            val viewModel = createViewModel()
            advanceUntilIdle()

            viewModel.submit("player@example.com", "password123", register = false)
            advanceUntilIdle()

            assertTrue(viewModel.state.value.signedIn)
        }

    @Test
    fun `при неверном пароле появляется сообщение`() =
        runTest {
            coEvery { repository.currentUser() } returns null
            coEvery { repository.signIn("player@example.com", "wrong-password") } returns
                Result.failure(
                    DomainError.Unauthorized(),
                )
            val message = "Проверьте почту и пароль"
            every { strings.get(R.string.credentials_error) } returns message
            val viewModel = createViewModel()
            advanceUntilIdle()

            viewModel.submit("player@example.com", "wrong-password", register = false)
            advanceUntilIdle()

            assertFalse(viewModel.state.value.signedIn)
            assertEquals(message, viewModel.state.value.message)
        }

    private fun createViewModel(): AuthViewModel =
        AuthViewModel(
            strings,
            GetCurrentUserUseCase(repository),
            SignOutUseCase(repository),
            SignInUseCase(repository),
            SignUpUseCase(repository),
        )
}
