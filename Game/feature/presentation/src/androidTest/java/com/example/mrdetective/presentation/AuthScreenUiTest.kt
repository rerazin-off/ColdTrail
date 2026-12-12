package com.example.mrdetective.presentation

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Проверяет обратную связь на экране входа. */
@RunWith(AndroidJUnit4::class)
class AuthScreenUiTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private val testComponent = DaggerStartupTestComponent.create()

    @Before
    fun setUp() {
        testComponent.fakeAuth().finishSessionCheck()
        composeRule.setStartupContent(composeRule.activity, testComponent)
    }

    @Test
    fun signInOpensCasesWhenCredentialsAreValid() {
        signIn("correct-password")

        composeRule.onNodeWithText(composeRule.activity.getString(R.string.your_cases)).assertIsDisplayed()
    }

    @Test
    fun signInShowsErrorWhenPasswordIsRejected() {
        signIn("wrong-password")

        composeRule.onNodeWithText(composeRule.activity.getString(R.string.credentials_error)).assertIsDisplayed()
    }

    private fun signIn(password: String) {
        val signInButton = hasText(composeRule.activity.getString(R.string.sign_in)) and hasClickAction()
        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodes(signInButton).fetchSemanticsNodes().isNotEmpty()
        }

        composeRule.onNodeWithContentDescription(composeRule.activity.getString(R.string.email))
            .performTextInput("player@example.com")
        composeRule.onNodeWithContentDescription(composeRule.activity.getString(R.string.password))
            .performTextInput(password)
        composeRule.onNode(signInButton).performScrollTo().performClick()
    }
}
