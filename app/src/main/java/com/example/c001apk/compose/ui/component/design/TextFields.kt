package com.example.c001apk.compose.ui.component.design

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.TextFieldColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.c001apk.compose.ui.theme.isMiuix
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
fun TextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    textStyle: TextStyle = LocalTextStyle.current,
    label: (@Composable () -> Unit)? = null,
    labelText: String? = null,
    placeholder: (@Composable () -> Unit)? = null,
    placeholderText: String? = null,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
    singleLine: Boolean = false,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    colors: TextFieldColors? = null,
) {
    if (isMiuix()) {
        FieldDecoration(modifier, value.isEmpty(), label, placeholder, leadingIcon != null) {
            top.yukonga.miuix.kmp.basic.TextField(
                value = value, onValueChange = onValueChange, modifier = Modifier.fillMaxWidth(),
                label = labelText ?: placeholderText.orEmpty(), useLabelAsPlaceholder = labelText == null,
                textStyle = textStyle.copy(color = MiuixTheme.colorScheme.onSurface),
                colors = top.yukonga.miuix.kmp.basic.TextFieldDefaults.textFieldColors(
                    backgroundColor = colors?.unfocusedContainerColor ?: MiuixTheme.colorScheme.secondaryContainer),
                leadingIcon = leadingIcon, trailingIcon = trailingIcon, singleLine = singleLine,
                maxLines = maxLines, keyboardOptions = keyboardOptions, keyboardActions = keyboardActions,
                visualTransformation = visualTransformation,
            )
        }
    } else if (colors == null) {
        androidx.compose.material3.OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = modifier,
            textStyle = textStyle,
            label = label ?: labelText?.let { { androidx.compose.material3.Text(it) } },
            placeholder = placeholder ?: placeholderText?.let { { androidx.compose.material3.Text(it) } },
            leadingIcon = leadingIcon,
            trailingIcon = trailingIcon,
            singleLine = singleLine,
            maxLines = maxLines,
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            visualTransformation = visualTransformation,
            shape = androidx.compose.material3.MaterialTheme.shapes.large,
            colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                unfocusedContainerColor = androidx.compose.material3.MaterialTheme.colorScheme.surfaceContainerLow,
                focusedContainerColor = androidx.compose.material3.MaterialTheme.colorScheme.surfaceContainerLow,
            ),
        )
    } else {
        androidx.compose.material3.TextField(
            value, onValueChange, modifier, textStyle = textStyle,
            label = label ?: labelText?.let { { androidx.compose.material3.Text(it) } },
            placeholder = placeholder ?: placeholderText?.let { { androidx.compose.material3.Text(it) } },
            leadingIcon = leadingIcon, trailingIcon = trailingIcon,
            singleLine = singleLine, maxLines = maxLines, keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions, visualTransformation = visualTransformation,
            shape = androidx.compose.material3.MaterialTheme.shapes.large,
            colors = colors,
        )
    }
}

@Composable
fun TextField(
    value: TextFieldValue,
    onValueChange: (TextFieldValue) -> Unit,
    modifier: Modifier = Modifier,
    textStyle: TextStyle = LocalTextStyle.current,
    label: (@Composable () -> Unit)? = null,
    labelText: String? = null,
    placeholder: (@Composable () -> Unit)? = null,
    placeholderText: String? = null,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
    singleLine: Boolean = false,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    colors: TextFieldColors? = null,
) {
    if (isMiuix()) {
        FieldDecoration(modifier, value.text.isEmpty(), label, placeholder, leadingIcon != null) {
            top.yukonga.miuix.kmp.basic.TextField(
                value = value, onValueChange = onValueChange, modifier = Modifier.fillMaxWidth(),
                label = labelText ?: placeholderText.orEmpty(), useLabelAsPlaceholder = labelText == null,
                textStyle = textStyle.copy(color = MiuixTheme.colorScheme.onSurface),
                colors = top.yukonga.miuix.kmp.basic.TextFieldDefaults.textFieldColors(
                    backgroundColor = colors?.unfocusedContainerColor ?: MiuixTheme.colorScheme.secondaryContainer),
                leadingIcon = leadingIcon, trailingIcon = trailingIcon, singleLine = singleLine,
                maxLines = maxLines, keyboardOptions = keyboardOptions, keyboardActions = keyboardActions,
                visualTransformation = visualTransformation,
            )
        }
    } else if (colors == null) {
        androidx.compose.material3.OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = modifier,
            textStyle = textStyle,
            label = label ?: labelText?.let { { androidx.compose.material3.Text(it) } },
            placeholder = placeholder ?: placeholderText?.let { { androidx.compose.material3.Text(it) } },
            leadingIcon = leadingIcon,
            trailingIcon = trailingIcon,
            singleLine = singleLine,
            maxLines = maxLines,
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            visualTransformation = visualTransformation,
            shape = androidx.compose.material3.MaterialTheme.shapes.large,
            colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                unfocusedContainerColor = androidx.compose.material3.MaterialTheme.colorScheme.surfaceContainerLow,
                focusedContainerColor = androidx.compose.material3.MaterialTheme.colorScheme.surfaceContainerLow,
            ),
        )
    } else {
        androidx.compose.material3.TextField(
            value, onValueChange, modifier, textStyle = textStyle,
            label = label ?: labelText?.let { { androidx.compose.material3.Text(it) } },
            placeholder = placeholder ?: placeholderText?.let { { androidx.compose.material3.Text(it) } },
            leadingIcon = leadingIcon, trailingIcon = trailingIcon,
            singleLine = singleLine, maxLines = maxLines, keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions, visualTransformation = visualTransformation,
            shape = androidx.compose.material3.MaterialTheme.shapes.large,
            colors = colors,
        )
    }
}

@Composable
fun OutlinedTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: (@Composable () -> Unit)? = null,
    placeholderText: String? = null,
    leadingIcon: (@Composable () -> Unit)? = null,
    singleLine: Boolean = false,
) {
    if (isMiuix()) {
        TextField(value, onValueChange, modifier, placeholder = placeholder, placeholderText = placeholderText,
            leadingIcon = leadingIcon, singleLine = singleLine)
    } else {
        androidx.compose.material3.OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = modifier,
            placeholder = placeholder ?: placeholderText?.let { { androidx.compose.material3.Text(it) } },
            leadingIcon = leadingIcon,
            singleLine = singleLine,
            shape = androidx.compose.material3.MaterialTheme.shapes.large,
            colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                unfocusedContainerColor = androidx.compose.material3.MaterialTheme.colorScheme.surfaceContainerLow,
                focusedContainerColor = androidx.compose.material3.MaterialTheme.colorScheme.surfaceContainerLow,
            ),
        )
    }
}

@Composable
fun OutlinedTextField(
    value: TextFieldValue,
    onValueChange: (TextFieldValue) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: (@Composable () -> Unit)? = null,
    placeholderText: String? = null,
    leadingIcon: (@Composable () -> Unit)? = null,
    singleLine: Boolean = false,
) {
    if (isMiuix()) {
        TextField(value, onValueChange, modifier, placeholder = placeholder, placeholderText = placeholderText,
            leadingIcon = leadingIcon, singleLine = singleLine)
    } else {
        androidx.compose.material3.OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = modifier,
            placeholder = placeholder ?: placeholderText?.let { { androidx.compose.material3.Text(it) } },
            leadingIcon = leadingIcon,
            singleLine = singleLine,
            shape = androidx.compose.material3.MaterialTheme.shapes.large,
            colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                unfocusedContainerColor = androidx.compose.material3.MaterialTheme.colorScheme.surfaceContainerLow,
                focusedContainerColor = androidx.compose.material3.MaterialTheme.colorScheme.surfaceContainerLow,
            ),
        )
    }
}

@Composable
private fun FieldDecoration(
    modifier: Modifier,
    empty: Boolean,
    label: (@Composable () -> Unit)?,
    placeholder: (@Composable () -> Unit)?,
    hasLeadingIcon: Boolean,
    field: @Composable () -> Unit,
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        label?.invoke()
        Box {
            field()
            if (empty && placeholder != null) {
                Box(Modifier.align(Alignment.CenterStart)
                    .padding(start = if (hasLeadingIcon) 52.dp else 16.dp, end = 16.dp)) {
                    CompositionLocalProvider(
                        LocalContentColor provides MiuixTheme.colorScheme.onSurfaceVariantSummary,
                        top.yukonga.miuix.kmp.theme.LocalContentColor provides MiuixTheme.colorScheme.onSurfaceVariantSummary,
                    ) {
                        placeholder()
                    }
                }
            }
        }
    }
}
