package com.example.c001apk.compose.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.ToggleButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.c001apk.compose.UiStyle
import com.example.c001apk.compose.ui.component.design.Text
import com.example.c001apk.compose.ui.component.rememberHapticClick
import com.example.c001apk.compose.ui.component.settings.PreferenceDropdown
import com.example.c001apk.compose.ui.theme.isMiuix

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun UiStyleSelector(selected: UiStyle, onSelect: (UiStyle) -> Unit) {
    if (isMiuix()) {
        val options = listOf(UiStyle.MD3, UiStyle.MIUIX)
        PreferenceDropdown(title = "界面风格", summary = "切换后立即生效", items = listOf("MD3E", "miuix"),
            selectedIndex = options.indexOf(selected).coerceAtLeast(0),
            modifier = Modifier.testTag("ui-style-${selected.name}").semantics { this.selected = true },
            onSelectedIndexChange = { index -> onSelect(options[index]) })
        return
    }
    val styles = listOf(UiStyle.MD3, UiStyle.MIUIX)
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
    ) {
        styles.forEachIndexed { index, style ->
            val active = selected == style
            val select = rememberHapticClick { if (!active) onSelect(style) }
            val shape = if (index == 0) ButtonGroupDefaults.connectedLeadingButtonShapes()
                else ButtonGroupDefaults.connectedTrailingButtonShapes()
            ToggleButton(
                checked = active,
                onCheckedChange = { select() },
                shapes = shape,
                modifier = Modifier.weight(1f).testTag("ui-style-${style.name}")
                    .semantics { this.selected = active },
            ) {
                Text(if (style == UiStyle.MIUIX) "miuix" else "MD3E")
            }
        }
    }
}
