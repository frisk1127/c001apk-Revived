package com.example.c001apk.compose.ui.component.design

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.selection.selectable
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SwitchDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import top.yukonga.miuix.kmp.squircle.squircleBorder
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.RoundedCornerShape
import com.example.c001apk.compose.ui.theme.isMiuix
import top.yukonga.miuix.kmp.basic.Button as MiuixButton
import top.yukonga.miuix.kmp.basic.ButtonDefaults as MiuixButtonDefaults
import top.yukonga.miuix.kmp.basic.IconButton as MiuixIconButton
import top.yukonga.miuix.kmp.glass.GlassDialogButton
import top.yukonga.miuix.kmp.glass.GlassDialogButtonRole
import top.yukonga.miuix.kmp.glass.GlassFloatingActionButton
import top.yukonga.miuix.kmp.glass.GlassPopupDefaults
import top.yukonga.miuix.kmp.glass.GlassTopAppBarDefaults
import top.yukonga.miuix.kmp.glass.glass
import top.yukonga.miuix.kmp.glass.glassShadow
import top.yukonga.miuix.kmp.material.GlassDefaults
import top.yukonga.miuix.kmp.material.GlassShadows
import top.yukonga.miuix.kmp.material.GlassShape
import top.yukonga.miuix.kmp.material.drawEdgeStroke
import top.yukonga.miuix.kmp.material.drawGlassMask
import top.yukonga.miuix.kmp.material.isRuntimeShaderSupported
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.MiuixIndication

internal val LocalPrimaryDialogAction = compositionLocalOf { false }
internal val NoNativeHaptics = object : HapticFeedback {
    override fun performHapticFeedback(hapticFeedbackType: HapticFeedbackType) = Unit
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun Button(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: ButtonColors? = null,
    contentPadding: PaddingValues? = null,
    content: @Composable RowScope.() -> Unit,
) {
    if (isMiuix()) {
        val nativeColors = colors?.let {
            MiuixButtonDefaults.buttonColors(it.containerColor, it.disabledContainerColor,
                it.contentColor, it.disabledContentColor)
        } ?: MiuixButtonDefaults.buttonColorsPrimary()
        val foreground = if (enabled) nativeColors.contentColor else nativeColors.disabledContentColor
        MiuixButton(onClick, modifier, enabled, insideMargin = contentPadding ?: MiuixButtonDefaults.InsideMargin, colors = nativeColors) {
            CompositionLocalProvider(
                LocalContentColor provides foreground,
                top.yukonga.miuix.kmp.theme.LocalContentColor provides foreground,
                LocalTextStyle provides MiuixTheme.textStyles.button.copy(
                    color = foreground,
                ),
            ) {
                content()
            }
        }
    } else {
        androidx.compose.material3.Button(
            onClick = onClick,
            shapes = ButtonDefaults.shapes(),
            modifier = modifier,
            enabled = enabled,
            colors = colors ?: ButtonDefaults.buttonColors(),
            contentPadding = contentPadding ?: ButtonDefaults.ContentPadding,
            content = content,
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun OutlinedButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentPadding: PaddingValues? = null,
    content: @Composable RowScope.() -> Unit,
) {
    if (isMiuix()) {
        val colors = MiuixButtonDefaults.buttonColors()
        val foreground = if (enabled) colors.contentColor else colors.disabledContentColor
        MiuixButton(onClick, modifier, enabled, colors = colors,
            insideMargin = contentPadding ?: MiuixButtonDefaults.InsideMargin) {
            CompositionLocalProvider(
                LocalContentColor provides foreground,
                top.yukonga.miuix.kmp.theme.LocalContentColor provides foreground,
                LocalTextStyle provides MiuixTheme.textStyles.button.copy(color = foreground),
                content = { content() },
            )
        }
    } else {
        androidx.compose.material3.OutlinedButton(
            onClick = onClick,
            shapes = ButtonDefaults.shapes(),
            modifier = modifier,
            enabled = enabled,
            contentPadding = contentPadding ?: ButtonDefaults.ContentPadding,
            content = content,
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun StyleButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    primary: Boolean = false,
    content: @Composable RowScope.() -> Unit,
) {
    if (isMiuix()) {
        if (LocalDialogAction.current && com.example.c001apk.compose.ui.theme.isMiuixOs4()) {
            val role = if (primary) GlassDialogButtonRole.Primary else GlassDialogButtonRole.Normal
            val foreground = if (primary) {
                if (enabled) MiuixTheme.colorScheme.onPrimary else MiuixTheme.colorScheme.disabledOnPrimaryButton
            } else {
                if (enabled) MiuixTheme.colorScheme.onSurface else MiuixTheme.colorScheme.disabledOnSurface
            }
            GlassDialogButton(
                onClick = onClick,
                modifier = modifier.fillMaxWidth().heightIn(min = 48.dp),
                enabled = enabled,
                role = role,
            ) {
                CompositionLocalProvider(
                    LocalContentColor provides foreground,
                    top.yukonga.miuix.kmp.theme.LocalContentColor provides foreground,
                    LocalTextStyle provides MiuixTheme.textStyles.button.copy(color = foreground),
                ) { content() }
            }
        } else {
            val nativeColors = if (primary) MiuixButtonDefaults.buttonColorsPrimary()
                else MiuixButtonDefaults.buttonColors()
            val foreground = if (enabled) nativeColors.contentColor else nativeColors.disabledContentColor
            MiuixButton(
                onClick = onClick,
                modifier = modifier,
                enabled = enabled,
                colors = nativeColors,
            ) {
                CompositionLocalProvider(
                    LocalContentColor provides foreground,
                    top.yukonga.miuix.kmp.theme.LocalContentColor provides foreground,
                    LocalTextStyle provides MiuixTheme.textStyles.button.copy(color = foreground),
                ) { content() }
            }
        }
    } else {
        androidx.compose.material3.FilledTonalButton(
            onClick = onClick, modifier = modifier, enabled = enabled,
            shapes = ButtonDefaults.shapes(),
            colors = if (primary) ButtonDefaults.filledTonalButtonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            ) else ButtonDefaults.filledTonalButtonColors(),
            content = content,
        )
    }
}

@Composable
fun MiuixTopBarIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    if (com.example.c001apk.compose.ui.theme.isMiuixOs4()) {
        val size = GlassTopAppBarDefaults.ButtonSize
        val shape = remember(size) { GlassShape(size / 2) }
        val surfaceAlpha = rememberTopBarButtonSurfaceAlpha().coerceIn(0f, 1f)
        val keepMaterial = surfaceAlpha > 0.001f
        val effectiveBackdrop = activeGlassBackdrop()?.takeIf { isRuntimeShaderSupported() }
        val material = GlassPopupDefaults.material()
        val stroke = GlassTopAppBarDefaults.buttonStroke()
        val fill = GlassTopAppBarDefaults.buttonFill()
        val pressedOverlay = GlassTopAppBarDefaults.buttonPressedOverlay()
        val interactionSource = remember { MutableInteractionSource() }
        val indication = remember(pressedOverlay) {
            MiuixIndication(
                color = pressedOverlay.copy(alpha = 1f),
                pressAlpha = pressedOverlay.alpha,
                hoverAlpha = 0f,
                focusAlpha = 0f,
            )
        }
        Box(
            modifier = modifier
                .size(size)
                .glassShadow(shape, GlassShadows.Regular, surfaceAlpha)
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = onClick,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .graphicsLayer { alpha = surfaceAlpha }
                    .then(
                        if (effectiveBackdrop != null) {
                            Modifier.glass(
                                backdrop = effectiveBackdrop,
                                shape = shape,
                                style = GlassDefaults.Style,
                                alpha = surfaceAlpha,
                                material = material,
                                stroke = stroke.takeIf { keepMaterial },
                                enabled = keepMaterial,
                                shading = false,
                            )
                        } else {
                            Modifier
                                .then(
                                    if (isRuntimeShaderSupported()) {
                                        Modifier.graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                                    } else {
                                        Modifier.clip(shape)
                                    },
                                )
                                .background(fill.copy(alpha = fill.alpha * surfaceAlpha))
                                .drawWithContent {
                                    drawContent()
                                    if (keepMaterial) {
                                        drawEdgeStroke(shape, stroke, surfaceAlpha)
                                    }
                                    drawGlassMask(shape)
                                }
                        },
                    ),
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clip(shape)
                    .indication(interactionSource, indication),
            )
            content()
        }
    } else {
        MiuixIconButton(
            onClick = onClick,
            modifier = modifier,
            minWidth = 44.dp,
            minHeight = 44.dp,
            content = content,
        )
    }
}

@Composable
fun FilledTonalButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit,
) = StyleButton(onClick, modifier, enabled, content = content)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun TextButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit,
) {
    if (isMiuix()) {
        StyleButton(onClick, modifier, enabled, LocalPrimaryDialogAction.current, content)
    } else {
        androidx.compose.material3.TextButton(
            onClick = onClick,
            modifier = modifier,
            enabled = enabled,
            shapes = ButtonDefaults.shapes(),
            content = content,
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun IconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    interactionSource: MutableInteractionSource? = null,
    content: @Composable () -> Unit,
) {
    if (isMiuix()) {
        MiuixIconButton(onClick, modifier, enabled, minHeight = 48.dp, minWidth = 48.dp, content = content)
    } else {
        androidx.compose.material3.IconButton(
            onClick = onClick,
            modifier = modifier,
            enabled = enabled,
            shapes = IconButtonDefaults.shapes(),
            interactionSource = interactionSource,
            content = content,
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun OutlinedIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    border: BorderStroke? = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    content: @Composable () -> Unit,
) {
    if (isMiuix()) {
        val outlined = when (val brush = border?.brush) {
            is SolidColor -> modifier.squircleBorder(border.width, brush.value,
                top.yukonga.miuix.kmp.basic.IconButtonDefaults.CornerRadius)
            null -> modifier
            else -> modifier.border(border, RoundedCornerShape(top.yukonga.miuix.kmp.basic.IconButtonDefaults.CornerRadius))
        }
        MiuixIconButton(onClick, outlined, minWidth = 48.dp, minHeight = 48.dp, content = content)
    } else {
        androidx.compose.material3.OutlinedIconButton(
            onClick = onClick,
            modifier = modifier,
            shapes = IconButtonDefaults.shapes(),
            border = border,
            content = content,
        )
    }
}

@Composable
fun FloatingActionButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = Color.Unspecified,
    contentColor: Color = Color.Unspecified,
    content: @Composable () -> Unit,
) {
    if (isMiuix()) {
        val resolvedContainer = containerColor.takeOrElse { MiuixTheme.colorScheme.primary }
        val resolvedContent = contentColor.takeOrElse { MiuixTheme.colorScheme.onPrimary }
        if (com.example.c001apk.compose.ui.theme.isMiuixOs4()) {
            GlassFloatingActionButton(
                onClick = onClick,
                modifier = modifier,
                backdrop = null,
                fill = resolvedContainer,
            ) {
                CompositionLocalProvider(
                    LocalContentColor provides resolvedContent,
                    top.yukonga.miuix.kmp.theme.LocalContentColor provides resolvedContent,
                    content = content,
                )
            }
        } else {
            top.yukonga.miuix.kmp.basic.FloatingActionButton(
                onClick = onClick,
                modifier = modifier,
                containerColor = resolvedContainer,
            ) {
                CompositionLocalProvider(
                    LocalContentColor provides resolvedContent,
                    top.yukonga.miuix.kmp.theme.LocalContentColor provides resolvedContent,
                    content = content,
                )
            }
        }
    } else {
        androidx.compose.material3.FloatingActionButton(
            onClick = onClick,
            modifier = modifier,
            shape = MaterialTheme.shapes.large,
            containerColor = containerColor.takeOrElse { MaterialTheme.colorScheme.primaryContainer },
            contentColor = contentColor.takeOrElse { MaterialTheme.colorScheme.onPrimaryContainer },
            content = content,
        )
    }
}

@Composable
fun Switch(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val switchHaptics = com.example.c001apk.compose.ui.component.rememberSwitchHapticController()
    if (isMiuix()) {
        CompositionLocalProvider(LocalHapticFeedback provides switchHaptics.hapticFeedback) {
            top.yukonga.miuix.kmp.basic.Switch(checked, onCheckedChange, modifier, enabled = enabled)
        }
    } else {
        androidx.compose.material3.Switch(
            checked = checked,
            onCheckedChange = onCheckedChange?.let { callback ->
                { next ->
                    switchHaptics.triggerIfNotHandledBySwitch()
                    callback(next)
                }
            },
            modifier = modifier,
            enabled = enabled,
            thumbContent = if (checked) {
                {
                    androidx.compose.material3.Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        modifier = Modifier.size(SwitchDefaults.IconSize),
                    )
                }
            } else null,
        )
    }
}

@Composable
fun RadioButton(selected: Boolean, onClick: (() -> Unit)?, modifier: Modifier = Modifier) {
    if (isMiuix()) {
        val selection = if (onClick != null) Modifier.selectable(selected, role = Role.RadioButton, onClick = onClick)
            else Modifier.semantics { this.selected = selected; role = Role.RadioButton }
        Box(modifier.then(selection)) { ChoiceIndicator(selected) }
    } else {
        androidx.compose.material3.RadioButton(selected, onClick, modifier)
    }
}

@Composable
fun Slider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
) {
    if (isMiuix()) {
        top.yukonga.miuix.kmp.basic.Slider(
            value = value, onValueChange = onValueChange, modifier = modifier,
            valueRange = valueRange,
            hapticEffect = top.yukonga.miuix.kmp.basic.SliderDefaults.SliderHapticEffect.None,
        )
    } else {
        androidx.compose.material3.Slider(value, onValueChange, modifier, valueRange = valueRange)
    }
}
