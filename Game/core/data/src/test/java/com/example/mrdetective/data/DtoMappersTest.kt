package com.example.mrdetective.data.mapper

import com.example.mrdetective.data.remote.dto.CaseDto
import com.example.mrdetective.data.remote.dto.ClueDto
import com.example.mrdetective.data.remote.dto.NoteDto
import com.example.mrdetective.data.remote.dto.SuspectDto
import com.google.gson.GsonBuilder
import org.junit.Assert.assertEquals
import org.junit.Test

/** Проверяет преобразование четырёх сетевых DTO в доменные модели. */
class DtoMappersTest {
    /** Проверяет чтение записей архива при переименованных полях Kotlin. */
    @Test fun `case JSON keys stay stable after renaming Kotlin fields`() {
        val gson = GsonBuilder().setFieldNamingStrategy { "renamed_${it.name}" }.create()
        val json = """{"id":7,"title":"Дело","introduction":"Вступление","difficulty":3}"""
        val dto = gson.fromJson(json, CaseDto::class.java)

        assertEquals(7, dto.toDomain().id)
        assertEquals("Дело", dto.toDomain().title)
        assertEquals("Вступление", dto.toDomain().introduction)
        assertEquals(3, dto.difficulty)
    }

    /** Проверяет, что из DTO дела переносятся поля доменной модели. */
    @Test fun `case dto maps only fields represented in domain`() {
        val result = CaseDto(7, "Дело", "Вступление", 3, "2026-01-01T10:00:00Z").toDomain()
        assertEquals(7, result.id)
        assertEquals("Дело", result.title)
        assertEquals("Вступление", result.introduction)
        assertEquals("", result.objective)
        assertEquals("available", result.status)
    }

    /** Проверяет преобразование публичных полей подозреваемого. */
    @Test fun `suspect dto maps public fields`() {
        val result = SuspectDto(2, 5, "Анна", "Реставратор", "photo.webp", "date").toDomain()
        assertEquals(2, result.id)
        assertEquals(5, result.caseId)
        assertEquals("Анна", result.name)
        assertEquals("Реставратор", result.profile)
    }

    /** Проверяет преобразование изображения и временной метки улики. */
    @Test fun `clue dto maps image and timestamp`() {
        val result = ClueDto(1, 4, "Записка", "Описание", "clues/a.webp", "created").toDomain()
        assertEquals("clues/a.webp", result.image)
        assertEquals("created", result.createdAt)
    }

    /** Проверяет преобразование временных меток заметки. */
    @Test fun `note dto maps timestamps`() {
        val result = NoteDto(9, 3, "Текст", "created", "updated").toDomain()
        assertEquals(3, result.investigationId)
        assertEquals("Текст", result.text)
        assertEquals("created", result.createdAt)
        assertEquals("updated", result.updatedAt)
    }
}
