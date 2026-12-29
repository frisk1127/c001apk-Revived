package com.example.c001apk.compose.ui.component.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.c001apk.compose.ui.theme.isMiuix
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.SmallTitle

internal data class SegmentedItemPosition(val index: Int, val count: Int)

internal val LocalPreferenceGroup = compositionLocalOf { false }
internal val LocalSegmentedItemShape = compositionLocalOf<Shape?> { null }
internal val LocalSegmentedItemPosition = compositionLocalOf<SegmentedItemPosition?> { null }

internal fun segmentedCardShape(index: Int, count: Int): Shape {
    val outer = 18.dp
    val inner = 4.dp
    return when {
        count <= 1 -> RoundedCornerShape(outer)
        index == 0 -> RoundedCornerShape(topStart = outer, topEnd = outer, bottomStart = inner, bottomEnd = inner)
        index == count - 1 -> RoundedCornerShape(topStart = inner, topEnd = inner, bottomStart = outer, bottomEnd = outer)
        else -> RoundedCornerShape(inner)
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SegmentedPreferenceGroup(
    title: String,
    items: List<@Composable () -> Unit>,
    showTitleInMd3: Boolean = true,
) {
    if (items.isEmpty()) return
    if (isMiuix()) {
        PreferenceGroup(title = title, showTitleInMd3 = showTitleInMd3) {
            items.forEach { it() }
        }
        return
    }
    if (showTitleInMd3 && title.isNotEmpty()) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmallEmphasized,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 16.dp, bottom = 8.dp),
        )
    } else if (title.isEmpty()) {
        Spacer(Modifier.padding(top = 8.dp))
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .testTag("preference-group-$title"),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        items.forEachIndexed { index, item ->
            CompositionLocalProvider(
                LocalPreferenceGroup provides false,
                LocalSegmentedItemShape provides segmentedCardShape(index, items.size),
                LocalSegmentedItemPosition provides SegmentedItemPosition(index, items.size),
            ) {
                item()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun PreferenceGroup(title: String, showTitleInMd3: Boolean = true, content: @Composable ColumnScope.() -> Unit) {
    val miuix = isMiuix()
    if (miuix) {
        if (title.isNotEmpty()) SmallTitle(title, Modifier.padding(top = 16.dp))
        else Spacer(Modifier.padding(top = 8.dp))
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
            Spacer(Modifier.padding(top = 8.dp))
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
