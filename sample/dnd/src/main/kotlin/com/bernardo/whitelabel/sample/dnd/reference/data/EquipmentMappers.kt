package com.bernardo.whitelabel.sample.dnd.reference.data

import com.bernardo.whitelabel.sample.dnd.reference.domain.FactLabel
import com.bernardo.whitelabel.sample.dnd.reference.domain.ReferenceDocumentModel
import com.bernardo.whitelabel.sample.dnd.reference.domain.ReferenceFactModel
import com.bernardo.whitelabel.sample.dnd.reference.domain.ReferenceKind
import com.bernardo.whitelabel.sample.dnd.reference.domain.SectionTitle

internal fun EquipmentResponse.toDocument(): ReferenceDocumentModel = ReferenceDocumentModel(
    kind = ReferenceKind.Equipment,
    index = index,
    name = name,
    facts = listOfNotNull(
        category?.let { ReferenceFactModel(label = FactLabel.Category, value = it.name) },
        categoryRange?.let { ReferenceFactModel(label = FactLabel.WeaponType, value = it) },
        cost?.let {
            ReferenceFactModel(label = FactLabel.Cost, value = "${formatNumber(it.quantity)} ${it.unit}")
        },
        weight?.takeIf { it > 0 }?.let {
            ReferenceFactModel(label = FactLabel.Weight, value = "${formatNumber(it)} lb")
        },
        damage?.let { ReferenceFactModel(label = FactLabel.Damage, value = it.describe()) },
        twoHandedDamage?.let { ReferenceFactModel(label = FactLabel.TwoHandedDamage, value = it.describe()) },
        range?.describe()?.let { ReferenceFactModel(label = FactLabel.Range, value = it) },
        armorClass?.let { ReferenceFactModel(label = FactLabel.ArmorClass, value = it.describe()) },
        properties.names().takeIf { it.isNotEmpty() }
            ?.let { ReferenceFactModel(label = FactLabel.Properties, value = it) },
    ),
    sections = buildList {
        section(title = SectionTitle.Description, paragraphs = desc)
        section(title = SectionTitle.Contents, paragraphs = contents.map { "${it.quantity} × ${it.item.name}" })
    },
)

private fun DamageResponse.describe(): String = listOfNotNull(dice, type?.name).joinToString(" ")

private fun RangeResponse.describe(): String? = when {
    normal != null && long != null -> "$normal/$long ft."
    normal != null -> "$normal ft."
    else -> null
}

private fun ArmorClassInfoResponse.describe(): String {
    val dex = when {
        !dexBonus -> ""
        maxBonus != null -> " + Dex (max $maxBonus)"
        else -> " + Dex"
    }
    return "$base$dex"
}

/** `15.0` as `15`, `2.5` as `2.5`. */
private fun formatNumber(value: Double): String =
    if (value % 1.0 == 0.0) value.toLong().toString() else value.toString()
