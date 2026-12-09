package com.bernardo.whitelabel.sample.dnd.reference.presentation

import com.bernardo.whitelabel.sample.dnd.reference.domain.FactLabel
import com.bernardo.whitelabel.sample.dnd.reference.domain.ReferenceDocumentModel
import com.bernardo.whitelabel.sample.dnd.reference.domain.ReferenceEntryModel
import com.bernardo.whitelabel.sample.dnd.reference.domain.ReferenceFactModel
import com.bernardo.whitelabel.sample.dnd.reference.domain.ReferenceKind
import com.bernardo.whitelabel.sample.dnd.reference.domain.ReferenceSectionModel
import com.bernardo.whitelabel.sample.dnd.reference.domain.SectionTitle

/** Hardcoded sample data for previews and tests only. */
internal object PreviewReference {

    val classes = listOf(
        ReferenceEntryModel(index = "barbarian", name = "Barbarian"),
        ReferenceEntryModel(index = "bard", name = "Bard"),
        ReferenceEntryModel(index = "wizard", name = "Wizard"),
    )

    val wizard = ReferenceDocumentModel(
        kind = ReferenceKind.Classes,
        index = "wizard",
        name = "Wizard",
        facts = listOf(
            ReferenceFactModel(label = FactLabel.HitDie, value = "d6"),
            ReferenceFactModel(label = FactLabel.SavingThrows, value = "INT, WIS"),
            ReferenceFactModel(label = FactLabel.SpellcastingAbility, value = "INT"),
        ),
        sections = listOf(
            ReferenceSectionModel(
                title = SectionTitle.Proficiencies,
                paragraphs = listOf("Daggers, Darts, Slings, Quarterstaffs"),
            ),
            ReferenceSectionModel(
                title = SectionTitle.StartingEquipment,
                paragraphs = listOf("1 × Spellbook", "(a) a quarterstaff or (b) a dagger"),
            ),
            ReferenceSectionModel(
                heading = "Cantrips",
                paragraphs = listOf("At 1st level, you know three cantrips of your choice from the wizard spell list."),
            ),
        ),
    )
}
