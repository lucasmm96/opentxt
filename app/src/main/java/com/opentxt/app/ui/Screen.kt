package com.opentxt.app.ui

/**
 * One entry in the app's back stack.
 *
 * There is no navigation library here on purpose: the whole app is a handful of
 * screens with no arguments to carry between them, so [OpentxtApp] keeps a plain
 * list of these instead.
 *
 * [key] is how a screen survives process death — see the saver in `OpentxtApp`.
 */
sealed interface Screen {
    val key: String

    /** The home screen: new document, open file, recent files, settings. */
    data object Start : Screen {
        override val key = "start"
    }

    data object Editor : Screen {
        override val key = "editor"
    }

    data object Settings : Screen {
        override val key = "settings"
    }

    data object Privacy : Screen {
        override val key = "privacy"
    }

    data object Changelog : Screen {
        override val key = "changelog"
    }

    data object Tutorial : Screen {
        override val key = "tutorial"
    }

    companion object {
        private val ALL: List<Screen> =
            listOf(Start, Editor, Settings, Privacy, Changelog, Tutorial)

        /** Rebuilds a screen from the [key] it was saved as, or `null` if unknown. */
        fun fromKey(key: String): Screen? = ALL.firstOrNull { it.key == key }
    }
}
