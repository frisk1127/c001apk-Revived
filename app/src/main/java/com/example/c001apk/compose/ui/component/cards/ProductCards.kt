package com.example.c001apk.compose.ui.component.cards

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CompareArrows
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.HorizontalDivider
import com.example.c001apk.compose.ui.component.design.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.c001apk.compose.logic.model.HomeFeedResponse
import com.example.c001apk.compose.ui.component.CoilLoader
import com.example.c001apk.compose.ui.component.design.contentPress
import com.example.c001apk.compose.ui.component.rememberHapticClick
import com.example.c001apk.compose.ui.theme.isMiuix
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.preference.ArrowPreference
import top.yukonga.miuix.kmp.squircle.squircleClip
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
fun ProductConfigListCard(
    data: HomeFeedResponse.Data,
    configRows: List<HomeFeedResponse.ProductConfig>,
    selectedCompareIds: Set<String>,
    onViewConfig: (HomeFeedResponse.ProductConfig) -> Unit,
    onToggleCompare: (HomeFeedResponse.ProductConfig) -> Unit,
    onShowComparison: () -> Unit,
    onShowGlobalComparison: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val miuix = isMiuix()
    val sectionTitle = data.title.orEmpty().ifBlank { "版本配置" }
    if (miuix) {
        Column(modifier = modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 12.dp, end = 6.dp, top = 4.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SmallTitle(
                    text = sectionTitle,
                    insideMargin = PaddingValues(0.dp),
                    modifier = Modifier.weight(1f),
                )
                Row(
                    modifier = Modifier
                        .contentPress(pressedScale = 0.96f)
                        .squircleClip(10.dp)
                        .clickable(onClick = rememberHapticClick(onClick = onShowComparison))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    top.yukonga.miuix.kmp.basic.Text(
                        text = "配置对比",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = MiuixTheme.colorScheme.primary,
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = MiuixTheme.colorScheme.primary,
                    )
                }
            }
            Card(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 20.dp,
                insideMargin = PaddingValues(0.dp),
            ) {
                Column(Modifier.fillMaxWidth()) {
                    configRows.forEachIndexed { index, config ->
                        if (index > 0) {
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                thickness = 0.5.dp,
                                color = MiuixTheme.colorScheme.dividerLine,
                            )
                        }
                        MiuixProductConfigRow(
                            config = config,
                            selectedForCompare = config.id in selectedCompareIds,
                            onViewConfig = onViewConfig,
                            onToggleCompare = onToggleCompare,
                        )
                    }
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        thickness = 0.5.dp,
                        color = MiuixTheme.colorScheme.dividerLine,
                    )
                    ArrowPreference(
                        title = "跨机型对比",
                        summary = if (selectedCompareIds.isEmpty()) "选择不同机型的配置加入对比" else "已选 ${selectedCompareIds.size} / 10 款",
                        startAction = {
                            Icon(
                                imageVector = Icons.Rounded.CompareArrows,
                                contentDescription = null,
                                modifier = Modifier.padding(end = 12.dp).size(20.dp),
                                tint = MiuixTheme.colorScheme.primary,
                            )
                        },
                        onClick = rememberHapticClick(onClick = onShowGlobalComparison),
                    )
                }
            }
        }
    } else {
        Column(
            modifier = modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 8.dp, end = 4.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = sectionTitle,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary,
                )
                Surface(
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable(onClick = rememberHapticClick(onClick = onShowComparison)),
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.secondaryContainer,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = "配置对比",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                        )
                    }
                }
            }

            val totalCount = configRows.size + 1
            configRows.forEachIndexed { index, config ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = segmentedCardShape(index, totalCount),
                    color = MaterialTheme.colorScheme.surfaceBright,
                ) {
                    Md3eProductConfigRow(
                        config = config,
                        selectedForCompare = config.id in selectedCompareIds,
                        onViewConfig = onViewConfig,
                        onToggleCompare = onToggleCompare,
                    )
                }
            }
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(segmentedCardShape(totalCount - 1, totalCount))
                    .clickable(onClick = rememberHapticClick(onClick = onShowGlobalComparison)),
                shape = segmentedCardShape(totalCount - 1, totalCount),
                color = MaterialTheme.colorScheme.surfaceBright,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CompareArrows,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp),
                    )
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = "跨机型对比",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = if (selectedCompareIds.isEmpty()) "选择不同机型的配置进行对比" else "已添加 ${selectedCompareIds.size} / 10 款",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer,
                    ) {
                        Text(
                            text = "${selectedCompareIds.size}/10",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun MiuixProductConfigRow(
    config: HomeFeedResponse.ProductConfig,
    selectedForCompare: Boolean,
    onViewConfig: (HomeFeedResponse.ProductConfig) -> Unit,
    onToggleCompare: (HomeFeedResponse.ProductConfig) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = !config.id.isNullOrBlank(), onClick = rememberHapticClick { onViewConfig(config) })
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            top.yukonga.miuix.kmp.basic.Text(
                text = config.title.orEmpty(),
                style = MiuixTheme.textStyles.headline1,
                fontWeight = FontWeight.Medium,
                color = MiuixTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            top.yukonga.miuix.kmp.basic.Text(
                text = config.price.asPrice(),
                style = MiuixTheme.textStyles.footnote1,
                fontWeight = FontWeight.Medium,
                color = if (config.price.isPositivePrice()) {
                    MiuixTheme.colorScheme.error
                } else {
                    MiuixTheme.colorScheme.onSurfaceVariantSummary
                },
            )
        }

        if (!config.id.isNullOrBlank()) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                MiuixSoftActionChip(
                    label = "参数",
                    icon = Icons.Rounded.Tune,
                    highlighted = false,
                    onClick = { onViewConfig(config) },
                )
                MiuixSoftActionChip(
                    label = if (selectedForCompare) "已添加" else "对比",
                    icon = if (selectedForCompare) Icons.Rounded.Check else Icons.Rounded.Add,
                    highlighted = selectedForCompare,
                    onClick = { onToggleCompare(config) },
                )
            }
        }
    }
}

@Composable
private fun Md3eProductConfigRow(
    config: HomeFeedResponse.ProductConfig,
    selectedForCompare: Boolean,
    onViewConfig: (HomeFeedResponse.ProductConfig) -> Unit,
    onToggleCompare: (HomeFeedResponse.ProductConfig) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = !config.id.isNullOrBlank(), onClick = rememberHapticClick { onViewConfig(config) })
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(
                text = config.title.orEmpty(),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = config.price.asPrice(),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = if (config.price.isPositivePrice()) {
                    MaterialTheme.colorScheme.error
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
            )
        }

        if (!config.id.isNullOrBlank()) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Md3eTonalActionPill(
                    label = "参数",
                    icon = Icons.Rounded.Tune,
                    selected = false,
                    onClick = { onViewConfig(config) },
                )
                Md3eTonalActionPill(
                    label = if (selectedForCompare) "已添加" else "对比",
                    icon = if (selectedForCompare) Icons.Rounded.Check else Icons.Rounded.Add,
                    selected = selectedForCompare,
                    onClick = { onToggleCompare(config) },
                )
            }
        }
    }
}

@Composable
fun ProductListCard(
    data: HomeFeedResponse.Data,
    onOpenLink: (String, String?) -> Unit,
    selectedCompareIds: Set<String>,
    onToggleCompare: (HomeFeedResponse.Entities) -> Unit,
    modifier: Modifier = Modifier,
) {
    val products = data.entities.orEmpty()
    if (products.isEmpty()) return
    val miuix = isMiuix()
    val sectionTitle = data.title.orEmpty()

    if (miuix) {
        Column(modifier = modifier.fillMaxWidth()) {
            if (sectionTitle.isNotBlank()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 12.dp, end = 6.dp, top = 4.dp, bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    SmallTitle(
                        text = sectionTitle,
                        insideMargin = PaddingValues(0.dp),
                        modifier = Modifier.weight(1f),
                    )
                    if (!data.url.isNullOrBlank()) {
                        Row(
                            modifier = Modifier
                                .contentPress(pressedScale = 0.96f)
                                .squircleClip(10.dp)
                                .clickable(onClick = rememberHapticClick { onOpenLink(data.url, sectionTitle) })
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            top.yukonga.miuix.kmp.basic.Text(
                                text = "更多",
                                fontSize = 13.sp,
                                color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                            )
                        }
                    }
                }
            }
            Card(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 20.dp,
                insideMargin = PaddingValues(0.dp),
            ) {
                Column(Modifier.fillMaxWidth()) {
                    products.forEachIndexed { index, product ->
                        if (index > 0) {
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                thickness = 0.5.dp,
                                color = MiuixTheme.colorScheme.dividerLine,
                            )
                        }
                        ProductListRow(
                            miuix = true,
                            product = product,
                            selectedForCompare = product.configId in selectedCompareIds,
                            onOpenLink = onOpenLink,
                            onToggleCompare = onToggleCompare,
                        )
                    }
                }
            }
        }
    } else {
        Column(
            modifier = modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            if (sectionTitle.isNotBlank()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 8.dp, end = 4.dp, bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = sectionTitle,
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    if (!data.url.isNullOrBlank()) {
                        Row(
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable(onClick = rememberHapticClick { onOpenLink(data.url, sectionTitle) })
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "更多",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
            products.forEachIndexed { index, product ->
                val shape = segmentedCardShape(index, products.size)
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = shape,
                    color = MaterialTheme.colorScheme.surfaceBright,
                ) {
                    ProductListRow(
                        miuix = false,
                        product = product,
                        selectedForCompare = product.configId in selectedCompareIds,
                        onOpenLink = onOpenLink,
                        onToggleCompare = onToggleCompare,
                    )
                }
            }
        }
    }
}

@Composable
private fun ProductListRow(
    miuix: Boolean,
    product: HomeFeedResponse.Entities,
    selectedForCompare: Boolean,
    onOpenLink: (String, String?) -> Unit,
    onToggleCompare: (HomeFeedResponse.Entities) -> Unit,
) {
    val description = product.configName
        ?.takeIf { it.isNotBlank() }
        ?: product.productSpecs.orEmpty().filter { it.isNotBlank() }.take(2).joinToString(" · ")
    val price = productPrice(product)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                enabled = !product.url.isNullOrBlank(),
                onClick = rememberHapticClick { onOpenLink(product.url.orEmpty(), product.title) },
            )
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        CoilLoader(
            url = product.logo,
            modifier = Modifier
                .size(56.dp)
                .then(
                    if (miuix) Modifier.squircleClip(12.dp)
                    else Modifier.clip(RoundedCornerShape(14.dp)),
                ),
        )
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            if (miuix) {
                top.yukonga.miuix.kmp.basic.Text(
                    text = product.title.orEmpty(),
                    style = MiuixTheme.textStyles.headline1,
                    fontWeight = FontWeight.Medium,
                    color = MiuixTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            } else {
                Text(
                    text = product.title.orEmpty(),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (description.isNotBlank()) {
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (miuix) MiuixTheme.colorScheme.onSurfaceVariantSummary
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = price,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = if (price == "暂无价格") {
                        if (miuix) MiuixTheme.colorScheme.onSurfaceVariantSummary
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    } else {
                        if (miuix) MiuixTheme.colorScheme.error else MaterialTheme.colorScheme.error
                    },
                )
                if (!product.configId.isNullOrBlank()) {
                    if (miuix) {
                        MiuixSoftActionChip(
                            label = if (selectedForCompare) "已添加" else "对比",
                            icon = if (selectedForCompare) Icons.Rounded.Check else Icons.Rounded.Add,
                            highlighted = selectedForCompare,
                            onClick = { onToggleCompare(product) },
                        )
                    } else {
                        Md3eTonalActionPill(
                            label = if (selectedForCompare) "已添加" else "对比",
                            icon = if (selectedForCompare) Icons.Rounded.Check else Icons.Rounded.Add,
                            selected = selectedForCompare,
                            onClick = { onToggleCompare(product) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MiuixSoftActionChip(
    label: String,
    icon: ImageVector,
    highlighted: Boolean,
    onClick: () -> Unit,
) {
    val bg = if (highlighted) MiuixTheme.colorScheme.primaryContainer
    else MiuixTheme.colorScheme.secondaryContainer
    val fg = if (highlighted) MiuixTheme.colorScheme.onPrimaryContainer
    else MiuixTheme.colorScheme.onSecondaryContainer
    Row(
        modifier = Modifier
            .contentPress(pressedScale = 0.95f)
            .squircleClip(10.dp)
            .background(bg)
            .clickable(onClick = rememberHapticClick(onClick = onClick))
            .padding(horizontal = 10.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(15.dp), tint = fg)
        top.yukonga.miuix.kmp.basic.Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = fg,
            maxLines = 1,
        )
    }
}

@Composable
private fun Md3eTonalActionPill(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val bg = if (selected) MaterialTheme.colorScheme.primaryContainer
    else MaterialTheme.colorScheme.secondaryContainer
    val fg = if (selected) MaterialTheme.colorScheme.onPrimaryContainer
    else MaterialTheme.colorScheme.onSecondaryContainer
    Surface(
        modifier = Modifier
            .clip(CircleShape)
            .clickable(onClick = rememberHapticClick(onClick = onClick)),
        shape = CircleShape,
        color = bg,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(15.dp), tint = fg)
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Medium,
                color = fg,
                maxLines = 1,
            )
        }
    }
}

private fun segmentedCardShape(index: Int, count: Int): RoundedCornerShape {
    val outer = 20.dp
    val inner = 4.dp
    return when {
        count <= 1 -> RoundedCornerShape(outer)
        index == 0 -> RoundedCornerShape(topStart = outer, topEnd = outer, bottomStart = inner, bottomEnd = inner)
        index == count - 1 -> RoundedCornerShape(topStart = inner, topEnd = inner, bottomStart = outer, bottomEnd = outer)
        else -> RoundedCornerShape(inner)
    }
}

private fun productPrice(product: HomeFeedResponse.Entities): String {
    val min = product.priceMin.takeIf { it.isPositivePrice() }
    val max = product.priceMax.takeIf { it.isPositivePrice() }
    if (min == null && max == null) return "暂无价格"

    val currency = product.priceCurrency?.takeIf { it.isNotBlank() } ?: "¥"
    return when {
        min == null -> "$currency$max"
        max == null || min == max -> "$currency$min"
        else -> "$currency$min - $currency$max"
    }
}

private fun String?.asPrice(): String =
    takeIf { it.isPositivePrice() }?.let { "¥$it" } ?: "暂无价格"

private fun String?.isPositivePrice(): Boolean =
    !isNullOrBlank() && (toBigDecimalOrNull()?.signum() ?: 0) > 0
