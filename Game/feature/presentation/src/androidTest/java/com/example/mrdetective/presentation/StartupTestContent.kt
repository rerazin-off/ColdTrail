package com.example.mrdetective.presentation

import android.content.Context
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.mrdetective.domain.usecases.auth.GetCurrentUserUseCase
import com.example.mrdetective.domain.usecases.auth.SignInUseCase
import com.example.mrdetective.domain.usecases.auth.SignOutUseCase
import com.example.mrdetective.domain.usecases.auth.SignUpUseCase
import com.example.mrdetective.domain.usecases.cases.LoadAvailableCasesUseCase
import com.example.mrdetective.presentation.ui.AuthViewModel
import com.example.mrdetective.presentation.ui.CasesViewModel
import com.example.mrdetective.presentation.ui.ColdTrailNavigation
import com.example.mrdetective.presentation.ui.UiStrings
import com.example.mrdetective.presentation.ui.theme.ColdTrailTheme

/** Открывает экран запуска в тестовой Activity с тестовыми репозиториями. */
internal fun ComposeContentTestRule.setStartupContent(
    context: Context,
    testComponent: StartupTestComponent,
) {
    val strings = UiStrings(context)
    val authRepository = testComponent.authRepository()
    val factory =
        viewModelFactory {
            initializer {
                AuthViewModel(
                    strings,
                    GetCurrentUserUseCase(authRepository),
                    SignOutUseCase(authRepository),
                    SignInUseCase(authRepository),
                    SignUpUseCase(authRepository),
                )
            }
            initializer {
                CasesViewModel(strings, LoadAvailableCasesUseCase(testComponent.casesRepository()))
            }
        }

    setContent {
        ColdTrailTheme {
            val auth = viewModel<AuthViewModel>(factory = factory)
            val cases = viewModel<CasesViewModel>(factory = factory)
            ColdTrailNavigation(auth) { cases }
        }
    }
}
