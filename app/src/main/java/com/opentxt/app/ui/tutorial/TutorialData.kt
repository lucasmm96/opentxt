package com.opentxt.app.ui.tutorial

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.InsertDriveFile
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.PrivacyTip
import androidx.compose.material.icons.outlined.Search
import androidx.compose.ui.graphics.vector.ImageVector
import com.opentxt.app.R

/** One page of the first-run tour. */
data class TutorialPage(
    val icon: ImageVector,
    @param:StringRes val titleRes: Int,
    @param:StringRes val bodyRes: Int,
)

/**
 * The tour, in order. The icons are the ones the app already uses for the same
 * features elsewhere, so the pages read as a reminder rather than new material.
 */
val TUTORIAL_PAGES: List<TutorialPage> = listOf(
    TutorialPage(
        icon = Icons.Outlined.Description,
        titleRes = R.string.tutorial_p1_title,
        bodyRes = R.string.tutorial_p1_body,
    ),
    TutorialPage(
        icon = Icons.AutoMirrored.Outlined.InsertDriveFile,
        titleRes = R.string.tutorial_p2_title,
        bodyRes = R.string.tutorial_p2_body,
    ),
    TutorialPage(
        icon = Icons.Outlined.Edit,
        titleRes = R.string.tutorial_p3_title,
        bodyRes = R.string.tutorial_p3_body,
    ),
    TutorialPage(
        icon = Icons.Outlined.Search,
        titleRes = R.string.tutorial_p4_title,
        bodyRes = R.string.tutorial_p4_body,
    ),
    TutorialPage(
        icon = Icons.Outlined.History,
        titleRes = R.string.tutorial_p5_title,
        bodyRes = R.string.tutorial_p5_body,
    ),
    TutorialPage(
        icon = Icons.Outlined.Palette,
        titleRes = R.string.tutorial_p6_title,
        bodyRes = R.string.tutorial_p6_body,
    ),
    TutorialPage(
        icon = Icons.Outlined.PrivacyTip,
        titleRes = R.string.tutorial_p7_title,
        bodyRes = R.string.tutorial_p7_body,
    ),
)
