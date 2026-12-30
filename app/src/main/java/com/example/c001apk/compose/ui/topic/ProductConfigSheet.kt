package com.example.c001apk.compose.ui.topic

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import com.example.c001apk.compose.logic.model.ProductSpecItem
import com.example.c001apk.compose.logic.model.ProductSpecSection
import com.example.c001apk.compose.ui.component.CoilLoader
import com.example.c001apk.compose.ui.component.design.CircularProgressIndicator
import com.example.c001apk.compose.ui.component.design.FullScreenDialog as Dialog
import com.example.c001apk.compose.ui.component.design.MiuixSymbols
import com.example.c001apk.compose.ui.component.design.MiuixTopBarIconButton
import com.example.c001apk.compose.ui.component.design.ModalBottomSheet
import com.example.c001apk.compose.ui.component.design.ReportHeaderScroll
import com.example.c001apk.compose.ui.component.design.Scaffold
import com.example.c001apk.compose.ui.component.design.Switch
import com.example.c001apk.compose.ui.component.design.TextButton
import com.example.c001apk.compose.ui.component.design.TopAppBar
import com.example.c001apk.compose.ui.component.design.contentPress
import com.example.c001apk.compose.ui.component.rememberHapticClick
import com.example.c001apk.compose.ui.theme.isMiuix
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.squircle.squircleClip
import top.yukonga.miuix.kmp.theme.MiuixTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductConfigSheet(
    state: ProductConfigSheetState,
    topPadding: Dp,
    onDismiss: () -> Unit,
    onRemoveComparison: (String) -> Unit,
) {
    if (state is ProductConfigSheetState.Hidden) return
    if (state is ProductConfigSheetState.Comparison) {
        Dialog(
            onDismissRequest = onDismiss,
            properties = DialogProperties(
                usePlatformDefaultWidth = false,
                decorFitsSystemWindows = false,
            ),
        ) {
            ComparisonContent(
                state = state,
                onDismiss = onDismiss,
                onRemoveComparison = onRemoveComparison,
            )
        }
        return
    }

    val sheetTitle = when (state) {
        is ProductConfigSheetState.Loading -> state.title.ifBlank { "产品参数" }
        is ProductConfigSheetState.Details -> state.title.ifBlank { "产品参数" }
        is ProductConfigSheetState.Error -> "产品参数"
        ProductConfigSheetState.Hidden,
        is ProductConfigSheetState.Comparison -> null
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        title = sheetTitle,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        modifier = if (isMiuix()) Modifier else Modifier.padding(top = topPadding),
    ) {
        when (state) {
            ProductConfigSheetState.Hidden,
            is ProductConfigSheetState.Comparison -> Unit
            is ProductConfigSheetState.Loading -> LoadingContent(sheetTitle.orEmpty())
            is ProductConfigSheetState.Error -> ErrorContent(state.message, onDismiss)
            is ProductConfigSheetState.Details -> DetailsContent(sheetTitle.orEmpty(), state.sections)
        }
    }
}

@Composable
private fun Md3SheetHeader(title: String) {
    if (!isMiuix()) {
        Text(
            text = title,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun LoadingContent(title: String) {
    Column(modifier = Modifier.fillMaxWidth().navigationBarsPadding()) {
        Md3SheetHeader(title)
        Box(
            modifier = Modifier.fillMaxWidth().height(180.dp),
            contentAlignment = Alignment.Center,
        ) {
            CircularProgressIndicator()
        }
    }
}

@Composable
private fun ErrorContent(message: String, onDismiss: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text("加载失败", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = if (isMiuix()) MiuixTheme.colorScheme.onSurfaceVariantSummary
            else MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        TextButton(onClick = onDismiss) { Text("关闭") }
    }
}

@Composable
private fun DetailsContent(title: String, sections: List<ProductSpecSection>) {
    val miuix = isMiuix()
    Column(modifier = Modifier.fillMaxSize()) {
        Md3SheetHeader(title)
        if (sections.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxWidth().weight(1f).navigationBarsPadding(),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    "暂无参数",
                    color = if (miuix) MiuixTheme.colorScheme.onSurfaceVariantSummary
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxWidth().weight(1f),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                sections.forEach { section ->
                    item(key = "section_card_${section.title}") {
                        SpecSectionCard(miuix = miuix, section = section)
                    }
                }
            }
        }
    }
}

@Composable
private fun SpecSectionCard(miuix: Boolean, section: ProductSpecSection) {
    Column(modifier = Modifier.fillMaxWidth()) {
        if (miuix) {
            SmallTitle(
                text = section.title,
                insideMargin = PaddingValues(start = 8.dp, end = 8.dp, top = 4.dp, bottom = 6.dp),
            )
            Card(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 18.dp,
                insideMargin = PaddingValues(0.dp),
            ) {
                SpecSectionRows(miuix = true, items = section.items)
            }
        } else {
            Text(
                text = section.title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(start = 8.dp, bottom = 6.dp),
            )
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceBright,
            ) {
                SpecSectionRows(miuix = false, items = section.items)
            }
        }
    }
}

@Composable
private fun SpecSectionRows(miuix: Boolean, items: List<ProductSpecItem>) {
    Column(Modifier.fillMaxWidth()) {
        var previousGroup: String? = null
        items.forEachIndexed { index, spec ->
            if (!spec.group.isNullOrBlank() && spec.group != previousGroup) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            if (miuix) MiuixTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)
                            else MaterialTheme.colorScheme.surfaceContainerLow,
                        )
                        .padding(horizontal = 16.dp, vertical = 7.dp),
                ) {
                    Text(
                        text = spec.group.orEmpty(),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = if (miuix) MiuixTheme.colorScheme.onSecondaryContainer
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else if (index > 0) {
                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    thickness = 0.5.dp,
                    color = if (miuix) MiuixTheme.colorScheme.dividerLine
                    else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 11.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = spec.name,
                    modifier = Modifier.weight(0.36f),
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (miuix) MiuixTheme.colorScheme.onSurfaceVariantSummary
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = spec.value,
                    modifier = Modifier.weight(0.64f),
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (miuix) MiuixTheme.colorScheme.onSurface
                    else MaterialTheme.colorScheme.onSurface,
                )
            }
            previousGroup = spec.group
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ComparisonContent(
    state: ProductConfigSheetState.Comparison,
    onDismiss: () -> Unit,
    onRemoveComparison: (String) -> Unit,
) {
    val context = LocalContext.current
    val miuix = isMiuix()
    val layoutDirection = LocalLayoutDirection.current
    val horizontalState = rememberScrollState()
    val listState = rememberLazyListState()
    val md3ScrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    var hideSame by rememberSaveable(state.mode) { mutableStateOf(false) }

    val sections = (if (state.columns.isEmpty()) {
        EMPTY_COMPARISON_SECTIONS
    } else {
        mergeSections(state.columns)
    })
        .map { section ->
            if (!hideSame) section else section.copy(
                items = section.items.filterNot { it.values.hasSameValues() },
            )
        }
        .filter { it.items.isNotEmpty() }

    val shareComparison = rememberHapticClick {
        val text = buildString {
            appendLine(state.title)
            state.columns.forEach { column ->
                appendLine(column.selection.displayTitle(state.mode))
            }
        }.trim()
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(Intent.createChooser(intent, state.title))
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .then(if (!miuix) Modifier.nestedScroll(md3ScrollBehavior.nestedScrollConnection) else Modifier),
        topBar = {
            TopAppBar(
                title = state.title,
                windowInsets = WindowInsets.systemBars.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Top),
                scrollBehavior = if (miuix) null else md3ScrollBehavior,
                navigationIcon = {
                    if (miuix) {
                        MiuixTopBarIconButton(onClick = rememberHapticClick(onClick = onDismiss)) {
                            top.yukonga.miuix.kmp.basic.Icon(
                                MiuixSymbols.Close,
                                contentDescription = "关闭",
                                tint = MiuixTheme.colorScheme.onSurface,
                            )
                        }
                    } else {
                        IconButton(onClick = rememberHapticClick(onClick = onDismiss)) {
                            Icon(Icons.Rounded.Close, contentDescription = "关闭")
                        }
                    }
                },
                actions = {
                    if (state.columns.isNotEmpty()) {
                        if (miuix) {
                            MiuixTopBarIconButton(onClick = shareComparison) {
                                top.yukonga.miuix.kmp.basic.Icon(
                                    MiuixSymbols.Share,
                                    contentDescription = "分享",
                                    tint = MiuixTheme.colorScheme.onSurface,
                                )
                            }
                        } else {
                            IconButton(onClick = shareComparison) {
                                Icon(Icons.Rounded.Share, contentDescription = "分享")
                            }
                        }
                    }
                },
            )
        },
    ) { paddingValues ->
        ReportHeaderScroll(listState.canScrollBackward)
        val topInset = if (miuix) paddingValues.calculateTopPadding() else 0.dp
        val startInset = paddingValues.calculateStartPadding(layoutDirection)
        val endInset = paddingValues.calculateEndPadding(layoutDirection)
        val bottomInset = paddingValues.calculateBottomPadding()

        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    top = if (miuix) 0.dp else paddingValues.calculateTopPadding(),
                    start = startInset,
                    end = endInset,
                ),
            contentPadding = PaddingValues(
                top = topInset + 10.dp,
                bottom = bottomInset + 24.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(key = "comparison_controls") {
                ComparisonControlStrip(
                    miuix = miuix,
                    count = state.columns.size,
                    hideSame = hideSame,
                    onHideSameChange = { hideSame = it },
                )
            }

            item(key = "comparison_devices") {
                ComparisonDevicesHeader(
                    miuix = miuix,
                    state = state,
                    horizontalState = horizontalState,
                    onAddComparison = onDismiss,
                    onRemoveComparison = onRemoveComparison,
                )
            }

            if (sections.isEmpty()) {
                item(key = "comparison_empty_diff") {
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 40.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = if (hideSame) "所选配置的参数完全相同" else "暂无可对比参数",
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (miuix) MiuixTheme.colorScheme.onSurfaceVariantSummary
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            } else {
                val includeAddColumn = state.mode == ProductComparisonMode.CROSS_PRODUCT &&
                    state.columns.size < MAX_GLOBAL_COMPARISON_COUNT
                sections.forEach { section ->
                    item(key = "compare_section_card_${section.title}") {
                        ComparisonSectionCard(
                            miuix = miuix,
                            section = section,
                            columnCount = state.columns.size,
                            horizontalState = horizontalState,
                            includeAddColumn = includeAddColumn,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ComparisonControlStrip(
    miuix: Boolean,
    count: Int,
    hideSame: Boolean,
    onHideSameChange: (Boolean) -> Unit,
) {
    val canFilter = count > 1
    if (miuix) {
        Card(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            cornerRadius = 18.dp,
            insideMargin = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    top.yukonga.miuix.kmp.basic.Text(
                        text = "隐藏相同配置",
                        style = MiuixTheme.textStyles.headline1,
                        fontWeight = FontWeight.Medium,
                        color = MiuixTheme.colorScheme.onSurface,
                    )
                    top.yukonga.miuix.kmp.basic.Text(
                        text = "当前共 $count 款配置参与对比",
                        style = MiuixTheme.textStyles.footnote1,
                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                    )
                }
                Switch(
                    checked = hideSame,
                    onCheckedChange = onHideSameChange,
                    enabled = canFilter,
                )
            }
        }
    } else {
        Surface(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surfaceBright,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "$count 款配置对比",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = if (hideSame) "仅显示存在差异的参数" else "展示全部规格参数",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                FilterChip(
                    selected = hideSame,
                    enabled = canFilter,
                    onClick = rememberHapticClick { onHideSameChange(!hideSame) },
                    label = { Text("隐藏相同项") },
                    leadingIcon = if (hideSame) {
                        { Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                    } else null,
                )
            }
        }
    }
}

@Composable
private fun ComparisonDevicesHeader(
    miuix: Boolean,
    state: ProductConfigSheetState.Comparison,
    horizontalState: androidx.compose.foundation.ScrollState,
    onAddComparison: () -> Unit,
    onRemoveComparison: (String) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .width(PARAMETER_COLUMN_WIDTH)
                .padding(end = 8.dp),
            contentAlignment = Alignment.CenterStart,
        ) {
            Text(
                text = "对比机型",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = if (miuix) MiuixTheme.colorScheme.onSurfaceVariantSummary
                else MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Row(
            modifier = Modifier.horizontalScroll(horizontalState),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            state.columns.forEach { column ->
                ProductComparisonHeaderCard(
                    miuix = miuix,
                    column = column,
                    mode = state.mode,
                    onRemove = if (state.mode == ProductComparisonMode.CROSS_PRODUCT) {
                        { column.selection.config.id?.let(onRemoveComparison) }
                    } else null,
                )
            }
            if (state.mode == ProductComparisonMode.CROSS_PRODUCT &&
                state.columns.size < MAX_GLOBAL_COMPARISON_COUNT
            ) {
                val addModifier = Modifier
                    .width(VALUE_COLUMN_WIDTH)
                    .height(COMPARISON_CARD_HEIGHT)
                    .then(
                        if (miuix) Modifier.contentPress().squircleClip(16.dp).background(MiuixTheme.colorScheme.surfaceContainer)
                        else Modifier.clip(RoundedCornerShape(18.dp)).background(MaterialTheme.colorScheme.surfaceBright),
                    )
                    .clickable(onClick = rememberHapticClick(onClick = onAddComparison))
                Column(
                    modifier = addModifier,
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        modifier = Modifier.size(28.dp),
                        tint = if (miuix) MiuixTheme.colorScheme.primary else MaterialTheme.colorScheme.primary,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "添加对比",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (miuix) MiuixTheme.colorScheme.primary else MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }
    }
}

@Composable
private fun ProductComparisonHeaderCard(
    miuix: Boolean,
    column: ProductComparisonColumn,
    mode: ProductComparisonMode,
    onRemove: (() -> Unit)?,
) {
    val config = column.selection.config
    val cardModifier = Modifier
        .width(VALUE_COLUMN_WIDTH)
        .height(COMPARISON_CARD_HEIGHT)
    val content: @Composable () -> Unit = {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Box(modifier = Modifier.fillMaxWidth().height(64.dp)) {
                CoilLoader(
                    url = column.selection.productLogo,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .size(62.dp)
                        .align(Alignment.Center)
                        .then(if (miuix) Modifier.squircleClip(10.dp) else Modifier.clip(RoundedCornerShape(10.dp))),
                )
                onRemove?.let { remove ->
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .align(Alignment.TopEnd)
                            .clip(CircleShape)
                            .background(
                                if (miuix) MiuixTheme.colorScheme.secondaryContainer
                                else MaterialTheme.colorScheme.surfaceContainerHigh,
                            )
                            .clickable(onClick = rememberHapticClick(onClick = remove)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "移除",
                            modifier = Modifier.size(14.dp),
                            tint = if (miuix) MiuixTheme.colorScheme.onSecondaryContainer
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
            Text(
                text = column.selection.displayTitle(mode),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = if (miuix) MiuixTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            if (mode == ProductComparisonMode.CROSS_PRODUCT) {
                Text(
                    text = config.title.orEmpty(),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (miuix) MiuixTheme.colorScheme.onSurfaceVariantSummary
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.weight(1f))
            Text(
                text = config.price.asComparisonPrice(),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = if (config.price.isPositivePrice()) {
                    if (miuix) MiuixTheme.colorScheme.error else MaterialTheme.colorScheme.error
                } else {
                    if (miuix) MiuixTheme.colorScheme.onSurfaceVariantSummary
                    else MaterialTheme.colorScheme.onSurfaceVariant
                },
            )
        }
    }

    if (miuix) {
        Card(
            modifier = cardModifier,
            cornerRadius = 16.dp,
            insideMargin = PaddingValues(0.dp),
        ) { content() }
    } else {
        Surface(
            modifier = cardModifier,
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surfaceBright,
        ) { content() }
    }
}

@Composable
private fun ComparisonSectionCard(
    miuix: Boolean,
    section: ComparisonSection,
    columnCount: Int,
    horizontalState: androidx.compose.foundation.ScrollState,
    includeAddColumn: Boolean,
) {
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
        if (miuix) {
            SmallTitle(
                text = section.title,
                insideMargin = PaddingValues(start = 8.dp, end = 8.dp, top = 2.dp, bottom = 6.dp),
            )
            Card(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 18.dp,
                insideMargin = PaddingValues(0.dp),
            ) {
                ComparisonSectionBody(
                    miuix = true,
                    section = section,
                    columnCount = columnCount,
                    horizontalState = horizontalState,
                    includeAddColumn = includeAddColumn,
                )
            }
        } else {
            Text(
                text = section.title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(start = 8.dp, bottom = 6.dp),
            )
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceBright,
            ) {
                ComparisonSectionBody(
                    miuix = false,
                    section = section,
                    columnCount = columnCount,
                    horizontalState = horizontalState,
                    includeAddColumn = includeAddColumn,
                )
            }
        }
    }
}

@Composable
private fun ComparisonSectionBody(
    miuix: Boolean,
    section: ComparisonSection,
    columnCount: Int,
    horizontalState: androidx.compose.foundation.ScrollState,
    includeAddColumn: Boolean,
) {
    val dividerColor = if (miuix) MiuixTheme.colorScheme.dividerLine
    else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
    Column(Modifier.fillMaxWidth()) {
        var previousGroup: String? = null
        section.items.forEachIndexed { index, item ->
            if (!item.group.isNullOrBlank() && item.group != previousGroup) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            if (miuix) MiuixTheme.colorScheme.secondaryContainer.copy(alpha = 0.42f)
                            else MaterialTheme.colorScheme.surfaceContainerLow,
                        )
                        .padding(horizontal = 14.dp, vertical = 7.dp),
                ) {
                    Text(
                        text = item.group.orEmpty(),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = if (miuix) MiuixTheme.colorScheme.onSecondaryContainer
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else if (index > 0) {
                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 12.dp),
                    thickness = 0.5.dp,
                    color = dividerColor,
                )
            }

            val isDifferent = item.values.size > 1 && !item.values.hasSameValues()
            Row(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .width(PARAMETER_COLUMN_WIDTH)
                        .heightIn(min = 52.dp)
                        .padding(start = 12.dp, end = 8.dp, top = 11.dp, bottom = 11.dp),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    Text(
                        text = item.name,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = if (isDifferent) FontWeight.Medium else FontWeight.Normal,
                        color = if (miuix) MiuixTheme.colorScheme.onSurfaceVariantSummary
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Row(
                    modifier = Modifier.horizontalScroll(horizontalState),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    item.values.forEach { value ->
                        Box(
                            modifier = Modifier
                                .width(VALUE_COLUMN_WIDTH)
                                .heightIn(min = 52.dp)
                                .padding(horizontal = 10.dp, vertical = 11.dp),
                            contentAlignment = Alignment.CenterStart,
                        ) {
                            Text(
                                text = value,
                                style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                                fontWeight = if (isDifferent) FontWeight.Medium else FontWeight.Normal,
                                color = when {
                                    isDifferent && miuix -> MiuixTheme.colorScheme.onSurface
                                    isDifferent -> MaterialTheme.colorScheme.onSurface
                                    miuix -> MiuixTheme.colorScheme.onSurfaceVariantSummary
                                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                                },
                            )
                        }
                    }
                    if (includeAddColumn) {
                        Spacer(modifier = Modifier.width(VALUE_COLUMN_WIDTH))
                    }
                }
            }
            previousGroup = item.group
        }
    }
}

private data class ComparisonSection(
    val title: String,
    val items: List<ComparisonItem>,
)

private data class ComparisonItem(
    val name: String,
    val values: List<String>,
    val group: String? = null,
)

private val EMPTY_COMPARISON_SECTIONS = listOf(
    ComparisonSection(
        title = "重要参数",
        items = listOf("性能", "芯片", "RAM & ROM").map { ComparisonItem(it, emptyList()) },
    ),
    ComparisonSection(
        title = "屏幕",
        items = listOf("屏幕").map { ComparisonItem(it, emptyList()) },
    ),
    ComparisonSection(
        title = "影像",
        items = listOf(
            "影像联名",
            "后置主摄",
            "后置长焦①",
            "后置长焦②",
            "后置超广角",
            "前置主摄",
            "前置副摄",
        ).map { ComparisonItem(it, emptyList()) },
    ),
    ComparisonSection(
        title = "充电与电池",
        items = listOf("电池容量", "有线充电", "无线充电").map {
            ComparisonItem(it, emptyList())
        },
    ),
)

private fun mergeSections(
    columns: List<ProductComparisonColumn>,
): List<ComparisonSection> {
    val sectionKeys = linkedSetOf<String>()
    columns.forEach { column ->
        column.sections.forEach { sectionKeys += it.title.normalizedSpecKey() }
    }
    val sectionMaps = columns.map { column ->
        column.sections.associateBy { it.title.normalizedSpecKey() }
    }

    return sectionKeys.mapNotNull { sectionKey ->
        val sections = sectionMaps.map { it[sectionKey] }
        val itemKeys = linkedSetOf<String>()
        sections.forEach { section ->
            section?.items?.forEach { itemKeys += it.comparisonKey() }
        }
        val itemMaps = sections.map { section ->
            section?.items.orEmpty().associateBy { it.comparisonKey() }
        }
        val items = itemKeys.map { itemKey ->
            val source = itemMaps.firstNotNullOfOrNull { it[itemKey] }
            ComparisonItem(
                name = source?.name.orEmpty(),
                values = itemMaps.map { itemsByName ->
                    itemsByName[itemKey]?.value ?: "-"
                },
                group = source?.group,
            )
        }
        items.takeIf { it.isNotEmpty() }?.let {
            ComparisonSection(
                title = sections.firstNotNullOfOrNull { it?.title }.orEmpty(),
                items = it,
            )
        }
    }
}

private fun ProductSpecItem.comparisonKey(): String =
    "${group.orEmpty().normalizedSpecKey()}\u0000${name.normalizedSpecKey()}"

private fun List<String>.hasSameValues(): Boolean =
    size > 1 && map { it.normalizedSpecKey() }.distinct().size == 1

private fun com.example.c001apk.compose.logic.model.ProductComparisonSelection.displayTitle(
    mode: ProductComparisonMode,
): String = if (mode == ProductComparisonMode.CURRENT_PRODUCT) {
    config.title.orEmpty()
} else {
    productTitle
}

private fun String.normalizedSpecKey(): String =
    trim().replace(Regex("\\s+"), "").lowercase()

private fun String?.asComparisonPrice(): String =
    takeIf { it.isPositivePrice() }?.let { "¥$it" } ?: "暂无价格"

private fun String?.isPositivePrice(): Boolean =
    !isNullOrBlank() && (toBigDecimalOrNull()?.signum() ?: 0) > 0

private val PARAMETER_COLUMN_WIDTH = 88.dp
private val VALUE_COLUMN_WIDTH = 144.dp
private val COMPARISON_CARD_HEIGHT = 172.dp
private const val MAX_GLOBAL_COMPARISON_COUNT = 10
