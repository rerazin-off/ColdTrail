package com.example.mrdetective.presentation

import androidx.lifecycle.SavedStateHandle
import com.example.mrdetective.domain.models.DomainError
import com.example.mrdetective.domain.repositories.ProgressRepository
import com.example.mrdetective.domain.usecases.cases.RestoreInvestigationProgressUseCase
import com.example.mrdetective.presentation.ui.CluePickerState
import com.example.mrdetective.presentation.ui.InventoryViewModel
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
class InventoryViewModelUnitTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule(StandardTestDispatcher())

    @Test
    fun `у неначатого дела инвентарь пустой`() =
        runTest {
            val progress = mockk<ProgressRepository>()
            coEvery { progress.getProgress(1) } returns Result.failure(DomainError.NotFound())

            val viewModel =
                InventoryViewModel(
                    savedState = SavedStateHandle(mapOf("caseId" to 1)),
                    strings = mockk(),
                    restoreProgress = RestoreInvestigationProgressUseCase(progress),
                    loadInventory = mockk(),
                )
            advanceUntilIdle()

            assertEquals(CluePickerState.Content(emptyList()), viewModel.state.value)
        }
}
