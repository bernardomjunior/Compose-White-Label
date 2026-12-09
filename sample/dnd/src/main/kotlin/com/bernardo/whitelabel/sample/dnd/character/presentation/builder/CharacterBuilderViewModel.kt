package com.bernardo.whitelabel.sample.dnd.character.presentation.builder

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bernardo.whitelabel.core.common.result.DataResult
import com.bernardo.whitelabel.sample.dnd.character.domain.AbilityScoreRules
import com.bernardo.whitelabel.sample.dnd.character.domain.CharacterOptionModel
import com.bernardo.whitelabel.sample.dnd.character.domain.ScoreMethod
import com.bernardo.whitelabel.sample.dnd.character.domain.Skill
import com.bernardo.whitelabel.sample.dnd.character.domain.SkillRules
import com.bernardo.whitelabel.sample.dnd.character.domain.usecase.CharacterOptionKind
import com.bernardo.whitelabel.sample.dnd.character.domain.usecase.GetBackgroundOptionUseCase
import com.bernardo.whitelabel.sample.dnd.character.domain.usecase.GetCharacterOptionsUseCase
import com.bernardo.whitelabel.sample.dnd.character.domain.usecase.GetClassOptionUseCase
import com.bernardo.whitelabel.sample.dnd.character.domain.usecase.GetRaceOptionUseCase
import com.bernardo.whitelabel.sample.dnd.character.domain.usecase.SaveCharacterUseCase
import com.bernardo.whitelabel.sample.dnd.common.domain.Ability
import com.bernardo.whitelabel.sample.dnd.common.domain.DataError
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit

/** At most this many option details are requested at the same time. */
private const val MAX_PARALLEL_DETAILS = 4

/** How long a picked row stays highlighted before the builder moves to the next step. */
private const val PICK_FEEDBACK_MILLIS = 300L

/**
 * Moves to the step after [step] if the builder is on [step] and it is complete (a pick whose
 * details are in). Otherwise unchanged, so a pick made from another step does not jump around.
 */
private fun CharacterBuilderUiState.advancedFrom(step: BuilderStep): CharacterBuilderUiState =
    if (this.step == step && isComplete(step)) copy(step = BuilderStep.entries[step.ordinal + 1]) else this

/** Opens [step] if the steps before it are complete. */
private fun CharacterBuilderUiState.withStep(step: BuilderStep): CharacterBuilderUiState =
    if (isReachable(step)) copy(step = step) else this

/** Skills come from the class, so a new class starts with none picked. */
private fun CharacterBuilderUiState.withClass(index: String): CharacterBuilderUiState =
    if (selectedClass == index) this else copy(selectedClass = index, skills = emptySet())

/** A skill the background gives is no longer a class pick. */
private fun CharacterBuilderUiState.withBackground(index: String): CharacterBuilderUiState {
    val given = backgroundDetails[index]?.valueOrNull()?.skills.orEmpty()
    return copy(selectedBackground = index, skills = skills - given)
}

/** A new method starts again from its initial scores. */
private fun CharacterBuilderUiState.withMethod(method: ScoreMethod): CharacterBuilderUiState =
    if (this.method == method) this else copy(method = method, scores = AbilityScoreRules.initialScores(method))

private fun CharacterBuilderUiState.withStandardScore(ability: Ability, value: Int): CharacterBuilderUiState =
    if (method != ScoreMethod.StandardArray) {
        this
    } else {
        copy(scores = AbilityScoreRules.assignStandard(scores = scores, ability = ability, value = value))
    }

private fun CharacterBuilderUiState.withScoreChange(ability: Ability, delta: Int): CharacterBuilderUiState =
    copy(scores = AbilityScoreRules.adjust(method = method, scores = scores, ability = ability, delta = delta))

/** Picks or unpicks [skill], when the class offers it and there is still room for it. */
private fun CharacterBuilderUiState.withSkillToggled(skill: Skill): CharacterBuilderUiState {
    val chosenClass = characterClass.valueOrNull()
    val choosable = chosenClass != null &&
        skill in SkillRules.choosable(characterClass = chosenClass, background = background.valueOrNull())
    return when {
        chosenClass == null -> this
        skill in skills -> copy(skills = skills - skill)
        !choosable || skills.size >= skillsRequired -> this
        else -> copy(skills = skills + skill)
    }
}

/**
 * The multi-step character builder. Option lists load at start, and as soon as a list is in, the
 * details of every option in it load too (bonuses, hit die, skill choices), so each row can show
 * them and picking is instant. Picking a race, class or background moves to the next step; any
 * step can be opened from the step list once the steps before it are complete. Every rule lives in
 * the domain (`AbilityScoreRules`, `SkillRules`); this class only keeps the choices and the step.
 */
class CharacterBuilderViewModel(
    private val getCharacterOptions: GetCharacterOptionsUseCase,
    getRaceOption: GetRaceOptionUseCase,
    getClassOption: GetClassOptionUseCase,
    getBackgroundOption: GetBackgroundOptionUseCase,
    private val saveCharacter: SaveCharacterUseCase,
) : ViewModel() {

    private val mutableState = MutableStateFlow(CharacterBuilderUiState())
    val state: StateFlow<CharacterBuilderUiState> = mutableState.asStateFlow()

    private val detailLimit = Semaphore(MAX_PARALLEL_DETAILS)

    private var advanceJob: Job? = null

    // When the picked option's details arrive after the pick, the builder moves on then.
    private val raceDetails = DetailLoader(
        step = BuilderStep.Race,
        selected = { it.selectedRace },
        read = { it.raceDetails },
        write = { copy(raceDetails = it) },
        fetch = { getRaceOption(it) },
    )
    private val classDetails = DetailLoader(
        step = BuilderStep.Class,
        selected = { it.selectedClass },
        read = { it.classDetails },
        write = { copy(classDetails = it) },
        fetch = { getClassOption(it) },
    )
    private val backgroundDetails = DetailLoader(
        step = BuilderStep.Background,
        selected = { it.selectedBackground },
        read = { it.backgroundDetails },
        write = { copy(backgroundDetails = it) },
        fetch = { getBackgroundOption(it) },
        // A skill the picked background gives is no longer a class pick.
        onLoaded = { index, background ->
            if (selectedBackground == index) copy(skills = skills - background.skills) else this
        },
    )

    init {
        loadLists()
    }

    fun onAction(action: CharacterBuilderAction) {
        when (action) {
            is CharacterBuilderAction.StepSelected -> {
                advanceJob?.cancel()
                mutableState.update { it.withStep(action.step) }
            }

            is CharacterBuilderAction.RacePicked -> {
                mutableState.update { it.copy(selectedRace = action.index) }
                raceDetails.pick(action.index)
            }

            is CharacterBuilderAction.ClassPicked -> {
                mutableState.update { it.withClass(action.index) }
                classDetails.pick(action.index)
            }

            is CharacterBuilderAction.BackgroundPicked -> {
                mutableState.update { it.withBackground(action.index) }
                backgroundDetails.pick(action.index)
            }

            is CharacterBuilderAction.MethodSelected -> mutableState.update { it.withMethod(action.method) }

            is CharacterBuilderAction.ScoreAssigned -> mutableState.update {
                it.withStandardScore(ability = action.ability, value = action.value)
            }

            is CharacterBuilderAction.ScoreChanged -> mutableState.update {
                it.withScoreChange(ability = action.ability, delta = action.delta)
            }

            is CharacterBuilderAction.SkillToggled -> mutableState.update { it.withSkillToggled(action.skill) }

            is CharacterBuilderAction.NameChanged -> mutableState.update { it.copy(name = action.name) }

            CharacterBuilderAction.Save -> save()

            CharacterBuilderAction.Retry -> retry()
        }
    }

    private fun retry() {
        loadLists(onlyFailed = true)
        raceDetails.retryFailed()
        classDetails.retryFailed()
        backgroundDetails.retryFailed()
    }

    private fun loadLists(onlyFailed: Boolean = false) {
        val state = mutableState.value
        if (!onlyFailed || state.races is OptionList.Failed) {
            loadList(
                load = { getCharacterOptions(CharacterOptionKind.Race) },
                details = raceDetails,
            ) { list -> copy(races = list) }
        }
        if (!onlyFailed || state.classes is OptionList.Failed) {
            loadList(
                load = { getCharacterOptions(CharacterOptionKind.CharacterClass) },
                details = classDetails,
            ) { list -> copy(classes = list) }
        }
        if (!onlyFailed || state.backgrounds is OptionList.Failed) {
            loadList(
                load = { getCharacterOptions(CharacterOptionKind.Background) },
                details = backgroundDetails,
            ) { list -> copy(backgrounds = list) }
        }
    }

    /** Loads a list, then the details of every option in it. */
    private fun loadList(
        load: suspend () -> DataResult<List<CharacterOptionModel>, DataError>,
        details: DetailLoader<*>,
        set: CharacterBuilderUiState.(OptionList) -> CharacterBuilderUiState,
    ) {
        mutableState.update { it.set(OptionList.Loading) }
        viewModelScope.launch {
            when (val result = load()) {
                is DataResult.Success -> {
                    mutableState.update { it.set(OptionList.Ready(result.value)) }
                    result.value.forEach { details.load(it.index) }
                }

                is DataResult.Failure -> mutableState.update { it.set(OptionList.Failed(result.error)) }
            }
        }
    }

    private fun save() {
        val state = mutableState.value
        if (!state.canSave) return
        val character = state.preview ?: return
        mutableState.update { it.copy(isSaving = true) }
        viewModelScope.launch {
            val id = saveCharacter(character)
            mutableState.update { it.copy(isSaving = false, savedId = id) }
        }
    }

    /**
     * Moves on from [step] after a short pause, if the builder is still on it and it is complete.
     * The pause shows the picked row highlighted, and keeps the tap that picked it from also
     * landing on the next step's list, which appears under the same finger.
     */
    private fun advanceSoon(step: BuilderStep) {
        if (mutableState.value.step != step) return
        advanceJob?.cancel()
        advanceJob = viewModelScope.launch {
            delay(PICK_FEEDBACK_MILLIS)
            mutableState.update { it.advancedFrom(step) }
        }
    }

    /**
     * Loads the details of one kind of option (race, class or background) into the state, each
     * index once. A failed index loads again when asked (a pick or a retry). Once the picked
     * option's details are in, the builder moves on from [step].
     */
    private inner class DetailLoader<T>(
        private val step: BuilderStep,
        private val selected: (CharacterBuilderUiState) -> String?,
        private val read: (CharacterBuilderUiState) -> Map<String, Picked<T>>,
        private val write: CharacterBuilderUiState.(Map<String, Picked<T>>) -> CharacterBuilderUiState,
        private val fetch: suspend (String) -> DataResult<T, DataError>,
        private val onLoaded: CharacterBuilderUiState.(String, T) -> CharacterBuilderUiState = { _, _ -> this },
    ) {
        /** After the user picked [index]: move on now if its details are in, else when they arrive. */
        fun pick(index: String) {
            if (read(mutableState.value)[index] is Picked.Ready) advanceSoon(step) else load(index)
        }

        fun load(index: String) {
            val current = read(mutableState.value)[index]
            if (current is Picked.Loading || current is Picked.Ready) return
            mutableState.update { it.write(read(it) + (index to Picked.Loading(index))) }
            viewModelScope.launch {
                val picked = when (val result = detailLimit.withPermit { fetch(index) }) {
                    is DataResult.Success -> Picked.Ready(index = index, value = result.value)
                    is DataResult.Failure -> Picked.Failed(index = index, error = result.error)
                }
                mutableState.update { state ->
                    val updated = state.write(read(state) + (index to picked))
                    if (picked is Picked.Ready) updated.onLoaded(index, picked.value) else updated
                }
                if (picked is Picked.Ready && selected(mutableState.value) == index) advanceSoon(step)
            }
        }

        fun retryFailed() {
            read(mutableState.value).filterValues { it is Picked.Failed }.keys.forEach(::load)
        }
    }
}
