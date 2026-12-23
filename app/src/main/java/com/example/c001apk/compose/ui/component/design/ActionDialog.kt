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
    var visible by remember { mutableStateOf(true) }
    var selected by remember { mutableStateOf<(() -> Unit)?>(null) }
    if (isMiuix()) {
        GlobalPopupBlur(visible)
        GlassDialog(
            show = visible,
            title = title,
            backdrop = activeWindowGlassBackdrop(),
            modifier = Modifier.testTag("miuix-action-dialog"),
            onDismissRequest = { visible = false },
            onDismissFinished = { onDismiss(); selected?.invoke() },
        ) {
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
    GlobalPopupBlur(true)
    if (isMiuix()) GlassDialog(
        show = true,
        title = message,
        backdrop = activeWindowGlassBackdrop(),
        onDismissRequest = {},
    ) {
        ProgressContent()
    } else AlertDialog(onDismissRequest = {}, confirmButton = {}, title = { androidx.compose.material3.Text(message) },
        properties = androidx.compose.ui.window.DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false),
        text = { CircularProgressIndicator() })
}
