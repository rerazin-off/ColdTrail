package com.example.mrdetective.presentation

import androidx.activity.ComponentActivity
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Проверяет заставку во время проверки сохранённой сессии. */
@RunWith(AndroidJUnit4::class)
class SplashScreenUiTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun splashShowsProgressWhileCheckingSession() {
        val testComponent = DaggerStartupTestComponent.create()
        composeRule.setStartupContent(composeRule.activity, testComponent)

        composeRule.onNodeWithText(composeRule.activity.getString(R.string.checking_session)).assertIsDisplayed()
        composeRule.onNode(SemanticsMatcher.keyIsDefined(SemanticsProperties.ProgressBarRangeInfo)).assertIsDisplayed()
        composeRule.onNodeWithText(composeRule.activity.getString(R.string.sign_in_title)).assertDoesNotExist()
    }

    @Test
    fun failedSessionCheckShowsErrorOnSignInScreen() {
        val testComponent = DaggerStartupTestComponent.create()
        testComponent.fakeAuth().failSessionCheck()
        composeRule.setStartupContent(composeRule.activity, testComponent)

        composeRule.expectText(R.string.session_restore_error)
    }
}
