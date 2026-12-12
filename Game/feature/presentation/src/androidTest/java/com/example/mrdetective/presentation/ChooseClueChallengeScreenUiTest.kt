package com.example.mrdetective.presentation

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.mrdetective.domain.usecases.clues.ClueChallengeChoice
import com.example.mrdetective.domain.usecases.clues.ClueChallengeKind
import com.example.mrdetective.presentation.ui.ChooseClueChallengeScreen
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.util.concurrent.atomic.AtomicReference

@RunWith(AndroidJUnit4::class)
class ChooseClueChallengeScreenUiTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun opensAvailablePuzzle() {
        val data = GameScreenTestData()
        val choice = AtomicReference<ClueChallengeChoice?>()
        composeRule.showGameScreen { strings ->
            ChooseClueChallengeScreen(
                screenModel { data.picker(strings) },
                screenModel { data.vibration(strings) },
                screenModel { data.cameraSettings(strings) },
                { choice.set(it) },
                {},
            )
        }

        composeRule.waitUntil(timeoutMillis = 10_000) {
            choice.get() == ClueChallengeChoice(data.codePuzzle.id, ClueChallengeKind.Code)
        }
    }

    @Test
    fun showsPuzzleLoadError() {
        val data = GameScreenTestData(failing = true)
        composeRule.showGameScreen { strings ->
            ChooseClueChallengeScreen(
                screenModel { data.picker(strings) },
                screenModel { data.vibration(strings) },
                screenModel { data.cameraSettings(strings) },
                {},
                {},
            )
        }

        composeRule.expectText(R.string.network_server)
    }
}
