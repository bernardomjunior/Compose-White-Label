package com.bernardo.whitelabel.sample.dnd.character.presentation

import com.bernardo.whitelabel.sample.dnd.character.domain.AbilityScoreRules
import com.bernardo.whitelabel.sample.dnd.character.domain.BackgroundOptionModel
import com.bernardo.whitelabel.sample.dnd.character.domain.CharacterModel
import com.bernardo.whitelabel.sample.dnd.character.domain.CharacterOptionModel
import com.bernardo.whitelabel.sample.dnd.character.domain.CharacterOriginModel
import com.bernardo.whitelabel.sample.dnd.character.domain.ClassOptionModel
import com.bernardo.whitelabel.sample.dnd.character.domain.EquipmentItemModel
import com.bernardo.whitelabel.sample.dnd.character.domain.RaceOptionModel
import com.bernardo.whitelabel.sample.dnd.character.domain.ScoreMethod
import com.bernardo.whitelabel.sample.dnd.character.domain.Skill
import com.bernardo.whitelabel.sample.dnd.character.domain.buildCharacter
import com.bernardo.whitelabel.sample.dnd.character.presentation.builder.BuilderStep
import com.bernardo.whitelabel.sample.dnd.character.presentation.builder.CharacterBuilderUiState
import com.bernardo.whitelabel.sample.dnd.character.presentation.builder.OptionList
import com.bernardo.whitelabel.sample.dnd.character.presentation.builder.Picked
import com.bernardo.whitelabel.sample.dnd.common.domain.Ability

/** Hardcoded sample data for previews and tests (never a ViewModel or Koin). */
internal object PreviewCharacters {
    val races = listOf(
        CharacterOptionModel(index = "dwarf", name = "Dwarf"),
        CharacterOptionModel(index = "elf", name = "Elf"),
        CharacterOptionModel(index = "halfling", name = "Halfling"),
    )
    val classes = listOf(
        CharacterOptionModel(index = "fighter", name = "Fighter"),
        CharacterOptionModel(index = "wizard", name = "Wizard"),
    )
    val backgrounds = listOf(CharacterOptionModel(index = "acolyte", name = "Acolyte"))

    val elf = RaceOptionModel(
        option = CharacterOptionModel(index = "elf", name = "Elf"),
        speed = 30,
        abilityBonuses = mapOf(Ability.Dexterity to 2),
    )

    val dwarf = RaceOptionModel(
        option = CharacterOptionModel(index = "dwarf", name = "Dwarf"),
        speed = 25,
        abilityBonuses = mapOf(Ability.Constitution to 2),
    )

    /** Dwarf and elf loaded, halfling still loading. */
    val raceDetails: Map<String, Picked<RaceOptionModel>> = mapOf(
        "dwarf" to Picked.Ready(index = "dwarf", value = dwarf),
        "elf" to Picked.Ready(index = "elf", value = elf),
        "halfling" to Picked.Loading("halfling"),
    )

    val wizard = ClassOptionModel(
        option = CharacterOptionModel(index = "wizard", name = "Wizard"),
        hitDie = 6,
        savingThrows = setOf(Ability.Intelligence, Ability.Wisdom),
        skillCount = 2,
        skillOptions = listOf(
            Skill.Arcana,
            Skill.History,
            Skill.Insight,
            Skill.Investigation,
            Skill.Medicine,
            Skill.Religion,
        ),
        equipment = listOf(EquipmentItemModel("Spellbook")),
        equipmentChoices = listOf("(a) a quarterstaff or (b) a dagger", "(a) a component pouch or (b) an arcane focus"),
    )

    val acolyte = BackgroundOptionModel(
        option = CharacterOptionModel(index = "acolyte", name = "Acolyte"),
        skills = setOf(Skill.Insight, Skill.Religion),
        equipment = listOf(EquipmentItemModel("Clothes, common"), EquipmentItemModel("Pouch")),
    )

    /** Standard array with intelligence first. */
    val wizardScores: Map<Ability, Int> = mapOf(
        Ability.Strength to 8,
        Ability.Dexterity to 14,
        Ability.Constitution to 13,
        Ability.Intelligence to 15,
        Ability.Wisdom to 12,
        Ability.Charisma to 10,
    )

    val elara: CharacterModel = buildCharacter(
        name = "Elara",
        origin = CharacterOriginModel(
            race = elf,
            characterClass = wizard,
            background = acolyte,
        ),
        method = ScoreMethod.StandardArray,
        baseScores = wizardScores,
        chosenSkills = setOf(Skill.Arcana, Skill.History),
    ).copy(id = 1)

    val brom: CharacterModel = elara.copy(
        id = 2,
        name = "Brom",
        race = CharacterOptionModel(index = "dwarf", name = "Dwarf"),
        characterClass = CharacterOptionModel(index = "fighter", name = "Fighter"),
        hitDie = 10,
        baseScores = AbilityScoreRules.initialScores(ScoreMethod.StandardArray),
    )

    /** A builder on the review step with every choice made. */
    val completeBuilder = CharacterBuilderUiState(
        step = BuilderStep.Review,
        races = OptionList.Ready(races),
        classes = OptionList.Ready(classes),
        backgrounds = OptionList.Ready(backgrounds),
        raceDetails = raceDetails,
        classDetails = mapOf("wizard" to Picked.Ready(index = "wizard", value = wizard)),
        backgroundDetails = mapOf("acolyte" to Picked.Ready(index = "acolyte", value = acolyte)),
        selectedRace = "elf",
        selectedClass = "wizard",
        selectedBackground = "acolyte",
        scores = wizardScores,
        skills = setOf(Skill.Arcana, Skill.History),
        name = "Elara",
    )
}
