package com.example.c001apk.compose.ui.component.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.c001apk.compose.ui.theme.isMiuix
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.SmallTitle

internal val LocalPreferenceGroup = compositionLocalOf { false }

@OptIn(androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun PreferenceGroup(title: String, showTitleInMd3: Boolean = true, content: @Composable ColumnScope.() -> Unit) {
    val miuix = isMiuix()
    if (miuix) {
        if (title.isNotEmpty()) SmallTitle(title, Modifier.padding(top = 16.dp))
        else androidx.compose.foundation.layout.Spacer(Modifier.padding(top = 8.dp))
        Card(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).testTag("preference-group-$title"),
            cornerRadius = top.yukonga.miuix.kmp.basic.CardDefaults.CornerRadius,
            colors = top.yukonga.miuix.kmp.basic.CardDefaults.defaultColors(),
        ) {
            CompositionLocalProvider(LocalPreferenceGroup provides true) { content() }
        }
    } else {
        if (showTitleInMd3 && title.isNotEmpty()) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmallEmphasized,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 16.dp, bottom = 8.dp),
            )
        } else if (title.isEmpty()) {
            androidx.compose.foundation.layout.Spacer(Modifier.padding(top = 8.dp))
        }
        Surface(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).testTag("preference-group-$title"),
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surfaceBright,
            contentColor = MaterialTheme.colorScheme.onSurface,
        ) {
            CompositionLocalProvider(LocalPreferenceGroup provides false) {
                Column(content = content)
            }
        }
    }
}

@Composable
internal fun PreferenceFrame(content: @Composable () -> Unit) {
    if (LocalPreferenceGroup.current) content()
    else Card(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 2.dp)) { content() }
}
