package com.opentxt.app.ui.changelog

import androidx.annotation.ArrayRes
import com.opentxt.app.R

/**
 * One released version and what it brought.
 *
 * [versionName] must match `versionName` in `app/build.gradle.kts` exactly: the
 * screen marks the entry that equals the installed version as "current", so a
 * mismatch leaves the newest release looking unremarkable.
 */
data class AppVersionEntry(
    val versionName: String,
    @param:ArrayRes val highlightsRes: Int,
)

/**
 * Release notes, newest first.
 *
 * Adding a release means one entry here plus the matching `string-array` in
 * `values/changelog.xml`, `values-pt/changelog.xml` and
 * `values-es/changelog.xml` — the same three-locale rule as every other string.
 */
val APP_VERSION_HISTORY: List<AppVersionEntry> = listOf(
    AppVersionEntry(
        versionName = "0.3.1",
        highlightsRes = R.array.changelog_0_3_1,
    ),
    AppVersionEntry(
        versionName = "0.3.0",
        highlightsRes = R.array.changelog_0_3_0,
    ),
    AppVersionEntry(
        versionName = "0.2.0",
        highlightsRes = R.array.changelog_0_2_0,
    ),
    AppVersionEntry(
        versionName = "0.1.0",
        highlightsRes = R.array.changelog_0_1_0,
    ),
)
