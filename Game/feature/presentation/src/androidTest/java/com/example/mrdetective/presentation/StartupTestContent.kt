package com.example.mrdetective.presentation

import android.content.Context
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.mrdetective.domain.repositories.AuthRepository
import com.example.mrdetective.domain.usecases.auth.SignInUseCase
import com.example.mrdetective.domain.usecases.auth.SignUpUseCase
import com.example.mrdetective.presentation.ui.AuthViewModel
import com.example.mrdetective.presentation.ui.ColdTrailNavigation
import com.example.mrdetective.presentation.ui.UiStrings
import com.example.mrdetective.presentation.ui.theme.ColdTrailTheme

/** Открывает экран запуска в тестовой Activity с переданным репозиторием. */
internal fun ComposeContentTestRule.setStartupContent(
    context: Context,
    authRepository: AuthRepository,
) {
    val strings = UiStrings(context)
    val factory =
        viewModelFactory {
            initializer {
                AuthViewModel(strings, authRepository, SignInUseCase(authRepository), SignUpUseCase(authRepository))
            }
        }

    setContent {
        ColdTrailTheme {
            ColdTrailNavigation(viewModel<AuthViewModel>(factory = factory)) {
                error("В этих сценариях игрок ещё не вошёл в аккаунт")
            }
        }
    }
}
