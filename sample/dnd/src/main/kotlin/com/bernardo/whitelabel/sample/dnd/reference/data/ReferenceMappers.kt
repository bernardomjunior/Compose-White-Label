package com.bernardo.whitelabel.sample.dnd.reference.data

import com.bernardo.whitelabel.sample.dnd.common.data.remote.ResourceListResponse
import com.bernardo.whitelabel.sample.dnd.common.data.remote.ResourceRefResponse
import com.bernardo.whitelabel.sample.dnd.reference.domain.FactLabel
import com.bernardo.whitelabel.sample.dnd.reference.domain.ReferenceDocumentModel
import com.bernardo.whitelabel.sample.dnd.reference.domain.ReferenceEntryModel
import com.bernardo.whitelabel.sample.dnd.reference.domain.ReferenceFactModel
import com.bernardo.whitelabel.sample.dnd.reference.domain.ReferenceKind
import com.bernardo.whitelabel.sample.dnd.reference.domain.ReferenceSectionModel
import com.bernardo.whitelabel.sample.dnd.reference.domain.SectionTitle

internal fun ResourceListResponse.toReferenceEntries(): List<ReferenceEntryModel> =
    results.map { ReferenceEntryModel(index = it.index, name = it.name) }.sortedBy { it.name.lowercase() }

internal fun ClassResponse.toDocument(): ReferenceDocumentModel = ReferenceDocumentModel(
    kind = ReferenceKind.Classes,
    index = index,
    name = name,
    facts = listOfNotNull(
        ReferenceFactModel(label = FactLabel.HitDie, value = "d$hitDie").takeIf { hitDie > 0 },
        savingThrows.names().takeIf { it.isNotEmpty() }
            ?.let { ReferenceFactModel(label = FactLabel.SavingThrows, value = it) },
        spellcasting?.ability?.let { ReferenceFactModel(label = FactLabel.SpellcastingAbility, value = it.name) },
    ),
    sections = buildList {
        section(title = SectionTitle.Proficiencies, value = proficiencies.names())
        section(title = SectionTitle.SkillChoices, paragraphs = proficiencyChoices.map { it.desc })
        section(
            title = SectionTitle.StartingEquipment,
            paragraphs = startingEquipment.map { "${it.quantity} × ${it.equipment.name}" } +
                startingEquipmentOptions.map { it.desc },
        )
        // Each spellcasting rule keeps the heading the API gives it ("Cantrips", "Spellbook", ...).
        spellcasting?.info?.forEach { info ->
            add(ReferenceSectionModel(heading = info.name, paragraphs = info.desc))
        }
        section(title = SectionTitle.Subclasses, value = subclasses.names())
    },
)

internal fun RaceResponse.toDocument(): ReferenceDocumentModel = ReferenceDocumentModel(
    kind = ReferenceKind.Races,
    index = index,
    name = name,
    facts = listOfNotNull(
        ReferenceFactModel(label = FactLabel.Speed, value = "$speed ft.").takeIf { speed > 0 },
        size?.let { ReferenceFactModel(label = FactLabel.Size, value = it) },
        abilityBonuses
            .joinToString { "${it.abilityScore.name} ${formatBonus(it.bonus)}" }
            .takeIf { it.isNotEmpty() }
            ?.let { ReferenceFactModel(label = FactLabel.AbilityBonuses, value = it) },
        languages.names().takeIf { it.isNotEmpty() }
            ?.let { ReferenceFactModel(label = FactLabel.Languages, value = it) },
    ),
    sections = buildList {
        section(title = SectionTitle.Age, paragraphs = listOfNotNull(age))
        section(title = SectionTitle.Alignment, paragraphs = listOfNotNull(alignment))
        section(title = SectionTitle.SizeDetails, paragraphs = listOfNotNull(sizeDescription))
        section(title = SectionTitle.LanguageDetails, paragraphs = listOfNotNull(languageDescription))
        section(title = SectionTitle.Traits, value = traits.names())
        section(title = SectionTitle.Subraces, value = subraces.names())
    },
)

internal fun ConditionResponse.toDocument(): ReferenceDocumentModel = ReferenceDocumentModel(
    kind = ReferenceKind.Conditions,
    index = index,
    name = name,
    // The API writes each effect as a "- " bullet.
    sections = buildList {
        section(title = SectionTitle.Description, paragraphs = desc.map { "• " + it.removePrefix("- ") })
    },
)

internal fun RuleResponse.toDocument(): ReferenceDocumentModel = ReferenceDocumentModel(
    kind = ReferenceKind.Rules,
    index = index,
    name = name,
    subtitle = parent?.name,
    sections = buildList {
        // Paragraphs are split on blank lines, and the API's markdown bold marks are dropped.
        section(
            title = SectionTitle.Description,
            paragraphs = desc.orEmpty().split("\n\n").map { it.replace(oldValue = "**", newValue = "").trim() },
        )
        section(title = SectionTitle.SubRules, value = children.names())
    },
)

internal fun List<ResourceRefResponse>.names(): String = joinToString { it.name }

/** Adds a section, or nothing when there is no text to show. */
internal fun MutableList<ReferenceSectionModel>.section(title: SectionTitle, paragraphs: List<String>) {
    val text = paragraphs.filter { it.isNotBlank() }
    if (text.isNotEmpty()) add(ReferenceSectionModel(title = title, paragraphs = text))
}

/** A single-line value as one paragraph: skipped when empty. */
internal fun MutableList<ReferenceSectionModel>.section(title: SectionTitle, value: String) {
    if (value.isNotBlank()) section(title = title, paragraphs = listOf(value))
}

/** `+2`, `-1`. */
private fun formatBonus(bonus: Int): String = if (bonus >= 0) "+$bonus" else bonus.toString()
