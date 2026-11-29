package com.opentxt.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.opentxt.app.R

/**
 * Bottom sheet with find / replace fields and a live occurrence count.
 *
 * Replacement is handed back to the caller rather than applied here, because the
 * edit has to go through the editor's `TextFieldState` to be undoable.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchReplaceSheet(
    text: String,
    onReplaceAll: (query: String, replacement: String, matchCase: Boolean) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberBottomSheetState(SheetValue.Hidden)
    var query by rememberSaveable { mutableStateOf("") }
    var replacement by rememberSaveable { mutableStateOf("") }
    var matchCase by rememberSaveable { mutableStateOf(false) }

    // Recomputed only when an input actually changes, not on every recomposition.
    val matches = remember(text, query, matchCase) {
        SearchReplace.count(text, query, matchCase)
    }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = stringResource(R.string.search_title),
                style = MaterialTheme.typography.titleMedium,
            )

            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                label = { Text(stringResource(R.string.search_find_hint)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )

            OutlinedTextField(
                value = replacement,
                onValueChange = { replacement = it },
                label = { Text(stringResource(R.string.search_replace_hint)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = matchCase, onCheckedChange = { matchCase = it })
                Text(
                    text = stringResource(R.string.search_case_sensitive),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }

            Text(
                text = when {
                    query.isEmpty() -> stringResource(R.string.search_prompt)
                    matches == 0 -> stringResource(R.string.search_no_matches)
                    else -> pluralStringResource(R.plurals.search_matches, matches, matches)
                },
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
            ) {
                Button(
                    onClick = { onReplaceAll(query, replacement, matchCase) },
                    enabled = matches > 0,
                ) {
                    Text(stringResource(R.string.search_replace_all))
                }
            }
        }
    }
}
