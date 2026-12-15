package com.example.mrdetective.domain.usecases.device

import com.example.mrdetective.domain.hardware.CameraPreferences
import com.example.mrdetective.domain.hardware.VibrationPreferences
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * Отслеживает настройку использования камеры.
 *
 * @param repository Источник данных для операции.
 */
class ObserveCameraPreferenceUseCase
    @Inject
    constructor(private val repository: CameraPreferences) {
        /**
         * Отслеживает настройку использования камеры.
         *
         * @return Поток выбора игрока. `null` означает, что выбора ещё не было.
         */
        operator fun invoke(): Flow<Boolean?> = repository.cameraEnabled
    }

/**
 * Сохраняет настройку использования камеры.
 *
 * @param repository Источник данных для операции.
 */
class SetCameraPreferenceUseCase
    @Inject
    constructor(private val repository: CameraPreferences) {
        /**
         * Сохраняет настройку использования камеры.
         *
         * @param enabled Включил ли игрок поиск камерой.
         */
        suspend operator fun invoke(enabled: Boolean) = repository.setCameraEnabled(enabled)
    }

/**
 * Читает настройку использования вибрации.
 *
 * @param repository Источник данных для операции.
 */
class LoadVibrationPreferenceUseCase
    @Inject
    constructor(private val repository: VibrationPreferences) {
        /**
         * Читает настройку использования вибрации.
         *
         * @return Выбор игрока или `null`, если он ещё не задан.
         */
        suspend operator fun invoke(): Boolean? = repository.getVibrationEnabled()
    }

/**
 * Сохраняет настройку использования вибрации.
 *
 * @param repository Источник данных для операции.
 */
class SetVibrationPreferenceUseCase
    @Inject
    constructor(private val repository: VibrationPreferences) {
        /**
         * Сохраняет настройку использования вибрации.
         *
         * @param enabled Включил ли игрок вибрацию.
         */
        suspend operator fun invoke(enabled: Boolean) = repository.setVibrationEnabled(enabled)
    }
