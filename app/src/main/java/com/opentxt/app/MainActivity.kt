package com.opentxt.app

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.opentxt.app.ui.EditorScreen
import com.opentxt.app.ui.EditorViewModel
import com.opentxt.app.ui.IncomingFile
import com.opentxt.app.ui.theme.OpenTxtTheme
import kotlinx.coroutines.flow.MutableStateFlow

class MainActivity : ComponentActivity() {

    /**
     * The most recent file another app asked us to open. Kept as state rather
     * than read from [getIntent] once, because `singleTask` delivers later files
     * through [onNewIntent] instead of a fresh Activity.
     */
    private val incomingFile = MutableStateFlow<IncomingFile?>(null)

    private var incomingToken = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        incomingFile.value = intent.toIncomingFile()

        setContent {
            val viewModel: EditorViewModel = viewModel()
            val state by viewModel.state.collectAsStateWithLifecycle()
            val incoming by incomingFile.collectAsStateWithLifecycle()

            // The theme is decided above EditorScreen so the whole window,
            // including the system bars, flips together.
            OpenTxtTheme(themeMode = state.themeMode) {
                EditorScreen(
                    viewModel = viewModel,
                    incomingFile = incoming,
                    onExit = { finish() },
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
