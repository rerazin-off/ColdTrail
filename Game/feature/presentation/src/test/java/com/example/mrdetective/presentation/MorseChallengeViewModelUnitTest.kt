package com.example.mrdetective.presentation

import androidx.lifecycle.SavedStateHandle
import com.example.mrdetective.domain.models.MorseChallenge
import com.example.mrdetective.domain.models.MorseChallenges
import com.example.mrdetective.domain.repositories.MorseChallengeRepository
import com.example.mrdetective.domain.usecases.puzzles.LoadMorseChallengesUseCase
import com.example.mrdetective.presentation.ui.MorseChallengeViewModel
import com.example.mrdetective.presentation.ui.UiStrings
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
@OptIn(ExperimentalCoroutinesApi::class)
class MorseChallengeViewModelUnitTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule(StandardTestDispatcher())

    @Test
    fun `короткий ответ Морзе показывает подсказку`() =
        runTest {
            val repository = mockk<MorseChallengeRepository>()
            val strings = mockk<UiStrings>()
            val message = "Введите 3 символа"
            val challenge =
                MorseChallenge(
                    id = 2,
                    title = "Сигнал",
                    hint = null,
                    signal = "... --- ...",
                    rewardClueId = 7,
                    solved = false,
                    rewardClaimed = false,
                )
            coEvery { repository.load(1) } returns Result.success(MorseChallenges(10, listOf(challenge)))
            every { strings.get(R.string.answer_required_length, 3) } returns message

            val viewModel =
                MorseChallengeViewModel(
                    strings = strings,
                    savedState = SavedStateHandle(mapOf("caseId" to 1, "puzzleId" to 2)),
                    loadChallenges = LoadMorseChallengesUseCase(repository),
                    playPuzzle = mockk(),
                    loadInventory = mockk(),
                    scheduleSync = mockk(),
                )
            advanceUntilIdle()

            viewModel.updateAnswer("SO")
            viewModel.submit()

            assertEquals(message, viewModel.state.value.answerError)
            assertFalse(viewModel.state.value.solved)
        }
}
