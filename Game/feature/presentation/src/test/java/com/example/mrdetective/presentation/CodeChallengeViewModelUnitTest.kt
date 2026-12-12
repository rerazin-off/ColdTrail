package com.example.mrdetective.presentation

import androidx.lifecycle.SavedStateHandle
import com.example.mrdetective.domain.models.CodeChallenge
import com.example.mrdetective.domain.models.CodeChallenges
import com.example.mrdetective.domain.repositories.CodeChallengeRepository
import com.example.mrdetective.presentation.ui.CodeChallengeViewModel
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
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

    @Test
    fun `кодовый замок сохраняет начальный ноль и оставляет четыре цифры`() =
        runTest {
            val repository = mockk<CodeChallengeRepository>()
            val challenge =
                CodeChallenge(
                    id = 2,
                    title = "Замок",
                    hint = null,
                    rewardClueId = 7,
                    solved = false,
                    rewardClaimed = false,
                )
            coEvery { repository.load(1) } returns Result.success(CodeChallenges(10, listOf(challenge)))

            val viewModel =
                CodeChallengeViewModel(
                    strings = mockk(),
                    savedState = SavedStateHandle(mapOf("caseId" to 1, "puzzleId" to 2)),
                    challenges = repository,
                    playCode = mockk(),
                    loadInventory = mockk(),
                    progress = mockk(),
                )
            advanceUntilIdle()

            viewModel.updateAnswer("0а4279")

            assertEquals("0427", viewModel.answer.value)
        }
}
