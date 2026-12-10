package com.bernardo.whitelabel.sample.dnd.theme

import com.bernardo.whitelabel.core.brand.BrandConfig

/** [BrandConfig] extended with the feature flags specific to the D&D sample. */
interface DndBrandConfig : BrandConfig {
    /** Which parts of the D&D sample this brand ships. Everything is on unless a brand turns it off. */
    val features: DndFeatures get() = DndFeatures()
}

/**
 * Which top-level parts of the D&D sample a brand ships. The app builds its navigation from these
 * flags, so enabling or disabling a feature never touches feature code.
 */
data class DndFeatures(
    val bestiary: Boolean = true,
    val spellbook: Boolean = true,
    val reference: Boolean = true,
    val characters: Boolean = true,
    /** The encounter builder, opened from a button on the bestiary screen (so it needs [bestiary]). */
    val encounters: Boolean = true,
    val favorites: Boolean = true,
    val settings: Boolean = true,
)
