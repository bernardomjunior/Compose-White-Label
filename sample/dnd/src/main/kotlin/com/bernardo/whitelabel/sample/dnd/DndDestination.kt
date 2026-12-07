package com.bernardo.whitelabel.sample.dnd

import com.bernardo.whitelabel.core.ui.adaptive.AppDestinationKey

/** The top-level destinations of the sample. [id] is what the shell saves, so keep it stable. */
internal enum class DndDestination(override val id: String) : AppDestinationKey {
    Characters("characters"),
    Bestiary("bestiary"),
    Spellbook("spellbook"),
    Reference("reference"),
    Favorites("favorites"),
    Settings("settings"),
}
