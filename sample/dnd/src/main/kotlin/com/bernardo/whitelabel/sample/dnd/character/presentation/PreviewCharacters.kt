package com.bernardo.whitelabel.sample.dnd.character.presentation

import com.bernardo.whitelabel.sample.dnd.character.domain.AbilityScoreRules
import com.bernardo.whitelabel.sample.dnd.character.domain.BackgroundOption
import com.bernardo.whitelabel.sample.dnd.character.domain.Character
import com.bernardo.whitelabel.sample.dnd.character.domain.CharacterOption
import com.bernardo.whitelabel.sample.dnd.character.domain.CharacterOrigin
import com.bernardo.whitelabel.sample.dnd.character.domain.ClassOption
import com.bernardo.whitelabel.sample.dnd.character.domain.EquipmentItem
import com.bernardo.whitelabel.sample.dnd.character.domain.RaceOption
import com.bernardo.whitelabel.sample.dnd.character.domain.ScoreMethod
import com.bernardo.whitelabel.sample.dnd.character.domain.Skill
import com.bernardo.whitelabel.sample.dnd.character.domain.buildCharacter
import com.bernardo.whitelabel.sample.dnd.common.domain.Ability

/** Hardcoded sample data for previews and tests (never a ViewModel or Koin). */
internal object PreviewCharacters {
    val races = listOf(
        CharacterOption(index = "dwarf", name = "Dwarf"),
        CharacterOption(index = "elf", name = "Elf"),
        CharacterOption(index = "halfling", name = "Halfling"),
    )
    val classes = listOf(
        CharacterOption(index = "fighter", name = "Fighter"),
        CharacterOption(index = "wizard", name = "Wizard"),
    )
    val backgrounds = listOf(CharacterOption(index = "acolyte", name = "Acolyte"))

    val elf = RaceOption(
        option = CharacterOption(index = "elf", name = "Elf"),
        speed = 30,
        abilityBonuses = mapOf(Ability.Dexterity to 2),
    )

    val dwarf = RaceOption(
        option = CharacterOption(index = "dwarf", name = "Dwarf"),
        speed = 25,
        abilityBonuses = mapOf(Ability.Constitution to 2),
    )

    /** Dwarf and elf loaded, halfling still loading. */
    val raceDetails: Map<String, Picked<RaceOption>> = mapOf(
        "dwarf" to Picked.Ready(index = "dwarf", value = dwarf),
        "elf" to Picked.Ready(index = "elf", value = elf),
        "halfling" to Picked.Loading("halfling"),
    )

    val wizard = ClassOption(
        option = CharacterOption(index = "wizard", name = "Wizard"),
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
        equipment = listOf(EquipmentItem("Spellbook")),
        equipmentChoices = listOf("(a) a quarterstaff or (b) a dagger", "(a) a component pouch or (b) an arcane focus"),
    )

    val acolyte = BackgroundOption(
        option = CharacterOption(index = "acolyte", name = "Acolyte"),
        skills = setOf(Skill.Insight, Skill.Religion),
        equipment = listOf(EquipmentItem("Clothes, common"), EquipmentItem("Pouch")),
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

    val elara: Character = buildCharacter(
        name = "Elara",
        origin = CharacterOrigin(
            race = elf,
            characterClass = wizard,
            background = acolyte,
        ),
        method = ScoreMethod.StandardArray,
        baseScores = wizardScores,
        chosenSkills = setOf(Skill.Arcana, Skill.History),
    ).copy(id = 1)

    val brom: Character = elara.copy(
        id = 2,
        name = "Brom",
        race = CharacterOption(index = "dwarf", name = "Dwarf"),
        characterClass = CharacterOption(index = "fighter", name = "Fighter"),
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
