package com.example.mrdetective.presentation

import androidx.lifecycle.SavedStateHandle
import com.example.mrdetective.domain.hardware.PuzzlePermissionsPreferences
import com.example.mrdetective.domain.repositories.AuthRepository
import com.example.mrdetective.domain.usecases.auth.GetCurrentUserUseCase
import com.example.mrdetective.domain.usecases.device.ResolvePuzzlePermissionsUseCase
import com.example.mrdetective.presentation.ui.ClueChallengePickerViewModel
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
@OptIn(ExperimentalCoroutinesApi::class)
class ClueChallengePickerViewModelUnitTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule(StandardTestDispatcher())

    @Test
    fun `перед первой головоломкой запрашиваются настройки разрешений`() =
        runTest {
            val auth = mockk<AuthRepository>()
            val permissions = mockk<PuzzlePermissionsPreferences>()
            coEvery { auth.currentUser() } returns "player-1"
            coEvery { permissions.hasSeenPuzzlePermissions("player-1") } returns false

            val viewModel =
                ClueChallengePickerViewModel(
                    strings = mockk(),
                    savedState = SavedStateHandle(mapOf("caseId" to 1)),
                    chooseChallenge = mockk(),
                    resolvePermissions = ResolvePuzzlePermissionsUseCase(GetCurrentUserUseCase(auth), permissions, mockk()),
                )
            advanceUntilIdle()

            assertTrue(viewModel.state.value.permissionsRequired)
        }
}
