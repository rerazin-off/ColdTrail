package com.example.mrdetective.presentation

import androidx.lifecycle.SavedStateHandle
import com.example.mrdetective.domain.models.CameraChallenge
import com.example.mrdetective.domain.repositories.CameraChallengeRepository
import com.example.mrdetective.domain.usecases.clues.LoadCameraChallengesUseCase
import com.example.mrdetective.domain.usecases.clues.ObserveCameraSubmissionUseCase
import com.example.mrdetective.domain.usecases.clues.SubmitCameraPhotoUseCase
import com.example.mrdetective.presentation.ui.CameraClueViewModel
import com.example.mrdetective.presentation.ui.UiStrings
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
@OptIn(ExperimentalCoroutinesApi::class)
class CameraClueViewModelUnitTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule(StandardTestDispatcher())

    @Test
    fun `при ошибке камеры включается поиск на складе`() =
        runTest {
            val repository = mockk<CameraChallengeRepository>()
            val strings = mockk<UiStrings>()
            val message = "Камера недоступна"
            val challenge =
                CameraChallenge(
                    id = 2,
                    investigationId = 10,
                    title = "Поиск улики",
                    hint = null,
                    clueId = 7,
                    clueTitle = "Ключ",
                    clueDescription = "Ключ от склада",
                    imageUrl = null,
                    pendingOrCompleted = false,
                    rewardClaimed = false,
                )
            coEvery { repository.load(1) } returns Result.success(listOf(challenge))
            every { strings.get(R.string.rear_camera_error) } returns message
            every { strings.domainMessage(message, message) } returns message

            val viewModel =
                CameraClueViewModel(
                    strings = strings,
                    savedState = SavedStateHandle(mapOf("caseId" to 1, "puzzleId" to 2)),
                    loadCameraChallenges = LoadCameraChallengesUseCase(repository),
                    submitCameraPhoto = SubmitCameraPhotoUseCase(repository),
                    observeCameraSubmission = ObserveCameraSubmissionUseCase(repository),
                    camera = mockk(),
                    captureClue = mockk(),
                    loadSceneDecoys = mockk(),
                    submitSceneClue = mockk(),
                    inspectScene = mockk(),
                    scheduleSync = mockk(),
                )
            advanceUntilIdle()

            viewModel.fallbackAfterCameraError(message)

            assertTrue(viewModel.searchingScene.value)
            assertEquals(message, viewModel.state.value.sceneMessage)
        }
}
