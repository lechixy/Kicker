package com.lechixy.kick.integration

import androidx.activity.BackEventCompat
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedDispatcher
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.unit.dp
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.navigation.compose.*
import com.lechixy.kick.R
import com.lechixy.kick.components.*
import com.lechixy.kick.components.account.AdaptiveModalSheet
import com.lechixy.kick.components.settings.SettingDropdown
import com.lechixy.kick.components.settings.SettingSlider
import com.lechixy.kick.components.settings.SettingSwitch
import com.lechixy.kick.components.settings.SettingsTopBar
import com.lechixy.kick.data.following.model.FollowedChannel
import com.lechixy.kick.data.releases.GitHubRelease
import com.lechixy.kick.data.settings.model.SettingsKeys
import com.lechixy.kick.data.settings.repository.*
import com.lechixy.kick.screens.settings.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.first
import org.junit.*
import org.junit.Assert.*
import java.io.File
import java.time.Instant
import java.time.temporal.ChronoUnit

class NavigationUpdatesUiTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private lateinit var settings: SettingsRepository
    private lateinit var file: File
    private lateinit var scope: CoroutineScope
    private fun label(id: Int) = compose.activity.getString(id)
    @Before fun prepare() {
        androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().uiAutomation.executeShellCommand("input keyevent KEYCODE_WAKEUP").close()
        compose.activityRule.scenario.onActivity {
            it.setShowWhenLocked(true); it.setTurnScreenOn(true)
            it.window.addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
        scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        file = File(compose.activity.cacheDir, "navigation-updates-${System.nanoTime()}.preferences_pb")
        settings = SettingsRepository(PreferenceDataStoreFactory.create(scope = scope, produceFile = { file }))
    }
    @After fun cleanup() { scope.cancel(); file.delete() }
    private fun show(content: @Composable () -> Unit) {
        compose.setContent {
            CompositionLocalProvider(LocalSettingsRepository provides settings, LocalSharedTopBar provides true) {
                MaterialTheme { content() }
            }
        }
        compose.mainClock.advanceTimeByFrame()
        compose.waitUntil(20_000) { runCatching { compose.onAllNodes(isRoot()).fetchSemanticsNodes().isNotEmpty() }.getOrDefault(false) }
    }
    private fun startBack(dispatcher: OnBackPressedDispatcher, progress: Float = .6f) {
        compose.runOnIdle { dispatcher.dispatchOnBackStarted(BackEventCompat(0f, 200f, 0f, BackEventCompat.EDGE_LEFT)) }
        compose.mainClock.advanceTimeByFrame()
        compose.runOnIdle { dispatcher.dispatchOnBackProgressed(BackEventCompat(200f, 200f, progress, BackEventCompat.EDGE_LEFT)) }
        // The panel follows the finger with a spring, not at once.
        compose.mainClock.advanceTimeBy(300)
    }
    @Test fun predictiveDialogUsesItsOwnDispatcherAndRestoresAfterCancel() {
        var dispatcher: OnBackPressedDispatcher? = null
        var dismissed = false
        compose.mainClock.autoAdvance = false
        show {
            PredictiveDialog({ dismissed = true }) {
                val owner = LocalOnBackPressedDispatcherOwner.current!!
                SideEffect { dispatcher = owner.onBackPressedDispatcher }
                Surface(Modifier.size(240.dp).testTag("panel")) { Text("Predictive panel") }
            }
        }
        compose.runOnIdle { assertNotNull(dispatcher); assertNotSame(compose.activity.onBackPressedDispatcher, dispatcher) }
        val width = compose.onNodeWithTag("panel").fetchSemanticsNode().boundsInRoot.width
        startBack(dispatcher!!)
        assertTrue(compose.onNodeWithTag("panel").fetchSemanticsNode().boundsInRoot.width < width)
        compose.runOnIdle { dispatcher!!.dispatchOnBackCancelled() }
        compose.mainClock.advanceTimeBy(300)
        compose.runOnIdle { assertFalse(dismissed) }
        assertEquals(width, compose.onNodeWithTag("panel").fetchSemanticsNode().boundsInRoot.width, 1f)
        startBack(dispatcher!!)
        compose.runOnIdle { dispatcher!!.onBackPressed() }
        compose.mainClock.advanceTimeBy(250)
        compose.runOnIdle { assertTrue(dismissed) }
    }
    @Test fun tabletAccountAndChallengeSheetSeekBackAndCancelWithoutClosing() {
        var dispatcher: OnBackPressedDispatcher? = null
        var dismissed = false
        compose.mainClock.autoAdvance = false
        show {
            AdaptiveModalSheet({ dismissed = true }) {
                val owner = LocalOnBackPressedDispatcherOwner.current!!
                SideEffect { dispatcher = owner.onBackPressedDispatcher }
                Box(Modifier.fillMaxSize().testTag("sheet")) { Text("Account or challenges") }
            }
        }
        compose.mainClock.advanceTimeBy(1_500)
        val original = compose.onNodeWithTag("sheet").fetchSemanticsNode().boundsInRoot.width
        startBack(dispatcher!!)
        assertTrue(compose.onNodeWithTag("sheet").fetchSemanticsNode().boundsInRoot.width < original)
        compose.runOnIdle { dispatcher!!.dispatchOnBackCancelled() }
        compose.mainClock.advanceTimeBy(400)
        compose.runOnIdle { assertFalse(dismissed) }
        startBack(dispatcher!!)
        compose.runOnIdle { dispatcher!!.onBackPressed() }
        compose.mainClock.advanceTimeBy(1_000)
        compose.runOnIdle { assertTrue(dismissed) }
    }
    @Test fun navHostScreensAndSubsettingsSupportSeekCancelAndCommit() {
        lateinit var nav: androidx.navigation.NavHostController
        compose.mainClock.autoAdvance = false
        show {
            nav = rememberNavController()
            NavHost(nav, "home", popEnterTransition = { navigationPopEnter(initialState.destination.route, targetState.destination.route) }, popExitTransition = { navigationPopExit(initialState.destination.route, targetState.destination.route) }) {
                listOf("home", "following", "settings", "settings/chat").forEach { route ->
                    composable(route) { Box(Modifier.fillMaxSize().testTag(route)) { Text("Page $route") } }
                }
            }
        }
        for (route in listOf("following", "settings", "settings/chat")) {
            compose.runOnIdle { nav.navigate(route) }
            compose.mainClock.advanceTimeBy(800)
        }
        val dispatcher = compose.activity.onBackPressedDispatcher
        val width = compose.onNodeWithTag("settings/chat").fetchSemanticsNode().boundsInRoot.width
        startBack(dispatcher)
        assertTrue(compose.onNodeWithTag("settings/chat").fetchSemanticsNode().boundsInRoot.width < width)
        compose.runOnIdle { dispatcher.dispatchOnBackCancelled() }
        compose.mainClock.advanceTimeBy(800)
        compose.runOnIdle { assertEquals("settings/chat", nav.currentDestination?.route) }
        for (expected in listOf("settings", "following", "home")) {
            startBack(dispatcher)
            compose.runOnIdle { dispatcher.onBackPressed() }
            compose.mainClock.advanceTimeBy(800)
            compose.runOnIdle { assertEquals(expected, nav.currentDestination?.route) }
        }
    }
    @Test fun settingsDestinationCardsHaveEqualRowHeightWhenDescriptionsWrap() {
        show { Box(Modifier.width(820.dp)) { SettingsOverview(SettingsDestinations.entries, {}, null, {}) } }
        val titles = listOf(R.string.settings_general, R.string.settings_customization, R.string.player_playback)
        val bounds = titles.map { title ->
            compose.onNode(hasText(label(title)) and hasClickAction()).fetchSemanticsNode().boundsInRoot
        }
        assertEquals(bounds[0].top, bounds[1].top, 1f)
        assertEquals(bounds[0].height, bounds[1].height, 1f)
        assertEquals(bounds[0].height, bounds[2].height, 1f)
        compose.onRoot().captureToImage().asAndroidBitmap().let { bitmap ->
            File(compose.activity.getExternalFilesDir(null), "settings-tablet-update.png").outputStream().use {
                bitmap.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it)
            }
        }
    }
    @Test fun tabletSubsettingHeaderIsCenteredAtTheContentWidth() {
        show { Box(Modifier.fillMaxWidth().testTag("window")) { SettingsTopBar("Header", {}) } }
        val window = compose.onNodeWithTag("window").fetchSemanticsNode().boundsInRoot
        val back = compose.onNodeWithContentDescription(label(R.string.navigation_back)).fetchSemanticsNode().boundsInRoot
        val maxWidthPx = with(compose.density) { 840.dp.toPx() }
        if (window.width > maxWidthPx + 20) assertTrue(back.left >= (window.width - maxWidthPx) / 2 - 1)
        compose.onNodeWithText("Header").assertIsDisplayed()
    }
    @Test fun settingsSwitchRespondsToTrackDragsAndTapsOnTheTrackAndRow() {
        val changes = mutableListOf<Boolean>()
        show {
            var checked by remember { mutableStateOf(false) }
            Column(Modifier.verticalScroll(rememberScrollState())) {
                SettingSwitch("Switch row", checked, { checked = it; changes.add(it) })
            }
        }
        val row = compose.onNode(hasText("Switch row") and isToggleable())
        row.assertIsOff().performTouchInput {
            down(Offset(width - 49.dp.toPx(), centerY))
            moveBy(Offset(38.dp.toPx(), 0f))
        }
        row.assertIsOff()
        row.performTouchInput { up() }
        row.assertIsOn().performTouchInput {
            swipe(Offset(width - 29.dp.toPx(), centerY), Offset(width - 67.dp.toPx(), centerY))
        }
        row.assertIsOff().performTouchInput { click(Offset(width - 42.dp.toPx(), centerY)) }
        row.assertIsOn().performTouchInput { click(Offset(32.dp.toPx(), centerY)) }
        row.assertIsOff()
        compose.runOnIdle { assertEquals(listOf(true, false, true, false), changes) }
    }

    @Test fun settingsDropdownOpensFromTheRowAndItsButton() {
        val current = SettingsKeys.THEME.defaultValue
        show { SettingDropdown(SettingsKeys.THEME, "Menu row", listOf(current to "Selected", "light" to "Other option")) }
        compose.onNodeWithText("Menu row").performTouchInput { click() }
        compose.onNodeWithText("Other option").assertIsDisplayed().performClick()
        compose.onNodeWithText("Other option").assertIsDisplayed().performTouchInput { click() }
        compose.onNodeWithText("Selected").assertIsDisplayed()
    }

    @Test fun changedSettingsResetToTheirEffectiveDefaultsAndHideTheResetButton() {
        val toggle = SettingsKeys.DYNAMIC_COLOR
        val slider = SettingsKeys.chatFontSize(720)
        val dropdown = SettingsKeys.THEME.copy(defaultProvider = { "dark" })
        var dropdownChange: String? = null
        runBlocking {
            settings.set(toggle, !toggle.defaultValue)
            settings.set(slider, 22)
            settings.set(dropdown, "light")
        }
        show {
            Column {
                SettingSwitch(toggle, "Colors")
                SettingSlider(slider, "Font", 10f..24f)
                SettingDropdown(dropdown, "Theme", listOf("dark" to "Dark mode", "light" to "Light mode"),
                    onValueChanged = { dropdownChange = it })
            }
        }
        for (title in listOf("Colors", "Font", "Theme")) {
            val description = compose.activity.getString(R.string.settings_reset_value, title)
            compose.waitUntil(5_000) { compose.onAllNodesWithContentDescription(description).fetchSemanticsNodes().isNotEmpty() }
            val button = compose.onNodeWithContentDescription(description)
            button.performTouchInput { click() }
            compose.waitUntil(5_000) { compose.onAllNodesWithContentDescription(description).fetchSemanticsNodes().isEmpty() }
        }
        compose.onNodeWithText("16").assertIsDisplayed()
        compose.onNodeWithText("Dark mode").assertIsDisplayed()
        compose.runOnIdle { assertEquals("dark", dropdownChange) }
        val stored = runBlocking { settings.snapshot() }
        assertNull(stored[toggle.key])
        assertNull(stored[slider.key])
        assertNull(stored[dropdown.key])
    }

    @Test fun changelogOpensPublishedReleaseNotesAndCanDismissThem() {
        val latest = Instant.now().minus(5, ChronoUnit.DAYS)
        val older = latest.minus(1, ChronoUnit.DAYS)
        val relative = com.lechixy.kick.util.FormatUtils.formatRelativeTime(
            latest,
            compose.activity.resources.configuration.locales[0],
        )
        show {
            val releases = listOf(
                GitHubRelease("v3.0", publishedAt = older.toString()),
                GitHubRelease("v2.0", name = "Release two", body = "# Actual notes\n\n- Change one", publishedAt = latest.toString()),
            )
            SettingsAboutPage(ReleaseHistoryState(releases, loaded = true), {}, {})
        }
        compose.onNodeWithText("($relative)", substring = true).assertIsDisplayed()
        compose.onNode(hasScrollAction()).performScrollToNode(hasText("Release two"))
        compose.onNodeWithText("Release two").performClick()
        val publicationDate = hasText("($relative)", substring = true)
        val github = hasText(label(R.string.github_label))
        compose.onNode(hasAnyAncestor(isDialog()) and publicationDate).assertIsDisplayed()
        val horizontallyScrollable = SemanticsMatcher.keyIsDefined(androidx.compose.ui.semantics.SemanticsProperties.HorizontalScrollAxisRange)
        compose.onNode(horizontallyScrollable and hasAnyDescendant(publicationDate) and hasAnyDescendant(github)).assertExists()
        compose.onNode(hasAnyAncestor(isDialog()) and github).performScrollTo().assertIsDisplayed()
        compose.onNodeWithText(label(android.R.string.ok)).assertIsDisplayed().performClick()
        compose.onNodeWithText("Release two").assertIsDisplayed()
    }
    @Test fun followingAvatarLabelSelectionAndOpeningUseTheChannelSlug() {
        var opened: String? = null
        var active by mutableStateOf<String?>("rraenee")
        val channel = FollowedChannel("rraenee", "RRaenee", null, true, null, null, 26233, true)
        show { Column(Modifier.width(80.dp)) {
            FollowingRailItem(channel, channel.slug == active, { opened = channel.slug })
        } }
        compose.onNode(hasText("RRaenee") and isSelectable()).assertIsSelected().performClick()
        compose.runOnIdle { assertEquals("rraenee", opened); active = null }
        compose.onNode(hasText("RRaenee") and isSelectable()).assertIsNotSelected()
    }
    @Test fun navigationOrderSavesMovedDestinations() {
        runBlocking {
            settings.set(SettingsKeys.NAVIGATION_ORDER, "HOME,FOLLOWING,SETTINGS,SEARCH,BROWSE,EVENTS")
        }
        show { com.lechixy.kick.components.settings.NavigationOrderSetting() }
        compose.onNodeWithText(label(R.string.settings_navigation_order)).performClick()
        dragOrderRowDown(label(R.string.home))
        compose.waitForIdle()
        compose.onNodeWithText(label(R.string.settings_navigation_order_save)).performClick()
        compose.waitForIdle()
        runBlocking {
            val order = withTimeout(10_000) {
                settings.get(SettingsKeys.NAVIGATION_ORDER).first { "YOU" in it }
            }
            assertEquals("FOLLOWING,HOME,YOU,SEARCH,BROWSE,EVENTS", order)
        }
    }

    @Test fun homeOrderSavesDraggedSectionsSeparately() {
        show { com.lechixy.kick.components.settings.HomeSectionOrderSetting() }
        compose.onNodeWithText(label(R.string.settings_home_order)).performClick()
        dragOrderRowDown(label(R.string.home_continue_watching))
        compose.waitForIdle()
        compose.onNodeWithText(label(R.string.settings_navigation_order_save)).performClick()
        runBlocking {
            val order = withTimeout(10_000) { settings.get(SettingsKeys.HOME_SECTION_ORDER).first { it.isNotEmpty() } }
            assertEquals("FOLLOWING,CONTINUE_WATCHING,CATEGORIES,RECOMMENDED", order)
            assertEquals("", settings.get(SettingsKeys.NAVIGATION_ORDER).first())
        }
    }

    @Test fun wideSettingsSidebarStaysInPlaceDuringSectionTransition() {
        org.junit.Assume.assumeTrue(compose.activity.resources.configuration.screenWidthDp >= 680)
        show { SettingsHost(null, {}) }
        val search = compose.onNode(hasText(label(R.string.settings_search)) and hasSetTextAction())
        val general = compose.onNode(hasText(label(R.string.settings_general)) and hasClickAction())
        val before = search.fetchSemanticsNode().boundsInRoot
        val sidebarRow = general.fetchSemanticsNode().boundsInRoot
        compose.mainClock.autoAdvance = false
        try {
            general.performClick()
            compose.mainClock.advanceTimeBy(130)
            assertEquals(before, search.fetchSemanticsNode().boundsInRoot)
            compose.mainClock.advanceTimeBy(500)
            compose.onNodeWithText(label(R.string.settings_app_language)).assertIsDisplayed()
            search.performTextInput(label(R.string.player_chat_font))
            compose.mainClock.advanceTimeBy(130)
            assertEquals(sidebarRow, general.fetchSemanticsNode().boundsInRoot)
            compose.mainClock.advanceTimeBy(500)
            compose.onNode(hasText(label(R.string.player_chat_font)) and !hasSetTextAction()).assertIsDisplayed()
        } finally {
            compose.mainClock.autoAdvance = true
        }
    }

    private fun dragOrderRowDown(name: String) {
        val distance = with(compose.density) { 56.dp.toPx() }
        compose.onNodeWithText(name).performTouchInput {
            down(center)
            advanceEventTime(650)
            moveBy(Offset(0f, distance))
            up()
        }
    }

    @Test fun expandedRailShowsTitleWithoutViewerCount() {
        var expanded by mutableStateOf(false)
        val channel = FollowedChannel("rraenee", "RRaenee", null, true, "A live stream title", null, 26233, true)
        show {
            Column(Modifier.width(240.dp)) { FollowingRailItem(channel, false, {}, expanded = expanded) }
        }
        compose.onNodeWithText("A live stream title").assertDoesNotExist()
        compose.runOnIdle { expanded = true }
        compose.onNodeWithText("A live stream title").assertIsDisplayed()
        val count = java.text.NumberFormat.getIntegerInstance(compose.activity.resources.configuration.locales[0]).format(26233)
        compose.onNodeWithText(compose.activity.getString(R.string.navigation_following_viewers, count)).assertDoesNotExist()
    }
    @Test fun followingRowsAnimateTogetherAndReturnToCompactSpacing() {
        var expanded by mutableStateOf(false)
        compose.mainClock.autoAdvance = false
        show {
            val width by androidx.compose.animation.core.animateDpAsState(if (expanded) 240.dp else 80.dp,
                animationSpec = androidx.compose.animation.core.tween(400), label = "test rail width")
            Column(Modifier.width(width)) {
                FollowingRailHeader(expanded)
                repeat(3) { index ->
                    FollowingRailItem(FollowedChannel("channel$index", "Long channel name $index", null, true,
                        if (index == 1) "A very long stream title that wraps over several lines while expanding" else "Title $index",
                        null, 100, true), false, {}, expanded, Modifier.testTag("row$index"))
                }
            }
        }
        compose.mainClock.advanceTimeBy(500)
        val initial = (0..2).map { compose.onNodeWithTag("row$it").fetchSemanticsNode().boundsInRoot }
        for (target in listOf(true, false)) {
            compose.runOnIdle { expanded = target }
            repeat(12) {
                compose.mainClock.advanceTimeBy(40)
                (0..2).forEach { index ->
                    val bounds = compose.onNodeWithTag("row$index").fetchSemanticsNode().boundsInRoot
                    assertTrue(bounds.height >= with(compose.density) { 48.dp.toPx() } - 1f)
                    if (index > 0) {
                        val previous = compose.onNodeWithTag("row${index - 1}").fetchSemanticsNode().boundsInRoot
                        assertEquals(previous.bottom, bounds.top, 1f)
                    }
                }
            }
            val settled = compose.onNodeWithTag("row0").fetchSemanticsNode().boundsInRoot
            if (target) assertTrue(settled.height < initial[0].height)
            else assertEquals(initial[0].height, settled.height, 1f)
        }
    }
    @Test fun chatterProfileRendersTheChannelSubscriptionBadgeForItsMonths() {
        val assets = listOf(com.lechixy.kick.data.channel.model.SubscriberBadge(24, months = 24,
            badgeImage = com.lechixy.kick.data.channel.model.SubscriberBadgeImage(src = "android.resource://com.lechixy.kick/drawable/reward_case")))
        val badges = com.lechixy.kick.components.channel.chat.resolveProfileBadges(
            com.lechixy.kick.data.chat.model.ChatIdentity(), 26, assets)
        show {
            Box(Modifier.width(420.dp)) {
                com.lechixy.kick.components.channel.chat.KickUserProfileCard(
                    com.lechixy.kick.components.channel.chat.UserProfileCardUiState(username = "Subscriber", subscribedMonths = 26,
                        badges = badges, isLoading = false))
            }
        }
        compose.onNodeWithContentDescription(compose.activity.getString(R.string.badge_subscriber_months, 26)).assertIsDisplayed()
    }
    @Test fun recommendedLanguageDefaultUsesRegionAndPreservesExplicitChoice() = runBlocking {
        val expected = com.lechixy.kick.util.systemRecommendedStreamLanguage()
        assertEquals(expected, settings.get(SettingsKeys.RECOMMENDED_LIVESTREAM_LANGUAGE).first())
        settings.set(SettingsKeys.RECOMMENDED_LIVESTREAM_LANGUAGE, "EN-us")
        assertEquals("en", settings.get(SettingsKeys.RECOMMENDED_LIVESTREAM_LANGUAGE).first())
        settings.reset(SettingsKeys.RECOMMENDED_LIVESTREAM_LANGUAGE)
        assertEquals(expected, settings.get(SettingsKeys.RECOMMENDED_LIVESTREAM_LANGUAGE).first())
    }
}
