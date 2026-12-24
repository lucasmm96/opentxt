package com.opentxt.app.ui.privacy

import android.content.Context
import android.content.Intent
import androidx.annotation.ArrayRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import com.opentxt.app.R

/**
 * Where the published policy lives. The same address is recorded in the Play
 * listing, and it stays the canonical version: the copy below is a mirror kept
 * in step by hand whenever the policy changes.
 */
private const val PRIVACY_POLICY_URL = "https://lucasmm96.github.io/opentxt/privacy/"

/**
 * One piece of the policy, in reading order. Modelling the document as blocks
 * rather than one long string keeps the three translations line up: every block
 * is a resource, so a missing one is a build error rather than a hole.
 */
private sealed interface PrivacyBlock {
    data class Heading(@param:StringRes val res: Int) : PrivacyBlock
    data class SubHeading(@param:StringRes val res: Int) : PrivacyBlock
    data class Body(@param:StringRes val res: Int) : PrivacyBlock
    data class Bullets(@param:ArrayRes val res: Int) : PrivacyBlock
    data class Callout(@param:StringRes val res: Int) : PrivacyBlock
}

private val PRIVACY_BLOCKS: List<PrivacyBlock> = listOf(
    PrivacyBlock.Heading(R.string.privacy_s1_title),
    PrivacyBlock.Body(R.string.privacy_s1_p1),
    PrivacyBlock.Body(R.string.privacy_s1_p2),
    PrivacyBlock.Body(R.string.privacy_s1_p3),
    PrivacyBlock.Body(R.string.privacy_s1_p4),

    PrivacyBlock.Heading(R.string.privacy_s2_title),
    PrivacyBlock.Body(R.string.privacy_s2_p1),
    PrivacyBlock.Body(R.string.privacy_s2_p2),

    PrivacyBlock.Heading(R.string.privacy_s3_title),
    PrivacyBlock.SubHeading(R.string.privacy_s3_1_title),
    PrivacyBlock.Body(R.string.privacy_s3_1_p1),
    PrivacyBlock.Body(R.string.privacy_s3_1_p2),
    PrivacyBlock.Bullets(R.array.privacy_s3_1_bullets),
    PrivacyBlock.Body(R.string.privacy_s3_1_p3),
    PrivacyBlock.Body(R.string.privacy_s3_1_p4),
    PrivacyBlock.SubHeading(R.string.privacy_s3_2_title),
    PrivacyBlock.Body(R.string.privacy_s3_2_p1),
    PrivacyBlock.Bullets(R.array.privacy_s3_2_bullets),
    PrivacyBlock.Body(R.string.privacy_s3_2_p2),
    PrivacyBlock.Callout(R.string.privacy_s3_2_callout),
    PrivacyBlock.SubHeading(R.string.privacy_s3_3_title),
    PrivacyBlock.Body(R.string.privacy_s3_3_p1),

    PrivacyBlock.Heading(R.string.privacy_s4_title),
    PrivacyBlock.Body(R.string.privacy_s4_p1),
    PrivacyBlock.Body(R.string.privacy_s4_p2),
    PrivacyBlock.Bullets(R.array.privacy_s4_bullets),
    PrivacyBlock.SubHeading(R.string.privacy_s4_sub_title),
    PrivacyBlock.Body(R.string.privacy_s4_sub_p1),
    PrivacyBlock.Body(R.string.privacy_s4_sub_p2),
    PrivacyBlock.Body(R.string.privacy_s4_sub_p3),

    PrivacyBlock.Heading(R.string.privacy_s5_title),
    PrivacyBlock.Bullets(R.array.privacy_s5_bullets),

    PrivacyBlock.Heading(R.string.privacy_s6_title),
    PrivacyBlock.Body(R.string.privacy_s6_p1),
    PrivacyBlock.Body(R.string.privacy_s6_p2),
    PrivacyBlock.Body(R.string.privacy_s6_p3),
    PrivacyBlock.Body(R.string.privacy_s6_p4),

    PrivacyBlock.Heading(R.string.privacy_s7_title),
    PrivacyBlock.Body(R.string.privacy_s7_p0),
    PrivacyBlock.Body(R.string.privacy_s7_p1),
    PrivacyBlock.Bullets(R.array.privacy_s7_bullets),
    PrivacyBlock.Body(R.string.privacy_s7_p2),
    PrivacyBlock.Body(R.string.privacy_s7_p3),
    PrivacyBlock.Body(R.string.privacy_s7_p4),
    PrivacyBlock.Body(R.string.privacy_s7_p5),

    PrivacyBlock.Heading(R.string.privacy_s8_title),
    PrivacyBlock.Bullets(R.array.privacy_s8_bullets),

    PrivacyBlock.Heading(R.string.privacy_s9_title),
    PrivacyBlock.SubHeading(R.string.privacy_s9_1_title),
    PrivacyBlock.Body(R.string.privacy_s9_1_p1),
    PrivacyBlock.Bullets(R.array.privacy_s9_1_bullets),
    PrivacyBlock.Body(R.string.privacy_s9_1_p2),
    PrivacyBlock.SubHeading(R.string.privacy_s9_2_title),
    PrivacyBlock.Bullets(R.array.privacy_s9_2_bullets),

    PrivacyBlock.Heading(R.string.privacy_s10_title),
    PrivacyBlock.Body(R.string.privacy_s10_p1),
    PrivacyBlock.Body(R.string.privacy_s10_p2),

    PrivacyBlock.Heading(R.string.privacy_s11_title),
    PrivacyBlock.Body(R.string.privacy_s11_p1),
    PrivacyBlock.Body(R.string.privacy_s11_p2),
)

/**
 * The privacy policy, rendered from the app's own resources so it reads in the
 * language the user picked and needs no network — the policy's whole point is
 * that this app never talks to a server.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrivacyScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current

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
                title = { Text(stringResource(R.string.privacy_title)) },
            )
        },
    ) { contentPadding ->
        Column(
            modifier = Modifier
                .padding(contentPadding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
        ) {
            Text(
                text = stringResource(R.string.privacy_meta),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 8.dp, bottom = 16.dp),
            )

            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = stringResource(R.string.privacy_summary_lead),
                        style = MaterialTheme.typography.bodyLarge,
                    )
                    stringArrayResource(R.array.privacy_summary_bullets).forEach { bullet ->
                        BulletLine(bullet)
                    }
                }
            }

            PRIVACY_BLOCKS.forEach { block -> PrivacyBlockView(block) }

            TextButton(
                onClick = { context.openWebPage(PRIVACY_POLICY_URL) },
                modifier = Modifier.padding(vertical = 8.dp),
            ) {
                Text(stringResource(R.string.privacy_open_web))
            }
            Text(
                text = PRIVACY_POLICY_URL,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant,
                modifier = Modifier.padding(top = 24.dp),
            )
            Text(
                text = stringResource(R.string.privacy_footer),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 12.dp, bottom = 32.dp),
            )
        }
    }
}

@Composable
private fun PrivacyBlockView(block: PrivacyBlock) {
    when (block) {
        is PrivacyBlock.Heading -> Text(
            text = stringResource(block.res),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(top = 28.dp, bottom = 8.dp),
        )

        is PrivacyBlock.SubHeading -> Text(
            text = stringResource(block.res),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(top = 16.dp, bottom = 4.dp),
        )

        is PrivacyBlock.Body -> Text(
            text = stringResource(block.res),
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(vertical = 6.dp),
        )

        is PrivacyBlock.Bullets -> Column(modifier = Modifier.padding(vertical = 4.dp)) {
            stringArrayResource(block.res).forEach { item -> BulletLine(item) }
        }

        is PrivacyBlock.Callout -> Surface(
            color = MaterialTheme.colorScheme.tertiaryContainer,
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp),
        ) {
            Text(
                text = stringResource(block.res),
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}

@Composable
private fun BulletLine(text: String) {
    Text(
        text = "•  $text",
        style = MaterialTheme.typography.bodyLarge,
        modifier = Modifier.padding(start = 8.dp, top = 4.dp, bottom = 4.dp),
    )
}

/**
 * Hands [url] to whatever the system uses for web links.
 *
 * Only ever reached by an explicit tap on the link at the foot of the policy:
 * the app itself has no network access, and the in-app copy above is what the
 * screen is really for.
 */
private fun Context.openWebPage(url: String) {
    runCatching { startActivity(Intent(Intent.ACTION_VIEW, url.toUri())) }
}
