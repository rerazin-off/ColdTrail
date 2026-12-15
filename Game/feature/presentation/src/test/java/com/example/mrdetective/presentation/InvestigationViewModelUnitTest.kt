package com.example.mrdetective.presentation

import androidx.lifecycle.SavedStateHandle
import com.example.mrdetective.domain.models.Case
import com.example.mrdetective.domain.models.DomainError
import com.example.mrdetective.domain.repositories.CaseRepository
import com.example.mrdetective.domain.repositories.ProgressRepository
import com.example.mrdetective.domain.repositories.SuspectRepository
import com.example.mrdetective.domain.usecases.cases.LoadCaseDetailsUseCase
import com.example.mrdetective.domain.usecases.cases.LoadSuspectsUseCase
import com.example.mrdetective.domain.usecases.cases.ObserveCollectedCluesUseCase
import com.example.mrdetective.domain.usecases.cases.RestoreInvestigationProgressUseCase
import com.example.mrdetective.presentation.ui.InvestigationViewModel
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
@OptIn(ExperimentalCoroutinesApi::class)
class InvestigationViewModelUnitTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule(StandardTestDispatcher())

    @Test
    fun `после сбора всех улик в деле больше нечего искать`() =
        runTest {
            val cases = mockk<CaseRepository>()
            val suspects = mockk<SuspectRepository>()
            val progress = mockk<ProgressRepository>()
            val case = Case(id = 1, title = "Пропажа", introduction = "Пропала картина", clueIds = setOf(7, 8))
            coEvery { cases.getCase(1) } returns Result.success(case)
            coEvery { suspects.getSuspects(1) } returns Result.success(emptyList())
            coEvery { progress.getProgress(1) } returns Result.failure(DomainError.NotFound())
            val foundClues = MutableStateFlow(setOf(7, 90))
            every { progress.observeCollectedClueIds(1) } returns foundClues

            val viewModel =
                InvestigationViewModel(
                    strings = mockk(),
                    savedState = SavedStateHandle(mapOf("caseId" to 1)),
                    loadCaseDetails = LoadCaseDetailsUseCase(cases),
                    loadSuspects = LoadSuspectsUseCase(suspects),
                    startInvestigation = mockk(),
                    restoreProgress = RestoreInvestigationProgressUseCase(progress),
                    observeCollectedClues = ObserveCollectedCluesUseCase(progress),
                    loadNotebook = mockk(),
                    saveNote = mockk(),
                )
            advanceUntilIdle()

            assertEquals(2, viewModel.state.value.totalClueCount)
            assertEquals(1, viewModel.state.value.collectedClueCount)
            assertTrue(viewModel.state.value.hasRemainingClues)

            foundClues.value = setOf(7, 8, 90)
            advanceUntilIdle()

            assertEquals(2, viewModel.state.value.collectedClueCount)
            assertFalse(viewModel.state.value.hasRemainingClues)
        }
}
