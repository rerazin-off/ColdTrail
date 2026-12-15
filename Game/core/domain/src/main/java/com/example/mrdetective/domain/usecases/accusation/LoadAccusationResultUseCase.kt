package com.example.mrdetective.domain.usecases.accusation

import com.example.mrdetective.domain.models.Accusation
import com.example.mrdetective.domain.repositories.AccusationRepository
import javax.inject.Inject

/**
 * Загружает сохранённый вердикт по делу.
 *
 * @param repository Источник данных для операции.
 */
class LoadAccusationResultUseCase
    @Inject
    constructor(private val repository: AccusationRepository) {
        /**
         * Загружает сохранённый вердикт по делу.
         *
         * @param caseId Идентификатор дела.
         * @return Вердикт или ошибка загрузки.
         */
        suspend operator fun invoke(caseId: Int): Result<Accusation> = repository.getResult(caseId)
    }
