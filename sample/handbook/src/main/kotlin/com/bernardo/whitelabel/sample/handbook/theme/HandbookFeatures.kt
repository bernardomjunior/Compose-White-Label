package com.bernardo.whitelabel.sample.handbook.theme

import com.bernardo.whitelabel.core.brand.BrandConfig

/** [BrandConfig] extended with the feature flags specific to Android Handbook. */
interface HandbookBrandConfig : BrandConfig {
    /** Which top-level sections this brand ships. Everything is on unless turned off. */
    val features: HandbookFeatures get() = HandbookFeatures()
}

/**
 * Which top-level sections of Android Handbook a brand ships. Navigation is built from these flags
 * so enabling or disabling a section never touches feature code.
 */
data class HandbookFeatures(
    val learn: Boolean = true,
    val practice: Boolean = true,
    val labs: Boolean = true,
    val saved: Boolean = true,
    val settings: Boolean = true,
)
