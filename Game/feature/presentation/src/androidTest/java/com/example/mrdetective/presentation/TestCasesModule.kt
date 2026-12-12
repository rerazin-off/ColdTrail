package com.example.mrdetective.presentation

import com.example.mrdetective.domain.models.Case
import com.example.mrdetective.domain.repositories.CaseRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.migration.DisableInstallInCheck
import javax.inject.Inject
import javax.inject.Singleton

/** Подключает тестовый источник списка дел. */
@Module
@DisableInstallInCheck
abstract class TestCasesModule {
    @Binds
    abstract fun bindCaseRepository(fake: FakeCaseRepository): CaseRepository
}

/** Возвращает список дел или ошибку, заданную в сценарии. */
@Singleton
class FakeCaseRepository
    @Inject
    constructor() : CaseRepository {
        var response: Result<List<Case>> = Result.success(emptyList())

        override suspend fun getAvailableCases(): Result<List<Case>> = response

        override suspend fun getCase(id: Int): Result<Case> = error("Дело не открывается в этих сценариях")

        override suspend fun startCase(id: Int): Result<Unit> = error("Расследование не начинается в этих сценариях")
    }
