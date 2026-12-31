package com.example.c001apk.compose.ui.component.design

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.c001apk.compose.ui.theme.isMiuix
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.glass.GlassDialog
import top.yukonga.miuix.kmp.squircle.squircleClip

@Composable
fun ActionDialog(title: String, actions: List<MenuAction>, onDismiss: () -> Unit) {
    var visible by rememberModalOverlayVisibility()
    var selected by remember { mutableStateOf<(() -> Unit)?>(null) }
    if (isMiuix()) {
        GlobalPopupBlur(visible)
        val body: @Composable () -> Unit = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                actions.forEach { action ->
                    BasicComponent(
                        title = action.title,
                        modifier = Modifier.squircleClip(12.dp),
                        onClick = { selected = action.onClick; visible = false },
                    )
                }
            }
        }
        if (com.example.c001apk.compose.ui.theme.isMiuixOs4()) {
            GlassDialog(
                show = visible,
                title = title,
                backdrop = activeWindowGlassBackdrop(),
                modifier = Modifier.testTag("miuix-action-dialog"),
                onDismissRequest = { visible = false },
                onDismissFinished = { onDismiss(); selected?.invoke() },
                content = body,
            )
        } else {
            top.yukonga.miuix.kmp.overlay.OverlayDialog(
                show = visible,
                title = title,
                modifier = Modifier.testTag("miuix-action-dialog"),
                onDismissRequest = { visible = false },
                onDismissFinished = { onDismiss(); selected?.invoke() },
                content = body,
            )
        }
    } else AlertDialog(onDismissRequest = onDismiss, title = { androidx.compose.material3.Text(title) },
        confirmButton = {}, text = {
            Column {
                actions.forEach { action ->
                    TextButton(onClick = { onDismiss(); action.onClick() }, modifier = Modifier.fillMaxWidth()) {
                        androidx.compose.material3.Text(action.title)
                    }
                }
            }
        })
}

@Composable
fun ProgressContent() {
    Box(Modifier.fillMaxWidth().padding(vertical = 20.dp), contentAlignment = androidx.compose.ui.Alignment.Center) {
        CircularProgressIndicator()
    }
}

@Composable
fun ProgressDialog(message: String) {
    val visible by rememberModalOverlayVisibility()
    GlobalPopupBlur(visible)
    if (com.example.c001apk.compose.ui.theme.isMiuixOs4()) GlassDialog(
        show = visible,
        title = message,
        backdrop = activeWindowGlassBackdrop(),
        onDismissRequest = {},
    ) {
        ProgressContent()
    } else if (isMiuix()) top.yukonga.miuix.kmp.overlay.OverlayDialog(
        show = visible,
        title = message,
        onDismissRequest = {},
    ) {
        ProgressContent()
    } else AlertDialog(onDismissRequest = {}, confirmButton = {}, title = { androidx.compose.material3.Text(message) },
        properties = androidx.compose.ui.window.DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false),
        text = { CircularProgressIndicator() })
}
