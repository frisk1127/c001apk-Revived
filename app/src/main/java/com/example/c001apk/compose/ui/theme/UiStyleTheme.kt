package com.example.c001apk.compose.ui.theme

import com.example.c001apk.compose.ui.component.design.GlassOverlayHost
import com.example.c001apk.compose.ui.component.design.GlassOverlayHostLayer
import com.example.c001apk.compose.ui.component.design.LocalGlassOverlayHost
import com.example.c001apk.compose.ui.component.design.LocalModalBlur
import com.example.c001apk.compose.ui.component.design.LocalWindowBackdrop
import com.example.c001apk.compose.ui.component.design.LocalWindowBackdropState
import com.example.c001apk.compose.ui.component.design.ModalBlurState
import com.example.c001apk.compose.ui.component.design.WindowBackdropState
import com.example.c001apk.compose.ui.component.design.isMiuixWindowBlurEnabled
import com.example.c001apk.compose.ui.component.design.rememberModalBlurState
import com.example.c001apk.compose.ui.component.design.modalBackgroundBlur
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.LocalOverscrollFactory
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.example.c001apk.compose.UiStyle
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.blur.LayerBackdrop
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.theme.ColorSchemeMode
import top.yukonga.miuix.kmp.theme.Colors
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.ThemeColorSpec
import top.yukonga.miuix.kmp.theme.ThemeController
import top.yukonga.miuix.kmp.theme.ThemePaletteStyle

val LocalUiStyle = compositionLocalOf { UiStyle.MD3 }
val LocalMiuixOs4Style = compositionLocalOf { true }

@Composable
fun isMiuix() = LocalUiStyle.current == UiStyle.MIUIX

@Composable
fun isMiuixOs4() = isMiuix() && LocalMiuixOs4Style.current

@Composable
fun rememberMiuixController(
    dark: Boolean,
    keyColor: Color?,
    pureBlack: Boolean,
    paletteStyle: String,
    colorSpec: Int = 0,
): ThemeController {
    val controller = remember(dark, keyColor, paletteStyle, colorSpec) {
        ThemeController(
            colorSchemeMode = if (dark) ColorSchemeMode.MonetDark else ColorSchemeMode.MonetLight,
            keyColor = keyColor,
            colorSpec = if (colorSpec == 1) ThemeColorSpec.Spec2021 else ThemeColorSpec.Spec2025,
            paletteStyle = ThemePaletteStyle.entries.firstOrNull { it.name == paletteStyle }
                ?: ThemePaletteStyle.TonalSpot,
        )
    }
    val colors = controller.currentColors()
    // Keep card surfaces (surfaceContainer) elevated above pure black so cards remain distinct.
    return if (dark && pureBlack) remember(colors) {
        ThemeController(
            ColorSchemeMode.Dark,
            darkColors = colors.copy(
                background = Color.Black,
                surface = Color.Black,
            ),
        )
    } else controller
}

fun ColorScheme.withMiuixSurfaces(colors: Colors): ColorScheme = copy(
    primary = colors.primary,
    onPrimary = colors.onPrimary,
    primaryContainer = colors.tertiaryContainer,
    onPrimaryContainer = colors.onTertiaryContainer,
    error = colors.error,
    onError = colors.onError,
    errorContainer = colors.errorContainer,
    onErrorContainer = colors.onErrorContainer,
    outline = colors.outline,
    background = colors.surface,
    onBackground = colors.onSurface,
    surface = colors.background,
    onSurface = colors.onBackground,
    surfaceVariant = colors.secondaryContainer,
    onSurfaceVariant = colors.onSurfaceVariantSummary,
    surfaceContainerLowest = colors.surface,
    surfaceContainerLow = colors.background,
    surfaceContainer = colors.surfaceContainer,
    surfaceContainerHigh = colors.surfaceContainerHigh,
    surfaceContainerHighest = colors.surfaceContainerHighest,
    surfaceBright = colors.surfaceContainer,
    outlineVariant = colors.dividerLine,
)

@Composable
fun UiStyleTheme(
    style: UiStyle,
    controller: ThemeController,
    os4Style: Boolean = true,
    provideWindowHost: Boolean = true,
    transparentWindowHost: Boolean = false,
    content: @Composable () -> Unit,
) {
    val materialIndication = LocalIndication.current
    val materialOverscroll = LocalOverscrollFactory.current
    // Keep the provider tree stable so a style change does not discard page state.
    val modalBlur = rememberModalBlurState()
    val overlayHost = remember { GlassOverlayHost() }
    val windowBackdropState = remember { WindowBackdropState() }
    MiuixTheme(controller = controller) {
        CompositionLocalProvider(
            LocalUiStyle provides style,
            LocalMiuixOs4Style provides os4Style,
            LocalModalBlur provides modalBlur,
            LocalWindowBackdropState provides windowBackdropState,
            LocalGlassOverlayHost provides overlayHost,
            LocalOverscrollFactory provides if (style == UiStyle.MIUIX) LocalOverscrollFactory.current else materialOverscroll,
            LocalIndication provides if (style == UiStyle.MIUIX) LocalIndication.current
                else materialIndication,
        ) {
            if (!provideWindowHost) {
                content()
            } else Box(Modifier.fillMaxSize()) {
                val windowBlur = !transparentWindowHost && isMiuixWindowBlurEnabled()
                val windowBackdrop = if (windowBlur) rememberLayerBackdrop(backgroundColor = MiuixTheme.colorScheme.surface) else null
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = Color.Transparent,
                    contentWindowInsets = WindowInsets(0, 0, 0, 0),
                ) { padding ->
                    WindowBackdropBox(
                        windowBackdrop = windowBackdrop,
                        state = windowBackdropState,
                        modalBlur = modalBlur,
                        modifier = Modifier.fillMaxSize().padding(padding),
                    ) {
                        CompositionLocalProvider(LocalWindowBackdrop provides windowBackdrop) {
                            content()
                        }
                    }
                }
                // Drawn above Scaffold (including GlassBottomSheet/GlassDialog) so menus inside sheets stay visible.
                GlassOverlayHostLayer(overlayHost, Modifier.fillMaxSize())
            }
        }
    }
}

@Composable
private fun WindowBackdropBox(
    windowBackdrop: LayerBackdrop?,
    state: WindowBackdropState,
    modalBlur: ModalBlurState,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val recording by remember(state) { derivedStateOf { state.consumers.isNotEmpty() } }
    Box(
        modifier
            .then(if (windowBackdrop != null && recording) Modifier.layerBackdrop(windowBackdrop) else Modifier)
            .modalBackgroundBlur(modalBlur),
    ) {
        content()
    }
}
