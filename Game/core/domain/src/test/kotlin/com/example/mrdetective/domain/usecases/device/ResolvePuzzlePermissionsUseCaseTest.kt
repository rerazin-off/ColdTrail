package com.example.mrdetective.domain.usecases.device

import com.example.mrdetective.domain.fakes.FakeAuthRepository
import com.example.mrdetective.domain.hardware.CameraPreferences
import com.example.mrdetective.domain.hardware.PuzzlePermissionsPreferences
import com.example.mrdetective.domain.repositories.AuthRepository
import com.example.mrdetective.domain.usecases.auth.GetCurrentUserUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Проверяет сохранение правил первого показа разрешений. */
class ResolvePuzzlePermissionsUseCaseTest {
    /** После отказа при первом запросе можно продолжить поиск без камеры. */
    @Test
    fun continuesWithoutCameraAfterFirstDenial() =
        runTest {
            val auth =
                object : AuthRepository by FakeAuthRepository() {
                    override suspend fun currentUser() = "player-1"
                }
            val seenBy = mutableSetOf<String>()
            val permissions =
                object : PuzzlePermissionsPreferences {
                    override suspend fun hasSeenPuzzlePermissions(userId: String) = userId in seenBy

                    override suspend fun markPuzzlePermissionsSeen(userId: String) {
                        seenBy.add(userId)
                    }
                }
            val camera =
                object : CameraPreferences {
                    override val cameraEnabled = MutableStateFlow<Boolean?>(null)

                    override suspend fun setCameraEnabled(enabled: Boolean) {
                        cameraEnabled.value = enabled
                    }
                }
            val useCase = ResolvePuzzlePermissionsUseCase(GetCurrentUserUseCase(auth), permissions, camera)

            assertFalse(useCase(cameraGranted = null))
            assertTrue(useCase(cameraGranted = false))
            assertEquals(false, camera.cameraEnabled.value)
            assertTrue(useCase(cameraGranted = null))
        }
}
