package com.lechixy.kick.data.settings.model

import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey

sealed class SettingType {
    data object BooleanType : SettingType()
    data object StringType : SettingType()
    data object IntType : SettingType()
    data object FloatType : SettingType()
}

data class SettingKey<T>(
    val key: Preferences.Key<T>,
    val defaultValue: T,
    val type: SettingType,
    val isExportable: Boolean = true,
    val validator: ((T) -> Boolean)? = null,
    val defaultProvider: (() -> T)? = null
)

internal val <T> SettingKey<T>.resolvedDefault: T
    get() = defaultProvider?.invoke() ?: defaultValue

object SettingsKeys {
    internal fun chatRulesAcceptance(userId: Long, channelId: Long) = SettingKey(
        stringPreferencesKey("chat_rules_accepted_${userId}_$channelId"),
        "", SettingType.StringType, isExportable = false
    )

    val IS_FIRST_RUN = SettingKey(booleanPreferencesKey("is_first_run"), true, SettingType.BooleanType, isExportable = false)
    val WELCOME_COMPLETED = SettingKey(booleanPreferencesKey("welcome_completed"), false, SettingType.BooleanType, isExportable = false)
    val LAST_USED_VERSION = SettingKey(stringPreferencesKey("last_used_version"), "", SettingType.StringType, isExportable = false)
    /** On how many different days the app was opened, counted until it has asked for a star on GitHub. */
    val STAR_DAYS = SettingKey(intPreferencesKey("star_days"), 0, SettingType.IntType, isExportable = false)
    /** The last counted day, in days since 1970. */
    val STAR_LAST_DAY = SettingKey(intPreferencesKey("star_last_day"), 0, SettingType.IntType, isExportable = false)
    val STAR_ASKED = SettingKey(booleanPreferencesKey("star_asked"), false, SettingType.BooleanType, isExportable = false)
    val NAVIGATION_RAIL_EXPANDED = SettingKey(booleanPreferencesKey("navigation_rail_expanded"), false, SettingType.BooleanType)
    val BLUR_EFFECTS = SettingKey(booleanPreferencesKey("blur_effects"), true, SettingType.BooleanType)
    val DEVELOPER_ENABLED = SettingKey(booleanPreferencesKey("developer_enabled"), false, SettingType.BooleanType, isExportable = false)
    val DEVELOPER_FLOATING_MENU = SettingKey(booleanPreferencesKey("developer_floating_menu"), true, SettingType.BooleanType, isExportable = false)
    val DEVELOPER_MENU_X = SettingKey(floatPreferencesKey("developer_menu_x"), 0.5f, SettingType.FloatType, isExportable = false)
    val DEVELOPER_MENU_Y = SettingKey(floatPreferencesKey("developer_menu_y"), 0.5f, SettingType.FloatType, isExportable = false)
    /*
     * General
     */
    val APP_LANGUAGE = SettingKey(
        key = stringPreferencesKey("app_language"),
        defaultValue = "system",
        type = SettingType.StringType
    )
    /** On unless turned off; see `CrashReports`. */
    val CRASH_REPORTS = SettingKey(booleanPreferencesKey("crash_reports"), true, SettingType.BooleanType)
    val THEME = SettingKey(
        key = stringPreferencesKey("theme"),
        defaultValue = "system",
        type = SettingType.StringType
    )
    val DYNAMIC_COLOR = SettingKey(
        key = booleanPreferencesKey("dynamic_color"),
        defaultValue = false,
        type = SettingType.BooleanType
    )
    val NAVIGATION_ORDER = SettingKey(stringPreferencesKey("navigation_order"), "", SettingType.StringType)
    val WINTER_SNOW = SettingKey(booleanPreferencesKey("winter_snow"), false, SettingType.BooleanType)
    val WINTER_SNOW_STYLE = SettingKey(stringPreferencesKey("winter_snow_style"), SnowParticleStyle.Dots.name,
        SettingType.StringType, validator = { value -> SnowParticleStyle.entries.any { it.name == value } })
    val WINTER_SNOW_INTENSITY = SettingKey(intPreferencesKey("winter_snow_intensity"), 100,
        SettingType.IntType, validator = { it in 50..150 })
    val WINTER_SNOW_SPEED = SettingKey(intPreferencesKey("winter_snow_speed"), 100,
        SettingType.IntType, validator = { it in 50..200 })
    val WINTER_SNOW_SIZE = SettingKey(intPreferencesKey("winter_snow_size"), 100,
        SettingType.IntType, validator = { it in 75..150 })
    val WINTER_SNOW_SCROLL = SettingKey(booleanPreferencesKey("winter_snow_scroll"), true, SettingType.BooleanType)
    val HOME_SECTION_ORDER = SettingKey(stringPreferencesKey("home_section_order"), "", SettingType.StringType)
    val TOP_BAR_LOGO_ANIMATION = SettingKey(booleanPreferencesKey("top_bar_logo_animation"), true, SettingType.BooleanType)

    /*
     * Player & Playback
     */
    val AUTOPLAY = SettingKey(
        key = booleanPreferencesKey("autoplay"),
        defaultValue = true,
        type = SettingType.BooleanType
    )
    val ASK_BEFORE_MATURE_LIVE = SettingKey(
        key = booleanPreferencesKey("ask_before_mature_live"),
        defaultValue = true,
        type = SettingType.BooleanType
    )
    val LAST_SLEEP_TIMER_MINUTES = SettingKey(
        key = intPreferencesKey("last_sleep_timer_minutes"),
        defaultValue = 30,
        type = SettingType.IntType,
        validator = { it in 5..60 && it % 5 == 0 }
    )
    val PIP_ENABLED = SettingKey(
        key = booleanPreferencesKey("pip_enabled"),
        defaultValue = true,
        type = SettingType.BooleanType
    )
    val LOW_LATENCY = SettingKey(
        key = booleanPreferencesKey("low_latency_v2_enabled"),
        defaultValue = false,
        type = SettingType.BooleanType
    )
    val SYNC_PLAYER_VOLUME_WITH_DEVICE = SettingKey(
        key = booleanPreferencesKey("sync_player_volume_with_device"),
        defaultValue = false,
        type = SettingType.BooleanType
    )
    val AUTO_FULLSCREEN_LIVE = SettingKey(
        key = booleanPreferencesKey("auto_fullscreen_live"),
        defaultValue = false,
        type = SettingType.BooleanType
    )
    val VIDEO_NOISE_REDUCTION = SettingKey(
        key = booleanPreferencesKey("video_noise_reduction"),
        defaultValue = false,
        type = SettingType.BooleanType
    )
    val AMBIENT_MODE = SettingKey(
        key = stringPreferencesKey("player_ambient_mode"),
        defaultValue = PlayerAmbientMode.Off.value,
        type = SettingType.StringType,
        validator = { value -> PlayerAmbientMode.entries.any { it.value == value } }
    )
    val AMBIENT_LIVE_FPS = SettingKey(
        key = intPreferencesKey("player_ambient_live_fps"),
        defaultValue = 30,
        type = SettingType.IntType,
        validator = { it == 30 || it == 60 }
    )
    val AMBIENT_INTENSITY_RANGE = 10..200
    val AMBIENT_SPREAD_RANGE = 25..200
    val AMBIENT_INTENSITY = SettingKey(intPreferencesKey("player_ambient_intensity"), 100, SettingType.IntType,
        validator = { it in AMBIENT_INTENSITY_RANGE })
    val AMBIENT_SPREAD = SettingKey(intPreferencesKey("player_ambient_spread"), 100, SettingType.IntType,
        validator = { it in AMBIENT_SPREAD_RANGE })
    val AMBIENT_FULLSCREEN = SettingKey(booleanPreferencesKey("player_ambient_fullscreen"), true, SettingType.BooleanType)
    val AMBIENT_THROUGH_UI = SettingKey(booleanPreferencesKey("player_ambient_through_ui"), true, SettingType.BooleanType)
    val AMBIENT_CHAT_OPACITY = SettingKey(intPreferencesKey("player_ambient_chat_opacity"), 35, SettingType.IntType,
        validator = { it in 0..100 })
    val AMBIENT_NAVIGATION_OPACITY = SettingKey(intPreferencesKey("player_ambient_navigation_opacity"), 35, SettingType.IntType,
        validator = { it in 0..100 })
    val AMBIENT_BATTERY_SAVER = SettingKey(booleanPreferencesKey("player_ambient_battery_saver"), true, SettingType.BooleanType)
    val AMBIENT_PRESERVE_BLACK_BARS = SettingKey(booleanPreferencesKey("player_ambient_preserve_black_bars"), false, SettingType.BooleanType)
    val VIDEO_REMOVE_HORIZONTAL_BARS = SettingKey(booleanPreferencesKey("player_remove_horizontal_bars"), false, SettingType.BooleanType)
    val VIDEO_REMOVE_VERTICAL_BARS = SettingKey(booleanPreferencesKey("player_remove_vertical_bars"), false, SettingType.BooleanType)
    val VIDEO_DETECT_COLORED_BARS = SettingKey(booleanPreferencesKey("player_detect_colored_bars"), true, SettingType.BooleanType)
    val VIDEO_QUALITY = SettingKey(
        key = intPreferencesKey("video_quality"),
        defaultValue = 720,
        type = SettingType.IntType
    )
    val CHAT_TIMESTAMPS = SettingKey(
        key = stringPreferencesKey("chat_timestamps"),
        defaultValue = "only_video",
        type = SettingType.StringType,
        validator = { value -> com.lechixy.kick.data.chat.model.ChatTimestampMode.entries.any { it.value == value } }
    )
    val CHAT_FONT_SIZE = SettingKey(
        key = intPreferencesKey("chat_font_size"),
        defaultValue = 15,
        type = SettingType.IntType,
        validator = { it in 10..24 }
    )
    val AUTO_CONNECT_CHAT = SettingKey(
        key = booleanPreferencesKey("auto_connect_chat"),
        defaultValue = true,
        type = SettingType.BooleanType
    )
    val CHAT_MESSAGE_SPACING = SettingKey(
        key = intPreferencesKey("chat_message_spacing"),
        defaultValue = 3,
        type = SettingType.IntType,
        validator = { it in 0..25 }
    )
    val CHAT_WIDTH_FRACTION = SettingKey(
        key = floatPreferencesKey("chat_width_fraction"),
        defaultValue = 0.32f,
        type = SettingType.FloatType,
        validator = { it in 0.18f..0.60f }
    )
    fun chatFontSize(smallestWidthDp: Int) =
        CHAT_FONT_SIZE.copy(defaultValue = if (smallestWidthDp >= 600) 16 else CHAT_FONT_SIZE.defaultValue)

    fun chatMessageSpacing(smallestWidthDp: Int) =
        CHAT_MESSAGE_SPACING.copy(defaultValue = if (smallestWidthDp >= 600) 4 else CHAT_MESSAGE_SPACING.defaultValue)

    fun chatWidth(screenWidthDp: Int): SettingKey<Float> = CHAT_WIDTH_FRACTION.copy(
        defaultValue = if (screenWidthDp < 700) CHAT_WIDTH_FRACTION.defaultValue else
            ((screenWidthDp * .28f).coerceIn(280f, 360f) / screenWidthDp).coerceIn(.18f, .60f),
    )
    val FULLSCREEN_CHAT_ENABLED = SettingKey(
        booleanPreferencesKey("fullscreen_chat_enabled"), false, SettingType.BooleanType
    )
    val FULLSCREEN_CHAT_HORIZONTAL = SettingKey(
        booleanPreferencesKey("fullscreen_chat_horizontal"), false, SettingType.BooleanType
    )
    val FULLSCREEN_CHAT_LANES = SettingKey(
        intPreferencesKey("fullscreen_chat_lanes"), 1, SettingType.IntType,
        validator = { it in 1..4 }
    )
    val FULLSCREEN_CHAT_SCALE = SettingKey(
        intPreferencesKey("fullscreen_chat_scale"), 100, SettingType.IntType,
        validator = { it in 70..150 }
    )
    val FULLSCREEN_CHAT_FONT_SIZE = SettingKey(
        intPreferencesKey("fullscreen_chat_font_size"), CHAT_FONT_SIZE.defaultValue, SettingType.IntType,
        validator = { it in 10..24 }
    )
    val FULLSCREEN_CHAT_SHAPE = SettingKey(
        stringPreferencesKey("fullscreen_chat_shape"), FullscreenChatShape.Rounded.value, SettingType.StringType,
        validator = { value -> FullscreenChatShape.entries.any { it.value == value } }
    )
    val FULLSCREEN_CHAT_OPACITY_RANGE = 0f..0.85f
    val FULLSCREEN_CHAT_OPACITY = SettingKey(
        floatPreferencesKey("fullscreen_chat_opacity"), 0.60f, SettingType.FloatType,
        validator = { it in FULLSCREEN_CHAT_OPACITY_RANGE }
    )
    val FULLSCREEN_CHAT_BLUR = SettingKey(
        booleanPreferencesKey("fullscreen_chat_blur"), false, SettingType.BooleanType
    )
    val FULLSCREEN_CHAT_BLUR_STYLE = SettingKey(
        stringPreferencesKey("fullscreen_chat_blur_style"), FullscreenChatBlurStyle.Soft.value,
        SettingType.StringType,
        validator = { value -> FullscreenChatBlurStyle.entries.any { it.value == value } },
    )
    val FULLSCREEN_CHAT_BADGES = SettingKey(
        booleanPreferencesKey("fullscreen_chat_badges"), true, SettingType.BooleanType
    )
    val FULLSCREEN_CHAT_POSITION_LOCKED = SettingKey(
        booleanPreferencesKey("fullscreen_chat_position_locked"), false, SettingType.BooleanType
    )
    val FULLSCREEN_CHAT_VERTICAL_POSITION = SettingKey(
        stringPreferencesKey("fullscreen_chat_vertical_position"),
        FullscreenChatPosition.VerticalDefault.encode(),
        SettingType.StringType,
        validator = { FullscreenChatPosition.decode(it) != null }
    )
    val FULLSCREEN_CHAT_HORIZONTAL_POSITION = SettingKey(
        stringPreferencesKey("fullscreen_chat_horizontal_position"),
        FullscreenChatPosition.HorizontalDefault.encode(),
        SettingType.StringType,
        validator = { FullscreenChatPosition.decode(it) != null }
    )
    val MINI_PLAYER_WIDTH_DP = SettingKey(
        key = floatPreferencesKey("mini_player_width_dp"),
        defaultValue = MiniPlayerSize.TABLET_DEFAULT_WIDTH_DP,
        type = SettingType.FloatType,
        validator = { it in MiniPlayerSize.MIN_WIDTH_DP..MiniPlayerSize.MAX_WIDTH_DP }
    )

    fun miniPlayerWidth(smallestScreenWidthDp: Int): SettingKey<Float> =
        MINI_PLAYER_WIDTH_DP.copy(defaultValue = MiniPlayerSize.defaultWidthDp(smallestScreenWidthDp))

    val RECOMMENDED_LIVESTREAM_LANGUAGE = SettingKey(
        key = stringPreferencesKey("recommended_livestream_language"),
        defaultValue = com.lechixy.kick.util.recommendedStreamLanguage(java.util.Locale.getDefault()),
        type = SettingType.StringType,
        defaultProvider = { com.lechixy.kick.util.systemRecommendedStreamLanguage() }
    )
    /*
     * Exportable Keys
     */
    val ALL_KEYS: List<SettingKey<*>> by lazy {
        listOf(
            NAVIGATION_RAIL_EXPANDED,
            APP_LANGUAGE,
            CRASH_REPORTS,
            THEME,
            DYNAMIC_COLOR,
            BLUR_EFFECTS,
            WINTER_SNOW,
            WINTER_SNOW_STYLE,
            WINTER_SNOW_INTENSITY,
            WINTER_SNOW_SPEED,
            WINTER_SNOW_SIZE,
            WINTER_SNOW_SCROLL,
            NAVIGATION_ORDER,
            HOME_SECTION_ORDER,
            TOP_BAR_LOGO_ANIMATION,
            AUTOPLAY,
            ASK_BEFORE_MATURE_LIVE,
            LAST_SLEEP_TIMER_MINUTES,
            PIP_ENABLED,
            SYNC_PLAYER_VOLUME_WITH_DEVICE,
            LOW_LATENCY,
            AUTO_FULLSCREEN_LIVE,
            AMBIENT_MODE,
            AMBIENT_LIVE_FPS,
            AMBIENT_INTENSITY,
            AMBIENT_SPREAD,
            AMBIENT_FULLSCREEN,
            AMBIENT_THROUGH_UI,
            AMBIENT_CHAT_OPACITY,
            AMBIENT_NAVIGATION_OPACITY,
            AMBIENT_BATTERY_SAVER,
            AMBIENT_PRESERVE_BLACK_BARS,
            VIDEO_REMOVE_HORIZONTAL_BARS,
            VIDEO_REMOVE_VERTICAL_BARS,
            VIDEO_DETECT_COLORED_BARS,
            VIDEO_QUALITY,
            RECOMMENDED_LIVESTREAM_LANGUAGE,
            CHAT_TIMESTAMPS,
            CHAT_FONT_SIZE,
            AUTO_CONNECT_CHAT,
            CHAT_MESSAGE_SPACING,
            CHAT_WIDTH_FRACTION,
            FULLSCREEN_CHAT_ENABLED,
            FULLSCREEN_CHAT_HORIZONTAL,
            FULLSCREEN_CHAT_LANES,
            FULLSCREEN_CHAT_SCALE,
            FULLSCREEN_CHAT_FONT_SIZE,
            FULLSCREEN_CHAT_SHAPE,
            FULLSCREEN_CHAT_OPACITY,
            FULLSCREEN_CHAT_BLUR,
            FULLSCREEN_CHAT_BLUR_STYLE,
            FULLSCREEN_CHAT_BADGES,
            FULLSCREEN_CHAT_POSITION_LOCKED,
            FULLSCREEN_CHAT_VERTICAL_POSITION,
            FULLSCREEN_CHAT_HORIZONTAL_POSITION,
            MINI_PLAYER_WIDTH_DP
        )
    }
}
