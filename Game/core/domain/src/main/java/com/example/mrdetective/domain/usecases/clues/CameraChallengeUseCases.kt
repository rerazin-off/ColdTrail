package com.example.mrdetective.domain.usecases.clues

import com.example.mrdetective.domain.models.CameraChallenge
import com.example.mrdetective.domain.repositories.CameraChallengeRepository
import com.example.mrdetective.domain.repositories.CameraSubmission
import com.example.mrdetective.domain.repositories.SceneClueImage
import com.example.mrdetective.domain.repositories.SceneClueRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import javax.inject.Inject

/**
 * Загружает задания с камерой для дела.
 *
 * @param repository Источник данных для операции.
 */
class LoadCameraChallengesUseCase
    @Inject
    constructor(private val repository: CameraChallengeRepository) {
        /**
         * Загружает задания с камерой для дела.
         *
         * @param caseId Идентификатор дела.
         * @return Задания с камерой или ошибка загрузки.
         */
        suspend operator fun invoke(caseId: Int): Result<List<CameraChallenge>> = repository.load(caseId)
    }

/**
 * Отправляет снимок улики на проверку.
 *
 * @param repository Источник данных для операции.
 */
class SubmitCameraPhotoUseCase
    @Inject
    constructor(private val repository: CameraChallengeRepository) {
        /**
         * Отправляет снимок улики на проверку.
         *
         * @param challenge Текущее задание.
         * @param photoPath Путь к сохранённому снимку.
         * @return Результат отправки или постановки снимка в очередь.
         */
        suspend operator fun invoke(
            challenge: CameraChallenge,
            photoPath: String,
        ): Result<Unit> = repository.submit(challenge, photoPath)
    }

/**
 * Отслеживает подтверждение результата поиска улики.
 *
 * @param repository Источник данных для операции.
 */
class ObserveCameraSubmissionUseCase
    @Inject
    constructor(private val repository: CameraChallengeRepository) {
        /**
         * Отслеживает подтверждение результата поиска улики.
         *
         * @param challenge Текущее задание.
         * @return Поток состояний отправки с последней ошибкой.
         */
        operator fun invoke(challenge: CameraChallenge): Flow<Pair<CameraSubmission, String?>> =
            combine(repository.observeSubmission(challenge), repository.observeSubmissionError(challenge)) { submission, error ->
                submission to error
            }
    }

/**
 * Загружает изображения отвлекающих предметов для склада.
 *
 * @param repository Источник данных для операции.
 */
class LoadSceneDecoysUseCase
    @Inject
    constructor(private val repository: SceneClueRepository) {
        /**
         * Загружает изображения отвлекающих предметов для склада.
         *
         * @param targetClueId Идентификатор искомой улики.
         * @return Изображения для сцены поиска.
         */
        suspend operator fun invoke(targetClueId: Int): List<SceneClueImage> = repository.loadDecoys(targetClueId)
    }

/**
 * Подтверждает выбор предмета на складе.
 *
 * @param repository Источник данных для операции.
 */
class SubmitSceneClueUseCase
    @Inject
    constructor(private val repository: SceneClueRepository) {
        /**
         * Подтверждает выбор предмета на складе.
         *
         * @param challenge Текущее задание.
         * @param selectedClueId Идентификатор выбранного предмета.
         * @return Результат подтверждения улики.
         */
        suspend operator fun invoke(
            challenge: CameraChallenge,
            selectedClueId: Int,
        ): Result<Unit> = repository.submit(challenge, selectedClueId)
    }
