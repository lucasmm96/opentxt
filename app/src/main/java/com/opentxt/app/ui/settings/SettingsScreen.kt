package com.opentxt.app.ui.settings

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.NewReleases
import androidx.compose.material.icons.outlined.PrivacyTip
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.opentxt.app.R
import com.opentxt.app.model.AppLanguage
import com.opentxt.app.model.ThemeMode
import com.opentxt.app.ui.EditorViewModel

/** The app's own version, as the package manager reports it. */
private fun Context.installedVersionName(): String = runCatching {
    packageManager.getPackageInfo(packageName, 0).versionName
}.getOrNull().orEmpty()

/** Walks out of any context wrapper to the Activity hosting this composition. */
private fun Context.findActivity(): Activity? {
    var context = this
    while (context is ContextWrapper) {
        if (context is Activity) return context
        context = context.baseContext
    }
    return null
}

/**
 * Theme, language, the legal and release notes, and the version footer.
 *
 * Changing the language needs the Activity to be rebuilt, because the locale is
 * applied in `attachBaseContext` before any of this exists.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: EditorViewModel,
    onOpenPrivacy: () -> Unit,
    onOpenChangelog: () -> Unit,
    onOpenTutorial: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val versionName = remember { context.installedVersionName() }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.action_back),
                        )
                    }
                },
                title = { Text(stringResource(R.string.settings_title)) },
            )
        },
    ) { contentPadding ->
        Column(
            modifier = Modifier
                .padding(contentPadding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
        ) {
            SectionHeader(R.string.settings_theme)
            ThemeMode.entries.forEach { mode ->
                ChoiceRow(
                    label = stringResource(mode.labelRes()),
                    selected = mode == state.themeMode,
                    onSelect = { viewModel.setThemeMode(mode) },
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            SectionHeader(R.string.settings_language)
            AppLanguage.entries.forEach { language ->
                ChoiceRow(
                    label = stringResource(language.labelRes()),
                    selected = language == state.appLanguage,
                    onSelect = {
                        if (language != state.appLanguage) {
                            viewModel.setAppLanguage(language)
                            // The locale is applied before the Activity's
                            // resources are built, so the rebuild is what makes
                            // the choice visible.
                            context.findActivity()?.recreate()
                        }
                    },
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            ListItem(
                leadingContent = {
                    Icon(Icons.AutoMirrored.Outlined.HelpOutline, contentDescription = null)
                },
                modifier = Modifier.clickable(onClick = onOpenTutorial),
            ) {
                Text(stringResource(R.string.settings_tutorial))
            }
            ListItem(
                leadingContent = {
                    Icon(Icons.Outlined.PrivacyTip, contentDescription = null)
                },
                modifier = Modifier.clickable(onClick = onOpenPrivacy),
            ) {
                Text(stringResource(R.string.action_privacy_policy))
            }
            ListItem(
                leadingContent = {
                    Icon(Icons.Outlined.NewReleases, contentDescription = null)
                },
                modifier = Modifier.clickable(onClick = onOpenChangelog),
            ) {
                Text(stringResource(R.string.settings_changelog))
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            SectionHeader(R.string.settings_about)
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Outlined.Info,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Column(modifier = Modifier.padding(start = 16.dp)) {
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.bodyLarge,
                    )
                    Text(
                        text = stringResource(R.string.settings_version, versionName),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = stringResource(R.string.settings_contact),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }
            }
            // Breathing room under the last row, above the navigation bar.
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun SectionHeader(@StringRes titleRes: Int) {
    Text(
        text = stringResource(titleRes),
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 4.dp),
    )
}

@Composable
private fun ChoiceRow(label: String, selected: Boolean, onSelect: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .selectable(selected = selected, role = Role.RadioButton, onClick = onSelect)
            .padding(horizontal = 16.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(selected = selected, onClick = null)
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(start = 16.dp),
        )
    }
}

private fun ThemeMode.labelRes(): Int = when (this) {
    ThemeMode.LIGHT -> R.string.theme_light
    ThemeMode.DARK -> R.string.theme_dark
    ThemeMode.SYSTEM -> R.string.theme_system
}

/**
 * The language names stay in their own language in every locale: a user who
 * picked the wrong one still has to be able to recognise their way back.
 */
private fun AppLanguage.labelRes(): Int = when (this) {
    AppLanguage.SYSTEM -> R.string.language_system
    AppLanguage.PT_BR -> R.string.language_portuguese
    AppLanguage.ES -> R.string.language_spanish
    AppLanguage.EN -> R.string.language_english
}
