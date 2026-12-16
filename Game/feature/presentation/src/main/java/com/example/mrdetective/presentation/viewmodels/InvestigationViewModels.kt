package com.example.mrdetective.presentation.ui

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.example.mrdetective.domain.models.Case
import com.example.mrdetective.domain.models.Clue
import com.example.mrdetective.domain.models.DialogueMessage
import com.example.mrdetective.domain.models.DomainError
import com.example.mrdetective.domain.models.MessageAuthor
import com.example.mrdetective.domain.models.Note
import com.example.mrdetective.domain.models.Suspect
import com.example.mrdetective.domain.usecases.cases.LoadCaseDetailsUseCase
import com.example.mrdetective.domain.usecases.cases.LoadSuspectsUseCase
import com.example.mrdetective.domain.usecases.cases.ObserveCollectedCluesUseCase
import com.example.mrdetective.domain.usecases.cases.RestoreInvestigationProgressUseCase
import com.example.mrdetective.domain.usecases.cases.ScheduleProgressSyncUseCase
import com.example.mrdetective.domain.usecases.cases.StartInvestigationUseCase
import com.example.mrdetective.domain.usecases.dialogue.LoadDialogueHistoryUseCase
import com.example.mrdetective.domain.usecases.dialogue.MAX_DIALOGUE_MESSAGE_LENGTH
import com.example.mrdetective.domain.usecases.dialogue.PresentClueToSuspectUseCase
import com.example.mrdetective.domain.usecases.dialogue.SendSuspectMessageUseCase
import com.example.mrdetective.domain.usecases.inventory.LoadInventoryUseCase
import com.example.mrdetective.domain.usecases.notebook.LoadNotebookUseCase
import com.example.mrdetective.domain.usecases.notebook.SaveNoteUseCase
import com.example.mrdetective.presentation.R
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException

/**
 * Передаёт идентификатор открытого дела.
 *
 * @property caseId Идентификатор дела, к которому относится запись или операция.
 */
@Serializable
internal data class InvestigationRoute(val caseId: Int)

/**
 * Передаёт идентификаторы дела и подозреваемого для диалога.
 *
 * @property caseId Идентификатор дела, к которому относится запись или операция.
 * @property suspectId Идентификатор подозреваемого.
 */
@Serializable
internal data class InterrogationRoute(val caseId: Int, val suspectId: Int)

/**
 * Хранит данные дела, подозреваемых, прогресс поиска улик и доступные действия.
 *
 * @property loading Выполняется ли первоначальная или повторная загрузка данных.
 * @property case Загруженные данные дела, если они уже доступны.
 * @property suspects Подозреваемые, доступные на экране дела.
 * @property suspectsUnavailable Не удалось загрузить список подозреваемых.
 * @property suspectsError Причина ошибки загрузки подозреваемых, если она есть.
 * @property starting Выполняется ли запуск расследования.
 * @property started Начато ли расследование текущим игроком.
 * @property status Текущее состояние дела или расследования.
 * @property collectedClueIds Идентификаторы улик, которые игрок уже собрал.
 * @property error Причина ошибки, если она возникла.
 */
internal data class InvestigationState(
    val loading: Boolean = true,
    val case: Case? = null,
    val suspects: List<Suspect> = emptyList(),
    val suspectsUnavailable: Boolean = false,
    val suspectsError: String? = null,
    val starting: Boolean = false,
    val started: Boolean = false,
    val status: String? = null,
    val collectedClueIds: Set<Int> = emptySet(),
    val error: String? = null,
) {
    val totalClueCount get() = case?.clueIds?.size
    val collectedClueCount get() = case?.clueIds?.count { it in collectedClueIds } ?: collectedClueIds.size
    val hasRemainingClues get() = totalClueCount?.let { collectedClueCount < it } ?: true
}

/**
 * Загружает подробности расследования и отслеживает прогресс поиска улик.
 *
 * @param strings Локализованные строки для сообщений и состояний экрана.
 * @param savedState Аргументы маршрута и данные экрана, переживающие его пересоздание.
 * @param loadCaseDetails Загружает сведения о деле.
 * @param loadSuspects Сценарий загрузки подозреваемых указанного дела.
 * @param startInvestigation Сценарий запуска расследования по выбранному делу.
 * @param restoreProgress Сценарий восстановления расследования текущего игрока.
 * @param observeCollectedClues Отслеживает найденные улики.
 * @param loadNotebook Сценарий загрузки последней сохранённой заметки.
 * @param saveNote Сценарий проверки и сохранения текста заметки.
 */
@HiltViewModel
internal class InvestigationViewModel
    @Inject
    constructor(
        private val strings: UiStrings,
        private val savedState: SavedStateHandle,
        private val loadCaseDetails: LoadCaseDetailsUseCase,
        private val loadSuspects: LoadSuspectsUseCase,
        private val startInvestigation: StartInvestigationUseCase,
        private val restoreProgress: RestoreInvestigationProgressUseCase,
        private val observeCollectedClues: ObserveCollectedCluesUseCase,
        private val loadNotebook: LoadNotebookUseCase,
        private val saveNote: SaveNoteUseCase,
    ) : ViewModel() {
        private val caseId = savedState.toRoute<InvestigationRoute>().caseId
        private val mutableState = MutableStateFlow(InvestigationState())
        val state = mutableState.asStateFlow()
        private val mutableNote = MutableStateFlow<Note?>(null)
        val note = mutableNote.asStateFlow()
        val noteEditorOpen = savedState.getStateFlow("noteEditorOpen", false)
        val noteDraft = savedState.getStateFlow("noteDraft", "")
        private val mutableNoteSaving = MutableStateFlow(false)
        val noteSaving = mutableNoteSaving.asStateFlow()
        private val mutableNoteError = MutableStateFlow<String?>(null)
        val noteError = mutableNoteError.asStateFlow()

        init {
            viewModelScope.launch {
                observeCollectedClues(caseId).collect { clueIds ->
                    mutableState.update { it.copy(collectedClueIds = clueIds) }
                }
            }
            load()
        }

        /** Загружает текущее дело, подозреваемых и сохранённый прогресс. */
        fun load() {
            viewModelScope.launch {
                val previous = state.value
                mutableState.value = previous.copy(loading = true, error = null)
                val caseResult = loadCaseDetails(caseId)
                val case = caseResult.valueOrThrowCancellation()
                if (case == null) {
                    val message =
                        caseResult.exceptionOrNull()?.uiMessage(strings, strings.get(R.string.case_load_error))
                            ?: strings.get(R.string.case_unavailable)
                    mutableState.update { it.copy(loading = false, error = message) }
                    return@launch
                }
                val suspectsResult = loadSuspects(caseId)
                val suspects = suspectsResult.valueOrThrowCancellation()
                val progress = restoreProgress(caseId).valueOrThrowCancellation()
                mutableState.update {
                    it.copy(
                        loading = false,
                        case = case,
                        suspects = suspects ?: it.suspects,
                        suspectsUnavailable = suspects == null,
                        suspectsError = suspectsResult.exceptionOrNull()?.uiMessage(strings, strings.get(R.string.suspects_load_error)),
                        started = it.started || progress != null,
                        status = progress?.status ?: it.status,
                        error = null,
                    )
                }
                if (progress != null) {
                    val previousNote = mutableNote.value
                    val loaded = loadNotebook(progress.id).valueOrThrowCancellation()
                    if (loaded != null) mutableNote.compareAndSet(previousNote, loaded)
                }
            }
        }

        /** Обновляет количество найденных улик и статус при возврате к делу. */
        fun refreshProgress() {
            if (state.value.loading || state.value.starting) return
            viewModelScope.launch {
                val progress = restoreProgress(caseId).valueOrThrowCancellation() ?: return@launch
                mutableState.value =
                    state.value.copy(
                        started = true,
                        status = progress.status,
                    )
            }
        }

        /** Запускает дело для текущего игрока и обновляет отображаемый статус. */
        fun start() {
            val current = state.value
            if (current.case == null || current.loading || current.starting || current.started) return
            mutableState.value = current.copy(starting = true, error = null)
            viewModelScope.launch {
                val result = startInvestigation(caseId)
                val started = result.valueOrThrowCancellation() != null
                val status = if (started) restoreProgress(caseId).valueOrThrowCancellation()?.status ?: "in_progress" else null
                mutableState.value =
                    state.value.copy(
                        starting = false,
                        started = started,
                        status = status,
                        error = result.exceptionOrNull()?.uiMessage(strings, strings.get(R.string.investigation_start_error)),
                    )
            }
        }

        /** Открывает редактор новой заметки. */
        fun openNoteEditor() {
            mutableNoteError.value = null
            savedState["noteEditorOpen"] = true
        }

        /** Закрывает редактор и очищает черновик. */
        fun closeNoteEditor() {
            if (noteSaving.value) return
            savedState["noteEditorOpen"] = false
            savedState["noteDraft"] = ""
        }

        /** Обновляет черновик заметки, который сохраняется при повороте экрана. */
        fun updateNoteDraft(text: String) {
            if (noteSaving.value) return
            savedState["noteDraft"] = text.take(1000)
            mutableNoteError.value = null
        }

        /** Сохраняет заметку для текущего расследования и закрывает редактор после записи. */
        fun submitNote() {
            if (!noteEditorOpen.value || noteSaving.value) return
            mutableNoteSaving.value = true
            mutableNoteError.value = null
            viewModelScope.launch {
                try {
                    val investigation = restoreProgress(caseId).getOrThrow()
                    mutableNote.value = saveNote(investigation.id, noteDraft.value.trim()).getOrThrow()
                    savedState["noteEditorOpen"] = false
                    savedState["noteDraft"] = ""
                } catch (error: CancellationException) {
                    throw error
                } catch (error: Exception) {
                    mutableNoteError.value =
                        when (error) {
                            is DomainError.Validation -> strings.get(R.string.note_invalid)
                            else -> error.uiMessage(strings, strings.get(R.string.note_save_error))
                        }
                } finally {
                    mutableNoteSaving.value = false
                }
            }
        }
    }

/**
 * Хранит диалог, черновик игрока и выбор прикрепляемой улики.
 *
 * @property loading Выполняется ли первоначальная или повторная загрузка данных.
 * @property suspect Выбранный подозреваемый, если профиль уже загружен.
 * @property messages Сообщения, отображаемые в текущем диалоге.
 * @property animatedMessageIds Идентификаторы сообщений, для которых включена анимация появления.
 * @property sending Ожидается ли ответ на отправленную реплику.
 * @property historyUnavailable Не удалось получить историю диалога.
 * @property historyError Причина сбоя загрузки истории или данных подозреваемого, если она известна.
 * @property feedback Сообщение игроку о результате последнего действия.
 * @property pendingFeedback Относится ли сообщение к реплике, которая ожидает синхронизации.
 */
internal data class InterrogationState(
    val loading: Boolean = true,
    val suspect: Suspect? = null,
    val messages: List<DialogueMessage> = emptyList(),
    val animatedMessageIds: Set<Long> = emptySet(),
    val sending: Boolean = false,
    val historyUnavailable: Boolean = false,
    val historyError: String? = null,
    val feedback: String? = null,
    val pendingFeedback: Boolean = false,
)

/** Описывает состояние выбора прикрепляемой улики. */
internal sealed interface CluePickerState {
    /** Обозначает загрузку улик, доступных для прикрепления. */
    data object Loading : CluePickerState

    /**
     * Хранит состояние ошибки при выборе улики.
     *
     * @property message Сообщение, которое описывает состояние или ошибку.
     */
    data class Error(val message: String) : CluePickerState

    /**
     * Хранит найденные улики, которые можно прикрепить к сообщению.
     *
     * @property clues Список улик, которые можно прикрепить к сообщению.
     */
    data class Content(val clues: List<Clue>) : CluePickerState
}

/**
 * Управляет историей диалога, черновиками, вложениями и повторной отправкой.
 *
 * @param strings Локализованные строки для сообщений и состояний экрана.
 * @param savedState Аргументы маршрута и данные экрана, переживающие его пересоздание.
 * @param loadSuspects Сценарий загрузки подозреваемых указанного дела.
 * @param history Сценарий загрузки сохранённых реплик подозреваемого.
 * @param sendMessage Сценарий проверки и отправки вопроса подозреваемому.
 * @param presentClue Сценарий отправки улики подозреваемому.
 * @param restoreProgress Сценарий восстановления расследования текущего игрока.
 * @param loadInventory Сценарий чтения инвентаря расследования.
 * @param scheduleSync Запускает фоновую синхронизацию.
 */
@HiltViewModel
internal class InterrogationViewModel
    @Inject
    constructor(
        private val strings: UiStrings,
        private val savedState: SavedStateHandle,
        private val loadSuspects: LoadSuspectsUseCase,
        private val history: LoadDialogueHistoryUseCase,
        private val sendMessage: SendSuspectMessageUseCase,
        private val presentClue: PresentClueToSuspectUseCase,
        private val restoreProgress: RestoreInvestigationProgressUseCase,
        private val loadInventory: LoadInventoryUseCase,
        private val scheduleSync: ScheduleProgressSyncUseCase,
    ) : ViewModel() {
        private val route = savedState.toRoute<InterrogationRoute>()
        val draft = savedState.getStateFlow("draft", "")
        private val mutableState = MutableStateFlow(InterrogationState())
        val state = mutableState.asStateFlow()
        private val mutableClues = MutableStateFlow<CluePickerState>(CluePickerState.Loading)
        val clues = mutableClues.asStateFlow()
        private val mutableAttachment = MutableStateFlow<Clue?>(null)
        val attachment = mutableAttachment.asStateFlow()
        private var inventoryJob: kotlinx.coroutines.Job? = null

        init {
            load()
            viewModelScope.launch {
                history.observe(route.caseId, route.suspectId)
                    .catch { error ->
                        mutableState.update { current ->
                            if (current.messages.isNotEmpty()) {
                                current
                            } else {
                                current.copy(
                                    historyUnavailable = true,
                                    historyError = error.uiMessage(strings, strings.get(R.string.history_error)),
                                )
                            }
                        }
                    }.collect { messages ->
                        mutableState.update { current ->
                            if (messages.isEmpty() || current.messages == messages) return@update current
                            val oldIds = current.messages.mapTo(mutableSetOf()) { it.id }
                            val stillPending = current.pendingFeedback && messages.any { it.pending }
                            current.copy(
                                messages = messages,
                                animatedMessageIds =
                                    messages.filter { it.author == MessageAuthor.SUSPECT && it.id !in oldIds }
                                        .mapTo(mutableSetOf()) { it.id },
                                historyUnavailable = false,
                                historyError = null,
                                feedback = if (current.pendingFeedback && !stillPending) null else current.feedback,
                                pendingFeedback = stillPending,
                            )
                        }
                    }
            }
        }

        /** Загружает выбранного подозреваемого и сохранённую историю разговора. */
        fun load() {
            if (state.value.sending) return
            viewModelScope.launch {
                val previous = state.value
                mutableState.value = previous.copy(loading = true, feedback = null)
                val suspectsResult = if (previous.suspect == null) loadSuspects(route.caseId) else null
                val suspect =
                    previous.suspect ?: suspectsResult?.valueOrThrowCancellation()
                        ?.firstOrNull { it.id == route.suspectId }
                val historyResult = if (suspect == null) null else history(route.caseId, route.suspectId)
                val messages = historyResult?.valueOrThrowCancellation()
                mutableState.value =
                    mutableState.value.copy(
                        loading = false,
                        suspect = suspect,
                        messages = messages ?: mutableState.value.messages,
                        historyUnavailable = messages == null,
                        historyError =
                            (suspectsResult?.exceptionOrNull() ?: historyResult?.exceptionOrNull())
                                ?.uiMessage(strings, strings.get(R.string.history_error)),
                        feedback = null,
                        pendingFeedback = false,
                    )
            }
        }

        /** Хранит черновик до отправки сообщения. */
        fun updateDraft(text: String) {
            savedState["draft"] = text.take(MAX_DIALOGUE_MESSAGE_LENGTH)
        }

        /** Загружает найденные улики, которые можно прикрепить в текущем диалоге. */
        fun loadClues() {
            if (inventoryJob?.isActive == true) return
            mutableClues.value = CluePickerState.Loading
            inventoryJob =
                viewModelScope.launch {
                    mutableClues.value =
                        try {
                            val progress = restoreProgress(route.caseId).getOrThrow()
                            val items = loadInventory(progress.id).getOrThrow()
                            CluePickerState.Content(items.filter { it.caseId == route.caseId })
                        } catch (error: CancellationException) {
                            throw error
                        } catch (error: Exception) {
                            CluePickerState.Error(error.uiMessage(strings, strings.get(R.string.clues_load_error)))
                        }
                }
        }

        /** Назначает или снимает улику, прикреплённую к черновику. */
        fun attach(clue: Clue?) {
            if (!state.value.sending) mutableAttachment.value = clue
        }

        /** Отправляет черновик вместе с прикреплённой уликой, если она есть. */
        fun send() {
            val question = draft.value.trim()
            val clue = attachment.value
            val current = state.value
            if (current.suspect == null || current.loading || current.sending || (question.isBlank() && clue == null)) return
            val text =
                if (clue == null) {
                    question
                } else {
                    val label = strings.get(R.string.clue_attachment_label, clue.title.take(200))
                    if (question.isBlank()) label else "$question\n\n$label"
                }
            if (text.length > MAX_DIALOGUE_MESSAGE_LENGTH) {
                val message = if (clue == null) R.string.dialogue_message_too_long else R.string.shorten_message
                mutableState.value = current.copy(feedback = strings.get(message, MAX_DIALOGUE_MESSAGE_LENGTH), pendingFeedback = false)
                return
            }
            mutableState.value = current.copy(sending = true, feedback = null)
            viewModelScope.launch {
                val result =
                    if (clue == null) {
                        sendMessage(route.caseId, route.suspectId, text)
                    } else {
                        presentClue(route.caseId, route.suspectId, clue.id, text)
                    }
                val message = result.valueOrThrowCancellation()
                if (message == null) {
                    val failure = result.exceptionOrNull()
                    mutableState.value =
                        mutableState.value.copy(
                            sending = false,
                            feedback =
                                failure?.uiMessage(strings, strings.get(R.string.message_send_error))
                                    ?: strings.get(R.string.message_send_error),
                            pendingFeedback = false,
                        )
                    return@launch
                }
                savedState["draft"] = ""
                mutableAttachment.value = null
                val updated = history(route.caseId, route.suspectId).valueOrThrowCancellation()
                val latest = mutableState.value
                val messages = if (updated.isNullOrEmpty()) (latest.messages + message).distinctBy { it.id } else updated
                val oldIds = current.messages.mapTo(mutableSetOf()) { it.id }
                val outgoing = messages.lastOrNull { it.id !in oldIds && it.author == MessageAuthor.PLAYER && it.text == text }
                val pending = messages.any { it.pending }
                mutableState.value =
                    latest.copy(
                        sending = false,
                        messages = messages,
                        animatedMessageIds = setOfNotNull(message.id, outgoing?.id) - oldIds,
                        historyUnavailable = updated == null,
                        feedback = if (pending) strings.get(R.string.message_pending) else null,
                        pendingFeedback = pending,
                    )
            }
        }

        /** Повторяет отправку сообщения, которое осталось в очереди после сбоя. */
        fun retryPendingMessage() {
            viewModelScope.launch {
                val result = scheduleSync()
                mutableState.update {
                    it.copy(
                        feedback = result.exceptionOrNull()?.uiMessage(strings, strings.get(R.string.sync_start_error)),
                    )
                }
            }
        }
    }

private fun <T> Result<T>.valueOrThrowCancellation(): T? {
    val failure = exceptionOrNull()
    if (failure is CancellationException) throw failure
    return getOrNull()
}
