package com.lechixy.kick.screens.settings

import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.heading
import androidx.compose.runtime.Composable
import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.lechixy.kick.R
import com.lechixy.kick.components.AppLoadingIndicator
import com.lechixy.kick.components.settings.SettingCard
import com.lechixy.kick.data.releases.GitHubRelease
import com.lechixy.kick.data.releases.ReleaseConfig

/** Who helped with the app, and with what. */
private val Thanks = listOf("Ahmet İ." to R.string.settings_thanks_ahmet, "Ömer P." to R.string.settings_thanks_omer)

internal fun LazyListScope.thanks() {
    item("thanks-header") { AboutHeading(R.string.settings_thanks, R.drawable.favorite_24dp_e3e3e3_fill1_wght400_grad0_opsz24) }
    items(Thanks, key = { (name) -> "thanks:$name" }) { (name, reason) -> SettingCard(title = name, description = stringResource(reason)) }
}

@Composable
private fun AboutHeading(title: Int, icon: Int) = Row(
    Modifier.heightIn(min = 48.dp).padding(8.dp), Arrangement.spacedBy(8.dp), Alignment.CenterVertically,
) {
    Icon(painterResource(icon), null, Modifier.size(20.dp), MaterialTheme.colorScheme.primary)
    Text(stringResource(title), Modifier.semantics { heading() }, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
}

internal fun LazyListScope.releaseNotes(state: ReleaseHistoryState, onRetry: () -> Unit, onSelect: (GitHubRelease) -> Unit) {
    item("releases-header") { AboutHeading(R.string.settings_changelog, R.drawable.history_24dp_e3e3e3_fill0_wght400_grad0_opsz24) }
    if (state.loading) item("releases-loading") { AppLoadingIndicator(Modifier.padding(16.dp)) }
    if (state.failed) item("releases-error") {
        Column {
            Text(stringResource(R.string.changelog_failed))
            TextButton(onClick = onRetry) { Text(stringResource(R.string.chat_retry)) }
        }
    }
    if (state.loaded && state.releases.isEmpty()) item("releases-empty") { Text(stringResource(R.string.changelog_empty)) }
    items(state.releases, key = { "release:${it.tagName}" }) { release ->
        SettingCard(title = release.name?.takeIf { it.isNotBlank() } ?: release.tagName,
            description = release.body.orEmpty().lineSequence().firstOrNull { it.isNotBlank() }
                ?.trim()?.trimStart('#', '*', ' ')?.take(160),
            onClick = { onSelect(release) })
    }
    item("releases-github") {
        val uri = LocalUriHandler.current
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
            FilledTonalButton(onClick = { runCatching { uri.openUri(ReleaseConfig.RELEASES_URL) } }) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(painterResource(R.drawable.github), null)
                    Text(stringResource(R.string.github_label))
                }
            }
        }
    }
}
