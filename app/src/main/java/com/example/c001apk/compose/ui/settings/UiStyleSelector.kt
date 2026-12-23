package com.example.c001apk.compose.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.c001apk.compose.UiStyle
import com.example.c001apk.compose.ui.component.design.Text
import com.example.c001apk.compose.ui.component.design.contentPress
import com.example.c001apk.compose.ui.component.rememberHapticClick
import com.example.c001apk.compose.ui.theme.isMiuix
import top.yukonga.miuix.kmp.squircle.squircleBorder
import top.yukonga.miuix.kmp.squircle.squircleClip
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
fun UiStyleSelector(selected: UiStyle, onSelect: (UiStyle) -> Unit) {
    val miuix = isMiuix()
    val styles = listOf(UiStyle.MD3, UiStyle.MIUIX)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        styles.forEach { style ->
            val active = selected == style
            val select = rememberHapticClick { if (!active) onSelect(style) }
            StylePreviewCard(
                style = style,
                selected = active,
                miuix = miuix,
                onClick = select,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun StylePreviewCard(
    style: UiStyle,
    selected: Boolean,
    miuix: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val accent = if (miuix) MiuixTheme.colorScheme.primary else MaterialTheme.colorScheme.primary
    val surface = if (miuix) MiuixTheme.colorScheme.surface else MaterialTheme.colorScheme.surface
    val cardBg = if (miuix) MiuixTheme.colorScheme.surfaceContainerHigh else MaterialTheme.colorScheme.surfaceContainerHigh
    val outline = if (miuix) MiuixTheme.colorScheme.outline else MaterialTheme.colorScheme.outlineVariant
    val onSurface = if (miuix) MiuixTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface
    val muted = if (miuix) MiuixTheme.colorScheme.onSurfaceVariantSummary else MaterialTheme.colorScheme.onSurfaceVariant
    val shape = RoundedCornerShape(18.dp)
    val label = if (style == UiStyle.MIUIX) "miuix" else "MD3E"
    val borderWidth = if (selected) 2.dp else 1.dp
    val borderColor = if (selected) accent else outline.copy(alpha = 0.45f)

    Column(
        modifier = modifier
            .testTag("ui-style-${style.name}")
            .semantics { this.selected = selected }
            .contentPress(enabled = true)
            .then(if (miuix) Modifier.squircleClip(18.dp) else Modifier.clip(shape))
            .clickable(role = Role.RadioButton, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1.08f)
                .then(if (miuix) Modifier.squircleClip(18.dp) else Modifier.clip(shape))
                .background(surface)
                .then(
                    if (miuix) Modifier.squircleBorder(borderWidth, borderColor, 18.dp)
                    else Modifier.border(width = borderWidth, color = borderColor, shape = shape)
                )
                .padding(10.dp),
        ) {
            if (style == UiStyle.MIUIX) {
                MiuixStyleThumbnail(accent = accent, cardBg = cardBg, lineColor = onSurface)
            } else {
                Md3StyleThumbnail(accent = accent, cardBg = cardBg, lineColor = onSurface)
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = label,
            fontSize = 13.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            color = if (selected) accent else muted,
        )
    }
}

@Composable
private fun Md3StyleThumbnail(accent: Color, cardBg: Color, lineColor: Color) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        // MD3E top tab bar + tonal cards + bottom pill bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(Modifier.width(26.dp).height(6.dp).clip(CircleShape).background(accent))
            Box(Modifier.width(22.dp).height(5.dp).clip(CircleShape).background(lineColor.copy(alpha = 0.25f)))
            Box(Modifier.width(22.dp).height(5.dp).clip(CircleShape).background(lineColor.copy(alpha = 0.25f)))
        }
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            PreviewBlock(cardBg = accent.copy(alpha = 0.22f), lineColor = lineColor, radius = 12.dp)
            PreviewBlock(cardBg = cardBg, lineColor = lineColor, radius = 12.dp)
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(16.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(cardBg)
                .padding(horizontal = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(Modifier.width(18.dp).height(8.dp).clip(CircleShape).background(accent.copy(alpha = 0.85f)))
            Box(Modifier.width(10.dp).height(6.dp).clip(CircleShape).background(lineColor.copy(alpha = 0.3f)))
            Box(Modifier.width(10.dp).height(6.dp).clip(CircleShape).background(lineColor.copy(alpha = 0.3f)))
        }
    }
}

@Composable
private fun MiuixStyleThumbnail(accent: Color, cardBg: Color, lineColor: Color) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        // Miuix-OS4 capsule tabs + squircle grouped cards + floating glass capsule nav bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(Modifier.width(28.dp).height(11.dp).clip(CircleShape).background(accent.copy(alpha = 0.85f)))
            Box(Modifier.width(24.dp).height(11.dp).clip(CircleShape).background(cardBg))
            Box(Modifier.width(24.dp).height(11.dp).clip(CircleShape).background(cardBg))
        }
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            PreviewBlock(cardBg = cardBg, lineColor = lineColor, radius = 10.dp)
            PreviewBlock(cardBg = cardBg, lineColor = lineColor, radius = 10.dp)
        }
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth(0.78f)
                    .height(16.dp)
                    .clip(CircleShape)
                    .background(cardBg)
                    .border(0.75.dp, lineColor.copy(alpha = 0.16f), CircleShape)
                    .padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(Modifier.width(16.dp).height(8.dp).clip(CircleShape).background(accent.copy(alpha = 0.85f)))
                Box(Modifier.width(8.dp).height(6.dp).clip(CircleShape).background(lineColor.copy(alpha = 0.3f)))
                Box(Modifier.width(8.dp).height(6.dp).clip(CircleShape).background(lineColor.copy(alpha = 0.3f)))
            }
        }
    }
}

@Composable
private fun PreviewBlock(cardBg: Color, lineColor: Color, radius: androidx.compose.ui.unit.Dp) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(radius))
            .background(cardBg)
            .padding(horizontal = 10.dp, vertical = 7.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Box(Modifier.fillMaxWidth(0.72f).height(5.dp).clip(CircleShape).background(lineColor.copy(alpha = 0.72f)))
        Box(Modifier.fillMaxWidth(0.46f).height(4.dp).clip(CircleShape).background(lineColor.copy(alpha = 0.32f)))
    }
}
