package com.example.c001apk.compose.ui.component

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.c001apk.compose.ui.component.design.Icon
import com.example.c001apk.compose.ui.component.design.IconButton
import com.example.c001apk.compose.ui.component.design.MiuixSymbols
import com.example.c001apk.compose.ui.theme.isMiuix
import com.example.c001apk.compose.util.composeClick
import top.yukonga.miuix.kmp.glass.GlassIconButton

/**
 * Created by bggRGjQaUbCoE on 2024/6/2
 */
@Composable
fun BackButton(
    onBackClick: () -> Unit,
) = BackButton(
    modifier = Modifier,
    inTopBar = true,
    onBackClick = onBackClick,
)

@Composable
fun BackButton(
    modifier: Modifier = Modifier,
    inTopBar: Boolean = true,
    onBackClick: () -> Unit,
) {
    if (isMiuix()) {
        if (inTopBar && com.example.c001apk.compose.ui.theme.isMiuixOs4()) {
            GlassIconButton(
                modifier = modifier,
                surfaceAlpha = com.example.c001apk.compose.ui.component.design.rememberTopBarButtonSurfaceAlpha(),
                onClick = composeClick { onBackClick() },
            ) {
                top.yukonga.miuix.kmp.basic.Icon(
                    imageVector = MiuixSymbols.Back,
                    contentDescription = "返回",
                )
            }
        } else {
            top.yukonga.miuix.kmp.basic.IconButton(
                modifier = modifier,
                minWidth = 44.dp,
                minHeight = 44.dp,
                onClick = composeClick { onBackClick() },
            ) {
                top.yukonga.miuix.kmp.basic.Icon(
                    imageVector = MiuixSymbols.Back,
                    contentDescription = "返回",
                )
            }
        }
    } else {
        IconButton(
            modifier = modifier,
            onClick = composeClick {
                onBackClick()
            }
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                contentDescription = "返回"
            )
        }
    }
}
