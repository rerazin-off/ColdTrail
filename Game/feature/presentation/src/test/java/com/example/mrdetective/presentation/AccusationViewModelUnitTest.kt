package com.example.mrdetective.presentation

import androidx.lifecycle.SavedStateHandle
import com.example.mrdetective.domain.models.Accusation
import com.example.mrdetective.domain.models.InvestigationProgress
import com.example.mrdetective.domain.models.Suspect
import com.example.mrdetective.domain.repositories.AccusationRepository
import com.example.mrdetective.domain.repositories.ProgressRepository
import com.example.mrdetective.domain.repositories.SuspectRepository
import com.example.mrdetective.domain.usecases.accusation.LoadAccusationResultUseCase
import com.example.mrdetective.domain.usecases.accusation.SubmitAccusationUseCase
import com.example.mrdetective.domain.usecases.cases.LoadSuspectsUseCase
import com.example.mrdetective.domain.usecases.cases.RestoreInvestigationProgressUseCase
import com.example.mrdetective.presentation.ui.AccusationViewModel
import io.mockk.coEvery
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
class AccusationViewModelUnitTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule(StandardTestDispatcher())

    @Test
    fun `после обвинения отображается вердикт`() =
        runTest {
            val suspects = mockk<SuspectRepository>()
            val progress = mockk<ProgressRepository>()
            val accusations = mockk<AccusationRepository>()
            val suspect = Suspect(id = 2, caseId = 1, name = "Иван Петров", profile = "Сотрудник галереи")
            val investigation = InvestigationProgress(10, "player-1", 1, emptyList(), "in_progress")
            val verdict = Accusation(id = 5, caseId = 1, suspectId = 2, isCorrect = true)
            coEvery { suspects.getSuspects(1) } returns Result.success(listOf(suspect))
            coEvery { progress.getProgress(1) } returns Result.success(investigation)
            coEvery { accusations.submitAccusation(1, 2, emptyList()) } returns Result.success(verdict)

            val viewModel =
                AccusationViewModel(
                    strings = mockk(),
                    savedState = SavedStateHandle(mapOf("caseId" to 1)),
                    loadSuspects = LoadSuspectsUseCase(suspects),
                    restoreProgress = RestoreInvestigationProgressUseCase(progress),
                    submitAccusation = SubmitAccusationUseCase(accusations),
                    loadResult = LoadAccusationResultUseCase(accusations),
                )
            advanceUntilIdle()

            viewModel.select(suspect.id)
            viewModel.accuse()
            advanceUntilIdle()

            assertEquals(verdict, viewModel.state.value.result)
            assertTrue(viewModel.state.value.closed)
        }
}
