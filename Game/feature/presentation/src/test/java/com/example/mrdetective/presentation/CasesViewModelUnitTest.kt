package com.example.mrdetective.presentation

import com.example.mrdetective.domain.models.Case
import com.example.mrdetective.domain.models.DomainError
import com.example.mrdetective.domain.repositories.CaseRepository
import com.example.mrdetective.domain.usecases.cases.LoadAvailableCasesUseCase
import com.example.mrdetective.presentation.ui.CasesUiState
import com.example.mrdetective.presentation.ui.CasesViewModel
import com.example.mrdetective.presentation.ui.UiStrings
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CasesViewModelUnitTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = mockk<CaseRepository>()
    private val strings = mockk<UiStrings>()

    @Test
    fun `после загрузки отображаются дела`() =
        runTest {
            val cases = listOf(Case(id = 1, title = "Пропажа", introduction = "Пропала картина"))
            coEvery { repository.getAvailableCases() } returns Result.success(cases)
            val viewModel = CasesViewModel(strings, LoadAvailableCasesUseCase(repository))

            viewModel.reload()
            advanceUntilIdle()

            assertEquals(CasesUiState.Content(cases), viewModel.state.value)
        }

    @Test
    fun `пустой список показывает пустое состояние`() =
        runTest {
            coEvery { repository.getAvailableCases() } returns Result.success(emptyList())
            val viewModel = CasesViewModel(strings, LoadAvailableCasesUseCase(repository))

            viewModel.reload()
            advanceUntilIdle()

            assertEquals(CasesUiState.Empty, viewModel.state.value)
        }

    @Test
    fun `без интернета появляется сообщение об ошибке`() =
        runTest {
            val message = "Нет подключения к интернету"
            every { strings.get(R.string.cases_load_error) } returns "Не удалось загрузить дела"
            every { strings.get(R.string.network_offline) } returns message
            val error = DomainError.Network(kind = DomainError.Network.Kind.Offline)
            coEvery { repository.getAvailableCases() } returns Result.failure(error)
            val viewModel = CasesViewModel(strings, LoadAvailableCasesUseCase(repository))

            viewModel.reload()
            advanceUntilIdle()

            assertEquals(CasesUiState.Error(unauthorized = false, message = message), viewModel.state.value)
        }
}
