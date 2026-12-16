package com.example.mrdetective.data

import com.example.mrdetective.data.local.entity.DialogueMessageEntity
import com.example.mrdetective.data.local.toDialogueHistory
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.Instant

class DialogueHistoryTest {
    @Test
    fun `история смешивает серверные и локальные даты в хронологическом порядке`() {
        val older = DialogueMessageEntity(1, 1, 1, 1, "suspect", "Первый ответ", "2026-12-16T12:00:00+00:00", true)
        val localTime = Instant.parse("2026-12-16T12:01:00Z").toEpochMilli().toString()
        val queued = older.copy(id = -4000000000L, author = "player", createdAt = localTime, synced = false)
        val sent = queued.copy(id = -3L, synced = true)
        val reply = sent.copy(id = 3L, author = "suspect")

        assertEquals(listOf(1L, -4000000000L), listOf(queued, older).toDialogueHistory().map { it.id })
        assertEquals(listOf(1L, -3L, 3L), listOf(reply, sent, older).toDialogueHistory().map { it.id })
    }
}
