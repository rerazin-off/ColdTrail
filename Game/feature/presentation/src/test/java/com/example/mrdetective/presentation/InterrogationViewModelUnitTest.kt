package com.example.mrdetective.presentation

import androidx.lifecycle.SavedStateHandle
import com.example.mrdetective.domain.models.Suspect
import com.example.mrdetective.domain.repositories.DialogueRepository
import com.example.mrdetective.domain.repositories.SuspectRepository
import com.example.mrdetective.domain.usecases.cases.LoadSuspectsUseCase
import com.example.mrdetective.domain.usecases.dialogue.LoadDialogueHistoryUseCase
import com.example.mrdetective.presentation.ui.InterrogationViewModel
import io.mockk.coEvery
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
class InterrogationViewModelUnitTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule(StandardTestDispatcher())

    @Test
    fun `в диалоге открывается выбранный подозреваемый`() =
        runTest {
            val suspects = mockk<SuspectRepository>()
            val dialogue = mockk<DialogueRepository>()
            val suspect = Suspect(id = 2, caseId = 1, name = "Иван Петров", profile = "Сотрудник галереи")
            coEvery { suspects.getSuspects(1) } returns Result.success(listOf(suspect))
            coEvery { dialogue.getHistory(1, 2) } returns Result.success(emptyList())

            val viewModel =
                InterrogationViewModel(
                    strings = mockk(),
                    savedState = SavedStateHandle(mapOf("caseId" to 1, "suspectId" to 2)),
                    loadSuspects = LoadSuspectsUseCase(suspects),
                    history = LoadDialogueHistoryUseCase(dialogue),
                    sendMessage = mockk(),
                    presentClue = mockk(),
                    restoreProgress = mockk(),
                    loadInventory = mockk(),
                    progressRepository = mockk(),
                )
            advanceUntilIdle()

            assertEquals(suspect, viewModel.state.value.suspect)
            assertFalse(viewModel.state.value.historyUnavailable)
        }
}
