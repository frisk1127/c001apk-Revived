package com.example.c001apk.compose.ui.component.cards.miuix

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.sp
import com.example.c001apk.compose.ui.component.LinkText
import com.example.c001apk.compose.ui.component.CoilLoader
import com.example.c001apk.compose.ui.component.rememberHapticClick
import com.example.c001apk.compose.util.withoutImagePlaceholder
import androidx.compose.foundation.shape.RoundedCornerShape
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Surface
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme
import com.example.c001apk.compose.ui.component.design.MiuixSymbols

internal typealias ContentAction = com.example.c001apk.compose.ui.component.design.MenuAction

@Composable
internal fun ContentAvatar(url: String?, size: Dp, tag: String, onClick: () -> Unit) {
    Surface(modifier = Modifier.size(size).clip(CircleShape).testTag(tag).clickable(onClick = onClick),
        shape = CircleShape, color = MiuixTheme.colorScheme.secondaryContainer) {
        if (!url.isNullOrBlank()) CoilLoader(url = url, modifier = Modifier.fillMaxSize())
        else Icon(MiuixSymbols.Contacts, null, Modifier.padding(7.dp),
            tint = MiuixTheme.colorScheme.onSurfaceVariantSummary)
    }
}

@Composable
internal fun ContentMenu(expanded: Boolean, onDismiss: () -> Unit, actions: List<ContentAction>) {
    com.example.c001apk.compose.ui.component.design.MiuixActionMenu(expanded, onDismiss, actions)
}

@Composable
internal fun ContentActionButton(
    icon: ImageVector,
    label: String,
    count: String,
    tag: String,
    active: Boolean = false,
    onClick: () -> Unit,
) {
    val foreground = if (active) MiuixTheme.colorScheme.primary else MiuixTheme.colorScheme.onSurfaceVariantSummary
    Surface(
        onClick = rememberHapticClick(onClick = onClick),
        modifier = Modifier.testTag(tag).heightIn(min = 40.dp).semantics {
            contentDescription = "$label ${count.ifBlank { "0" }}"
            selected = active
        },
        shape = RoundedCornerShape(12.dp),
        color = Color.Transparent,
    ) {
        Row(Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, Modifier.size(19.dp), tint = foreground)
            Text(count.takeIf { it.isNotBlank() && it != "0" } ?: label,
                color = foreground, fontSize = 13.sp, style = MiuixTheme.textStyles.footnote1)
        }
    }
}

@Composable
internal fun ContentRichText(
    text: String?,
    onOpenLink: (String, String?) -> Unit,
    modifier: Modifier = Modifier,
    size: Float = 16f,
    bold: Boolean = false,
    maxLines: Int? = null,
    secondary: Boolean = false,
    isReply: Boolean = false,
    onShowReplies: (() -> Unit)? = null,
    images: List<String>? = null,
    imagesDisplayed: Boolean = false,
) {
    val body = text.orEmpty().withoutImagePlaceholder(imagesDisplayed)
    if (body.isBlank()) return
    LinkText(
        modifier = modifier,
        text = body,
        textSize = size,
        isBold = bold,
        maxLines = maxLines,
        color = (if (secondary) MiuixTheme.colorScheme.onSurfaceVariantSummary
            else MiuixTheme.colorScheme.onBackground).toArgb(),
        linkColor = MiuixTheme.colorScheme.primary.toArgb(),
        lineSpacingMultiplier = 1.4f,
        onOpenLink = onOpenLink,
        isReply = isReply,
        onShowTotalReply = onShowReplies,
        imgList = images,
    )
}
