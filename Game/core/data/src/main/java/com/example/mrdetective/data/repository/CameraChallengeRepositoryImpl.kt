package com.example.mrdetective.data.repository

import android.content.Context
import androidx.room3.withWriteTransaction
import com.example.mrdetective.data.local.AppDatabase
import com.example.mrdetective.data.local.entity.ClueEntity
import com.example.mrdetective.data.local.entity.CollectedClueEntity
import com.example.mrdetective.data.local.entity.PuzzleEntity
import com.example.mrdetective.data.local.entity.SolvedPuzzleEntity
import com.example.mrdetective.data.local.entity.SyncQueueEntity
import com.example.mrdetective.data.local.toEntity
import com.example.mrdetective.data.network.ConnectivityChecker
import com.example.mrdetective.data.network.apiCall
import com.example.mrdetective.data.network.remoteOrCache
import com.example.mrdetective.data.network.toClueImageUrl
import com.example.mrdetective.data.remote.api.OfflineApi
import com.example.mrdetective.data.remote.dto.CameraCaptureDto
import com.example.mrdetective.data.sync.SyncScheduler
import com.example.mrdetective.domain.models.CameraChallenge
import com.example.mrdetective.domain.models.DomainError
import com.example.mrdetective.domain.repositories.AuthRepository
import com.example.mrdetective.domain.repositories.CameraChallengeRepository
import com.example.mrdetective.domain.repositories.CameraSubmission
import com.google.gson.Gson
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.map
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File
import javax.inject.Inject

/**
 * Загружает головоломки с камерой и отправляет фото через очередь синхронизации.
 *
 * @param auth Источник активной сессии и идентификатора игрока.
 * @param db Локальная база Room.
 * @param api Retrofit API операций расследования, головоломок и синхронизации.
 * @param connectivity Проверка доступности сети перед обращением к серверу.
 * @param gson Сериализатор JSON для сетевых данных и записей очереди.
 * @param context Контекст Android для доступа к ресурсам и системным службам.
 */
class CameraChallengeRepositoryImpl
    @Inject
    constructor(
        private val auth: AuthRepository,
        private val db: AppDatabase,
        private val api: OfflineApi,
        private val connectivity: ConnectivityChecker,
        private val gson: Gson,
        @param:ApplicationContext private val context: Context,
    ) : CameraChallengeRepository {
        /** Загружает доступные головоломки с камерой для указанного дела. */
        override suspend fun load(caseId: Int): Result<List<CameraChallenge>> =
            apiCall {
                val user = auth.currentUser() ?: throw DomainError.Unauthorized()
                val investigation =
                    db.investigationDao().getByCaseForUser(caseId, user)
                        ?: throw DomainError.NotFound("Сначала начните расследование.")
                val id = investigation.id
                if (id <= 0) throw DomainError.Validation("Дождитесь синхронизации расследования.")
                val queued =
                    db.syncQueueDao().pending()
                        .filter { it.entityType == "camera_capture" }
                        .mapTo(hashSetOf()) { it.entityId }

                remoteOrCache(
                    connectivity,
                    cached = {
                        val clues = db.clueDao().getByCase(caseId).associateBy { it.id }
                        val collected = db.investigationDao().collectedClueIds(id).toSet()
                        db.puzzleDao().getByCase(caseId)
                            .filter { it.kind == "camera" && (investigation.status == "in_progress" || it.rewardClueId in collected) }
                            .mapNotNull { puzzle ->
                                val clue = clues[puzzle.rewardClueId] ?: return@mapNotNull null
                                puzzle.toChallenge(id, clue, clue.id in collected || "$id:${puzzle.id}" in queued, clue.id in collected)
                            }.ifEmpty { null }
                    },
                    remote = {
                        val rows = api.getCameraChallenges(mapOf("p_investigation" to id))
                        val clues =
                            if (rows.isEmpty()) {
                                emptyMap()
                            } else {
                                val freshClues = api.getCluesByCase("eq.$caseId").map { it.toEntity() }
                                db.clueDao().upsertAll(freshClues)
                                freshClues.associateBy { it.id }
                            }
                        val puzzles = rows.map { PuzzleEntity(it.id, caseId, "camera", it.title, it.hint, it.rewardClueId) }
                        db.withWriteTransaction {
                            db.puzzleDao().upsertAll(puzzles)
                            val now = System.currentTimeMillis().toString()
                            rows.filter { it.rewardClaimed && it.rewardClueId in clues }.forEach { row ->
                                db.investigationDao().collectClue(CollectedClueEntity(id, row.rewardClueId, now, synced = true))
                            }
                        }
                        puzzles.zip(rows).mapNotNull { (puzzle, row) ->
                            val clue = clues[puzzle.rewardClueId] ?: return@mapNotNull null
                            val unavailable = investigation.status != "in_progress" || row.rewardClaimed
                            puzzle.toChallenge(id, clue, unavailable || "$id:${puzzle.id}" in queued, row.rewardClaimed)
                        }
                    },
                ).getOrThrow()
            }

        /** Отправляет локальный снимок для выбранной головоломки с камерой. */
        override suspend fun submit(
            challenge: CameraChallenge,
            photoPath: String,
        ): Result<Unit> =
            apiCall {
                val owner = auth.currentUser() ?: throw DomainError.Unauthorized()
                val investigation = db.investigationDao().getInvestigation(challenge.investigationId)
                if (investigation?.userId != owner || investigation.status != "in_progress") {
                    throw DomainError.Validation("Расследование уже недоступно.")
                }
                val file = File(photoPath)
                if (!file.isFile || file.length() !in 1..1_048_576L) {
                    throw DomainError.Validation("Не удалось сохранить снимок.")
                }
                val request = CameraCaptureDto(challenge.investigationId, challenge.id, challenge.clueId, photoPath)
                if (connectivity.isNetworkAvailable()) {
                    val result = apiCall { api.confirmCameraCapture(owner, request, file) }
                    val failure = result.exceptionOrNull()
                    if (failure == null) {
                        val now = System.currentTimeMillis().toString()
                        db.withWriteTransaction {
                            db.investigationDao().markPuzzleSolved(
                                SolvedPuzzleEntity(challenge.investigationId, challenge.id, now, synced = true),
                            )
                            db.investigationDao().collectClue(
                                CollectedClueEntity(challenge.investigationId, request.clueId, now, synced = true),
                            )
                        }
                        file.delete()
                        return@apiCall
                    }
                    if (failure !is DomainError.Network) throw failure
                }
                db.syncQueueDao().enqueue(
                    SyncQueueEntity(
                        entityType = "camera_capture",
                        entityId = challenge.queueKey,
                        operation = "upload",
                        payload = gson.toJson(request),
                    ),
                )
                SyncScheduler.enqueue(context)
            }

        /** Отслеживает, находится ли отправка снимка в очереди или уже принята. */
        override fun observeSubmission(challenge: CameraChallenge) =
            db.syncQueueDao().observeCameraCapture(challenge.investigationId, challenge.clueId, challenge.queueKey).map { status ->
                when (status) {
                    2 -> CameraSubmission.Awarded
                    1 -> CameraSubmission.Pending
                    else -> CameraSubmission.Failed
                }
            }

        /** Отслеживает ошибку отправки снимка, если она есть. */
        override fun observeSubmissionError(challenge: CameraChallenge) = db.syncQueueDao().observeCameraCaptureError(challenge.queueKey)

        private fun PuzzleEntity.toChallenge(
            investigationId: Int,
            clue: ClueEntity,
            pendingOrCompleted: Boolean,
            rewardClaimed: Boolean,
        ) = CameraChallenge(
            id, investigationId, title, hint, clue.id, clue.title, clue.description,
            clue.image.toClueImageUrl(), pendingOrCompleted, rewardClaimed,
        )

        private val CameraChallenge.queueKey get() = "$investigationId:$id"
    }

/** Загружает снимок или подтверждает выбор на сцене и проверяет выданную сервером улику. */
internal suspend fun OfflineApi.confirmCameraCapture(
    userId: String,
    request: CameraCaptureDto,
    file: File?,
): Int {
    val parameters = mapOf("p_investigation" to request.investigationId, "p_puzzle" to request.puzzleId)
    val reward =
        if (file == null) {
            completeSceneCameraPuzzle(parameters + ("p_selected_clue" to request.clueId))
        } else {
            uploadPhoto("clue-photos", "$userId/${request.clueId}.jpg", file.asRequestBody("image/jpeg".toMediaType())).close()
            completeCameraPuzzle(parameters)
        }
    if (reward != request.clueId) throw DomainError.Validation("Не удалось подтвердить улику.")
    return reward
}
