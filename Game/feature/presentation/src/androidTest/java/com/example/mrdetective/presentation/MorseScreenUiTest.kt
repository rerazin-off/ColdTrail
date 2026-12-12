package com.example.mrdetective.presentation

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.mrdetective.presentation.ui.MorseScreen
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MorseScreenUiTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun showsMorsePuzzle() {
        val data = GameScreenTestData()
        composeRule.showGameScreen { strings ->
            MorseScreen(screenModel { data.vibration(strings) }, screenModel { data.morse(strings) }, {})
        }

        composeRule.expectText(data.morsePuzzle.title)
    }

    @Test
    fun showsLoadError() {
        val data = GameScreenTestData(failing = true)
        composeRule.showGameScreen { strings ->
            MorseScreen(screenModel { data.vibration(strings) }, screenModel { data.morse(strings) }, {})
        }

        composeRule.expectText(R.string.network_server)
    }
}
