package com.example.mrdetective.presentation

import androidx.lifecycle.SavedStateHandle
import com.example.mrdetective.domain.models.Clue
import com.example.mrdetective.domain.models.DialogueMessage
import com.example.mrdetective.domain.models.DomainError
import com.example.mrdetective.domain.models.MessageAuthor
import com.example.mrdetective.domain.models.Suspect
import com.example.mrdetective.domain.repositories.DialogueRepository
import com.example.mrdetective.domain.repositories.SuspectRepository
import com.example.mrdetective.domain.usecases.cases.LoadSuspectsUseCase
import com.example.mrdetective.domain.usecases.dialogue.LoadDialogueHistoryUseCase
import com.example.mrdetective.domain.usecases.dialogue.PresentClueToSuspectUseCase
import com.example.mrdetective.domain.usecases.dialogue.SendSuspectMessageUseCase
import com.example.mrdetective.presentation.ui.InterrogationViewModel
import com.example.mrdetective.presentation.ui.UiStrings
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
@OptIn(ExperimentalCoroutinesApi::class)
class InterrogationViewModelUnitTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule(StandardTestDispatcher())

    private val suspects = mockk<SuspectRepository>()
    private val dialogue = mockk<DialogueRepository>()
    private val strings = mockk<UiStrings>()
    private val suspect = Suspect(id = 2, caseId = 1, name = "Иван Петров", profile = "Сотрудник галереи")
    private val savedMessages = MutableStateFlow(emptyList<DialogueMessage>())

    @Before
    fun setUp() {
        coEvery { suspects.getSuspects(1) } returns Result.success(listOf(suspect))
        coEvery { dialogue.getHistory(1, 2) } returns Result.success(emptyList())
        every { dialogue.observeHistory(1, 2) } returns savedMessages
    }

    @Test
    fun `в диалоге открывается выбранный подозреваемый`() =
        runTest {
            val viewModel = createViewModel()
            advanceUntilIdle()

            assertEquals(suspect, viewModel.state.value.suspect)
            assertFalse(viewModel.state.value.historyUnavailable)
        }

    @Test
    fun `при исчерпании лимита чат показывает причину и сохраняет вопрос`() =
        runTest {
            val question = "А".repeat(300)
            val feedback = "Суточный лимит исчерпан. Попробуйте завтра."
            every { strings.get(R.string.dialogue_daily_limit) } returns feedback
            every { strings.get(R.string.message_send_error) } returns "Не удалось отправить сообщение."
            coEvery { dialogue.sendMessage(1, 2, question) } returns Result.failure(DomainError.DialogueDailyLimit())
            val viewModel = createViewModel()
            advanceUntilIdle()

            viewModel.updateDraft(question + "Б")
            viewModel.send()
            advanceUntilIdle()

            assertEquals(question, viewModel.draft.value)
            assertEquals(feedback, viewModel.state.value.feedback)
        }

    @Test
    fun `после отправки улики в диалоге отображается ответ`() =
        runTest {
            val clue = Clue(7, 1, "Ключ", "Ключ от склада", null, "")
            val question = "Откуда этот ключ?"
            val attachmentLabel = "Улика: Ключ"
            val message = "$question\n\n$attachmentLabel"
            val outgoing = DialogueMessage(1, 1, 2, MessageAuthor.PLAYER, message, "")
            val reply = DialogueMessage(2, 1, 2, MessageAuthor.SUSPECT, "Ключ от склада.", "")
            every { strings.get(R.string.clue_attachment_label, clue.title) } returns attachmentLabel
            coEvery { dialogue.presentClue(1, 2, clue.id, message) } returns Result.success(reply)
            val viewModel = createViewModel()
            advanceUntilIdle()

            coEvery { dialogue.getHistory(1, 2) } returns Result.success(listOf(outgoing, reply))
            viewModel.updateDraft(question)
            viewModel.attach(clue)
            viewModel.send()
            advanceUntilIdle()

            assertEquals(listOf(outgoing, reply), viewModel.state.value.messages)
            assertEquals("", viewModel.draft.value)
            assertNull(viewModel.attachment.value)
        }

    @Test
    fun `ответ из очереди появляется без повторного открытия диалога`() =
        runTest {
            val older = DialogueMessage(1, 1, 2, MessageAuthor.SUSPECT, "Предыдущая реплика", "")
            val pending = DialogueMessage(-100L, 1, 2, MessageAuthor.PLAYER, "Где вы были?", "", pending = true)
            val sent = pending.copy(id = 2L, pending = false)
            val reply = DialogueMessage(3, 1, 2, MessageAuthor.SUSPECT, "Дома.", "")
            coEvery { dialogue.getHistory(1, 2) } returns Result.success(listOf(older))
            coEvery { dialogue.sendMessage(1, 2, pending.text) } returns Result.success(pending)
            every { strings.get(R.string.message_pending) } returns "Ожидает отправки"
            val viewModel = createViewModel()
            advanceUntilIdle()

            coEvery { dialogue.getHistory(1, 2) } returns Result.success(listOf(older, pending))
            viewModel.updateDraft(pending.text)
            viewModel.send()
            advanceUntilIdle()
            assertEquals(listOf(older, pending), viewModel.state.value.messages)

            savedMessages.value = listOf(older, sent, reply)
            advanceUntilIdle()
            assertEquals(listOf(older, sent, reply), viewModel.state.value.messages)
            assertFalse(viewModel.state.value.pendingFeedback)
            assertNull(viewModel.state.value.feedback)
        }

    private fun createViewModel(): InterrogationViewModel =
        InterrogationViewModel(
            strings = strings,
            savedState = SavedStateHandle(mapOf("caseId" to 1, "suspectId" to 2)),
            loadSuspects = LoadSuspectsUseCase(suspects),
            history = LoadDialogueHistoryUseCase(dialogue),
            sendMessage = SendSuspectMessageUseCase(dialogue),
            presentClue = PresentClueToSuspectUseCase(dialogue),
            restoreProgress = mockk(),
            loadInventory = mockk(),
            scheduleSync = mockk(),
        )
}
