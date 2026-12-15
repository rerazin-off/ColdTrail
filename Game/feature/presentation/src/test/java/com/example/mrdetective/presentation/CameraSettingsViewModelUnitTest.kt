package com.example.mrdetective.presentation

import androidx.lifecycle.viewModelScope
import com.example.mrdetective.domain.hardware.CameraPreferences
import com.example.mrdetective.domain.usecases.device.ObserveCameraPreferenceUseCase
import com.example.mrdetective.domain.usecases.device.SetCameraPreferenceUseCase
import com.example.mrdetective.presentation.ui.CameraSettingsViewModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CameraSettingsViewModelUnitTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule(StandardTestDispatcher())

    @Test
    fun `камера отключается в настройках`() =
        runTest {
            val preferences = mockk<CameraPreferences>()
            val cameraEnabled = MutableStateFlow<Boolean?>(true)
            every { preferences.cameraEnabled } returns cameraEnabled
            coEvery { preferences.setCameraEnabled(false) } coAnswers { cameraEnabled.value = false }
            val viewModel =
                CameraSettingsViewModel(mockk(), ObserveCameraPreferenceUseCase(preferences), SetCameraPreferenceUseCase(preferences))

            try {
                advanceUntilIdle()
                assertEquals(true, viewModel.state.value.enabled)

                viewModel.setEnabled(false)
                advanceUntilIdle()

                assertEquals(false, viewModel.state.value.enabled)
                coVerify(exactly = 1) { preferences.setCameraEnabled(false) }
            } finally {
                viewModel.viewModelScope.cancel()
            }
        }
}
