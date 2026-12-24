package com.example.c001apk.compose.ui.component.settings

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.rounded.UnfoldMore
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.SelectableDropdownMenuItem
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.round
import com.example.c001apk.compose.constant.Constants.EMPTY_STRING
import com.example.c001apk.compose.ui.component.design.OffsetAnchoredExpressiveMenu
import com.example.c001apk.compose.ui.component.design.Text
import com.example.c001apk.compose.ui.component.design.trackPressPosition
import com.example.c001apk.compose.ui.component.rememberHapticClick
import com.example.c001apk.compose.ui.theme.isMiuix

/**
 * Used for selections
 * If label is null, then value will be displayed on the screen
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun <T> StateDropdownListItem(
    isEnable: Boolean = true,
    value: T?,
    leadingImageVector: ImageVector? = null,
    headlineText: String,
    selections: List<SelectionItem<T>>,
    onValueChanged: (index: Int, value: T) -> Unit,
) {
    if (isMiuix()) {
        PreferenceDropdown(title = headlineText, items = selections.map { it.label }, enabled = isEnable,
            selectedIndex = selections.indexOfFirst { it.value == value }.coerceAtLeast(0),
            onSelectedIndexChange = { index -> onValueChanged(index, selections[index].value) })
        return
    }
    var dropdownMenuExpanded by remember { mutableStateOf(false) }
    var anchorOffset by remember { mutableStateOf(IntOffset.Zero) }
    val haptic = rememberHapticClick {}
    Box(modifier = Modifier.trackPressPosition { anchorOffset = it.round() }) {
        StateBasicListItem(
            isEnable = isEnable,
            headlineText = headlineText,
            supportingText = selections.find { it.value == value }?.label ?: EMPTY_STRING,
            onClick = { dropdownMenuExpanded = true },
            leadingImageVector = leadingImageVector,
            trailingContent = {
                Icon(
                    imageVector = Icons.Rounded.UnfoldMore,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(
                        alpha = if (isEnable) 1f else 0.38f,
                    ),
                )
            },
        )
        OffsetAnchoredExpressiveMenu(
            expanded = dropdownMenuExpanded,
            onDismissRequest = { dropdownMenuExpanded = false },
            anchorOffset = anchorOffset,
        ) {
            selections.forEachIndexed { index, selection ->
                SelectableDropdownMenuItem(
                    text = { Text(selection.label) },
                    selected = selection.value == value,
                    onClick = {
                        haptic()
                        dropdownMenuExpanded = false
                        onValueChanged(index, selection.value)
                    },
                    shapes = MenuDefaults.itemShape(index = index, count = selections.size),
                    selectedLeadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = null,
                            modifier = Modifier.size(MenuDefaults.LeadingIconSize),
                        )
                    },
                )
            }
        }
    }
}
