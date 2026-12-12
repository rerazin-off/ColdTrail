package com.example.mrdetective.presentation

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.mrdetective.presentation.ui.DeviceSettingsScreen
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DeviceSettingsScreenUiTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun showsDeviceSettings() {
        val data = GameScreenTestData()
        composeRule.showGameScreen { strings ->
            DeviceSettingsScreen(screenModel { data.vibration(strings) }, screenModel { data.cameraSettings(strings) }, {})
        }

        composeRule.expectText(R.string.device_features)
    }

    @Test
    fun showsLoadError() {
        val data = GameScreenTestData(failing = true)
        composeRule.showGameScreen { strings ->
            DeviceSettingsScreen(screenModel { data.vibration(strings) }, screenModel { data.cameraSettings(strings) }, {})
        }

        composeRule.expectText(R.string.read_vibration_error)
    }
}
