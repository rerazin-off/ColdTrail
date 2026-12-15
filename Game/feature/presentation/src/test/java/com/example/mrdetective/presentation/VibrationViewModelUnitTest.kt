package com.example.mrdetective.presentation

import com.example.mrdetective.domain.hardware.MorseSignalPlayer
import com.example.mrdetective.domain.hardware.VibrationPreferences
import com.example.mrdetective.domain.usecases.device.LoadVibrationPreferenceUseCase
import com.example.mrdetective.domain.usecases.device.SetVibrationPreferenceUseCase
import com.example.mrdetective.domain.usecases.puzzles.PlayMorseSignalUseCase
import com.example.mrdetective.presentation.ui.VibrationViewModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class VibrationViewModelUnitTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule(StandardTestDispatcher())

    @Test
    fun `вибрация включается на поддерживаемом устройстве`() =
        runTest {
            val preferences = mockk<VibrationPreferences>()
            val player = mockk<MorseSignalPlayer>()
            every { player.isAvailable() } returns true
            coEvery { preferences.getVibrationEnabled() } returns false
            coEvery { preferences.setVibrationEnabled(true) } returns Unit
            val viewModel =
                VibrationViewModel(
                    mockk(),
                    LoadVibrationPreferenceUseCase(preferences),
                    SetVibrationPreferenceUseCase(preferences),
                    PlayMorseSignalUseCase(player),
                )
            advanceUntilIdle()
            assertFalse(viewModel.state.value.usesVibration)

            viewModel.setEnabled(true)
            advanceUntilIdle()

            assertTrue(viewModel.state.value.usesVibration)
            coVerify(exactly = 1) { preferences.setVibrationEnabled(true) }
        }
}
