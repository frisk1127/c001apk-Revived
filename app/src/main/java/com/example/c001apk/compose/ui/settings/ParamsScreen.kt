package com.example.c001apk.compose.ui.settings

import com.example.c001apk.compose.ui.component.design.pageScroll
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.ui.unit.dp
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.foundation.text.selection.SelectionContainer
import com.example.c001apk.compose.ui.component.settings.PreferenceTopBar
import com.example.c001apk.compose.ui.component.design.AlertDialog
import com.example.c001apk.compose.ui.component.design.Text
import com.example.c001apk.compose.ui.component.design.TextButton
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import com.example.c001apk.compose.ui.component.design.Scaffold
import com.example.c001apk.compose.ui.component.design.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.c001apk.compose.R
import com.example.c001apk.compose.constant.Constants
import com.example.c001apk.compose.logic.providable.LocalUserPreferences
import com.example.c001apk.compose.ui.component.BackButton
import com.example.c001apk.compose.ui.component.settings.BasicListItem
import com.example.c001apk.compose.ui.component.settings.SegmentedPreferenceGroup
import com.example.c001apk.compose.ui.theme.isMiuix
import top.yukonga.miuix.kmp.preference.ArrowPreference
import com.example.c001apk.compose.util.TokenDeviceUtils.encode
import com.example.c001apk.compose.util.Utils.randomMacAddress

/**
 * Created by bggRGjQaUbCoE on 2024/6/1
 */
@OptIn(ExperimentalMaterial3Api::class, androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ParamsScreen(
    viewModel: SettingsViewModel = hiltViewModel(),
    onBackClick: () -> Unit
) {

    val rememberScrollState = rememberScrollState()
    val prefs = LocalUserPreferences.current
    val miuix = isMiuix()
    val behavior = MiuixScrollBehavior()
    val md3ScrollBehavior = androidx.compose.material3.TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    Scaffold(
        modifier = Modifier.fillMaxSize().nestedScroll(if (miuix) behavior.nestedScrollConnection else md3ScrollBehavior.nestedScrollConnection),
        topBar = { PreferenceTopBar(stringResource(R.string.params_title), behavior, onBack = onBackClick, md3ScrollBehavior = md3ScrollBehavior) },
    ) { paddingValues ->
        com.example.c001apk.compose.ui.component.design.ReportHeaderScroll(rememberScrollState.value > 0)
        Column(
            Modifier
                .fillMaxSize()
                .pageScroll(rememberScrollState, paddingValues)
        ) {

            SegmentedPreferenceGroup(
                title = "应用信息",
                items = listOf(
                    {
                        ParamsItem(
                            title = stringResource(id = R.string.params_version_name),
                            data = prefs.versionName.ifEmpty { null }
                        ) {
                            viewModel.setVersionName(it)
                            viewModel.setUserAgent(
                                "Dalvik/2.1.0 (Linux; U; Android ${prefs.androidVersion}; ${prefs.model} ${prefs.buildNumber}) (#Build; ${prefs.brand}; ${prefs.model}; ${prefs.buildNumber}; ${prefs.androidVersion}) +CoolMarket/$it-${prefs.versionCode}-${Constants.MODE}"
                            )
                        }
                    },
                    {
                        ParamsItem(
                            title = stringResource(id = R.string.params_api_version),
                            data = prefs.apiVersion.ifEmpty { null }
                        ) {
                            viewModel.setApiVersion(it)
                        }
                    },
                    {
                        ParamsItem(
                            title = stringResource(id = R.string.params_version_code),
                            data = prefs.versionCode.ifEmpty { null }
                        ) {
                            viewModel.setVersionCode(it)
                            viewModel.setUserAgent(
                                "Dalvik/2.1.0 (Linux; U; Android ${prefs.androidVersion}; ${prefs.model} ${prefs.buildNumber}) (#Build; ${prefs.brand}; ${prefs.model}; ${prefs.buildNumber}; ${prefs.androidVersion}) +CoolMarket/${prefs.versionName}-$it-${Constants.MODE}"
                            )
                        }
                    },
                ),
            )
            SegmentedPreferenceGroup(
                title = "设备信息",
                items = listOf(
                    {
                        ParamsItem(
                            title = stringResource(id = R.string.params_manufacturer),
                            data = prefs.manufacturer.ifEmpty { null }
                        ) {
                            viewModel.setManufacturer(it)
                            viewModel.setXAppDevice(
                                encode("${prefs.szlmId}; ; ; ${randomMacAddress()}; $it; ${prefs.brand}; ${prefs.model}; ${prefs.buildNumber}; null")
                            )
                        }
                    },
                    {
                        ParamsItem(
                            title = stringResource(id = R.string.params_brand),
                            data = prefs.brand.ifEmpty { null }
                        ) {
                            viewModel.setBrand(it)
                            viewModel.setXAppDevice(
                                encode("${prefs.szlmId}; ; ; ${randomMacAddress()}; ${prefs.manufacturer}; $it; ${prefs.model}; ${prefs.buildNumber}; null")
                            )
                            viewModel.setUserAgent(
                                "Dalvik/2.1.0 (Linux; U; Android ${prefs.androidVersion}; ${prefs.model} ${prefs.buildNumber}) (#Build; $it; ${prefs.model}; ${prefs.buildNumber}; ${prefs.androidVersion}) +CoolMarket/${prefs.versionName}-${prefs.versionCode}-${Constants.MODE}"
                            )
                        }
                    },
                    {
                        ParamsItem(
                            title = stringResource(id = R.string.params_model),
                            data = prefs.model.ifEmpty { null }
                        ) {
                            viewModel.setModel(it)
                            viewModel.setXAppDevice(
                                encode("${prefs.szlmId}; ; ; ${randomMacAddress()}; ${prefs.manufacturer}; ${prefs.brand}; $it; ${prefs.buildNumber}; null")
                            )
                            viewModel.setUserAgent(
                                "Dalvik/2.1.0 (Linux; U; Android ${prefs.androidVersion}; $it ${prefs.buildNumber}) (#Build; ${prefs.brand}; $it; ${prefs.buildNumber}; ${prefs.androidVersion}) +CoolMarket/${prefs.versionName}-${prefs.versionCode}-${Constants.MODE}"
                            )
                        }
                    },
                    {
                        ParamsItem(
                            title = stringResource(id = R.string.params_build_number),
                            data = prefs.buildNumber.ifEmpty { null }
                        ) {
                            viewModel.setBuildNumber(it)
                            viewModel.setXAppDevice(
                                encode("${prefs.szlmId}; ; ; ${randomMacAddress()}; ${prefs.manufacturer}; ${prefs.brand}; ${prefs.model}; $it; null")
                            )
                            viewModel.setUserAgent(
                                "Dalvik/2.1.0 (Linux; U; Android ${prefs.androidVersion}; ${prefs.model} ${prefs.buildNumber}) (#Build; ${prefs.brand}; ${prefs.model}; $it; ${prefs.androidVersion}) +CoolMarket/${prefs.versionName}-${prefs.versionCode}-${Constants.MODE}"
                            )
                        }
                    },
                    {
                        ParamsItem(
                            title = stringResource(id = R.string.params_sdk_int),
                            data = prefs.sdkInt.ifEmpty { null }
                        ) {
                            viewModel.setSdkInt(it)
                        }
                    },
                    {
                        ParamsItem(
                            title = stringResource(id = R.string.params_android_version),
                            data = prefs.androidVersion.ifEmpty { null }
                        ) {
                            viewModel.setAndroidVersion(it)
                            viewModel.setUserAgent(
                                "Dalvik/2.1.0 (Linux; U; Android $it; ${prefs.model} ${prefs.buildNumber}) (#Build; ${prefs.brand}; ${prefs.model}; ${prefs.buildNumber}; $it) +CoolMarket/${prefs.versionName}-${prefs.versionCode}-${Constants.MODE}"
                            )
                        }
                    },
                ),
            )
            SegmentedPreferenceGroup(
                title = "请求标识",
                items = listOf(
                    {
                        ParamsItem(
                            title = stringResource(id = R.string.params_user_agent),
                            data = prefs.userAgent.ifEmpty { null }
                        )
                    },
                    {
                        ParamsItem(
                            title = stringResource(id = R.string.params_x_app_device),
                            data = prefs.xAppDevice.ifEmpty { null }
                        )
                    },
                ),
            )
            if (miuix) {
                top.yukonga.miuix.kmp.basic.TextButton(
                    text = stringResource(R.string.params_regenerate), onClick = viewModel::regenerateParams,
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                )
            } else {
                androidx.compose.material3.FilledTonalButton(
                    onClick = viewModel::regenerateParams,
                    shapes = androidx.compose.material3.ButtonDefaults.shapes(),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 16.dp),
                ) {
                    Text(stringResource(R.string.params_regenerate))
                }
            }

        }
    }

}

@Composable
fun ParamsItem(
    title: String,
    data: String?,
    setData: ((String) -> Unit)? = null
) {

    var showDialog by rememberSaveable {
        mutableStateOf(false)
    }

    if (isMiuix()) {
        val preview = data?.let { if (it.length > 72) it.take(72) + "…" else it }
        ArrowPreference(title = title, summary = preview, onClick = { showDialog = true })
    } else {
        BasicListItem(headlineText = title, supportingText = data,
            onClick = if (setData != null) ({ showDialog = true }) else null)
    }

    when {
        showDialog && setData == null -> {
            AlertDialog(onDismissRequest = { showDialog = false }, title = { Text(title) },
                text = { SelectionContainer { Text(data.orEmpty(), Modifier.verticalScroll(rememberScrollState())) } },
                confirmButton = { TextButton(onClick = { showDialog = false }) { Text("关闭") } })
        }
        showDialog -> {
            EditTextDialog(
                data = data.orEmpty(),
                title = title,
                onDismiss = {
                    showDialog = false
                },
                setData = {
                    if (setData != null) {
                        setData(it)
                    }
                }
            )
        }
    }

}
