package com.example.c001apk.compose.ui.component

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.c001apk.compose.ui.component.design.Icon
import com.example.c001apk.compose.ui.component.design.MiuixSymbols
import com.example.c001apk.compose.ui.component.design.MiuixTopBarIconButton
import com.example.c001apk.compose.ui.theme.isMiuix
import com.example.c001apk.compose.util.composeClick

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

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun BackButton(
    modifier: Modifier = Modifier,
    inTopBar: Boolean = true,
    onBackClick: () -> Unit,
) {
    val throttledClick = composeClick { onBackClick() }
    val hapticBack = rememberHapticClick(onClick = throttledClick)
    if (isMiuix()) {
        if (inTopBar && com.example.c001apk.compose.ui.theme.isMiuixOs4()) {
            MiuixTopBarIconButton(
                modifier = modifier,
                onClick = hapticBack,
            ) {
                top.yukonga.miuix.kmp.basic.Icon(
                    imageVector = MiuixSymbols.Back,
                    contentDescription = "返回",
                    modifier = Modifier.size(24.dp),
                    tint = top.yukonga.miuix.kmp.theme.MiuixTheme.colorScheme.onSurface,
                )
            }
        } else {
            top.yukonga.miuix.kmp.basic.IconButton(
                modifier = modifier,
                minWidth = 44.dp,
                minHeight = 44.dp,
                onClick = hapticBack,
            ) {
                top.yukonga.miuix.kmp.basic.Icon(
                    imageVector = MiuixSymbols.Back,
                    contentDescription = "返回",
                    tint = top.yukonga.miuix.kmp.theme.MiuixTheme.colorScheme.onSurface,
                )
            }
        }
    } else {
        FilledTonalIconButton(
            modifier = modifier.padding(start = 4.dp),
            shapes = IconButtonDefaults.shapes(),
            colors = IconButtonDefaults.filledTonalIconButtonColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                contentColor = MaterialTheme.colorScheme.onSurface,
            ),
            onClick = hapticBack,
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                contentDescription = "返回",
                modifier = Modifier.size(20.dp),
            )
        }
    }
}
