package com.example.mrdetective.domain.usecases.device

import com.example.mrdetective.domain.hardware.CameraPreferences
import com.example.mrdetective.domain.hardware.PuzzlePermissionsPreferences
import com.example.mrdetective.domain.models.DomainError
import com.example.mrdetective.domain.usecases.auth.GetCurrentUserUseCase
import kotlinx.coroutines.flow.first
import javax.inject.Inject

/**
 * Определяет, можно ли открыть головоломку после проверки настроек разрешений игрока.
 *
 * @param currentUser Сценарий чтения текущей сессии.
 * @param permissions Хранилище отметки о показе разрешений.
 * @param cameraPreferences Хранилище настройки камеры.
 */
class ResolvePuzzlePermissionsUseCase
    @Inject
    constructor(
        private val currentUser: GetCurrentUserUseCase,
        private val permissions: PuzzlePermissionsPreferences,
        private val cameraPreferences: CameraPreferences,
    ) {
        /**
         * Проверяет, видел ли игрок настройки разрешений, и сохраняет выбор после их показа.
         *
         * @param cameraGranted Результат запроса доступа к камере или `null` при первичной проверке.
         * @return Можно ли продолжить выбор головоломки.
         * @throws DomainError.Unauthorized Если игрок не вошёл в аккаунт.
         */
        suspend operator fun invoke(cameraGranted: Boolean?): Boolean {
            val userId = currentUser() ?: throw DomainError.Unauthorized()
            if (cameraGranted != null) {
                if (!cameraGranted && cameraPreferences.cameraEnabled.first() == null) {
                    cameraPreferences.setCameraEnabled(false)
                }
                permissions.markPuzzlePermissionsSeen(userId)
            }
            return permissions.hasSeenPuzzlePermissions(userId)
        }
    }
