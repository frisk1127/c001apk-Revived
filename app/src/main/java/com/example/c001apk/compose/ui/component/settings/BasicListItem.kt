package com.example.c001apk.compose.ui.component.settings

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import com.example.c001apk.compose.ui.component.design.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import com.example.c001apk.compose.ui.component.design.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.example.c001apk.compose.ui.theme.isMiuix
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
fun BasicListItem(
    modifier: Modifier = Modifier,
    headlineText: String? = null,
    supportingText: String? = null,
    leadingImageVector: ImageVector? = null,
    leadingPainter: Painter? = null,
    leadingText: String? = null,
    trailingContent: @Composable () -> Unit = {},
    enabled: Boolean = true,
    onClick: (() -> Unit)? = null,
) {
    if (isMiuix()) {
        if (leadingText != null) {
            Text(leadingText, modifier.padding(start = 28.dp, top = 20.dp, bottom = 8.dp),
                color = MiuixTheme.colorScheme.onBackgroundVariant,
                style = MaterialTheme.typography.titleSmall)
        } else {
            val grouped = LocalPreferenceGroup.current
            PreferenceFrame {
                BasicComponent(
                    title = headlineText, summary = supportingText,
                    modifier = modifier, enabled = enabled,
                    startAction = if (!grouped && (leadingImageVector != null || leadingPainter != null)) ({
                        Box(Modifier.padding(end = 12.dp)) {
                            if (leadingImageVector != null) Icon(leadingImageVector, null,
                                tint = if (enabled) MiuixTheme.colorScheme.onBackground
                                    else MiuixTheme.colorScheme.disabledOnSurface)
                            else if (leadingPainter != null) Image(leadingPainter, null, Modifier.size(24.dp))
                        }
                    }) else null,
                    endActions = { trailingContent() },
                    onClick = onClick,
                )
            }
        }
        return
    }
    val segPos = LocalSegmentedItemPosition.current
    val segShape = LocalSegmentedItemShape.current
    val leadingSlot: (@Composable () -> Unit)? = when {
        leadingText != null -> ({
            Text(
                text = leadingText,
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.titleSmall
            )
        })
        leadingImageVector != null -> ({
            Icon(imageVector = leadingImageVector, contentDescription = null)
        })
        leadingPainter != null -> ({
            Image(
                painter = leadingPainter, contentDescription = null, modifier = Modifier
                    .clip(MaterialTheme.shapes.medium)
                    .size(24.dp)
            )
        })
        else -> null
    }
    if (segPos != null && onClick != null) {
        @OptIn(androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class)
        androidx.compose.material3.SegmentedListItem(
            onClick = onClick,
            modifier = modifier,
            enabled = enabled,
            shapes = androidx.compose.material3.ListItemDefaults.segmentedShapes(
                index = segPos.index,
                count = segPos.count,
            ),
            colors = androidx.compose.material3.ListItemDefaults.segmentedColors(
                containerColor = MaterialTheme.colorScheme.surfaceBright,
            ),
            leadingContent = leadingSlot,
            supportingContent = supportingText?.let { { Text(it) } },
            trailingContent = trailingContent,
        ) {
            if (headlineText != null) Text(headlineText)
        }
        return
    }
    val itemModifier = (if (segShape != null) modifier.clip(segShape) else modifier).let { base ->
        onClick?.let { base.clickable(enabled = enabled, onClick = it) } ?: base
    }
    ListItem(
        modifier = itemModifier,
        colors = androidx.compose.material3.ListItemDefaults.colors(
            containerColor = if (segShape != null) MaterialTheme.colorScheme.surfaceBright
            else androidx.compose.ui.graphics.Color.Transparent,
        ),
        headlineContent = {
            if (headlineText != null) {
                Text(headlineText)
            }
        },
        supportingContent = {
            if (supportingText != null) {
                Text(supportingText)
            }
        },
        leadingContent = leadingSlot,
        trailingContent = trailingContent
    )
}
