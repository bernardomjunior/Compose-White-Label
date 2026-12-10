package com.bernardo.whitelabel.sample.handbook

import com.bernardo.whitelabel.core.ui.adaptive.AppDestinationKey

/** The top-level destinations of Android Handbook. [id] is saved across launches, so keep it stable. */
internal enum class HandbookDestination(override val id: String) : AppDestinationKey {
    Learn("learn"),
    Practice("practice"),
    Labs("labs"),
    Saved("saved"),
    Settings("settings"),
}
