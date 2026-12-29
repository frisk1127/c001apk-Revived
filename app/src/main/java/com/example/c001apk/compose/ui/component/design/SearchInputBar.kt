package com.example.c001apk.compose.ui.component.design

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.c001apk.compose.ui.component.BackButton
import com.example.c001apk.compose.ui.component.rememberHapticClick
import top.yukonga.miuix.kmp.basic.InputField
import top.yukonga.miuix.kmp.theme.MiuixTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchInputBar(query: String, onQueryChange: (String) -> Unit, onSearch: (String) -> Unit,
    hint: String, onBack: () -> Unit, focusRequester: FocusRequester) {
    if (!com.example.c001apk.compose.ui.theme.isMiuix()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(androidx.compose.material3.MaterialTheme.colorScheme.surfaceContainer)
                .windowInsetsPadding(WindowInsets.systemBars.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            BackButton(onBack)
            androidx.compose.material3.Surface(
                modifier = Modifier.weight(1f),
                shape = CircleShape,
                color = androidx.compose.material3.MaterialTheme.colorScheme.surfaceContainerHigh,
            ) {
                androidx.compose.material3.SearchBarDefaults.InputField(
                    query = query,
                    onQueryChange = onQueryChange,
                    onSearch = onSearch,
                    expanded = true,
                    onExpandedChange = {},
                    placeholder = { androidx.compose.material3.Text(hint, maxLines = 1) },
                    leadingIcon = { androidx.compose.material3.Icon(Icons.Default.Search, null) },
                    trailingIcon = {
                        if (query.isNotEmpty()) IconButton(onClick = rememberHapticClick { onQueryChange("") }) {
                            androidx.compose.material3.Icon(Icons.Default.Close, "清空搜索词")
                        }
                    },
                    modifier = Modifier.fillMaxWidth().focusRequester(focusRequester),
                )
            }
            IconButton(onClick = rememberHapticClick { onSearch(query) }) {
                androidx.compose.material3.Icon(Icons.Default.Search, "搜索")
            }
        }
        return
    }
    val surfaceColor = MiuixTheme.colorScheme.surface
    val searchRow: @Composable () -> Unit = {
        Row(
            Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.systemBars.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))
                .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            InputField(
                query = query,
                onQueryChange = onQueryChange,
                onSearch = onSearch,
                expanded = true,
                onExpandedChange = {},
                label = hint,
                leadingIcon = {
                    top.yukonga.miuix.kmp.basic.Icon(
                        imageVector = MiuixSymbols.Search,
                        contentDescription = "搜索",
                        tint = MiuixTheme.colorScheme.onSurfaceContainerVariant,
                        modifier = Modifier.padding(start = 12.dp, end = 6.dp).size(20.dp),
                    )
                },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        top.yukonga.miuix.kmp.basic.IconButton(
                            onClick = rememberHapticClick { onQueryChange("") },
                            minWidth = 36.dp,
                            minHeight = 36.dp,
                        ) {
                            top.yukonga.miuix.kmp.basic.Icon(
                                imageVector = MiuixSymbols.Close,
                                contentDescription = "清空搜索词",
                                tint = MiuixTheme.colorScheme.onSurfaceContainerVariant,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                },
                modifier = Modifier.weight(1f).focusRequester(focusRequester),
            )
            if (com.example.c001apk.compose.ui.theme.isMiuixOs4()) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .contentPress(pressedScale = 0.92f)
                        .clip(CircleShape)
                        .background(MiuixTheme.colorScheme.surfaceContainer)
                        .clickable(onClick = rememberHapticClick(onClick = onBack)),
                    contentAlignment = Alignment.Center,
                ) {
                    top.yukonga.miuix.kmp.basic.Icon(
                        imageVector = MiuixSymbols.Close,
                        contentDescription = "关闭搜索",
                        tint = MiuixTheme.colorScheme.onSurface,
                        modifier = Modifier.size(20.dp),
                    )
                }
            } else {
                top.yukonga.miuix.kmp.basic.IconButton(
                    onClick = rememberHapticClick(onClick = onBack),
                    minWidth = 44.dp,
                    minHeight = 44.dp,
                ) {
                    top.yukonga.miuix.kmp.basic.Icon(
                        imageVector = MiuixSymbols.Close,
                        contentDescription = "关闭搜索",
                        tint = MiuixTheme.colorScheme.onSurface,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
        }
    }
    if (!com.example.c001apk.compose.ui.theme.isMiuixOs4()) {
        Box(Modifier.fillMaxWidth().background(barBackground(surfaceColor))) {
            searchRow()
        }
        return
    }
    val scrolled = LocalHeaderScrollState.current?.effectiveScrolled ?: false
    val overhangPx = with(androidx.compose.ui.platform.LocalDensity.current) {
        top.yukonga.miuix.kmp.glass.GlassTopAppBarDefaults.BandOverhang.roundToPx()
    }
    val backdropActive = activeGlassBackdrop() != null
    androidx.compose.runtime.CompositionLocalProvider(LocalBlurredBar provides backdropActive) {
        androidx.compose.ui.layout.Layout(
            content = {
                ProgressiveHeaderBand(scrolled = scrolled, surfaceColor = surfaceColor)
                searchRow()
            },
        ) { measurables, constraints ->
            val contentBar = measurables[1].measure(constraints.copy(minHeight = 0))
            val band = measurables[0].measure(
                androidx.compose.ui.unit.Constraints.fixed(
                    constraints.maxWidth,
                    (contentBar.height + overhangPx).coerceAtLeast(0),
                ),
            )
            layout(constraints.maxWidth, contentBar.height) {
                band.place(0, 0)
                contentBar.place(0, 0)
            }
        }
    }
}
