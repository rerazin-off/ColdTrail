package com.example.mrdetective.presentation

import androidx.lifecycle.SavedStateHandle
import com.example.mrdetective.domain.models.Clue
import com.example.mrdetective.domain.models.CodeChallenge
import com.example.mrdetective.domain.models.CodeChallenges
import com.example.mrdetective.domain.models.DomainError
import com.example.mrdetective.domain.repositories.CodeChallengeRepository
import com.example.mrdetective.domain.repositories.InventoryRepository
import com.example.mrdetective.domain.repositories.ProgressRepository
import com.example.mrdetective.domain.repositories.PuzzleRepository
import com.example.mrdetective.domain.usecases.cases.ScheduleProgressSyncUseCase
import com.example.mrdetective.domain.usecases.inventory.LoadInventoryUseCase
import com.example.mrdetective.domain.usecases.puzzles.LoadCodeChallengesUseCase
import com.example.mrdetective.domain.usecases.puzzles.PlayCodeChallengeUseCase
import com.example.mrdetective.domain.usecases.puzzles.PlayPuzzleUseCase
import com.example.mrdetective.presentation.ui.CodeChallengeViewModel
import com.example.mrdetective.presentation.ui.UiStrings
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
@OptIn(ExperimentalCoroutinesApi::class)
class CodeChallengeViewModelUnitTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule(StandardTestDispatcher())

    private val challenges = mockk<CodeChallengeRepository>()
    private val puzzles = mockk<PuzzleRepository>()
    private val inventory = mockk<InventoryRepository>()
    private val progress = mockk<ProgressRepository>()
    private val strings = mockk<UiStrings>()

    @Before
    fun setUp() {
        val challenge =
            CodeChallenge(
                id = 2,
                title = "Замок",
                hint = null,
                rewardClueId = 7,
                solved = false,
                rewardClaimed = false,
            )
        coEvery { challenges.load(1) } returns Result.success(CodeChallenges(10, listOf(challenge)))
    }

    @Test
    fun `кодовый замок сохраняет начальный ноль и оставляет четыре цифры`() =
        runTest {
            val viewModel = createViewModel()
            advanceUntilIdle()

            viewModel.updateAnswer("0а4279")

            assertEquals("0427", viewModel.answer.value)
        }

    @Test
    fun `правильный код выдаёт улику`() =
        runTest {
            val clue = Clue(7, 1, "Ключ", "Ключ от склада", null, "")
            coEvery { puzzles.checkAnswer(10, 2, "0427") } returns Result.success(true)
            coEvery { inventory.getInventory(10) } returns Result.success(listOf(clue))
            val viewModel = createViewModel()
            advanceUntilIdle()

            viewModel.updateAnswer("0427")
            viewModel.submit()
            advanceUntilIdle()

            assertTrue(viewModel.state.value.solved)
            assertEquals(clue, viewModel.state.value.reward)
        }

    @Test
    fun `ответ в очереди можно отправить на синхронизацию повторно`() =
        runTest {
            val message = "Ответ ожидает синхронизации"
            coEvery { puzzles.checkAnswer(10, 2, "0427") } returns Result.failure(DomainError.SyncPending())
            coEvery { progress.syncProgress() } returns Result.success(Unit)
            every { strings.get(R.string.code_check_error) } returns "Не удалось проверить код"
            every { strings.get(R.string.sync_pending) } returns message
            val viewModel = createViewModel()
            advanceUntilIdle()

            viewModel.updateAnswer("0427")
            viewModel.submit()
            advanceUntilIdle()

            assertFalse(viewModel.state.value.solved)
            assertTrue(viewModel.state.value.retrySync)
            assertFalse(viewModel.state.value.retryAnswer)
            assertEquals(message, viewModel.state.value.answerError)

            viewModel.retrySync()
            advanceUntilIdle()

            coVerify(exactly = 1) { progress.syncProgress() }
            assertNull(viewModel.state.value.answerError)
        }

    private fun createViewModel(): CodeChallengeViewModel =
        CodeChallengeViewModel(
            strings = strings,
            savedState = SavedStateHandle(mapOf("caseId" to 1, "puzzleId" to 2)),
            loadChallenges = LoadCodeChallengesUseCase(challenges),
            playCode = PlayCodeChallengeUseCase(PlayPuzzleUseCase(puzzles)),
            loadInventory = LoadInventoryUseCase(inventory),
            scheduleSync = ScheduleProgressSyncUseCase(progress),
        )
}
