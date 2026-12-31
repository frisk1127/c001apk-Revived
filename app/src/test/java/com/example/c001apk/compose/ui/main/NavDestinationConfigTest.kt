package com.example.c001apk.compose.ui.main

import org.junit.Assert.assertEquals
import org.junit.Test

class NavDestinationConfigTest {

    @Test
    fun emptyRawFallsBackToDefaultHomeNotificationsMine() {
        val tabs = buildMainTabs("")
        assertEquals(
            listOf(MainTab.Home, MainTab.Custom(CustomNavItem.NOTIFICATIONS), MainTab.Mine),
            tabs,
        )
    }

    @Test
    fun noneSentinelProducesMinimalTwoTabBar() {
        assertEquals(emptyList<CustomNavItem>(), CustomNavItem.parseNavBarItems(CustomNavItem.NONE_SENTINEL))
        assertEquals(listOf(MainTab.Home, MainTab.Mine), buildMainTabs(CustomNavItem.NONE_SENTINEL))
    }

    @Test
    fun parseDeduplicatesFiltersUnknownAndCapsAtThreePinnedItems() {
        val parsed = CustomNavItem.parseNavBarItems(
            "SETTINGS,INVALID,FAVORITES,SETTINGS,HISTORY,NOTIFICATIONS,CLOUD_COLLECTION",
        )
        assertEquals(
            listOf(CustomNavItem.SETTINGS, CustomNavItem.FAVORITES, CustomNavItem.HISTORY),
            parsed,
        )
    }

    @Test
    fun encodeAndParseRoundTrip() {
        val items = listOf(CustomNavItem.FAVORITES, CustomNavItem.SETTINGS)
        val encoded = CustomNavItem.encodeNavBarItems(items)
        assertEquals(items, CustomNavItem.parseNavBarItems(encoded))
        assertEquals(CustomNavItem.NONE_SENTINEL, CustomNavItem.encodeNavBarItems(emptyList()))
    }

    @Test
    fun publishActionIsExcludedFromPageTabsAndReportsBarSlotIndex() {
        val raw = CustomNavItem.encodeNavBarItems(
            listOf(CustomNavItem.NOTIFICATIONS, CustomNavItem.PUBLISH, CustomNavItem.HISTORY),
        )
        assertEquals(
            listOf(
                MainTab.Home,
                MainTab.Custom(CustomNavItem.NOTIFICATIONS),
                MainTab.Custom(CustomNavItem.HISTORY),
                MainTab.Mine,
            ),
            buildMainTabs(raw),
        )
        assertEquals(2, findPublishBarSlotIndex(raw))
        assertEquals(null, findPublishBarSlotIndex(""))
    }

    @Test
    fun publishNavBarAndCreateFeedFabStayMutuallyExclusive() {
        val pinnedWithPublish = CustomNavItem.encodeNavBarItems(
            listOf(CustomNavItem.NOTIFICATIONS, CustomNavItem.PUBLISH, CustomNavItem.HISTORY),
        )
        assertEquals(false, resolveShowCreateFeedFabForNavBar(true, pinnedWithPublish))
        assertEquals(true, resolveShowCreateFeedFabForNavBar(true, CustomNavItem.NONE_SENTINEL))

        val afterEnablingFab = resolveNavBarItemsForCreateFeedFab(pinnedWithPublish, showCreateFeedFab = true)
        assertEquals(
            listOf(CustomNavItem.NOTIFICATIONS, CustomNavItem.HISTORY),
            CustomNavItem.parseNavBarItems(afterEnablingFab),
        )

        val publishOnly = CustomNavItem.encodeNavBarItems(listOf(CustomNavItem.PUBLISH))
        assertEquals(
            CustomNavItem.NONE_SENTINEL,
            resolveNavBarItemsForCreateFeedFab(publishOnly, showCreateFeedFab = true),
        )
        assertEquals(
            publishOnly,
            resolveNavBarItemsForCreateFeedFab(publishOnly, showCreateFeedFab = false),
        )
    }
}
