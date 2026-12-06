package com.bernardo.whitelabel.sample.dnd.reference.presentation

import com.bernardo.whitelabel.sample.dnd.reference.domain.FactLabel
import com.bernardo.whitelabel.sample.dnd.reference.domain.ReferenceDocument
import com.bernardo.whitelabel.sample.dnd.reference.domain.ReferenceEntry
import com.bernardo.whitelabel.sample.dnd.reference.domain.ReferenceFact
import com.bernardo.whitelabel.sample.dnd.reference.domain.ReferenceKind
import com.bernardo.whitelabel.sample.dnd.reference.domain.ReferenceSection
import com.bernardo.whitelabel.sample.dnd.reference.domain.SectionTitle

/** Hardcoded sample data for previews and tests only. */
internal object PreviewReference {

    val classes = listOf(
        ReferenceEntry(index = "barbarian", name = "Barbarian"),
        ReferenceEntry(index = "bard", name = "Bard"),
        ReferenceEntry(index = "wizard", name = "Wizard"),
    )

    val wizard = ReferenceDocument(
        kind = ReferenceKind.Classes,
        index = "wizard",
        name = "Wizard",
        facts = listOf(
            ReferenceFact(label = FactLabel.HitDie, value = "d6"),
            ReferenceFact(label = FactLabel.SavingThrows, value = "INT, WIS"),
            ReferenceFact(label = FactLabel.SpellcastingAbility, value = "INT"),
        ),
        sections = listOf(
            ReferenceSection(
                title = SectionTitle.Proficiencies,
                paragraphs = listOf("Daggers, Darts, Slings, Quarterstaffs"),
            ),
            ReferenceSection(
                title = SectionTitle.StartingEquipment,
                paragraphs = listOf("1 × Spellbook", "(a) a quarterstaff or (b) a dagger"),
            ),
            ReferenceSection(
                heading = "Cantrips",
                paragraphs = listOf("At 1st level, you know three cantrips of your choice from the wizard spell list."),
            ),
        ),
    )
}
