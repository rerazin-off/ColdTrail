package com.example.mrdetective.domain.usecases.profile

import com.example.mrdetective.domain.repositories.ProfileStatistics
import com.example.mrdetective.domain.repositories.ProfileStatisticsRepository
import javax.inject.Inject

/**
 * Загружает никнейм текущего игрока.
 *
 * @param repository Источник данных для операции.
 */
class LoadProfileNicknameUseCase
    @Inject
    constructor(private val repository: ProfileStatisticsRepository) {
        /**
         * Загружает никнейм текущего игрока.
         *
         * @return Никнейм, `null` при его отсутствии или ошибка загрузки.
         */
        suspend operator fun invoke(): Result<String?> = repository.loadNickname()
    }

/**
 * Загружает статистику расследований игрока.
 *
 * @param repository Источник данных для операции.
 */
class LoadProfileStatisticsUseCase
    @Inject
    constructor(private val repository: ProfileStatisticsRepository) {
        /**
         * Загружает статистику расследований игрока.
         *
         * @return Сводка по расследованиям или ошибка загрузки.
         */
        suspend operator fun invoke(): Result<ProfileStatistics> = repository.load()
    }
