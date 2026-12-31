package com.lechixy.kick

import com.lechixy.kick.components.backExit
import com.lechixy.kick.components.backEnter
import com.lechixy.kick.components.PageBackMotion
import com.lechixy.kick.components.BackPage
import android.app.PictureInPictureUiState
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.RequiresApi
import androidx.annotation.StringRes
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Surface
import androidx.compose.material3.contentColorFor
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffoldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.movableContentOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.UriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.core.os.LocaleListCompat
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.rememberViewModelStoreOwner
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.lechixy.kick.components.ExpansionSource
import com.lechixy.kick.components.PlayerHost
import com.lechixy.kick.components.LocalPlayerAmbientState
import com.lechixy.kick.components.NavigationAmbientBackdrop
import com.lechixy.kick.components.PlayerAmbientState
import com.lechixy.kick.components.ambientUiVisible
import com.lechixy.kick.components.rememberPlayerAmbientState
import com.lechixy.kick.components.PlayerMode
import com.lechixy.kick.components.account.AccountAvatar
import com.lechixy.kick.components.rememberPlayerHostState
import com.lechixy.kick.data.account.AccountGraph
import com.lechixy.kick.data.settings.local.SettingsBackupManager
import com.lechixy.kick.data.settings.model.SettingsKeys
import com.lechixy.kick.data.settings.repository.LocalSettingsRepository
import com.lechixy.kick.data.settings.repository.LocalBlurEffectsEnabled
import com.lechixy.kick.data.settings.repository.SettingsRepository
import com.lechixy.kick.data.settings.repository.WinterWelcome
import com.lechixy.kick.screens.search.SearchScreen
import com.lechixy.kick.screens.channel.ChannelScreen
import com.lechixy.kick.screens.channel.ChannelViewModel
import com.lechixy.kick.screens.following.FollowingScreen
import com.lechixy.kick.screens.following.FollowingViewModel
import com.lechixy.kick.screens.home.HomeScreen
import com.lechixy.kick.screens.home.HomeViewModel
import com.lechixy.kick.screens.home.WatchHistoryRoute
import com.lechixy.kick.screens.home.WatchHistoryScreen
import com.lechixy.kick.screens.settings.WelcomeHost
import com.lechixy.kick.screens.settings.SettingsDestinations
import com.lechixy.kick.screens.settings.SettingsHost
import com.lechixy.kick.screens.you.YouHost
import com.lechixy.kick.screens.you.YouPage
import com.lechixy.kick.service.RecordingDownloadService
import com.lechixy.kick.theme.KickTheme
import com.lechixy.kick.util.KickLink
import com.lechixy.kick.util.incomingKickLink
import com.lechixy.kick.util.kickLinkDestination
import com.lechixy.kick.util.openBrowserTab
import com.lechixy.kick.util.webLink
import com.lechixy.kick.data.player.model.RecordedPlayback
import com.lechixy.kick.screens.channel.ChannelTab
import okhttp3.HttpUrl
import com.lechixy.kick.theme.Theme
import com.lechixy.kick.util.LanguageUtils.getCurrentAppLanguage
import com.lechixy.kick.util.findActivity
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.math.roundToInt
import kotlin.time.Duration.Companion.milliseconds

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    internal var inPipMode by mutableStateOf(false)
        private set
    internal var enteringPip by mutableStateOf(false)
        private set
    internal var openDownloadsRequested by mutableStateOf(false)
    internal var pendingKickLink by mutableStateOf<String?>(null)
    internal var pendingLauncherDestination by mutableStateOf<LauncherDestination?>(null)

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        if (intent.action == RecordingDownloadService.ACTION_OPEN_DOWNLOADS) openDownloadsRequested = true
        receiveKickLink(intent)
        LauncherDestination.fromIntent(intent)?.let { pendingLauncherDestination = it }
    }

    private fun receiveKickLink(intent: Intent) {
        if (intent.action == Intent.ACTION_VIEW) {
            pendingKickLink = intent.dataString?.let(::incomingKickLink)?.toString()
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putString("pending_kick_link", pendingKickLink)
        outState.putString("pending_launcher_route", pendingLauncherDestination?.route)
        super.onSaveInstanceState(outState)
    }

    @RequiresApi(Build.VERSION_CODES.S)
    override fun onPictureInPictureUiStateChanged(pipState: PictureInPictureUiState) {
        super.onPictureInPictureUiStateChanged(pipState)
        if (Build.VERSION.SDK_INT >= 35) enteringPip = pipState.isTransitioningToPip && !inPipMode
    }

    override fun onPictureInPictureModeChanged(isInPictureInPictureMode: Boolean, newConfig: Configuration) {
        super.onPictureInPictureModeChanged(isInPictureInPictureMode, newConfig)
        inPipMode = isInPictureInPictureMode
        enteringPip = false
    }

    @Inject
    lateinit var settingsRepository: SettingsRepository

    @Inject
    lateinit var settingsBackupManager: SettingsBackupManager

    override fun onStart() {
        super.onStart()
        com.lechixy.kick.data.common.remote.NetworkMonitor.setForeground(true)
    }

    override fun onStop() {
        com.lechixy.kick.data.common.remote.NetworkMonitor.setForeground(false)
        super.onStop()
    }

    override fun onResume() {
        super.onResume()
        volumeControlStream = android.media.AudioManager.STREAM_MUSIC
        syncLanguageWithDataStore()
    }

    private fun syncLanguageWithDataStore() {
        val systemLang = getCurrentAppLanguage(this)

        lifecycleScope.launch {
            val savedLang = settingsRepository.get(SettingsKeys.APP_LANGUAGE).first()
            // Sistemdeki dil ile DataStore farklıysa DataStore'u güncelle
            if (systemLang.isNotEmpty() && systemLang != savedLang) {
                settingsRepository.set(SettingsKeys.APP_LANGUAGE, systemLang)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)
        if (savedInstanceState == null) {
            receiveKickLink(intent)
            pendingLauncherDestination = LauncherDestination.fromIntent(intent)
        } else {
            pendingKickLink = savedInstanceState.getString("pending_kick_link")
            val route = savedInstanceState.getString("pending_launcher_route")
            pendingLauncherDestination = LauncherDestination.entries.firstOrNull { it.route == route }
        }
        if (savedInstanceState == null && intent.action == RecordingDownloadService.ACTION_OPEN_DOWNLOADS) {
            openDownloadsRequested = true
        }
        inPipMode = isInPictureInPictureMode
        enableEdgeToEdge()
        var nativeSplashDismissed by mutableStateOf(false)
        splashScreen.setOnExitAnimationListener { provider ->
            provider.remove()
            nativeSplashDismissed = true
        }

        lifecycleScope.launch {
            val currentSystemLocale = AppCompatDelegate.getApplicationLocales().toLanguageTags()

            settingsRepository.get(SettingsKeys.APP_LANGUAGE).first().let { savedLang ->
                if (currentSystemLocale.isNotEmpty() && currentSystemLocale != savedLang) {
                    settingsRepository.set(SettingsKeys.APP_LANGUAGE, currentSystemLocale)
                } else if (currentSystemLocale.isEmpty() && savedLang.isNotEmpty()) {
                    AppCompatDelegate.setApplicationLocales(
                        LocaleListCompat.forLanguageTags(
                            savedLang
                        )
                    )
                }
            }
        }

        setContent {
            CompositionLocalProvider(
                LocalSettingsRepository provides settingsRepository
            ) {
                val repository = LocalSettingsRepository.current
                val themeSettings: Pair<String, Boolean>? by remember(repository) {
                    combine(
                        repository.get(SettingsKeys.THEME),
                        repository.get(SettingsKeys.DYNAMIC_COLOR)
                    ) { theme, dynamicColor ->
                        theme to dynamicColor
                    }
                }.collectAsStateWithLifecycle(initialValue = null)
                val theme = themeSettings?.first ?: SettingsKeys.THEME.defaultValue
                val dynamicColor = themeSettings?.second ?: SettingsKeys.DYNAMIC_COLOR.defaultValue
                val blurEffects by remember(repository) { repository.get(SettingsKeys.BLUR_EFFECTS) }
                    .collectAsStateWithLifecycle(SettingsKeys.BLUR_EFFECTS.defaultValue)
                val themeEnum = when (theme) {
                    "system" -> Theme.SYSTEM
                    "light" -> Theme.LIGHT
                    "dark" -> Theme.DARK
                    "amoled" -> Theme.AMOLED
                    else -> Theme.SYSTEM
                }

                KickTheme(
                    theme = themeEnum,
                    dynamicColor = dynamicColor,
                    launchSplashVisible = !nativeSplashDismissed
                ) {
                    CompositionLocalProvider(LocalBlurEffectsEnabled provides blurEffects) {
                        WelcomeHost(settingsBackupManager) { restorePending ->
                            KickApp(restorePending)
                        }
                    }
                }
            }
        }
    }
}

enum class AppDestinations(
    @StringRes private val label: Int,
    val activeIcon: Int,
    val inactiveIcon: Int = activeIcon
) {
    HOME(
        R.string.home,
        R.drawable.home_24dp_e3e3e3_fill1_wght400_grad0_opsz24,
        R.drawable.home_24dp_e3e3e3_fill0_wght400_grad0_opsz24
    ),
    FOLLOWING(
        R.string.following,
        R.drawable.favorite_24dp_e3e3e3_fill1_wght400_grad0_opsz24,
        R.drawable.favorite_24dp_e3e3e3_fill0_wght400_grad0_opsz24
    ),
    SEARCH(R.string.search, R.drawable.search_24dp_e3e3e3_fill0_wght400_grad0_opsz24),
    BROWSE(
        R.string.browse,
        R.drawable.browse_24dp_e3e3e3_fill1_wght400_grad0_opsz24,
        R.drawable.browse_24dp_e3e3e3_fill0_wght400_grad0_opsz24
    ),
    EVENTS(
        R.string.events,
        R.drawable.local_activity_24dp_e3e3e3_fill1_wght400_grad0_opsz24,
        R.drawable.local_activity_24dp_e3e3e3_fill0_wght400_grad0_opsz24
    ),
    YOU(
        R.string.you_title,
        R.drawable.person_24dp_e3e3e3_fill1_wght400_grad0_opsz24,
        R.drawable.person_24dp_e3e3e3_fill0_wght400_grad0_opsz24
    );

    @StringRes
    fun labelFor(signedIn: Boolean): Int = if (this == YOU && !signedIn) R.string.account_sign_in else label
}

@Composable
fun KickApp(restorePending: Boolean = false) {
    val releaseViewModel: com.lechixy.kick.screens.settings.ReleaseViewModel = hiltViewModel()
    val releaseDialogs by releaseViewModel.dialogs.collectAsStateWithLifecycle()
    var challengesOpen by remember { mutableStateOf(false) }
    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val notifications = com.lechixy.kick.data.account.AccountGraph.notifications
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_START) notifications.setForeground(
                true
            )
            if (event == androidx.lifecycle.Lifecycle.Event.ON_STOP) notifications.setForeground(
                false
            )
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        notifications.setForeground(lifecycleOwner.lifecycle.currentState.isAtLeast(androidx.lifecycle.Lifecycle.State.STARTED))
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer); notifications.setForeground(
            false
        )
        }
    }
    val navController = rememberNavController()
    val eventsOwner = checkNotNull(LocalViewModelStoreOwner.current)
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val searchViewModel: com.lechixy.kick.screens.search.SearchViewModel = viewModel()
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }

    // Tek yerde tutulan player oturumu; ChannelScreen, mini player ve nav bar buradan beslenir.
    val chatWidth = SettingsKeys.chatWidth(androidx.compose.ui.platform.LocalConfiguration.current.screenWidthDp)
    val playerHost = rememberPlayerHostState(chatWidth.defaultValue)
    val playerAmbient = rememberPlayerAmbientState(playerHost)
    var activeClipId by rememberSaveable { mutableStateOf<String?>(null) }
    val settingsRepository = LocalSettingsRepository.current
    LaunchedEffect(settingsRepository, chatWidth) {
        settingsRepository.get(chatWidth).collect { savedFraction ->
            playerHost.updateChatWidthFraction(savedFraction)
        }
    }
    val pipActivity = activity as? MainActivity
    LaunchedEffect(pipActivity?.openDownloadsRequested, restorePending) {
        if (pipActivity?.openDownloadsRequested == true && !restorePending) {
            if (playerHost.isChannelVisible) playerHost.minimize()
            navController.navigate("you/downloads") { launchSingleTop = true }
            pipActivity.openDownloadsRequested = false
        }
    }
    val pipActive = pipActivity?.inPipMode == true
    val enteringPip = pipActivity?.enteringPip == true
    val isInPipMode = pipActive || enteringPip
    val winterSnow by settingsRepository.get(SettingsKeys.WINTER_SNOW)
        .collectAsStateWithLifecycle(SettingsKeys.WINTER_SNOW.defaultValue)
    var winterWelcome by rememberSaveable { mutableStateOf<WinterWelcome?>(null) }
    var winterPreview by rememberSaveable { mutableStateOf<WinterWelcome?>(null) }
    var snowCelebrating by remember { mutableStateOf(false) }
    val winterScope = rememberCoroutineScope()
    val canShowWinterWelcome = !isInPipMode && !restorePending && !challengesOpen &&
        releaseDialogs.isEmpty() && activeClipId == null
    val visibleWinterWelcome = (winterPreview ?: winterWelcome).takeIf { canShowWinterWelcome }
    val showSnow = !isInPipMode &&
        (snowCelebrating || (winterSnow && playerHost.mode != PlayerMode.Fullscreen && activeClipId == null))
    val previewWinterWelcome: (Boolean) -> Unit = { seasonal ->
        winterPreview = if (seasonal) WinterWelcome.Seasonal else WinterWelcome.OffSeason
    }
    LaunchedEffect(settingsRepository, lifecycleOwner, canShowWinterWelcome) {
        if (!canShowWinterWelcome) return@LaunchedEffect
        lifecycleOwner.lifecycle.repeatOnLifecycle(androidx.lifecycle.Lifecycle.State.RESUMED) {
            settingsRepository.get(SettingsKeys.WINTER_SNOW).collect {
                try {
                    settingsRepository.prepareWinterWelcome(java.time.LocalDate.now())?.let { winterWelcome = it }
                } catch (_: java.io.IOException) {
                    // Retry on the next foreground entry if preferences are temporarily unavailable.
                }
            }
        }
    }
    LaunchedEffect(snowCelebrating) {
        if (snowCelebrating) {
            delay(com.lechixy.kick.components.SNOW_FLURRY_DURATION_MS.toLong())
            snowCelebrating = false
        }
    }
    val snowFollowsScroll by settingsRepository.get(SettingsKeys.WINTER_SNOW_SCROLL)
        .collectAsStateWithLifecycle(SettingsKeys.WINTER_SNOW_SCROLL.defaultValue)
    val snowScrollOffset = remember { mutableDoubleStateOf(0.0) }
    val snowScrollConnection = remember {
        object : NestedScrollConnection {
            override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
                if (consumed.y != 0f) snowScrollOffset.doubleValue += consumed.y
                return Offset.Zero
            }
        }
    }
    var snowPlayerBounds by remember { mutableStateOf<androidx.compose.ui.geometry.Rect?>(null) }
    val updateSnowPlayerBounds: (androidx.compose.ui.geometry.Rect?) -> Unit = remember {
        { snowPlayerBounds = it }
    }

    val channelEntryScope = rememberCoroutineScope()
    val currentContext by rememberUpdatedState(context)
    val channelEntry = remember(playerHost, settingsRepository, channelEntryScope) {
        val repository = com.lechixy.kick.data.common.repository.KickRepository(
            com.lechixy.kick.data.common.remote.KickNetwork.api,
        )
        com.lechixy.kick.components.ChannelEntry(playerHost, settingsRepository, channelEntryScope, repository::getChannel) {
            android.widget.Toast.makeText(currentContext, R.string.channel_open_failed, android.widget.Toast.LENGTH_SHORT).show()
        }
    }
    DisposableEffect(navController, channelEntry) {
        val listener = androidx.navigation.NavController.OnDestinationChangedListener { _, _, _ -> channelEntry.cancel() }
        navController.addOnDestinationChangedListener(listener)
        onDispose {
            navController.removeOnDestinationChangedListener(listener)
            channelEntry.cancel()
        }
    }
    val openChannel: (String, ExpansionSource?) -> Unit = { slug, source -> channelEntry.open(slug, source) }
    val openRecording: (String, com.lechixy.kick.data.player.model.RecordedPlayback, ExpansionSource?) -> Unit =
        { slug, recording, source ->
            channelEntry.cancel()
            playerHost.open(slug, source)
            playerHost.playRecording(recording)
        }
    val openClip: (String) -> Unit = { id ->
        channelEntry.cancel()
        activeClipId = id
    }
    val openEvent: (String) -> Unit = { slug ->
        if (playerHost.isChannelVisible) playerHost.minimize()
        navController.navigate("events/${android.net.Uri.encode(slug)}") { launchSingleTop = true }
    }
    var linkedChannelTab by remember { mutableStateOf<Pair<String, ChannelTab>?>(null) }
    val openCategory: (String) -> Unit = { slug ->
        if (playerHost.isChannelVisible) playerHost.minimize()
        if (slug.isBlank()) {
            navController.navigate("browse") { launchSingleTop = true }
        } else if (navController.currentBackStackEntry?.arguments?.getString("slug") != slug ||
            navController.currentDestination?.route != "category/{slug}"
        ) {
            navController.navigate("category/${android.net.Uri.encode(slug)}")
        }
    }
    val openWebLink: (HttpUrl) -> Unit = { url ->
        when (val destination = kickLinkDestination(url)) {
            is KickLink.Clip -> openClip(destination.id)
            is KickLink.Channel -> {
                activeClipId = null
                val tab = destination.tab
                channelEntry.open(destination.slug, null, watchLive = tab == null || tab == ChannelTab.CHAT) {
                    if (tab != null) {
                        playerHost.consumeAutoFullscreen(enterFullscreen = false)
                        if (playerHost.isTheaterMode) playerHost.toggleTheaterMode()
                        if (tab == ChannelTab.CHAT) playerHost.updateChatVisibility(true)
                    }
                    linkedChannelTab = tab?.let { destination.slug to it }
                }
            }
            is KickLink.Recording -> {
                activeClipId = null
                openRecording(
                    destination.slug,
                    RecordedPlayback(
                        id = destination.id,
                        title = "",
                        durationMs = 0,
                        videoUuid = destination.id,
                        channelSlug = destination.slug,
                    ),
                    null,
                )
            }
            is KickLink.Category -> {
                activeClipId = null
                openCategory(destination.slug)
            }
            is KickLink.Screen -> {
                activeClipId = null
                if (playerHost.isChannelVisible) playerHost.minimize()
                navController.navigate(destination.route) { launchSingleTop = true }
            }
            null -> try {
                context.openBrowserTab(url)
            } catch (_: ActivityNotFoundException) {
                Toast.makeText(context, R.string.web_link_open_failed, Toast.LENGTH_SHORT).show()
            }
        }
    }
    val openLatestWebLink by rememberUpdatedState(openWebLink)
    val platformUriHandler = LocalUriHandler.current
    val appUriHandler = remember(platformUriHandler) {
        object : UriHandler {
            override fun openUri(uri: String) {
                val web = webLink(uri)
                if (web != null) openLatestWebLink(web)
                else if (!uri.startsWith("https:", true) && !uri.startsWith("http:", true)) {
                    platformUriHandler.openUri(uri)
                }
            }
        }
    }
    val pendingLink = pipActivity?.pendingKickLink
    val canOpenLink = currentRoute != null && !isInPipMode && !restorePending
    LaunchedEffect(pendingLink, canOpenLink) {
        if (pendingLink != null && canOpenLink) {
            pipActivity.pendingKickLink = null
            incomingKickLink(pendingLink)?.let(openLatestWebLink)
        }
    }
    val launcherDestination = pipActivity?.pendingLauncherDestination
    LaunchedEffect(launcherDestination, canOpenLink) {
        if (launcherDestination != null && canOpenLink) {
            pipActivity.pendingLauncherDestination = null
            activeClipId = null
            if (playerHost.isChannelVisible) playerHost.minimize()
            navController.navigate(launcherDestination.route) { launchSingleTop = true }
        }
    }
    val navType =
        NavigationSuiteScaffoldDefaults.calculateFromAdaptiveInfo(currentWindowAdaptiveInfoV2())
    val useBottomBar = navType.toString().contains("NavigationBar", ignoreCase = true)
    val isScaffoldHidden = if (useBottomBar) {
        playerHost.isChannelVisible || playerHost.mode == PlayerMode.Fullscreen || isInPipMode
    } else {
        ((playerHost.mode == PlayerMode.Fullscreen ||
                (playerHost.mode == PlayerMode.Expanded && playerHost.isTheaterMode)) &&
                !playerHost.isPlayerNavigationVisible) || isInPipMode
    }

    LaunchedEffect(isScaffoldHidden, playerHost.isDirectNavigationDrag) {
        if (!playerHost.isDirectNavigationDrag) {
            val velocity = playerHost.navigationReleaseVelocity
            playerHost.navigationReleaseVelocity = 0f
            playerHost.animateNavigationOpenProgressTo(if (isScaffoldHidden) 0f else 1f, velocity)
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
        contentColor = MaterialTheme.colorScheme.onBackground
    ) {
        CompositionLocalProvider(
            LocalUriHandler provides appUriHandler,
            com.lechixy.kick.components.channel.chat.LocalOpenChatClip provides openClip,
            com.lechixy.kick.components.account.LocalOpenChallenges provides {
                challengesOpen = true
            },
            com.lechixy.kick.components.LocalSharedTopBar provides true,
            com.lechixy.kick.components.LocalContentNavigation provides com.lechixy.kick.components.ContentNavigation(
                search = { query ->
                    navController.navigate(
                        "search?query=${
                            android.net.Uri.encode(
                                query
                            )
                        }"
                    ) { launchSingleTop = true }
                },
                category = openCategory,
                channel = { openChannel(it, null) },
                recording = openRecording,
                event = openEvent,
            )
        ) {
            val trackSnowScroll = showSnow && snowFollowsScroll && !playerHost.isChannelVisible
            Box(Modifier.fillMaxSize().then(if (trackSnowScroll) Modifier.nestedScroll(snowScrollConnection) else Modifier)) {
                KickNavScaffold(
                    hidden = isScaffoldHidden,
                    ambient = playerAmbient.takeIf { !isInPipMode && playerHost.isChannelVisible },
                    navigationProgress = { playerHost.navigationOpenProgress.value },
                    onNavigationWidthChanged = { playerHost.navigationWidthPx = it },
                    currentRoute = currentRoute,
                    activeChannelSlug = playerHost.pageSlug.takeIf { playerHost.isChannelVisible },
                    onChannelClick = { openChannel(it, null) },
                    onNavigate = { targetRoute ->
                        if (playerHost.isChannelVisible) playerHost.minimize()
                        if (currentRoute?.substringBefore("?") != targetRoute) {
                            navController.navigate(targetRoute) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    inclusive = false
                                }
                                launchSingleTop = true
                            }
                        }
                    }
                ) {
                    Box(
                        Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.background)
                    ) {
                        Column(Modifier.fillMaxSize()) {
                            com.lechixy.kick.components.HomeTopBar(
                                forceVisible = true,
                                settingsSelected = currentRoute?.substringBefore('/') == "settings",
                                onSettingsClick = {
                                    if (currentRoute?.substringBefore('/') != "settings") {
                                        navController.navigate("settings") { launchSingleTop = true }
                                    }
                                },
                                centerContent = if (currentRoute?.substringBefore("?") == "search" &&
                                    androidx.compose.ui.platform.LocalConfiguration.current.screenWidthDp >= 600
                                )
                                    ({
                                        com.lechixy.kick.screens.search.SearchBar(
                                            searchViewModel
                                        )
                                    }) else null
                            )
                            val settingsContent: @Composable (SettingsDestinations?) -> Unit = { initialSection ->
                                SettingsHost(releaseViewModel, onExit = { navController.popBackStack() }, initialSection = initialSection) { back ->
                                    com.lechixy.kick.screens.settings.DeveloperToolsScreen(
                                        onBackClick = back,
                                        onTriggerLive = { playerHost.triggerLiveAnnouncement(System.nanoTime()) },
                                        canTriggerLive = playerHost.channel?.livestream != null &&
                                            playerHost.recording == null && playerHost.mode != PlayerMode.Hidden,
                                        onPreviewWinter = previewWinterWelcome,
                                    )
                                }
                            }
                            PageBackMotion(navController) {
                                NavHost(
                                    navController = navController,
                                    modifier = Modifier
                                        .weight(1f)
                                        .consumeWindowInsets(WindowInsets.statusBars).clipToBounds(),
                                    startDestination = "home",
                                    enterTransition = {
                                        com.lechixy.kick.components.navigationEnter(
                                            initialState.destination.route,
                                            targetState.destination.route
                                        )
                                    },
                                    exitTransition = {
                                        com.lechixy.kick.components.navigationExit(
                                            initialState.destination.route,
                                            targetState.destination.route
                                        )
                                    },
                                    popEnterTransition = {
                                        com.lechixy.kick.components.navigationPopEnter(
                                            initialState.destination.route,
                                            targetState.destination.route
                                        )
                                    },
                                    popExitTransition = {
                                        com.lechixy.kick.components.navigationPopExit(
                                            initialState.destination.route,
                                            targetState.destination.route
                                        )
                                    },
                                    predictivePopEnterTransition = { _ -> backEnter() },
                                    predictivePopExitTransition = { _ -> backExit() },
                                ) {
                                    composable("home") { BackPage {
                                        val homeViewModel: HomeViewModel = hiltViewModel()
                                        HomeScreen(
                                            viewModel = homeViewModel,
                                            onStreamClick = { channelSlug, source ->
                                                openChannel(
                                                    channelSlug,
                                                    source
                                                )
                                            },
                                            onFollowingClick = {
                                                navController.navigate("following") {
                                                    launchSingleTop = true
                                                }
                                            },
                                            onHistoryMoreClick = {
                                                navController.navigate(WatchHistoryRoute) {
                                                    launchSingleTop = true
                                                }
                                            }
                                        )
                                    } }
                                    composable(WatchHistoryRoute) { entry -> BackPage {
                                        val homeEntry = remember(entry) { navController.getBackStackEntry("home") }
                                        WatchHistoryScreen(
                                            viewModel = hiltViewModel(homeEntry),
                                            onBack = { navController.popBackStack() },
                                        )
                                    } }
                                    composable("following") { BackPage {
                                        val followingViewModel: FollowingViewModel = viewModel()
                                        FollowingScreen(
                                            viewModel = followingViewModel,
                                            onStreamClick = { channelSlug, source ->
                                                openChannel(
                                                    channelSlug,
                                                    source
                                                )
                                            }
                                        )
                                    } }
                                    composable(
                                        "search?query={query}",
                                        arguments = listOf(navArgument("query") { defaultValue = "" })
                                    ) { entry -> BackPage {
                                        SearchScreen(
                                            viewModel = searchViewModel,
                                            initialQuery = entry.arguments?.getString("query")
                                                .orEmpty(),
                                            onChannelClick = { channelSlug, source ->
                                                openChannel(
                                                    channelSlug,
                                                    source
                                                )
                                            }
                                        )
                                    } }
                                    composable(
                                        "browse?slug={slug}",
                                        arguments = listOf(navArgument("slug") { defaultValue = "" })
                                    ) { entry -> BackPage {
                                        com.lechixy.kick.screens.browse.BrowseScreen(
                                            selectedSlug = entry.arguments?.getString("slug"),
                                            onEventsClick = { navController.navigate("events") { launchSingleTop = true } }
                                        )
                                    } }
                                    composable(
                                        "category/{slug}",
                                        arguments = listOf(navArgument("slug") { type = NavType.StringType }),
                                    ) { BackPage {
                                        com.lechixy.kick.screens.category.CategoryScreen(
                                            viewModel = hiltViewModel(),
                                            eventsViewModel = hiltViewModel(eventsOwner),
                                            onBack = { navController.popBackStack() },
                                            onStreamClick = openChannel,
                                            onEventClick = openEvent,
                                            onClipClick = openClip,
                                        )
                                    } }
                                    composable("events") { BackPage {
                                        com.lechixy.kick.screens.events.EventsScreen(
                                            onEventClick = openEvent,
                                            viewModel = hiltViewModel(eventsOwner),
                                        )
                                    } }
                                    composable(
                                        "events/{slug}",
                                        arguments = listOf(navArgument("slug") { type = NavType.StringType }),
                                    ) { BackPage {
                                        com.lechixy.kick.screens.events.EventDetailScreen(
                                            viewModel = hiltViewModel(),
                                            onBack = { navController.popBackStack() },
                                            onStreamClick = openChannel,
                                            onClipClick = openClip,
                                        )
                                    } }
                                    composable("you") { BackPage {
                                        YouHost(
                                            onExit = { navController.popBackStack() },
                                            onChannelClick = { openChannel(it, null) },
                                        )
                                    } }
                                    composable("you/downloads") { BackPage {
                                        YouHost({ navController.popBackStack() }, { openChannel(it, null) }, YouPage.DOWNLOADS)
                                    } }
                                    composable("you/data-usage") { BackPage {
                                        YouHost({ navController.popBackStack() }, { openChannel(it, null) }, YouPage.DATA_USAGE)
                                    } }
                                    composable("settings") { BackPage { settingsContent(null) } }
                                    // Previously saved back stacks can contain a settings subpage as a root destination.
                                    composable(
                                        route = "settings/{settingRoute}",
                                        arguments = listOf(navArgument("settingRoute") { type = NavType.StringType }),
                                    ) { entry -> BackPage {
                                        val section = entry.arguments?.getString("settingRoute")
                                        settingsContent(SettingsDestinations.entries.firstOrNull {
                                            it.name.equals(section, ignoreCase = true)
                                        } ?: SettingsDestinations.ABOUT)
                                    } }
                                }
                            }

                        }
                        val activeSlug = playerHost.slug
                        // Keep the same store in mini player and fullscreen. Clear the old
                        // channel's ViewModels and socket when the playback session changes.
                        val channelOwner = activeSlug?.let { slug ->
                            key(slug) { rememberViewModelStoreOwner() }
                        }
                        val activeChannelVm = channelOwner?.let { viewModel<ChannelViewModel>(viewModelStoreOwner = it) }
                        if (activeSlug != null && activeChannelVm != null) {
                            val activeChannelState by activeChannelVm.uiState.collectAsStateWithLifecycle()
                            LaunchedEffect(activeSlug, activeChannelState.channel) {
                                activeChannelState.channel?.let { detail ->
                                    playerHost.onChannelLoaded(activeSlug, detail)
                                }
                            }
                            LaunchedEffect(activeSlug, activeChannelState.liveAnnouncementId) {
                                val announcementId =
                                    activeChannelState.liveAnnouncementId ?: return@LaunchedEffect
                                playerHost.triggerLiveAnnouncement(announcementId)
                                activeChannelVm.consumeLiveAnnouncement(announcementId)
                            }
                        }

                        CompositionLocalProvider(LocalPlayerAmbientState provides playerAmbient) {
                            PlayerHost(
                                host = playerHost,
                                onVideoBoundsChanged = updateSnowPlayerBounds.takeIf { showSnow },
                                navigationRailAvailable = !useBottomBar,
                                isInPipMode = pipActive,
                                enteringPip = enteringPip,
                                onMinimize = playerHost::minimize,
                                onExpand = playerHost::expand,
                                onClose = playerHost::close,
                                liveChatViewModel = activeChannelVm,
                                pageContent = { slug ->
                                    if (channelOwner != null && activeChannelVm != null) {
                                        CompositionLocalProvider(LocalViewModelStoreOwner provides channelOwner) {
                                            ChannelScreen(
                                                channelSlug = slug,
                                                playerHost = playerHost,
                                                viewModel = activeChannelVm,
                                                onChannelLoaded = { playerHost.onChannelLoaded(slug, it) },
                                                onBackClick = playerHost::minimize,
                                                linkedTab = linkedChannelTab?.takeIf { it.first.equals(slug, ignoreCase = true) }?.second,
                                                onLinkedTabOpened = { linkedChannelTab = null },
                                            )
                                        }
                                    }
                                }
                            )
                        }

                    }
                }
                if (winterSnow || snowCelebrating) {
                    com.lechixy.kick.components.WinterSnowfall(
                        visible = showSnow,
                        playerBounds = { snowPlayerBounds },
                        scrollOffset = { snowScrollOffset.doubleValue },
                        modifier = Modifier.matchParentSize(),
                        celebrating = snowCelebrating,
                        ambient = winterSnow && playerHost.mode != PlayerMode.Fullscreen && activeClipId == null,
                    )
                }
                if (!isInPipMode) {
                    channelEntry.Confirmation()
                    com.lechixy.kick.components.InAppNotificationHost(
                        modifier = Modifier.align(Alignment.TopCenter),
                        enabled = !restorePending && !challengesOpen && releaseDialogs.isEmpty() && visibleWinterWelcome == null,
                        onActivate = { notification ->
                            when (notification.kind) {
                                com.lechixy.kick.data.notifications.NotificationKind.WatchTimeGoal -> challengesOpen =
                                    true

                                com.lechixy.kick.data.notifications.NotificationKind.StreamStarted -> notification.channelSlug?.let {
                                    openChannel(
                                        it,
                                        null
                                    )
                                }
                                com.lechixy.kick.data.notifications.NotificationKind.LevelUp,
                                com.lechixy.kick.data.notifications.NotificationKind.SleepTimerStarted,
                                com.lechixy.kick.data.notifications.NotificationKind.SleepTimerStopped -> Unit
                            }
                        })
                    com.lechixy.kick.components.account.AccountChallengeDialogHost(
                        challengesOpen,
                        { challengesOpen = false })
                    if (!restorePending && !challengesOpen) releaseDialogs.firstOrNull()?.let { request ->
                        com.lechixy.kick.screens.settings.ReleaseDialogHost(
                            request,
                            releaseViewModel::dismiss
                        )
                    }
                    // Never over a stream.
                    com.lechixy.kick.screens.settings.StarHost(
                        free = canShowWinterWelcome && visibleWinterWelcome == null && playerHost.mode == PlayerMode.Hidden,
                    )
                    visibleWinterWelcome?.let { welcome ->
                        val preview = winterPreview != null
                        val dismiss = { if (preview) winterPreview = null else winterWelcome = null }
                        com.lechixy.kick.components.WinterWelcomeDialog(
                            welcome = welcome,
                            onDismiss = dismiss,
                            onTurnOff = {
                                if (!preview) winterScope.launch { settingsRepository.set(SettingsKeys.WINTER_SNOW, false) }
                                dismiss()
                            },
                            onCelebrate = {
                                snowCelebrating = true
                                dismiss()
                            },
                        )
                    }
                }
                if (!isInPipMode) com.lechixy.kick.components.NetworkInfoBar(
                    Modifier.align(
                        Alignment.BottomCenter
                    )
                )
                com.lechixy.kick.screens.settings.DeveloperToolsOverlay(
                    isInPipMode = isInPipMode,
                    onTriggerLive = { playerHost.triggerLiveAnnouncement(System.nanoTime()) },
                    canTriggerLive = playerHost.channel?.livestream != null && playerHost.recording == null && playerHost.mode != PlayerMode.Hidden,
                    onPreviewWinter = previewWinterWelcome,
                )
                if (!isInPipMode) activeClipId?.let { id ->
                    key(id) {
                        com.lechixy.kick.screens.clip.ClipPlayerDialog(
                            clipId = id,
                            onClose = { activeClipId = null },
                            onWatchLivestream = { clip ->
                                activeClipId = null
                                channelEntry.open(clip.channel.slug, null, watchLive = true)
                            },
                            onWatchFullVideo = { clip ->
                                clip.video?.let { video ->
                                    activeClipId = null
                                    openRecording(
                                        clip.channel.slug,
                                        com.lechixy.kick.data.player.model.RecordedPlayback(
                                            id = video.id,
                                            title = video.title,
                                            durationMs = 0,
                                        ),
                                        null,
                                    )
                                }
                            },
                        )
                    }
                }
            }
        }
    }
}

internal fun orderedAppDestinations(savedOrder: String): List<AppDestinations> {
    val byName = AppDestinations.entries.associateBy { it.name }
    val savedDestinations = savedOrder.split(',').mapNotNull { name ->
        if (name == "SETTINGS") AppDestinations.YOU else byName[name]
    }
    return (savedDestinations + AppDestinations.entries).distinct()
}

internal fun AppDestinations.visibleInBottomBar(): Boolean = this != AppDestinations.EVENTS

@Composable
internal fun KickNavScaffold(
    hidden: Boolean,
    currentRoute: String?,
    onNavigate: (String) -> Unit,
    activeChannelSlug: String? = null,
    onChannelClick: (String) -> Unit = {},
    navigationProgress: (() -> Float)? = null,
    onNavigationWidthChanged: (Int) -> Unit = {},
    ambient: PlayerAmbientState? = null,
    content: @Composable () -> Unit
) {
    val type =
        NavigationSuiteScaffoldDefaults.calculateFromAdaptiveInfo(currentWindowAdaptiveInfoV2())
    val useBottomBar = type.toString().contains("NavigationBar", ignoreCase = true)
    val latestContent by rememberUpdatedState(content)
    val sharedContent = remember { movableContentOf { latestContent() } }
    val navigationOpacity = if (ambientUiVisible(ambient)) ambient?.navigationOpacity ?: 1f else 1f
    val navigationAmbient = ambient.takeIf { navigationOpacity < 1f }

    val settings = LocalSettingsRepository.current
    val savedOrder by settings.get(SettingsKeys.NAVIGATION_ORDER)
        .collectAsStateWithLifecycle(SettingsKeys.NAVIGATION_ORDER.defaultValue)
    val destinations = remember(savedOrder) { orderedAppDestinations(savedOrder) }
    val session by AccountGraph.auth.session.collectAsStateWithLifecycle()
    val dashboard by AccountGraph.dashboard.state.collectAsStateWithLifecycle()
    val railExpanded by settings.get(SettingsKeys.NAVIGATION_RAIL_EXPANDED)
        .collectAsStateWithLifecycle(false)
    val scope = rememberCoroutineScope()
    val railWidth = androidx.compose.animation.core.animateDpAsState(
        if (railExpanded) 240.dp else 80.dp,
        animationSpec = tween(320, easing = FastOutSlowInEasing),
        label = "rail width"
    )

    @Composable
    fun DestinationIcon(
        destination: AppDestinations,
        selected: Boolean,
        modifier: Modifier = Modifier
    ) {
        if (destination == AppDestinations.YOU && session.signedIn) {
            AccountAvatar(
                avatar = dashboard.channel?.user?.avatar ?: session.profile?.avatar,
                name = dashboard.channel?.user?.username ?: session.profile?.name
                    ?: stringResource(R.string.you_title),
                modifier = modifier.size(24.dp).clearAndSetSemantics {}
            )
            return
        }
        androidx.compose.animation.Crossfade(
            targetState = selected,
            animationSpec = tween(180),
            label = "navigation icon"
        ) { active ->
            Icon(
                painterResource(if (active) destination.activeIcon else destination.inactiveIcon),
                contentDescription = null,
                modifier = modifier.size(24.dp)
            )
        }
    }

    @Composable
    fun RowScope.BottomBarItems() {
        destinations.filter(AppDestinations::visibleInBottomBar).forEach { destination ->
            val targetRoute = destination.name.lowercase()
            val isSelected = com.lechixy.kick.components.navigationDestinationSelected(
                if (currentRoute?.substringBefore('/') == "events") "browse" else currentRoute,
                activeChannelSlug,
                targetRoute
            )
            androidx.compose.runtime.key(destination) {
                NavigationBarItem(
                    selected = isSelected,
                    onClick = { onNavigate(targetRoute) },
                    icon = {
                        val scale by androidx.compose.animation.core.animateFloatAsState(
                            if (isSelected) 1.08f else 1f,
                            animationSpec = androidx.compose.animation.core.spring(dampingRatio = 1f, stiffness = 500f),
                            label = "navigation icon scale"
                        )
                        DestinationIcon(destination, isSelected, Modifier.graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                        })
                    },
                    label = { Text(stringResource(destination.labelFor(session.signedIn))) }
                )
            }
        }
    }

    @Composable
    fun RailBarItems(expanded: Boolean) {
        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            destinations.forEach { destination ->
                val targetRoute = destination.name.lowercase()
                val isSelected = com.lechixy.kick.components.navigationDestinationSelected(
                    currentRoute,
                    activeChannelSlug,
                    targetRoute
                )
                androidx.compose.runtime.key(destination) {
                    com.lechixy.kick.components.RailNavigationItem(
                        expanded = expanded,
                        selected = isSelected,
                        label = stringResource(destination.labelFor(session.signedIn)),
                        onClick = { onNavigate(targetRoute) },
                        icon = { DestinationIcon(destination, isSelected) }
                    )
                }
            }
        }
    }

    if (useBottomBar) {
        Column(Modifier.fillMaxSize()) {
            Box(
                Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .let {
                        if (hidden) it else it.consumeWindowInsets(
                            WindowInsets.systemBars.only(
                                WindowInsetsSides.Bottom
                            )
                        )
                    }
            ) { sharedContent() }
            AnimatedVisibility(
                visible = !hidden,
                enter = slideInVertically { it } + expandVertically(),
                exit = slideOutVertically { it } + shrinkVertically()
            ) {
                Box {
                    if (navigationAmbient != null) NavigationAmbientBackdrop(navigationAmbient)
                    val color = NavigationBarDefaults.containerColor
                    NavigationBar(
                        containerColor = color.copy(alpha = navigationOpacity),
                        contentColor = contentColorFor(color),
                    ) { BottomBarItems() }
                }
            }
        }
    } else {
        val fallbackProgress = androidx.compose.animation.core.animateFloatAsState(
            if (hidden) 0f else 1f, label = "navigation rail"
        )
        KickRailLayout(
            navigationProgress = { navigationProgress?.invoke() ?: fallbackProgress.value },
            onNavigationWidthChanged = onNavigationWidthChanged,
            navigation = {
                NavigationRailSurface(navigationAmbient) {
                    Column(
                        Modifier
                            .layout { measurable, constraints ->
                                // Width animation should remeasure the page without recomposing its screens.
                                val width = railWidth.value.roundToPx()
                                    .coerceIn(constraints.minWidth, constraints.maxWidth)
                                val rail = measurable.measure(
                                    constraints.copy(
                                        minWidth = width,
                                        maxWidth = width
                                    )
                                )
                                layout(rail.width, rail.height) { rail.placeRelative(0, 0) }
                            }
                            .fillMaxHeight()
                            .windowInsetsPadding(WindowInsets.systemBars.only(WindowInsetsSides.Vertical)),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        val menuRotation by androidx.compose.animation.core.animateFloatAsState(
                            if (railExpanded) 90f else 0f,
                            animationSpec = tween(220),
                            label = "rail toggle"
                        )
                        Box(Modifier.fillMaxWidth().height(64.dp).clipToBounds()) {
                            com.lechixy.kick.components.SlidingAppBrand(
                                visible = railExpanded && !hidden,
                                modifier = Modifier.align(Alignment.CenterStart).padding(start = 20.dp)
                                    .wrapContentSize(Alignment.CenterStart, unbounded = true).widthIn(max = 164.dp),
                                offscreenInset = 20.dp,
                            )
                            val toggleBias by androidx.compose.animation.core.animateFloatAsState(
                                if (railExpanded) 1f else 0f,
                                animationSpec = tween(320, easing = FastOutSlowInEasing),
                                label = "rail toggle alignment"
                            )
                            androidx.compose.material3.IconButton(
                                onClick = {
                                    scope.launch {
                                        settings.set(SettingsKeys.NAVIGATION_RAIL_EXPANDED, !railExpanded)
                                    }
                                },
                                modifier = Modifier.align(androidx.compose.ui.BiasAlignment(toggleBias, 0f))
                                    .padding(end = if (railExpanded) 8.dp else 0.dp)
                            ) {
                                Icon(
                                    painterResource(R.drawable.menu_24dp),
                                    stringResource(if (railExpanded) R.string.navigation_collapse else R.string.navigation_expand),
                                    modifier = Modifier.graphicsLayer { rotationZ = menuRotation }
                                )
                            }
                        }
                        val following = AccountGraph.following.rail
                        val followed by following.state.collectAsStateWithLifecycle()
                        val favorites by com.lechixy.kick.data.favorites.local.FavoriteUsersStore.favorites.collectAsStateWithLifecycle()
                        val railChannels = remember(followed.channels, favorites) {
                            com.lechixy.kick.data.following.repository.rankRailChannels(
                                followed.channels,
                                favorites
                            )
                        }
                        val lifecycle =
                            androidx.lifecycle.compose.LocalLifecycleOwner.current.lifecycle
                        LaunchedEffect(session.signedIn, session.generation, lifecycle) {
                            if (session.signedIn) lifecycle.repeatOnLifecycle(androidx.lifecycle.Lifecycle.State.STARTED) {
                                while (true) {
                                    following.refresh(); kotlinx.coroutines.delay(60_000.milliseconds)
                                }
                            }
                        }
                        androidx.compose.foundation.lazy.LazyColumn(
                            Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 16.dp)
                        ) {
                            item("destinations") {
                                RailBarItems(railExpanded)
                            }
                            if (session.signedIn) {
                                item("following-header") {
                                    com.lechixy.kick.components.FollowingRailHeader(railExpanded)
                                }
                                items(
                                    railChannels.size,
                                    key = { "followed:${railChannels[it].slug}" }) { index ->
                                    val channel = railChannels[index]
                                    com.lechixy.kick.components.FollowingRailItem(
                                        channel,
                                        selected = channel.slug.equals(
                                            activeChannelSlug,
                                            ignoreCase = true
                                        ),
                                        onClick = { onChannelClick(channel.slug) },
                                        expanded = railExpanded
                                    )
                                }
                                item("following-status") {
                                    when {
                                        followed.loading -> com.lechixy.kick.components.AppLoadingIndicator(
                                            Modifier
                                                .padding(12.dp)
                                                .size(24.dp)
                                        )

                                        followed.failed -> androidx.compose.material3.TextButton(
                                            onClick = following::retry
                                        ) {
                                            Text(androidx.compose.ui.res.stringResource(R.string.chat_retry))
                                        }

                                        followed.loaded && followed.channels.isEmpty() -> Text(
                                            androidx.compose.ui.res.stringResource(R.string.navigation_following_empty),
                                            Modifier.padding(8.dp),
                                            style = MaterialTheme.typography.labelSmall,
                                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            },
            content = {
                CompositionLocalProvider(
                    com.lechixy.kick.components.LocalRailBrandVisible provides (railExpanded && !hidden)
                ) { sharedContent() }
            }
        )
    }
}

@Composable
private fun NavigationRailSurface(ambient: PlayerAmbientState?, content: @Composable () -> Unit) {
    val color = MaterialTheme.colorScheme.surfaceContainer
    Box {
        if (ambient != null) NavigationAmbientBackdrop(ambient)
        Surface(
            color = color.copy(alpha = ambient?.navigationOpacity ?: 1f),
            contentColor = contentColorFor(color),
            content = content,
        )
    }
}

@Composable
internal fun KickRailLayout(
    navigationProgress: () -> Float,
    onNavigationWidthChanged: (Int) -> Unit = {},
    navigation: @Composable () -> Unit,
    content: @Composable () -> Unit
) {
    Layout(
        contents = listOf(navigation, { Box(Modifier.fillMaxSize()) { content() } }),
        modifier = Modifier
            .fillMaxSize()
            .clipToBounds()
    ) { (navigationItems, body), constraints ->
        val rail = navigationItems.single().measure(constraints.copy(minWidth = 0))
        onNavigationWidthChanged(rail.width)
        // Read progress during measurement so each drag event resizes the page without
        // recomposing or recreating its player, just like the side chat panel.
        val visibleWidth = (rail.width * navigationProgress().coerceIn(0f, 1f))
            .roundToInt().coerceIn(0, constraints.maxWidth)
        val page = body.single().measure(
            Constraints.fixed(
                constraints.maxWidth - visibleWidth, constraints.maxHeight
            )
        )
        layout(constraints.maxWidth, constraints.maxHeight) {
            if (visibleWidth > 0) rail.placeRelative(visibleWidth - rail.width, 0)
            page.placeRelative(visibleWidth, 0)
        }
    }
}
