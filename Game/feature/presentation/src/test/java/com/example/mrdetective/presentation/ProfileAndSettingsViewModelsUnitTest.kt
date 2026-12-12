package com.example.mrdetective.presentation

import app.cash.turbine.test
import com.example.mrdetective.domain.hardware.CameraPreferences
import com.example.mrdetective.domain.hardware.MorseSignalPlayer
import com.example.mrdetective.domain.hardware.VibrationPreferences
import com.example.mrdetective.domain.repositories.ProfileStatistics
import com.example.mrdetective.domain.repositories.ProfileStatisticsRepository
import com.example.mrdetective.domain.usecases.puzzles.PlayMorseSignalUseCase
import com.example.mrdetective.presentation.ui.CameraSettingsViewModel
import com.example.mrdetective.presentation.ui.ProfileStatisticsState
import com.example.mrdetective.presentation.ui.ProfileStatisticsViewModel
import com.example.mrdetective.presentation.ui.VibrationViewModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ProfileAndSettingsViewModelsUnitTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule(StandardTestDispatcher())

    @Test
    fun `после загрузки профиль показывает статистику`() = runTest {
        val repository = mockk<ProfileStatisticsRepository>()
        val statistics = ProfileStatistics(total = 3, active = 2, solved = 1)
        coEvery { repository.load() } returns Result.success(statistics)
        val viewModel = ProfileStatisticsViewModel(mockk(), repository)

        viewModel.state.test {
            assertEquals(ProfileStatisticsState.Loading, awaitItem())
            viewModel.load()
            assertEquals(ProfileStatisticsState.Content(statistics), awaitItem())
        }
    }

    @Test
    fun `камера отключается в настройках`() = runTest {
        val preferences = mockk<CameraPreferences>()
        every { preferences.cameraEnabled } returns flowOf(true)
        coEvery { preferences.setCameraEnabled(false) } returns Unit
        val viewModel = CameraSettingsViewModel(mockk(), preferences)
        advanceUntilIdle()

        viewModel.setEnabled(false)
        advanceUntilIdle()

        assertEquals(false, viewModel.state.value.enabled)
        coVerify(exactly = 1) { preferences.setCameraEnabled(false) }
    }

    @Test
    fun `вибрация включается на поддерживаемом устройстве`() = runTest {
        val preferences = mockk<VibrationPreferences>()
        val player = mockk<MorseSignalPlayer>()
        every { player.isAvailable() } returns true
        coEvery { preferences.getVibrationEnabled() } returns false
        coEvery { preferences.setVibrationEnabled(true) } returns Unit
        val viewModel = VibrationViewModel(mockk(), preferences, PlayMorseSignalUseCase(player))
        advanceUntilIdle()
        assertFalse(viewModel.state.value.usesVibration)

        viewModel.setEnabled(true)
        advanceUntilIdle()

        assertTrue(viewModel.state.value.usesVibration)
        coVerify(exactly = 1) { preferences.setVibrationEnabled(true) }
    }
}