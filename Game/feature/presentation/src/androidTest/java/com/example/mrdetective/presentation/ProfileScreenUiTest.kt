package com.example.mrdetective.presentation

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.mrdetective.presentation.ui.AuthUiState
import com.example.mrdetective.presentation.ui.ProfileScreen
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ProfileScreenUiTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun showsNickname() {
        val data = GameScreenTestData()
        composeRule.showGameScreen { strings ->
            ProfileScreen(screenModel { data.profile(strings) }, AuthUiState(signedIn = true), {}, {}, {})
        }

        composeRule.expectText(data.nickname)
    }

    @Test
    fun showsLoadError() {
        val data = GameScreenTestData(failing = true)
        composeRule.showGameScreen { strings ->
            ProfileScreen(screenModel { data.profile(strings) }, AuthUiState(signedIn = true), {}, {}, {})
        }

        composeRule.expectText(R.string.network_server)
    }
}
