package com.bernardo.whitelabel.sample.dnd.reference.data

import com.bernardo.whitelabel.sample.dnd.common.data.ResourceListDto
import com.bernardo.whitelabel.sample.dnd.reference.domain.FactLabel
import com.bernardo.whitelabel.sample.dnd.reference.domain.ReferenceDocument
import com.bernardo.whitelabel.sample.dnd.reference.domain.ReferenceEntry
import com.bernardo.whitelabel.sample.dnd.reference.domain.ReferenceFact
import com.bernardo.whitelabel.sample.dnd.reference.domain.ReferenceKind
import com.bernardo.whitelabel.sample.dnd.reference.domain.ReferenceSection
import com.bernardo.whitelabel.sample.dnd.reference.domain.SectionTitle

internal fun ResourceListDto.toReferenceEntries(): List<ReferenceEntry> =
    results.map { ReferenceEntry(index = it.index, name = it.name) }.sortedBy { it.name.lowercase() }

internal fun ClassDto.toDocument(): ReferenceDocument = ReferenceDocument(
    kind = ReferenceKind.Classes,
    index = index,
    name = name,
    facts = listOfNotNull(
        ReferenceFact(label = FactLabel.HitDie, value = "d$hitDie").takeIf { hitDie > 0 },
        savingThrows.names().takeIf { it.isNotEmpty() }
            ?.let { ReferenceFact(label = FactLabel.SavingThrows, value = it) },
        spellcasting?.ability?.let { ReferenceFact(label = FactLabel.SpellcastingAbility, value = it.name) },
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
            add(ReferenceSection(heading = info.name, paragraphs = info.desc))
        }
        section(title = SectionTitle.Subclasses, value = subclasses.names())
    },
)

internal fun RaceDto.toDocument(): ReferenceDocument = ReferenceDocument(
    kind = ReferenceKind.Races,
    index = index,
    name = name,
    facts = listOfNotNull(
        ReferenceFact(label = FactLabel.Speed, value = "$speed ft.").takeIf { speed > 0 },
        size?.let { ReferenceFact(label = FactLabel.Size, value = it) },
        abilityBonuses
            .joinToString { "${it.abilityScore.name} ${formatBonus(it.bonus)}" }
            .takeIf { it.isNotEmpty() }
            ?.let { ReferenceFact(label = FactLabel.AbilityBonuses, value = it) },
        languages.names().takeIf { it.isNotEmpty() }
            ?.let { ReferenceFact(label = FactLabel.Languages, value = it) },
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

internal fun EquipmentDto.toDocument(): ReferenceDocument = ReferenceDocument(
    kind = ReferenceKind.Equipment,
    index = index,
    name = name,
    facts = listOfNotNull(
        category?.let { ReferenceFact(label = FactLabel.Category, value = it.name) },
        categoryRange?.let { ReferenceFact(label = FactLabel.WeaponType, value = it) },
        cost?.let {
            ReferenceFact(label = FactLabel.Cost, value = "${formatNumber(it.quantity)} ${it.unit}")
        },
        weight?.takeIf { it > 0 }?.let {
            ReferenceFact(label = FactLabel.Weight, value = "${formatNumber(it)} lb")
        },
        damage?.let { ReferenceFact(label = FactLabel.Damage, value = it.describe()) },
        twoHandedDamage?.let { ReferenceFact(label = FactLabel.TwoHandedDamage, value = it.describe()) },
        range?.describe()?.let { ReferenceFact(label = FactLabel.Range, value = it) },
        armorClass?.let { ReferenceFact(label = FactLabel.ArmorClass, value = it.describe()) },
        properties.names().takeIf { it.isNotEmpty() }
            ?.let { ReferenceFact(label = FactLabel.Properties, value = it) },
    ),
    sections = buildList {
        section(title = SectionTitle.Description, paragraphs = desc)
        section(title = SectionTitle.Contents, paragraphs = contents.map { "${it.quantity} × ${it.item.name}" })
    },
)

internal fun ConditionDto.toDocument(): ReferenceDocument = ReferenceDocument(
    kind = ReferenceKind.Conditions,
    index = index,
    name = name,
    // The API writes each effect as a "- " bullet.
    sections = buildList {
        section(title = SectionTitle.Description, paragraphs = desc.map { "• " + it.removePrefix("- ") })
    },
)

internal fun RuleDto.toDocument(): ReferenceDocument = ReferenceDocument(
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

private fun List<com.bernardo.whitelabel.sample.dnd.common.data.ResourceRefDto>.names(): String =
    joinToString { it.name }

/** Adds a section, or nothing when there is no text to show. */
private fun MutableList<ReferenceSection>.section(title: SectionTitle, paragraphs: List<String>) {
    val text = paragraphs.filter { it.isNotBlank() }
    if (text.isNotEmpty()) add(ReferenceSection(title = title, paragraphs = text))
}

/** A single-line value as one paragraph: skipped when empty. */
private fun MutableList<ReferenceSection>.section(title: SectionTitle, value: String) {
    if (value.isNotBlank()) section(title = title, paragraphs = listOf(value))
}

private fun DamageDto.describe(): String = listOfNotNull(dice, type?.name).joinToString(" ")

private fun RangeDto.describe(): String? = when {
    normal != null && long != null -> "$normal/$long ft."
    normal != null -> "$normal ft."
    else -> null
}

private fun ArmorClassInfoDto.describe(): String {
    val dex = when {
        !dexBonus -> ""
        maxBonus != null -> " + Dex (max $maxBonus)"
        else -> " + Dex"
    }
    return "$base$dex"
}

/** `+2`, `-1`. */
private fun formatBonus(bonus: Int): String = if (bonus >= 0) "+$bonus" else bonus.toString()

/** `15.0` as `15`, `2.5` as `2.5`. */
private fun formatNumber(value: Double): String =
    if (value % 1.0 == 0.0) value.toLong().toString() else value.toString()
