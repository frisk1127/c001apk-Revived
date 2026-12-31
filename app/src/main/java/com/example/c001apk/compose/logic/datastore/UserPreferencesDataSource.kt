package com.example.c001apk.compose.logic.datastore

import androidx.datastore.core.DataStore
import com.example.c001apk.compose.FollowType
import com.example.c001apk.compose.ThemeMode
import com.example.c001apk.compose.ThemeType
import com.example.c001apk.compose.UiStyle
import com.example.c001apk.compose.logic.model.HapticStrength
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class UserPreferencesDataSource @Inject constructor(
    private val userPreferences: DataStore<UserPreferencesCompat>
) {
    val data get() = userPreferences.data

    suspend fun setBlurScope(value: com.example.c001apk.compose.BlurScope) = withContext(Dispatchers.IO) {
        userPreferences.updateData { it.copy(blurScope = value) }
    }

    suspend fun setBlurEnabled(value: Boolean) = withContext(Dispatchers.IO) {
        userPreferences.updateData { it.copy(blurEnabled = value) }
    }

    suspend fun setUiStyle(value: UiStyle) = withContext(Dispatchers.IO) {
        userPreferences.updateData { it.copy(uiStyle = value) }
    }

    suspend fun setColorSpec(value: Int) = withContext(Dispatchers.IO) {
        userPreferences.updateData { it.copy(colorSpec = value) }
    }

    suspend fun setMiuixClassicStyle(value: Boolean) = withContext(Dispatchers.IO) {
        userPreferences.updateData { it.copy(miuixClassicStyle = value) }
    }

    suspend fun setNavBarItems(value: String) = withContext(Dispatchers.IO) {
        userPreferences.updateData { current ->
            current.copy(
                navBarItems = value,
                showCreateFeedFab = com.example.c001apk.compose.ui.main.resolveShowCreateFeedFabForNavBar(
                    currentShowCreateFeedFab = current.showCreateFeedFab,
                    newNavBarItems = value,
                ),
            )
        }
    }

    suspend fun setPredictiveBack(value: Boolean) = withContext(Dispatchers.IO) {
        userPreferences.updateData { it.copy(predictiveBack = value) }
    }

    suspend fun setThemeMode(value: ThemeMode) = withContext(Dispatchers.IO) {
        userPreferences.updateData { it.copy(themeMode = value) }
    }

    suspend fun setMaterialYou(value: Boolean) = withContext(Dispatchers.IO) {
        userPreferences.updateData { it.copy(materialYou = value) }
    }

    suspend fun setPureBlack(value: Boolean) = withContext(Dispatchers.IO) {
        userPreferences.updateData { it.copy(pureBlack = value) }
    }

    suspend fun setFontScale(value: Float) = withContext(Dispatchers.IO) {
        userPreferences.updateData { it.copy(fontScale = value) }
    }

    suspend fun setContentScale(value: Float) = withContext(Dispatchers.IO) {
        userPreferences.updateData { it.copy(contentScale = value) }
    }

    suspend fun setSZLMId(value: String) = withContext(Dispatchers.IO) {
        userPreferences.updateData { it.copy(szlmId = value) }
    }

    suspend fun setImageQuality(value: Int) = withContext(Dispatchers.IO) {
        userPreferences.updateData { it.copy(imageQuality = value) }
    }

    suspend fun setImageFilter(value: Boolean) = withContext(Dispatchers.IO) {
        userPreferences.updateData { it.copy(imageFilter = value) }
    }

    suspend fun setOpenInBrowser(value: Boolean) = withContext(Dispatchers.IO) {
        userPreferences.updateData { it.copy(openInBrowser = value) }
    }

    suspend fun setShowSquare(value: Boolean) = withContext(Dispatchers.IO) {
        userPreferences.updateData { it.copy(showSquare = value) }
    }

    suspend fun setRecordHistory(value: Boolean) = withContext(Dispatchers.IO) {
        userPreferences.updateData { it.copy(recordHistory = value) }
    }

    suspend fun setShowEmoji(value: Boolean) = withContext(Dispatchers.IO) {
        userPreferences.updateData { it.copy(showEmoji = value) }
    }

    suspend fun setCheckUpdate(value: Boolean) = withContext(Dispatchers.IO) {
        userPreferences.updateData { it.copy(checkUpdate = value) }
    }

    suspend fun setCheckCount(value: Boolean) = withContext(Dispatchers.IO) {
        userPreferences.updateData { it.copy(checkCount = value) }
    }

    suspend fun setVersionName(value: String) = withContext(Dispatchers.IO) {
        userPreferences.updateData { it.copy(versionName = value) }
    }

    suspend fun setApiVersion(value: String) = withContext(Dispatchers.IO) {
        userPreferences.updateData { it.copy(apiVersion = value) }
    }

    suspend fun setVersionCode(value: String) = withContext(Dispatchers.IO) {
        userPreferences.updateData { it.copy(versionCode = value) }
    }

    suspend fun setManufacturer(value: String) = withContext(Dispatchers.IO) {
        userPreferences.updateData { it.copy(manufacturer = value) }
    }

    suspend fun setBrand(value: String) = withContext(Dispatchers.IO) {
        userPreferences.updateData { it.copy(brand = value) }
    }

    suspend fun setModel(value: String) = withContext(Dispatchers.IO) {
        userPreferences.updateData { it.copy(model = value) }
    }

    suspend fun setBuildNumber(value: String) = withContext(Dispatchers.IO) {
        userPreferences.updateData { it.copy(buildNumber = value) }
    }

    suspend fun setSdkInt(value: String) = withContext(Dispatchers.IO) {
        userPreferences.updateData { it.copy(sdkInt = value) }
    }

    suspend fun setAndroidVersion(value: String) = withContext(Dispatchers.IO) {
        userPreferences.updateData { it.copy(androidVersion = value) }
    }

    suspend fun setUserAgent(value: String) = withContext(Dispatchers.IO) {
        userPreferences.updateData { it.copy(userAgent = value) }
    }

    suspend fun setXAppDevice(value: String) = withContext(Dispatchers.IO) {
        userPreferences.updateData {
            it.copy(xAppDevice = com.example.c001apk.compose.util.TokenDeviceUtils.withIdentifier(value, it.szlmId))
        }
    }

    suspend fun setXAppToken(value: String) = withContext(Dispatchers.IO) {
        userPreferences.updateData { it.copy(xAppToken = value) }
    }

    suspend fun setIsLogin(value: Boolean) = withContext(Dispatchers.IO) {
        userPreferences.updateData { it.copy(isLogin = value) }
    }

    suspend fun setUserAvatar(value: String) = withContext(Dispatchers.IO) {
        userPreferences.updateData { it.copy(userAvatar = value) }
    }

    suspend fun setUsername(value: String) = withContext(Dispatchers.IO) {
        userPreferences.updateData { it.copy(username = value) }
    }

    suspend fun setLevel(value: String) = withContext(Dispatchers.IO) {
        userPreferences.updateData { it.copy(level = value) }
    }

    suspend fun setExperience(value: String) = withContext(Dispatchers.IO) {
        userPreferences.updateData { it.copy(experience = value) }
    }

    suspend fun setNextLevelExperience(value: String) = withContext(Dispatchers.IO) {
        userPreferences.updateData { it.copy(nextLevelExperience = value) }
    }

    suspend fun setUid(value: String) = withContext(Dispatchers.IO) {
        userPreferences.updateData { it.copy(uid = value) }
    }

    suspend fun setToken(value: String) = withContext(Dispatchers.IO) {
        userPreferences.updateData { it.copy(token = value) }
    }

    suspend fun setFollowType(value: FollowType) = withContext(Dispatchers.IO) {
        userPreferences.updateData { it.copy(followType = value) }
    }

    suspend fun setRecentIds(value: String) = withContext(Dispatchers.IO) {
        userPreferences.updateData { it.copy(recentIds = value) }
    }

    suspend fun setCheckCountPeriod(value: Int) = withContext(Dispatchers.IO) {
        userPreferences.updateData { it.copy(checkCountPeriod = value) }
    }

    suspend fun setInstallTime(value: String) = withContext(Dispatchers.IO) {
        userPreferences.updateData { it.copy(installTime = value) }
    }

    suspend fun setThemeType(value: ThemeType) = withContext(Dispatchers.IO) {
        userPreferences.updateData { it.copy(themeType = value) }
    }

    suspend fun setSeedColor(value: String) = withContext(Dispatchers.IO) {
        userPreferences.updateData { it.copy(seedColor = value) }
    }

    suspend fun setPaletteStyle(value: Int) = withContext(Dispatchers.IO) {
        userPreferences.updateData { it.copy(paletteStyle = value) }
    }

    suspend fun setHapticFeedback(value: Boolean) = withContext(Dispatchers.IO) {
        userPreferences.updateData { it.copy(hapticFeedback = value) }
    }

    suspend fun setHapticStrength(value: HapticStrength) = withContext(Dispatchers.IO) {
        userPreferences.updateData { it.copy(hapticStrength = value) }
    }

    suspend fun setCustomHaptics(value: Boolean) = withContext(Dispatchers.IO) {
        userPreferences.updateData { it.copy(customHaptics = value) }
    }

    suspend fun setReverseHapticEffects(value: Boolean) = withContext(Dispatchers.IO) {
        userPreferences.updateData { it.copy(reverseHapticEffects = value) }
    }

    suspend fun setShowBackToTopFab(value: Boolean) = withContext(Dispatchers.IO) {
        userPreferences.updateData { it.copy(showBackToTopFab = value) }
    }

    suspend fun setShowCreateFeedFab(value: Boolean) = withContext(Dispatchers.IO) {
        userPreferences.updateData { current ->
            current.copy(
                showCreateFeedFab = value,
                navBarItems = com.example.c001apk.compose.ui.main.resolveNavBarItemsForCreateFeedFab(
                    currentNavBarItems = current.navBarItems,
                    showCreateFeedFab = value,
                ),
            )
        }
    }

    suspend fun setShowFeedReplyFab(value: Boolean) = withContext(Dispatchers.IO) {
        userPreferences.updateData { it.copy(showFeedReplyFab = value) }
    }

    suspend fun migrateProtocolParams() = withContext(Dispatchers.IO) {
        userPreferences.updateData { current ->
            if (current.protocolRevision >= UserPreferencesCompat.CURRENT_PROTOCOL_REVISION) {
                return@updateData current
            }
            val currentCode = current.versionCode.toLongOrNull() ?: 0L
            val currentApi = current.apiVersion.toIntOrNull() ?: 0
            val targetCode = com.example.c001apk.compose.constant.Constants.VERSION_CODE
            val targetName = com.example.c001apk.compose.constant.Constants.VERSION_NAME
            val targetApi = com.example.c001apk.compose.constant.Constants.API_VERSION
            val needsUpgrade = current.versionName.isBlank() ||
                currentCode < targetCode.toLong() ||
                currentApi < targetApi.toInt()
            if (!needsUpgrade) {
                return@updateData current.copy(protocolRevision = UserPreferencesCompat.CURRENT_PROTOCOL_REVISION)
            }
            val updatedAgent = if (current.userAgent.isBlank()) {
                current.userAgent
            } else {
                val appAgent = "+CoolMarket/$targetName-$targetCode-${com.example.c001apk.compose.constant.Constants.MODE}"
                val regex = Regex("""\+CoolMarket/\S+""")
                if (regex.containsMatchIn(current.userAgent)) {
                    regex.replace(current.userAgent, appAgent)
                } else {
                    "${current.userAgent} $appAgent".trim()
                }
            }
            current.copy(
                versionName = targetName,
                versionCode = targetCode,
                apiVersion = targetApi,
                userAgent = updatedAgent,
                protocolRevision = UserPreferencesCompat.CURRENT_PROTOCOL_REVISION,
            )
        }
    }

}
