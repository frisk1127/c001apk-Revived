package com.example.c001apk.compose.ui.component.design

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.dialog
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.example.c001apk.compose.ui.theme.isMiuix
import top.yukonga.miuix.kmp.glass.GlassDialog
import top.yukonga.miuix.kmp.overlay.OverlayListPopup
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.basic.ListPopupColumn
import top.yukonga.miuix.kmp.basic.PopupPositionProvider

@Composable
fun AlertDialog(
    onDismissRequest: () -> Unit,
    confirmButton: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    dismissButton: (@Composable () -> Unit)? = null,
    icon: (@Composable () -> Unit)? = null,
    title: (@Composable () -> Unit)? = null,
    text: (@Composable () -> Unit)? = null,
    properties: DialogProperties = DialogProperties(),
) {
    if (isMiuix()) {
        var visible by remember { mutableStateOf(true) }
        GlobalPopupBlur(visible)
        val dialogBody: @Composable () -> Unit = {
            CompositionLocalProvider(
                LocalContentColor provides MiuixTheme.colorScheme.onSurface,
                top.yukonga.miuix.kmp.theme.LocalContentColor provides MiuixTheme.colorScheme.onSurface,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    icon?.let { Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { it() } }
                    title?.let {
                        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                            CompositionLocalProvider(LocalTextStyle provides MiuixTheme.textStyles.title4.copy(textAlign = TextAlign.Center, fontWeight = FontWeight.Medium)) { it() }
                        }
                    }
                    if (text != null) Box(Modifier.weight(1f, fill = false)) { text() }
                    val actions = mutableListOf<@Composable () -> Unit>()
                    dismissButton?.let { actions.add(it) }
                    actions.add { CompositionLocalProvider(LocalPrimaryDialogAction provides true) { confirmButton() } }
                    DialogActions(actions)
                }
            }
        }
        if (com.example.c001apk.compose.ui.theme.isMiuixOs4()) {
            GlassDialog(
                show = visible,
                backdrop = activeWindowGlassBackdrop(),
                modifier = modifier.semantics { dialog() },
                onDismissRequest = { visible = false },
                onDismissFinished = onDismissRequest,
                content = dialogBody,
            )
        } else {
            top.yukonga.miuix.kmp.overlay.OverlayDialog(
                show = visible,
                modifier = modifier.semantics { dialog() },
                onDismissRequest = { visible = false },
                onDismissFinished = onDismissRequest,
                content = dialogBody,
            )
        }
    } else {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = onDismissRequest,
            confirmButton = confirmButton,
            modifier = modifier,
            dismissButton = dismissButton,
            icon = icon,
            title = title,
            text = text,
            shape = androidx.compose.material3.MaterialTheme.shapes.extraLarge,
            containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surfaceContainerHigh,
            properties = properties,
        )
    }
}

@OptIn(androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun DropdownMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    offset: DpOffset = DpOffset.Zero,
    scrollState: ScrollState = rememberScrollState(),
    content: @Composable ColumnScope.() -> Unit,
) {
    if (isMiuix()) {
        GlobalPopupBlur(expanded)
        OverlayListPopup(show = expanded, popupModifier = modifier, onDismissRequest = onDismissRequest,
            alignment = PopupPositionProvider.Align.End) {
            CompositionLocalProvider(
                LocalContentColor provides MiuixTheme.colorScheme.onSurface,
                top.yukonga.miuix.kmp.theme.LocalContentColor provides MiuixTheme.colorScheme.onSurface,
                LocalTextStyle provides MiuixTheme.textStyles.main,
            ) {
                ListPopupColumn { Column(content = content) }
            }
        }
    } else {
        androidx.compose.material3.DropdownMenuPopup(
            expanded = expanded,
            onDismissRequest = onDismissRequest,
            modifier = modifier,
        ) {
            androidx.compose.material3.DropdownMenuGroup(
                shapes = androidx.compose.material3.MenuDefaults.groupShape(index = 0, count = 1),
                containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier.verticalScroll(scrollState),
                content = content,
            )
        }
    }
}

@Composable
fun DropdownMenuItem(
    text: @Composable () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
    enabled: Boolean = true,
) {
    if (isMiuix()) {
        val foreground = if (enabled) MiuixTheme.colorScheme.onSurface else MiuixTheme.colorScheme.disabledOnSurface
        CompositionLocalProvider(LocalContentColor provides foreground,
            top.yukonga.miuix.kmp.theme.LocalContentColor provides foreground) {
            // Slot-based rows must support ListPopupColumn's intrinsic measurement.
            top.yukonga.miuix.kmp.basic.Surface(onClick = onClick, enabled = enabled,
                modifier = modifier, color = Color.Transparent, contentColor = foreground) {
                Row(Modifier.heightIn(min = 48.dp).padding(horizontal = 20.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    leadingIcon?.invoke()
                    Box(Modifier.weight(1f)) { text() }
                    trailingIcon?.invoke()
                }
            }
        }
    } else {
        androidx.compose.material3.DropdownMenuItem(
            text = text,
            onClick = onClick,
            modifier = modifier.clip(androidx.compose.foundation.shape.RoundedCornerShape(12.dp)),
            leadingIcon = leadingIcon,
            trailingIcon = trailingIcon,
            enabled = enabled,
        )
    }
}
