package com.example.mrdetective.presentation

import app.cash.turbine.test
import com.example.mrdetective.domain.repositories.ProfileStatistics
import com.example.mrdetective.domain.repositories.ProfileStatisticsRepository
import com.example.mrdetective.domain.usecases.profile.LoadProfileNicknameUseCase
import com.example.mrdetective.domain.usecases.profile.LoadProfileStatisticsUseCase
import com.example.mrdetective.presentation.ui.ProfileStatisticsState
import com.example.mrdetective.presentation.ui.ProfileStatisticsViewModel
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ProfileStatisticsViewModelUnitTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule(StandardTestDispatcher())

    @Test
    fun `после загрузки профиль показывает статистику`() =
        runTest {
            val repository = mockk<ProfileStatisticsRepository>()
            val statistics = ProfileStatistics(total = 3, active = 2, solved = 1)
            coEvery { repository.load() } returns Result.success(statistics)
            val viewModel =
                ProfileStatisticsViewModel(mockk(), LoadProfileNicknameUseCase(repository), LoadProfileStatisticsUseCase(repository))

            viewModel.state.test {
                assertEquals(ProfileStatisticsState.Loading, awaitItem())
                viewModel.load()
                assertEquals(ProfileStatisticsState.Content(statistics), awaitItem())
            }
        }
}
