package com.example.mrdetective.data

import com.example.mrdetective.data.local.entity.PuzzleEntity
import com.example.mrdetective.data.repository.collectibleClueIds
import org.junit.Assert.assertEquals
import org.junit.Test

/** Проверяет знаменатель счётчика улик расследования. */
class CollectibleCluesTest {
    /** Учитывает каждую доступную награду дела один раз. */
    @Test
    fun countsOnlyDistinctRewardsOfSupportedPuzzles() {
        val puzzles =
            listOf(
                PuzzleEntity(1, 1, "morse", "Морзе", null, 10),
                PuzzleEntity(2, 1, "camera", "Камера", null, 10),
                PuzzleEntity(3, 1, "code", "Код", null, 11),
                PuzzleEntity(4, 1, "code", "Код без награды", null, null),
                PuzzleEntity(5, 1, "camera", "Улика другого дела", null, 90),
                PuzzleEntity(6, 1, "unknown", "Неизвестный тип", null, 12),
            )

        assertEquals(setOf(10, 11), puzzles.collectibleClueIds(setOf(10, 11, 12, 13)))
    }
}
