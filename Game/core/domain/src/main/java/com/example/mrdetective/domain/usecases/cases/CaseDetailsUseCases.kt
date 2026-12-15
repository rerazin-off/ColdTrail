package com.example.mrdetective.domain.usecases.cases

import com.example.mrdetective.domain.models.Case
import com.example.mrdetective.domain.repositories.CaseRepository
import com.example.mrdetective.domain.repositories.ProgressRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * Загружает сведения о выбранном деле.
 *
 * @param repository Источник данных для операции.
 */
class LoadCaseDetailsUseCase
    @Inject
    constructor(private val repository: CaseRepository) {
        /**
         * Загружает сведения о выбранном деле.
         *
         * @param caseId Идентификатор дела.
         * @return Сведения о деле или ошибка загрузки.
         */
        suspend operator fun invoke(caseId: Int): Result<Case> = repository.getCase(caseId)
    }

/**
 * Отслеживает найденные в деле улики.
 *
 * @param repository Источник данных для операции.
 */
class ObserveCollectedCluesUseCase
    @Inject
    constructor(private val repository: ProgressRepository) {
        /**
         * Отслеживает найденные в деле улики.
         *
         * @param caseId Идентификатор дела.
         * @return Поток идентификаторов найденных улик.
         */
        operator fun invoke(caseId: Int): Flow<Set<Int>> = repository.observeCollectedClueIds(caseId)
    }

/**
 * Запрашивает фоновую синхронизацию локальных изменений.
 *
 * @param repository Источник данных для операции.
 */
class ScheduleProgressSyncUseCase
    @Inject
    constructor(private val repository: ProgressRepository) {
        /**
         * Запрашивает фоновую синхронизацию локальных изменений.
         *
         * @return Результат постановки синхронизации в очередь.
         */
        suspend operator fun invoke(): Result<Unit> = repository.syncProgress()
    }
