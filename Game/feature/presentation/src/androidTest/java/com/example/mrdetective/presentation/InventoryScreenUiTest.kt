package com.example.mrdetective.presentation

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.mrdetective.presentation.ui.InventoryScreen
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class InventoryScreenUiTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun showsCollectedClue() {
        val data = GameScreenTestData()
        composeRule.showGameScreen { strings ->
            InventoryScreen(screenModel { data.inventory(strings) }, {})
        }

        composeRule.expectText(data.clue.title)
    }

    @Test
    fun showsLoadError() {
        val data = GameScreenTestData(failing = true)
        composeRule.showGameScreen { strings ->
            InventoryScreen(screenModel { data.inventory(strings) }, {})
        }

        composeRule.expectText(R.string.network_server)
    }
}
