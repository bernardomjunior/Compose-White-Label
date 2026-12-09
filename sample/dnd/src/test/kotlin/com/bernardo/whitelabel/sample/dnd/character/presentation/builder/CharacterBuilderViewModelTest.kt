package com.bernardo.whitelabel.sample.dnd.character.presentation.builder

import com.bernardo.whitelabel.core.common.result.DataResult
import com.bernardo.whitelabel.sample.dnd.character.domain.AbilityScoreRules
import com.bernardo.whitelabel.sample.dnd.character.domain.ScoreMethod
import com.bernardo.whitelabel.sample.dnd.character.domain.Skill
import com.bernardo.whitelabel.sample.dnd.character.domain.usecase.GetBackgroundOptionUseCase
import com.bernardo.whitelabel.sample.dnd.character.domain.usecase.GetCharacterOptionsUseCase
import com.bernardo.whitelabel.sample.dnd.character.domain.usecase.GetClassOptionUseCase
import com.bernardo.whitelabel.sample.dnd.character.domain.usecase.GetRaceOptionUseCase
import com.bernardo.whitelabel.sample.dnd.character.domain.usecase.SaveCharacterUseCase
import com.bernardo.whitelabel.sample.dnd.character.presentation.FakeCharacterOptionsRepository
import com.bernardo.whitelabel.sample.dnd.character.presentation.FakeCharacterRepository
import com.bernardo.whitelabel.sample.dnd.character.presentation.PreviewCharacters
import com.bernardo.whitelabel.sample.dnd.common.domain.Ability
import com.bernardo.whitelabel.sample.dnd.common.domain.DataError
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class CharacterBuilderViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private val options = FakeCharacterOptionsRepository()
    private val characters = FakeCharacterRepository()

    @BeforeTest
    fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private fun newViewModel() = CharacterBuilderViewModel(
        getCharacterOptions = GetCharacterOptionsUseCase(options),
        getRaceOption = GetRaceOptionUseCase(options),
        getClassOption = GetClassOptionUseCase(options),
        getBackgroundOption = GetBackgroundOptionUseCase(options),
        saveCharacter = SaveCharacterUseCase(characters),
    )

    private fun TestScope.builder(): CharacterBuilderViewModel = newViewModel().also { advanceUntilIdle() }

    /** Picks elf, wizard and acolyte (each pick moves on after a short pause), then opens skills. */
    private fun TestScope.toSkills(viewModel: CharacterBuilderViewModel) {
        pickAll(viewModel)
        viewModel.onAction(CharacterBuilderAction.StepSelected(BuilderStep.Skills))
    }

    private fun TestScope.pickAll(viewModel: CharacterBuilderViewModel) {
        viewModel.onAction(CharacterBuilderAction.RacePicked("elf"))
        advanceUntilIdle()
        viewModel.onAction(CharacterBuilderAction.ClassPicked("wizard"))
        advanceUntilIdle()
        viewModel.onAction(CharacterBuilderAction.BackgroundPicked("acolyte"))
        advanceUntilIdle()
    }

    @Test
    fun loadsTheThreeListsAtStart() = runTest(dispatcher) {
        val viewModel = newViewModel()
        assertEquals(expected = OptionList.Loading, actual = viewModel.state.value.races)

        advanceUntilIdle()

        assertEquals(expected = OptionList.Ready(PreviewCharacters.races), actual = viewModel.state.value.races)
        assertEquals(expected = OptionList.Ready(PreviewCharacters.classes), actual = viewModel.state.value.classes)
        assertEquals(
            expected = OptionList.Ready(PreviewCharacters.backgrounds),
            actual = viewModel.state.value.backgrounds,
        )
    }

    @Test
    fun everyOptionsDetailsLoadWithTheListsSoEachRowCanShowThem() = runTest(dispatcher) {
        val viewModel = builder()

        val state = viewModel.state.value
        assertEquals(expected = setOf("dwarf", "elf", "halfling"), actual = state.raceDetails.keys)
        assertTrue(state.raceDetails.values.all { it is Picked.Ready })
        assertEquals(
            expected = Picked.Ready(index = "wizard", value = PreviewCharacters.wizard),
            actual = state.classDetails["wizard"],
        )
        assertEquals(
            expected = Picked.Ready(index = "acolyte", value = PreviewCharacters.acolyte),
            actual = state.backgroundDetails["acolyte"],
        )
        assertEquals(expected = Picked.None, actual = state.race)
    }

    @Test
    fun pickingAnOptionMovesToTheNextStepAfterAShortPause() = runTest(dispatcher) {
        val viewModel = builder()

        viewModel.onAction(CharacterBuilderAction.RacePicked("elf"))
        // The picked row stays on screen briefly, so the tap cannot land on the next list too.
        assertEquals(expected = BuilderStep.Race, actual = viewModel.state.value.step)
        advanceTimeBy(299)
        assertEquals(expected = BuilderStep.Race, actual = viewModel.state.value.step)
        advanceUntilIdle()
        assertEquals(expected = BuilderStep.Class, actual = viewModel.state.value.step)

        viewModel.onAction(CharacterBuilderAction.ClassPicked("wizard"))
        advanceUntilIdle()
        assertEquals(expected = BuilderStep.Background, actual = viewModel.state.value.step)
        viewModel.onAction(CharacterBuilderAction.BackgroundPicked("acolyte"))
        advanceUntilIdle()
        assertEquals(expected = BuilderStep.Abilities, actual = viewModel.state.value.step)
    }

    @Test
    fun openingAnotherStepDuringThePauseCancelsTheMove() = runTest(dispatcher) {
        val viewModel = builder()
        pickAll(viewModel)
        viewModel.onAction(CharacterBuilderAction.StepSelected(BuilderStep.Race))

        viewModel.onAction(CharacterBuilderAction.RacePicked("dwarf"))
        viewModel.onAction(CharacterBuilderAction.StepSelected(BuilderStep.Abilities))
        advanceUntilIdle()

        assertEquals(expected = BuilderStep.Abilities, actual = viewModel.state.value.step)
    }

    @Test
    fun aPickWhoseDetailsAreStillLoadingMovesOnWhenTheyArrive() = runTest(dispatcher) {
        // Picked before the list (and so the details) has loaded.
        val viewModel = newViewModel()

        viewModel.onAction(CharacterBuilderAction.RacePicked("elf"))
        assertEquals(expected = Picked.Loading("elf"), actual = viewModel.state.value.race)
        assertEquals(expected = BuilderStep.Race, actual = viewModel.state.value.step)

        advanceUntilIdle()
        assertEquals(
            expected = Picked.Ready(index = "elf", value = PreviewCharacters.elf),
            actual = viewModel.state.value.race,
        )
        assertEquals(expected = BuilderStep.Class, actual = viewModel.state.value.step)
    }

    @Test
    fun stepsOpenOnlyOnceEveryStepBeforeThemIsComplete() = runTest(dispatcher) {
        val viewModel = builder()
        assertTrue(viewModel.state.value.isReachable(BuilderStep.Race))
        assertFalse(viewModel.state.value.isReachable(BuilderStep.Class))

        viewModel.onAction(CharacterBuilderAction.StepSelected(BuilderStep.Background))
        assertEquals(expected = BuilderStep.Race, actual = viewModel.state.value.step)

        pickAll(viewModel)
        // Abilities start valid (standard array), skills do not: review stays locked.
        assertTrue(viewModel.state.value.isReachable(BuilderStep.Skills))
        assertFalse(viewModel.state.value.isReachable(BuilderStep.Review))

        // Going back to an earlier step is always allowed, and a pick there does not jump ahead.
        viewModel.onAction(CharacterBuilderAction.StepSelected(BuilderStep.Race))
        assertEquals(expected = BuilderStep.Race, actual = viewModel.state.value.step)
        viewModel.onAction(CharacterBuilderAction.StepSelected(BuilderStep.Review))
        assertEquals(expected = BuilderStep.Race, actual = viewModel.state.value.step)
    }

    @Test
    fun pickingUsesTheLoadedDetailsWithoutAnotherRequest() = runTest(dispatcher) {
        val viewModel = builder()

        viewModel.onAction(CharacterBuilderAction.RacePicked("elf"))
        assertEquals(
            expected = Picked.Ready(index = "elf", value = PreviewCharacters.elf),
            actual = viewModel.state.value.race,
        )
        viewModel.onAction(CharacterBuilderAction.RacePicked("dwarf"))
        viewModel.onAction(CharacterBuilderAction.RacePicked("elf"))
        advanceUntilIdle()

        assertEquals(expected = 1, actual = options.requested.count { it == "race/elf" })
        assertEquals(expected = 1, actual = options.requested.count { it == "race/dwarf" })
    }

    @Test
    fun pickingAnOptionWhoseDetailsFailedTriesAgain() = runTest(dispatcher) {
        options.raceDetails["elf"] = mutableListOf(DataResult.Failure(DataError.Network))
        val viewModel = builder()
        assertEquals(
            expected = Picked.Failed(index = "elf", error = DataError.Network),
            actual = viewModel.state.value.raceDetails["elf"],
        )

        viewModel.onAction(CharacterBuilderAction.RacePicked("elf"))
        advanceUntilIdle()

        assertEquals(
            expected = Picked.Ready(index = "elf", value = PreviewCharacters.elf),
            actual = viewModel.state.value.race,
        )
        assertEquals(expected = 2, actual = options.requested.count { it == "race/elf" })
    }

    @Test
    fun changingTheMethodResetsTheScores() = runTest(dispatcher) {
        val viewModel = builder()

        viewModel.onAction(CharacterBuilderAction.MethodSelected(ScoreMethod.PointBuy))
        assertEquals(
            expected = AbilityScoreRules.initialScores(ScoreMethod.PointBuy),
            actual = viewModel.state.value.scores,
        )
        assertEquals(expected = 27, actual = viewModel.state.value.pointsLeft)

        viewModel.onAction(CharacterBuilderAction.ScoreChanged(ability = Ability.Strength, delta = +1))
        assertEquals(expected = 9, actual = viewModel.state.value.scores[Ability.Strength])
        assertEquals(expected = 26, actual = viewModel.state.value.pointsLeft)

        // Standard array assignments are ignored outside the standard array.
        viewModel.onAction(CharacterBuilderAction.ScoreAssigned(ability = Ability.Strength, value = 15))
        assertEquals(expected = 9, actual = viewModel.state.value.scores[Ability.Strength])

        viewModel.onAction(CharacterBuilderAction.MethodSelected(ScoreMethod.StandardArray))
        assertNull(viewModel.state.value.pointsLeft)
        viewModel.onAction(CharacterBuilderAction.ScoreAssigned(ability = Ability.Charisma, value = 15))
        assertEquals(expected = 15, actual = viewModel.state.value.scores[Ability.Charisma])
        assertEquals(expected = 8, actual = viewModel.state.value.scores[Ability.Strength])
    }

    @Test
    fun skillsAreCappedAndBackgroundSkillsCannotBePicked() = runTest(dispatcher) {
        val viewModel = builder()
        toSkills(viewModel)
        assertEquals(expected = BuilderStep.Skills, actual = viewModel.state.value.step)
        assertEquals(expected = 2, actual = viewModel.state.value.skillsRequired)

        viewModel.onAction(CharacterBuilderAction.SkillToggled(Skill.Insight)) // from the background
        viewModel.onAction(CharacterBuilderAction.SkillToggled(Skill.Stealth)) // not a wizard skill
        viewModel.onAction(CharacterBuilderAction.SkillToggled(Skill.Arcana))
        viewModel.onAction(CharacterBuilderAction.SkillToggled(Skill.History))
        viewModel.onAction(CharacterBuilderAction.SkillToggled(Skill.Medicine)) // over the cap
        assertEquals(expected = setOf(Skill.Arcana, Skill.History), actual = viewModel.state.value.skills)
        assertTrue(viewModel.state.value.isReachable(BuilderStep.Review))

        viewModel.onAction(CharacterBuilderAction.SkillToggled(Skill.History))
        assertEquals(expected = setOf(Skill.Arcana), actual = viewModel.state.value.skills)
        assertFalse(viewModel.state.value.isReachable(BuilderStep.Review))
    }

    @Test
    fun anotherClassClearsTheSkillsAndABackgroundDropsTheSkillsItGives() = runTest(dispatcher) {
        val viewModel = builder()
        toSkills(viewModel)
        viewModel.onAction(CharacterBuilderAction.SkillToggled(Skill.Arcana))

        viewModel.onAction(CharacterBuilderAction.ClassPicked("fighter"))
        assertEquals(expected = emptySet(), actual = viewModel.state.value.skills)
        advanceUntilIdle()

        // A background that gives Arcana removes it from the class picks.
        options.backgroundDetails["sage"] = mutableListOf(
            DataResult.Success(PreviewCharacters.acolyte.copy(skills = setOf(Skill.Arcana))),
        )
        viewModel.onAction(CharacterBuilderAction.SkillToggled(Skill.Arcana))
        viewModel.onAction(CharacterBuilderAction.BackgroundPicked("sage"))
        advanceUntilIdle()
        assertEquals(expected = emptySet(), actual = viewModel.state.value.skills)
    }

    @Test
    fun savingStoresTheCharacterAndReportsItsId() = runTest(dispatcher) {
        val viewModel = builder()
        toSkills(viewModel)
        viewModel.onAction(CharacterBuilderAction.SkillToggled(Skill.Arcana))
        viewModel.onAction(CharacterBuilderAction.SkillToggled(Skill.History))
        viewModel.onAction(CharacterBuilderAction.StepSelected(BuilderStep.Review))
        assertEquals(expected = BuilderStep.Review, actual = viewModel.state.value.step)
        assertFalse(viewModel.state.value.canSave) // no name yet

        viewModel.onAction(CharacterBuilderAction.NameChanged("  Elara "))
        assertTrue(viewModel.state.value.canSave)
        viewModel.onAction(CharacterBuilderAction.Save)
        advanceUntilIdle()

        val saved = characters.characters.value.single()
        assertEquals(expected = "Elara", actual = saved.name)
        assertEquals(
            expected = setOf(Skill.Arcana, Skill.History, Skill.Insight, Skill.Religion),
            actual = saved.skills,
        )
        assertEquals(expected = saved.id, actual = viewModel.state.value.savedId)
        assertFalse(viewModel.state.value.canSave)

        viewModel.onAction(CharacterBuilderAction.Save)
        advanceUntilIdle()
        assertEquals(expected = 1, actual = characters.characters.value.size)
    }

    @Test
    fun retryReloadsOnlyWhatFailed() = runTest(dispatcher) {
        options.classes += DataResult.Failure(DataError.Network)
        options.raceDetails["halfling"] = mutableListOf(DataResult.Failure(DataError.Network))
        val viewModel = builder()
        assertIs<OptionList.Failed>(viewModel.state.value.classes)
        assertTrue(viewModel.state.value.classDetails.isEmpty())
        assertEquals(
            expected = Picked.Failed(index = "halfling", error = DataError.Network),
            actual = viewModel.state.value.raceDetails["halfling"],
        )

        viewModel.onAction(CharacterBuilderAction.Retry)
        advanceUntilIdle()

        assertEquals(expected = OptionList.Ready(PreviewCharacters.classes), actual = viewModel.state.value.classes)
        assertEquals(expected = setOf("fighter", "wizard"), actual = viewModel.state.value.classDetails.keys)
        assertIs<Picked.Ready<*>>(viewModel.state.value.raceDetails["halfling"])
        assertEquals(expected = 1, actual = options.requested.count { it == "races" })
        assertEquals(expected = 2, actual = options.requested.count { it == "classes" })
        assertEquals(expected = 1, actual = options.requested.count { it == "race/elf" })
        assertEquals(expected = 2, actual = options.requested.count { it == "race/halfling" })
    }
}
