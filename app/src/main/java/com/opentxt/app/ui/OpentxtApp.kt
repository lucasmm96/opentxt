package com.opentxt.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.opentxt.app.ads.BannerAdView
import com.opentxt.app.ui.changelog.ChangelogScreen
import com.opentxt.app.ui.privacy.PrivacyScreen
import com.opentxt.app.ui.settings.SettingsScreen
import com.opentxt.app.ui.start.StartScreen
import com.opentxt.app.ui.tutorial.TutorialScreen

/**
 * The back stack, saved as the screens' keys so it survives process death.
 */
private val ScreenStackSaver = listSaver<List<Screen>, String>(
    save = { screens -> screens.map { it.key } },
    restore = { keys -> keys.mapNotNull(Screen::fromKey) },
)

/**
 * Owns which screen is showing and the single rule for going back.
 *
 * There is no navigation library: the stack is a plain list, pushing appends and
 * back pops. When only one screen is left the back handler stands down and the
 * system finishes the Activity, which is what makes back leave the start screen
 * and close an editor opened straight from another app.
 */
@Composable
fun OpentxtApp(
    viewModel: EditorViewModel,
    incomingFile: IncomingFile?,
    onFinish: () -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    // A session restored after process death resumes in the editor. The
    // SavedStateHandle exists to bring the user's work back, and showing the
    // start screen over a half-written document would hide it — and offer to
    // start a new one on top of it.
    val launchScreen = remember {
        val restored = viewModel.state.value
        val hasWork = restored.currentUri != null || restored.text.isNotEmpty()
        if (incomingFile != null || hasWork) Screen.Editor else Screen.Start
    }

    var stack by rememberSaveable(stateSaver = ScreenStackSaver) {
        mutableStateOf(listOf(launchScreen))
    }

    fun push(screen: Screen) {
        stack = stack + screen
    }

    fun pop() {
        if (stack.size > 1) stack = stack.dropLast(1)
    }

    // Back pops, except at the root, where it leaves the app.
    BackHandler(enabled = stack.size > 1) { pop() }

    // A file pushed in from another app lands in the editor, whatever is showing.
    LaunchedEffect(incomingFile) {
        if (incomingFile != null && stack.lastOrNull() != Screen.Editor) push(Screen.Editor)
    }

    // The tour runs once, ahead of everything else. It waits for the stored flag
    // to load, and stands aside when the launch came from another app: that is
    // not a moment to interrupt.
    LaunchedEffect(state.hasSeenTutorial, stack) {
        val onlyStart = stack.size == 1 && stack.first() == Screen.Start
        if (state.hasSeenTutorial == false && onlyStart) push(Screen.Tutorial)
    }

    val currentScreen = stack.last()

    // One funnel for every screen but the two that should stay free of ads:
    // the first-run tour and the privacy policy itself are trust-building
    // moments, not places to monetize.
    Column(modifier = Modifier.fillMaxSize()) {
        Box(modifier = Modifier.weight(1f)) {
            when (currentScreen) {
                Screen.Start -> StartScreen(
                    viewModel = viewModel,
                    onDocumentReady = { push(Screen.Editor) },
                    onOpenSettings = { push(Screen.Settings) },
                )

                Screen.Editor -> EditorScreen(
                    viewModel = viewModel,
                    incomingFile = incomingFile,
                    // Leaving the editor closes the document, so the start screen is
                    // always shown over an empty buffer and never hides unsaved work.
                    onClose = {
                        if (stack.size > 1) pop() else onFinish()
                    },
                    onOpenPrivacy = { push(Screen.Privacy) },
                )

                Screen.Settings -> SettingsScreen(
                    viewModel = viewModel,
                    onOpenPrivacy = { push(Screen.Privacy) },
                    onOpenChangelog = { push(Screen.Changelog) },
                    onOpenTutorial = { push(Screen.Tutorial) },
                    onBack = { pop() },
                )

                Screen.Privacy -> PrivacyScreen(onBack = { pop() })

                Screen.Changelog -> ChangelogScreen(onBack = { pop() })

                Screen.Tutorial -> TutorialScreen(
                    onDone = {
                        viewModel.markTutorialSeen()
                        pop()
                    },
                )
            }
        }

        if (currentScreen != Screen.Tutorial && currentScreen != Screen.Privacy) {
            BannerAdView()
        }
    }
}
