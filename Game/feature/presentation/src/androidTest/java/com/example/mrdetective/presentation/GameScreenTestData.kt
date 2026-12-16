package com.example.mrdetective.presentation

import androidx.activity.ComponentActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.AndroidComposeTestRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.test.ext.junit.rules.ActivityScenarioRule
import com.example.mrdetective.domain.hardware.CameraPreferences
import com.example.mrdetective.domain.hardware.PuzzlePermissionsPreferences
import com.example.mrdetective.domain.hardware.VibrationPreferences
import com.example.mrdetective.domain.models.Accusation
import com.example.mrdetective.domain.models.CameraChallenge
import com.example.mrdetective.domain.models.Case
import com.example.mrdetective.domain.models.Clue
import com.example.mrdetective.domain.models.CodeChallenge
import com.example.mrdetective.domain.models.CodeChallenges
import com.example.mrdetective.domain.models.DialogueMessage
import com.example.mrdetective.domain.models.DomainError
import com.example.mrdetective.domain.models.InvestigationProgress
import com.example.mrdetective.domain.models.MorseChallenge
import com.example.mrdetective.domain.models.MorseChallenges
import com.example.mrdetective.domain.models.Note
import com.example.mrdetective.domain.models.Suspect
import com.example.mrdetective.domain.repositories.AccusationRepository
import com.example.mrdetective.domain.repositories.CameraChallengeRepository
import com.example.mrdetective.domain.repositories.CaseRepository
import com.example.mrdetective.domain.repositories.CodeChallengeRepository
import com.example.mrdetective.domain.repositories.DialogueRepository
import com.example.mrdetective.domain.repositories.InventoryRepository
import com.example.mrdetective.domain.repositories.MorseChallengeRepository
import com.example.mrdetective.domain.repositories.NotebookRepository
import com.example.mrdetective.domain.repositories.ProfileStatistics
import com.example.mrdetective.domain.repositories.ProfileStatisticsRepository
import com.example.mrdetective.domain.repositories.ProgressRepository
import com.example.mrdetective.domain.repositories.SceneClueImage
import com.example.mrdetective.domain.repositories.SceneClueRepository
import com.example.mrdetective.domain.repositories.SceneRepository
import com.example.mrdetective.domain.repositories.SuspectRepository
import com.example.mrdetective.domain.usecases.accusation.LoadAccusationResultUseCase
import com.example.mrdetective.domain.usecases.accusation.SubmitAccusationUseCase
import com.example.mrdetective.domain.usecases.auth.GetCurrentUserUseCase
import com.example.mrdetective.domain.usecases.cases.LoadCaseDetailsUseCase
import com.example.mrdetective.domain.usecases.cases.LoadSuspectsUseCase
import com.example.mrdetective.domain.usecases.cases.ObserveCollectedCluesUseCase
import com.example.mrdetective.domain.usecases.cases.RestoreInvestigationProgressUseCase
import com.example.mrdetective.domain.usecases.cases.ScheduleProgressSyncUseCase
import com.example.mrdetective.domain.usecases.cases.StartInvestigationUseCase
import com.example.mrdetective.domain.usecases.clues.CaptureCameraClueUseCase
import com.example.mrdetective.domain.usecases.clues.ChooseClueChallengeUseCase
import com.example.mrdetective.domain.usecases.clues.LoadCameraChallengesUseCase
import com.example.mrdetective.domain.usecases.clues.LoadSceneDecoysUseCase
import com.example.mrdetective.domain.usecases.clues.ObserveCameraSubmissionUseCase
import com.example.mrdetective.domain.usecases.clues.SubmitCameraPhotoUseCase
import com.example.mrdetective.domain.usecases.clues.SubmitSceneClueUseCase
import com.example.mrdetective.domain.usecases.device.LoadVibrationPreferenceUseCase
import com.example.mrdetective.domain.usecases.device.ObserveCameraPreferenceUseCase
import com.example.mrdetective.domain.usecases.device.ResolvePuzzlePermissionsUseCase
import com.example.mrdetective.domain.usecases.device.SetCameraPreferenceUseCase
import com.example.mrdetective.domain.usecases.device.SetVibrationPreferenceUseCase
import com.example.mrdetective.domain.usecases.dialogue.LoadDialogueHistoryUseCase
import com.example.mrdetective.domain.usecases.dialogue.PresentClueToSuspectUseCase
import com.example.mrdetective.domain.usecases.dialogue.SendSuspectMessageUseCase
import com.example.mrdetective.domain.usecases.inventory.LoadInventoryUseCase
import com.example.mrdetective.domain.usecases.notebook.LoadNotebookUseCase
import com.example.mrdetective.domain.usecases.notebook.SaveNoteUseCase
import com.example.mrdetective.domain.usecases.profile.LoadProfileNicknameUseCase
import com.example.mrdetective.domain.usecases.profile.LoadProfileStatisticsUseCase
import com.example.mrdetective.domain.usecases.puzzles.InspectSceneUseCase
import com.example.mrdetective.domain.usecases.puzzles.LoadCodeChallengesUseCase
import com.example.mrdetective.domain.usecases.puzzles.LoadMorseChallengesUseCase
import com.example.mrdetective.domain.usecases.puzzles.PlayCodeChallengeUseCase
import com.example.mrdetective.domain.usecases.puzzles.PlayMorseSignalUseCase
import com.example.mrdetective.domain.usecases.puzzles.PlayPuzzleUseCase
import com.example.mrdetective.presentation.ui.AccusationViewModel
import com.example.mrdetective.presentation.ui.CameraClueViewModel
import com.example.mrdetective.presentation.ui.CameraSettingsViewModel
import com.example.mrdetective.presentation.ui.ClueChallengePickerViewModel
import com.example.mrdetective.presentation.ui.CodeChallengeViewModel
import com.example.mrdetective.presentation.ui.InterrogationViewModel
import com.example.mrdetective.presentation.ui.InventoryViewModel
import com.example.mrdetective.presentation.ui.InvestigationViewModel
import com.example.mrdetective.presentation.ui.MorseChallengeViewModel
import com.example.mrdetective.presentation.ui.ProfileStatisticsViewModel
import com.example.mrdetective.presentation.ui.UiStrings
import com.example.mrdetective.presentation.ui.VibrationViewModel
import com.example.mrdetective.presentation.ui.theme.AppWindow
import com.example.mrdetective.presentation.ui.theme.ColdTrailTheme
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import java.lang.reflect.Proxy

internal typealias ScreenRule = AndroidComposeTestRule<ActivityScenarioRule<ComponentActivity>, ComponentActivity>

internal fun ScreenRule.showGameScreen(content: @Composable (UiStrings) -> Unit) {
    val strings = UiStrings(activity)
    setContent { ColdTrailTheme { AppWindow { content(strings) } } }
}

internal fun ScreenRule.expectText(text: String) {
    waitUntil(timeoutMillis = 10_000) {
        onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty()
    }
    onNodeWithText(text).assertIsDisplayed()
}

internal fun ScreenRule.expectText(resource: Int) = expectText(activity.getString(resource))

@Composable
internal inline fun <reified T : ViewModel> screenModel(noinline create: () -> T): T {
    val factory = remember { viewModelFactory { initializer { create() } } }
    return viewModel(factory = factory)
}

private inline fun <reified T> unusedDependency(): T =
    T::class.java.cast(
        Proxy.newProxyInstance(T::class.java.classLoader, arrayOf(T::class.java)) { _, method, _ ->
            error("Неожиданный вызов ${T::class.java.simpleName}.${method.name}")
        },
    )!!

/** Подставляет данные для UI-сценариев без сетевых запросов и обращения к устройству. */
internal class GameScreenTestData(private val failing: Boolean = false) {
    val case = Case(1, "Пропажа картины", "Из галереи исчезла картина.")
    val clue = Clue(7, 1, "Ключ от склада", "Ключ найден у двери.", null, "")
    val suspect = Suspect(2, 1, "Иван Петров", "Сотрудник галереи")
    val nickname = "Detective"
    val codePuzzle = CodeChallenge(3, "Код витрины", "Проверь время", 7, false, false)
    val morsePuzzle = MorseChallenge(3, "Сигнал связи", null, "... --- ...", 7, false, false)
    val cameraPuzzle = CameraChallenge(3, 10, "Поиск на складе", null, 7, clue.title, clue.description, null, false, false)
    val progress = InvestigationProgress(10, "player-1", 1, emptyList(), "in_progress")

    private fun <T> response(value: T): Result<T> =
        if (failing) Result.failure(DomainError.Network(kind = DomainError.Network.Kind.Server)) else Result.success(value)

    private val savedState get() = SavedStateHandle(mapOf("caseId" to 1, "suspectId" to 2, "puzzleId" to 3))
    private val cases =
        object : CaseRepository by unusedDependency<CaseRepository>() {
            override suspend fun getCase(id: Int) = response(case)
        }
    private val suspects =
        object : SuspectRepository by unusedDependency<SuspectRepository>() {
            override suspend fun getSuspects(caseId: Int) = response(listOf(suspect))
        }
    private val progressRepository =
        object : ProgressRepository by unusedDependency<ProgressRepository>() {
            override suspend fun getProgress(caseId: Int) = Result.success(progress)

            override fun observeCollectedClueIds(caseId: Int) = flowOf(emptySet<Int>())
        }
    private val inventory =
        object : InventoryRepository by unusedDependency<InventoryRepository>() {
            override suspend fun getInventory(investigationId: Int) = response(listOf(clue))
        }
    private val notebook =
        object : NotebookRepository by unusedDependency<NotebookRepository>() {
            override suspend fun getNote(investigationId: Int): Result<Note> = Result.failure(DomainError.NotFound())
        }
    private val dialogue =
        object : DialogueRepository by unusedDependency<DialogueRepository>() {
            override fun observeHistory(
                caseId: Int,
                suspectId: Int,
            ) = flowOf(emptyList<DialogueMessage>())

            override suspend fun getHistory(
                caseId: Int,
                suspectId: Int,
            ) = response(emptyList<DialogueMessage>())
        }
    private val accusations =
        object : AccusationRepository by unusedDependency<AccusationRepository>() {
            override suspend fun submitAccusation(
                caseId: Int,
                suspectId: Int,
                clueIds: List<Int>,
            ) = response(Accusation(1, caseId, suspectId, isCorrect = true, explanation = "Найдена улика"))
        }
    private val code =
        object : CodeChallengeRepository {
            override suspend fun load(caseId: Int) = response(CodeChallenges(10, listOf(codePuzzle)))
        }
    private val morse =
        object : MorseChallengeRepository {
            override suspend fun load(caseId: Int) = response(MorseChallenges(10, listOf(morsePuzzle)))
        }
    private val camera =
        object : CameraChallengeRepository by unusedDependency<CameraChallengeRepository>() {
            override suspend fun load(caseId: Int) = response(listOf(cameraPuzzle))
        }
    private val warehouse =
        object : SceneClueRepository by unusedDependency<SceneClueRepository>() {
            override suspend fun loadDecoys(targetClueId: Int) = emptyList<SceneClueImage>()

            override suspend fun submit(
                challenge: CameraChallenge,
                selectedClueId: Int,
            ) = response(Unit)
        }
    private val scenes =
        object : SceneRepository by unusedDependency<SceneRepository>() {
            override suspend fun getScene(
                caseId: Int,
                sceneId: Int,
            ): Result<String> = Result.success("Осмотрите склад.")
        }
    private val cameraPreferences =
        object : CameraPreferences {
            override val cameraEnabled = MutableStateFlow<Boolean?>(null)

            override suspend fun setCameraEnabled(enabled: Boolean) {
                cameraEnabled.value = enabled
            }
        }
    private val vibrationPreferences =
        object : VibrationPreferences {
            override suspend fun getVibrationEnabled(): Boolean {
                if (failing) throw DomainError.Network()
                return false
            }

            override suspend fun setVibrationEnabled(enabled: Boolean) = Unit
        }
    private val hardware = DaggerTestHardwareComponent.create()
    private val loadSuspects = LoadSuspectsUseCase(suspects)
    private val restoreProgress = RestoreInvestigationProgressUseCase(progressRepository)
    private val loadInventory = LoadInventoryUseCase(inventory)
    private val playPuzzle = PlayPuzzleUseCase(unusedDependency())

    fun investigation(strings: UiStrings) =
        InvestigationViewModel(
            strings, savedState, LoadCaseDetailsUseCase(cases), loadSuspects, StartInvestigationUseCase(cases), restoreProgress,
            ObserveCollectedCluesUseCase(progressRepository), LoadNotebookUseCase(notebook), SaveNoteUseCase(notebook),
        )

    fun interrogation(strings: UiStrings) =
        InterrogationViewModel(
            strings, savedState, loadSuspects, LoadDialogueHistoryUseCase(dialogue), SendSuspectMessageUseCase(dialogue),
            PresentClueToSuspectUseCase(dialogue), restoreProgress, loadInventory, ScheduleProgressSyncUseCase(progressRepository),
        )

    fun inventory(strings: UiStrings) = InventoryViewModel(savedState, strings, restoreProgress, loadInventory)

    fun accusation(strings: UiStrings) =
        AccusationViewModel(
            strings,
            savedState,
            loadSuspects,
            restoreProgress,
            SubmitAccusationUseCase(accusations),
            LoadAccusationResultUseCase(accusations),
        )

    fun code(strings: UiStrings) =
        CodeChallengeViewModel(
            strings,
            savedState,
            LoadCodeChallengesUseCase(code),
            PlayCodeChallengeUseCase(playPuzzle),
            loadInventory,
            ScheduleProgressSyncUseCase(progressRepository),
        )

    fun morse(strings: UiStrings) =
        MorseChallengeViewModel(
            strings,
            savedState,
            LoadMorseChallengesUseCase(morse),
            playPuzzle,
            loadInventory,
            ScheduleProgressSyncUseCase(progressRepository),
        )

    fun camera(strings: UiStrings) =
        CameraClueViewModel(
            strings,
            savedState,
            LoadCameraChallengesUseCase(camera),
            SubmitCameraPhotoUseCase(camera),
            ObserveCameraSubmissionUseCase(camera),
            hardware.camera(),
            CaptureCameraClueUseCase(),
            LoadSceneDecoysUseCase(warehouse),
            SubmitSceneClueUseCase(warehouse),
            InspectSceneUseCase(scenes),
            ScheduleProgressSyncUseCase(progressRepository),
        )

    fun picker(strings: UiStrings) =
        ClueChallengePickerViewModel(
            strings,
            savedState,
            ChooseClueChallengeUseCase(
                object : MorseChallengeRepository {
                    override suspend fun load(caseId: Int) = Result.success(MorseChallenges(10, emptyList()))
                },
                object : CameraChallengeRepository by unusedDependency<CameraChallengeRepository>() {
                    override suspend fun load(caseId: Int) = Result.success(emptyList<CameraChallenge>())
                },
                code,
            ),
            ResolvePuzzlePermissionsUseCase(
                GetCurrentUserUseCase(FakeAuthRepository().apply { finishSessionCheck("player-1") }),
                object : PuzzlePermissionsPreferences by unusedDependency<PuzzlePermissionsPreferences>() {
                    override suspend fun hasSeenPuzzlePermissions(userId: String) = true
                },
                cameraPreferences,
            ),
        )

    fun profile(strings: UiStrings): ProfileStatisticsViewModel {
        val profile =
            object : ProfileStatisticsRepository {
                override suspend fun load() = response(ProfileStatistics(3, 2, 1))

                override suspend fun loadNickname(): Result<String?> = Result.success(nickname)
            }
        return ProfileStatisticsViewModel(strings, LoadProfileNicknameUseCase(profile), LoadProfileStatisticsUseCase(profile))
    }

    fun vibration(strings: UiStrings) =
        VibrationViewModel(
            strings,
            LoadVibrationPreferenceUseCase(vibrationPreferences),
            SetVibrationPreferenceUseCase(vibrationPreferences),
            PlayMorseSignalUseCase(hardware.signalPlayer()),
        )

    fun cameraSettings(strings: UiStrings) =
        CameraSettingsViewModel(
            strings,
            ObserveCameraPreferenceUseCase(cameraPreferences),
            SetCameraPreferenceUseCase(cameraPreferences),
        )
}
