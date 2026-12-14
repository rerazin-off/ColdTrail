package com.example.mrdetective.presentation

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.mrdetective.domain.models.Case
import com.example.mrdetective.domain.models.DomainError
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Проверяет успешную загрузку и ошибку на экране списка дел. */
@RunWith(AndroidJUnit4::class)
class CasesScreenUiTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private val testComponent = DaggerStartupTestComponent.create()
    private val testCase = Case(id = 1, title = "Пропажа картины", introduction = "Из галереи исчезла картина.")

    @Test
    fun casesScreenShowsLoadedCase() {
        openCases(Result.success(listOf(testCase)))

        waitForText(testCase.title)
        composeRule.onNodeWithText(testCase.title).assertIsDisplayed()
        composeRule.onNodeWithText(testCase.introduction).assertIsDisplayed()
    }

    @Test
    fun casesScreenReloadsFromRetryButtonAfterErrorDialogIsClosed() {
        openCases(Result.failure(DomainError.Network(kind = DomainError.Network.Kind.Server)))

        val message = composeRule.activity.getString(R.string.network_server)
        waitForText(message)
        composeRule.onNodeWithText(message).assertIsDisplayed()
        composeRule.onNodeWithText(composeRule.activity.getString(R.string.close)).performClick()
        composeRule.onNodeWithText(message).assertDoesNotExist()

        val retryButton = composeRule.onNodeWithText(composeRule.activity.getString(R.string.retry))
        retryButton.assertIsDisplayed()

        composeRule.runOnIdle {
            testComponent.fakeCases().response = Result.success(listOf(testCase))
        }
        retryButton.performClick()

        waitForText(testCase.title)
        composeRule.onNodeWithText(testCase.title).assertIsDisplayed()
        composeRule.onNodeWithText(message).assertDoesNotExist()
    }

    private fun openCases(response: Result<List<Case>>) {
        testComponent.fakeCases().response = response
        testComponent.fakeAuth().finishSessionCheck("player-1")
        composeRule.setStartupContent(composeRule.activity, testComponent)
    }

    private fun waitForText(text: String) {
        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty()
        }
    }
}
