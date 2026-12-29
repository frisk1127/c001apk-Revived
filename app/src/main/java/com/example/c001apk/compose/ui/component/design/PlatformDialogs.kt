package com.example.c001apk.compose.ui.component.design

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.DialogInterface
import android.graphics.Bitmap
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.view.PixelCopy
import android.view.ViewGroup
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.GraphicsLayerScope
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.c001apk.compose.UiStyle
import com.example.c001apk.compose.logic.providable.LocalUserPreferences
import com.example.c001apk.compose.logic.repository.UserPreferencesRepository
import com.example.c001apk.compose.ui.theme.C001apkComposeTheme
import com.example.c001apk.compose.ui.theme.isMiuix
import com.example.c001apk.compose.ui.theme.isMiuixOs4
import com.example.c001apk.compose.util.CookieUtil
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import top.yukonga.miuix.kmp.blur.Backdrop
import top.yukonga.miuix.kmp.squircle.squircleClip

private class WindowSnapshotBackdrop(
    private val snapshot: ImageBitmap,
    private val windowSize: IntSize,
) : Backdrop {
    override val isCoordinatesDependent: Boolean = true

    override fun DrawScope.drawBackdrop(
        density: Density,
        coordinates: LayoutCoordinates?,
        layerBlock: (GraphicsLayerScope.() -> Unit)?,
        extraPaddingPx: Float,
    ) {
        val pos = coordinates?.positionInWindow() ?: Offset.Zero
        translate(left = -pos.x, top = -pos.y) {
            drawImage(image = snapshot, dstSize = windowSize)
        }
    }
}

@EntryPoint
@InstallIn(SingletonComponent::class)
interface DialogPreferencesEntryPoint {
    fun preferences(): UserPreferencesRepository
}

data class DialogAction(val label: String, val primary: Boolean = false, val onClick: () -> Unit = {})

/** Hosts themed Compose content for the WebView, gallery and native rich-text editor. */
fun showAppDialog(
    context: Context,
    title: String,
    message: String? = null,
    actions: List<DialogAction> = listOf(DialogAction("确定", primary = true)),
    choices: List<DialogAction> = emptyList(),
    cancelable: Boolean = true,
    content: (@Composable () -> Unit)? = null,
): DialogInterface {
    var current = context
    while (current is ContextWrapper && current !is Activity) current = current.baseContext
    val activity = current as? Activity ?: error("A dialog requires an Activity context")
    val root = activity.window.decorView as ViewGroup
    val host = ComposeView(activity).apply {
        setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
        tag = "themed-platform-dialog"
    }
    val repository = EntryPointAccessors.fromApplication(context.applicationContext,
        DialogPreferencesEntryPoint::class.java).preferences()
    val visible = mutableStateOf(true)
    val snapshotBitmap = mutableStateOf<Bitmap?>(null)
    var nextAction: (() -> Unit)? = null
    var attached = false
    var finished = false
    val handler = Handler(Looper.getMainLooper())
    val lifecycle = (activity as? LifecycleOwner)?.lifecycle
    var lifecycleObserver: DefaultLifecycleObserver? = null
    fun cleanup(runPendingAction: Boolean) {
        if (!finished) {
            finished = true
            handler.removeCallbacksAndMessages(null)
            lifecycleObserver?.let { lifecycle?.removeObserver(it) }
            lifecycleObserver = null
            if (attached) {
                runCatching { root.removeView(host) }
                attached = false
            }
            host.disposeComposition()
            snapshotBitmap.value = null
            if (runPendingAction) nextAction?.invoke()
            nextAction = null
        }
    }
    val finish = Runnable { cleanup(runPendingAction = true) }
    lifecycleObserver = object : DefaultLifecycleObserver {
        override fun onDestroy(owner: LifecycleOwner) {
            cleanup(runPendingAction = false)
        }
    }
    lifecycle?.addObserver(lifecycleObserver!!)
    val handle = object : DialogInterface {
        override fun cancel() = dismiss()
        override fun dismiss() {
            visible.value = false
            handler.postDelayed(finish, 750)
        }
    }
    host.setContent {
        val prefs by repository.data.collectAsStateWithLifecycle(initialValue = null)
        val rawSnapshot = snapshotBitmap.value
        val imageSnapshot: ImageBitmap? = remember(rawSnapshot) {
            rawSnapshot?.takeIf { !it.isRecycled }?.asImageBitmap()
        }
        prefs?.let { preferences ->
            CompositionLocalProvider(LocalUserPreferences provides preferences) {
                C001apkComposeTheme(darkTheme = preferences.isDarkMode(), themeType = preferences.themeType,
                    seedColor = preferences.seedColor, materialYou = preferences.materialYou,
                    pureBlack = preferences.pureBlack, paletteStyle = preferences.paletteStyle,
                    fontScale = preferences.fontScale, contentScale = preferences.contentScale,
                    uiStyle = preferences.uiStyle, applySystemBars = false, transparentWindowHost = true) {
                    val close = { handle.dismiss() }
                    val body: @Composable () -> Unit = {
                        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            Column(
                                Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(if (!isMiuix() && choices.isNotEmpty()) 2.dp else 0.dp),
                            ) {
                                message?.let { Text(it) }
                                content?.invoke()
                                choices.forEachIndexed { index, choice ->
                                    val select = { nextAction = choice.onClick; handle.dismiss() }
                                    if (isMiuix()) top.yukonga.miuix.kmp.basic.BasicComponent(
                                        title = choice.label,
                                        modifier = Modifier.squircleClip(12.dp),
                                        onClick = select,
                                    )
                                    else {
                                        @OptIn(androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class)
                                        androidx.compose.material3.SegmentedListItem(
                                            onClick = select,
                                            shapes = androidx.compose.material3.ListItemDefaults.segmentedShapes(
                                                index = index,
                                                count = choices.size,
                                            ),
                                            colors = androidx.compose.material3.ListItemDefaults.segmentedColors(
                                                containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surfaceContainerLow,
                                            ),
                                        ) {
                                            androidx.compose.material3.Text(
                                                text = choice.label,
                                                style = androidx.compose.material3.MaterialTheme.typography.bodyLarge,
                                            )
                                        }
                                    }
                                }
                            }
                            val buttons = actions.map { action ->
                                val button: @Composable () -> Unit = {
                                    StyleButton(primary = action.primary, onClick = {
                                        nextAction = action.onClick
                                        handle.dismiss()
                                    }) { Text(action.label) }
                                }
                                button
                            }
                            if (isMiuix()) DialogActions(buttons)
                            else if (buttons.isNotEmpty()) {
                                FlowRow(
                                    Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp, androidx.compose.ui.Alignment.End),
                                ) {
                                    buttons.forEach { it() }
                                }
                            }
                        }
                    }
                    if (isMiuix()) {
                        if (isMiuixOs4()) {
                            val blurEnabled = isMiuixWindowBlurEnabled()
                            val dialogBackdrop = remember(imageSnapshot, blurEnabled, root.width, root.height) {
                                if (blurEnabled && imageSnapshot != null && root.width > 0 && root.height > 0) {
                                    WindowSnapshotBackdrop(imageSnapshot, IntSize(root.width, root.height))
                                } else null
                            }
                            top.yukonga.miuix.kmp.glass.GlassDialog(
                                show = visible.value,
                                title = title,
                                backdrop = dialogBackdrop,
                                onDismissRequest = if (cancelable) close else ({}),
                                onDismissFinished = { handler.removeCallbacks(finish); finish.run() },
                                content = body,
                            )
                        } else {
                            top.yukonga.miuix.kmp.overlay.OverlayDialog(
                                show = visible.value,
                                title = title,
                                onDismissRequest = if (cancelable) close else ({}),
                                onDismissFinished = { handler.removeCallbacks(finish); finish.run() },
                                content = body,
                            )
                        }
                    } else if (visible.value) {
                        androidx.compose.material3.AlertDialog(
                            onDismissRequest = { if (cancelable) close() },
                            containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surfaceContainerHigh,
                            shape = androidx.compose.material3.MaterialTheme.shapes.extraLarge,
                            title = {
                                androidx.compose.material3.Text(
                                    text = title,
                                    style = androidx.compose.material3.MaterialTheme.typography.headlineSmall,
                                )
                            },
                            text = body,
                            confirmButton = {
                                if (actions.isEmpty() && cancelable) {
                                    androidx.compose.material3.TextButton(onClick = close) {
                                        androidx.compose.material3.Text("取消")
                                    }
                                }
                            },
                            properties = androidx.compose.ui.window.DialogProperties(
                                dismissOnBackPress = cancelable,
                                dismissOnClickOutside = cancelable,
                            ),
                        )
                    } else LaunchedEffect(Unit) { handler.removeCallbacks(finish); finish.run() }
                }
            }
        }
    }
    fun attachHost() {
        if (!finished && !attached && !activity.isFinishing && !activity.isDestroyed) {
            attached = true
            root.addView(host, ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT))
        }
    }
    val needBackdropSnapshot =
        CookieUtil.uiStyle == UiStyle.MIUIX &&
            CookieUtil.miuixOs4Blur &&
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !activity.isFinishing &&
            !activity.isDestroyed &&
            root.width > 0 &&
            root.height > 0
    if (needBackdropSnapshot) {
        val bitmap = runCatching {
            Bitmap.createBitmap(root.width, root.height, Bitmap.Config.ARGB_8888)
        }.getOrNull()
        if (bitmap != null) {
            val fallback = Runnable { attachHost() }
            handler.postDelayed(fallback, 120)
            runCatching {
                PixelCopy.request(activity.window, bitmap, { result ->
                    handler.removeCallbacks(fallback)
                    if (!finished && !activity.isFinishing && !activity.isDestroyed && result == PixelCopy.SUCCESS) {
                        snapshotBitmap.value = bitmap
                    }
                    attachHost()
                }, handler)
            }.onFailure {
                handler.removeCallbacks(fallback)
                attachHost()
            }
        } else {
            attachHost()
        }
    } else {
        attachHost()
    }
    return handle
}
