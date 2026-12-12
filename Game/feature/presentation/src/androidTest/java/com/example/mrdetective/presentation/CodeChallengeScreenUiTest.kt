package com.example.mrdetective.presentation

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.mrdetective.presentation.ui.CodeChallengeScreen
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CodeChallengeScreenUiTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun showsCodePuzzle() {
        val data = GameScreenTestData()
        composeRule.showGameScreen { strings ->
            CodeChallengeScreen(screenModel { data.code(strings) }, {})
        }

        composeRule.expectText(data.codePuzzle.title)
    }

    @Test
    fun showsLoadError() {
        val data = GameScreenTestData(failing = true)
        composeRule.showGameScreen { strings ->
            CodeChallengeScreen(screenModel { data.code(strings) }, {})
        }

        composeRule.expectText(R.string.network_server)
    }
}
