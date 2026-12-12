package com.example.mrdetective.presentation

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.mrdetective.presentation.ui.InvestigationScreen
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class InvestigationScreenUiTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun showsCaseDetails() {
        val data = GameScreenTestData()
        composeRule.showGameScreen { strings ->
            InvestigationScreen(screenModel { data.investigation(strings) }, {}, { _, _ -> }, {}, {}, { _, _ -> })
        }

        composeRule.expectText(data.case.title)
    }

    @Test
    fun showsLoadError() {
        val data = GameScreenTestData(failing = true)
        composeRule.showGameScreen { strings ->
            InvestigationScreen(screenModel { data.investigation(strings) }, {}, { _, _ -> }, {}, {}, { _, _ -> })
        }

        composeRule.expectText(R.string.network_server)
    }
}
