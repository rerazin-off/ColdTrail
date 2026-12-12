package com.example.mrdetective.presentation

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.mrdetective.presentation.ui.CameraClueScreen
import com.example.mrdetective.presentation.ui.components.CameraAccess
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CameraClueScreenUiTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun switchesToWarehouseWhenCameraPermissionIsDenied() {
        openCamera()
        composeRule.expectText(R.string.camera_permission_rationale)
        composeRule.onNodeWithText(composeRule.activity.getString(R.string.allow_access)).performClick()
        composeRule.expectText(R.string.find_in_warehouse)
    }

    @Test
    fun findsTheCorrectItemInWarehouse() {
        val data = openCamera()
        composeRule.expectText(R.string.search_picture)
        composeRule.onNodeWithText(composeRule.activity.getString(R.string.search_picture)).performClick()
        composeRule.expectText(R.string.find_in_warehouse)
        composeRule.onNodeWithContentDescription(data.clue.title).performClick()
        composeRule.expectText(R.string.clue_found)
    }

    @Test
    fun showsCameraPuzzleLoadError() {
        openCamera(failing = true)
        composeRule.expectText(R.string.network_server)
    }

    private fun openCamera(failing: Boolean = false): GameScreenTestData {
        val data = GameScreenTestData(failing)
        composeRule.showGameScreen { strings ->
            CameraClueScreen(
                screenModel { data.camera(strings) },
                screenModel { data.cameraSettings(strings) },
                cameraAccess = { onChoice -> CameraAccess(true, false, false, { onChoice(false) }, {}) },
                onBack = {},
            )
        }
        return data
    }
}
