package com.opentxt.app

import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.content.res.Resources
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.opentxt.app.data.LanguageRepository
import com.opentxt.app.ui.EditorViewModel
import com.opentxt.app.ui.IncomingFile
import com.opentxt.app.ui.OpentxtApp
import com.opentxt.app.ui.theme.OpentxtTheme
import kotlinx.coroutines.flow.MutableStateFlow
import java.util.Locale

class MainActivity : ComponentActivity() {

    /**
     * The most recent file another app asked us to open. Kept as state rather
     * than read from [getIntent] once, because `singleTask` delivers later files
     * through [onNewIntent] instead of a fresh Activity.
     */
    private val incomingFile = MutableStateFlow<IncomingFile?>(null)

    private var incomingToken = 0

    /**
     * Applies the language chosen inside the app.
     *
     * This has to happen here rather than in Compose: by the time `setContent`
     * runs the Activity's resources are already built, and every string in the
     * app — including the privacy policy and the release notes — resolves
     * against them. Overriding the configuration now is what makes
     * `values`/`values-pt`/`values-es` follow the in-app choice instead of the
     * device locale. The Activity is rebuilt whenever the choice changes, which
     * runs this again.
     */
    override fun attachBaseContext(newBase: Context) {
        val language = LanguageRepository(newBase).current()
        val locale = language.languageTag?.let(Locale::forLanguageTag)
            // `getSystem()` is the raw platform resources, so it still reports the
            // device locale even after a previous run changed the process default.
            ?: Resources.getSystem().configuration.locales[0]

        // Relative times and any other default-locale formatting should follow
        // the app's language too, not the device's.
        Locale.setDefault(locale)

        val configuration = Configuration(newBase.resources.configuration)
            .apply { setLocale(locale) }
        super.attachBaseContext(newBase.createConfigurationContext(configuration))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        incomingFile.value = intent.toIncomingFile()

        setContent {
            val viewModel: EditorViewModel = viewModel()
            val state by viewModel.state.collectAsStateWithLifecycle()
            val incoming by incomingFile.collectAsStateWithLifecycle()

            // The theme is decided above the screens so the whole window,
            // including the system bars, flips together.
            OpentxtTheme(themeMode = state.themeMode) {
                OpentxtApp(
                    viewModel = viewModel,
                    incomingFile = incoming,
                    onFinish = { finish() },
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        intent.toIncomingFile()?.let { incomingFile.value = it }
    }

    /**
     * Extracts the document URI from a `VIEW`/`EDIT` intent. The token makes
     * every delivered intent distinct, so re-sending the same file re-reads it.
     */
    private fun Intent?.toIncomingFile(): IncomingFile? {
        val intent = this ?: return null
        if (intent.action != Intent.ACTION_VIEW && intent.action != Intent.ACTION_EDIT) return null
        val uri: Uri = intent.data ?: return null
        return IncomingFile(uri = uri, token = ++incomingToken)
    }
}
