package com.example.mrdetective.domain.usecases.puzzles

import com.example.mrdetective.domain.models.CodeChallenges
import com.example.mrdetective.domain.models.MorseChallenges
import com.example.mrdetective.domain.repositories.CodeChallengeRepository
import com.example.mrdetective.domain.repositories.MorseChallengeRepository
import javax.inject.Inject

/**
 * Загружает цифровые головоломки дела.
 *
 * @param repository Источник данных для операции.
 */
class LoadCodeChallengesUseCase
    @Inject
    constructor(private val repository: CodeChallengeRepository) {
        /**
         * Загружает цифровые головоломки дела.
         *
         * @param caseId Идентификатор дела.
         * @return Головоломки с цифровым кодом или ошибка загрузки.
         */
        suspend operator fun invoke(caseId: Int): Result<CodeChallenges> = repository.load(caseId)
    }

/**
 * Загружает головоломки Морзе для дела.
 *
 * @param repository Источник данных для операции.
 */
class LoadMorseChallengesUseCase
    @Inject
    constructor(private val repository: MorseChallengeRepository) {
        /**
         * Загружает головоломки Морзе для дела.
         *
         * @param caseId Идентификатор дела.
         * @return Головоломки Морзе или ошибка загрузки.
         */
        suspend operator fun invoke(caseId: Int): Result<MorseChallenges> = repository.load(caseId)
    }
