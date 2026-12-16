package com.example.mrdetective.data.local

import androidx.room3.withWriteTransaction
import com.example.mrdetective.data.local.entity.DialogueMessageEntity

/** Сохраняет серверные реплики и заменяет ими временные копии из ответа npc-chat. */
internal suspend fun AppDatabase.cacheDialogueHistory(
    investigationId: Int,
    caseId: Int,
    suspectId: Int,
    rows: List<Map<String, Any?>>,
) {
    val remote =
        rows.mapNotNull { row ->
            val id = (row["id"] as? Number)?.toLong() ?: return@mapNotNull null
            DialogueMessageEntity(
                id = id,
                investigationId = investigationId,
                caseId = caseId,
                suspectId = suspectId,
                author = row["author"]?.toString() ?: "player",
                text = row["text"]?.toString().orEmpty(),
                createdAt = row["create_at"]?.toString().orEmpty(),
                synced = true,
            )
        }
    val replyIds = remote.filter { it.author == "suspect" }.mapTo(mutableSetOf()) { it.id }
    val playerTexts = remote.filter { it.author == "player" }.mapTo(mutableSetOf()) { it.text }
    val dialogue = dialogueDao()
    withWriteTransaction {
        val provisional =
            dialogue.getInvestigationHistory(investigationId, suspectId)
                .filter { it.synced && it.id < 0 && -it.id in replyIds && it.author == "player" && it.text in playerTexts }
                .map { it.id }
        remote.forEach { dialogue.insert(it) }
        if (provisional.isNotEmpty()) dialogue.removeProvisionalMessages(investigationId, suspectId, provisional)
    }
}
