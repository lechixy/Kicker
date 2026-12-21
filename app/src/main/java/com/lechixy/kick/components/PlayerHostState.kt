package com.lechixy.kick.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import kotlin.math.roundToInt
import kotlinx.serialization.json.Json

import com.lechixy.kick.KickApp
import com.lechixy.kick.data.channel.model.ChannelDetail
import com.lechixy.kick.data.player.model.RecordedPlayback

/**
 * Hidden     : oturum yok (player hiç yok, PiP kapalı, normal uygulama)
 * Expanded   : ChannelScreen açık, player sayfanın üstünde (16:9)
 * Fullscreen : ChannelScreen açık, player tam ekran
 * Mini       : ChannelScreen kapalı, player herhangi bir ekranın üstünde yüzen mini pencere
 */
enum class PlayerMode { Hidden, Expanded, Fullscreen, Mini }

internal enum class LivePlaybackAccess { Ready, CheckingRating, NeedsConfirmation }

internal data class RecordingChatSeek(val sequence: Int, val positionMs: Long)

/**
 * Player oturumunun TEK doğruluk kaynağı. KickApp'te yaşar, NavHost'un ÜSTÜNDEKİ PlayerHost'u besler.
 * Player artık ChannelScreen'in içinde değil; bu yüzden ekran değişse de yayın durmaz.
 */
@Stable
class PlayerHostState(
    initialMode: PlayerMode = PlayerMode.Hidden,
    initialSlug: String? = null,
    initialChatWidthFraction: Float = CHAT_WIDTH_FRACTION
) {
    // Read by PlayerHost during layout so returning live shares the page's height animation.
    var offlineCollapseProgress by mutableStateOf<androidx.compose.runtime.State<Float>?>(null)
    var mode by mutableStateOf(initialMode)
        private set
    var slug by mutableStateOf(initialSlug)
        private set
    var pageSlug by mutableStateOf(initialSlug)   // sayfada gösterilen kanal (oturumdan farklı olabilir)
        private set

    /** Son yüklenen kanal detayı: ChannelScreen kapansa (VM ölse) bile mini player bununla yaşar. */
    var channel by mutableStateOf<ChannelDetail?>(null)
        private set
    internal var openingChannelIsLive by mutableStateOf<Boolean?>(null)
        private set

    var recording by mutableStateOf<RecordedPlayback?>(null)
        private set
    internal var livePlaybackRequested by mutableStateOf(false)
        private set
    private var approvedMatureLivestreamId by mutableStateOf<Long?>(null)
    private var preloadedChannel: ChannelDetail? = null
    internal var preloadedChannelRevision by androidx.compose.runtime.mutableLongStateOf(0L)
        private set

    internal fun isMatureLivestreamApproved(slug: String, livestreamId: Long): Boolean =
        this.slug.equals(slug, ignoreCase = true) && approvedMatureLivestreamId == livestreamId

    internal fun openPreloadedChannel(
        slug: String,
        source: ExpansionSource?,
        detail: ChannelDetail,
        watchLive: Boolean,
        matureApproved: Boolean,
    ) {
        open(slug, source)
        onChannelLoaded(slug, detail)
        if (watchLive) requestLivePlayback()
        if (matureApproved) detail.livestream?.id?.let(::approveMatureLivestream)
        preloadedChannel = detail
        preloadedChannelRevision++
    }

    internal fun takePreloadedChannel(slug: String): ChannelDetail? =
        if (this.slug == slug) preloadedChannel.also { preloadedChannel = null } else null

    var recordingPositionMs by androidx.compose.runtime.mutableLongStateOf(0L)
        private set
    internal var recordingChatSeek by mutableStateOf<RecordingChatSeek?>(null)
        private set

    fun updateRecordingPosition(id: String, positionMs: Long) {
        if (recording?.id == id) recordingPositionMs = positionMs
    }

    internal fun seekRecording(id: String, positionMs: Long) {
        if (recording?.id != id) return
        recordingPositionMs = positionMs
        recordingChatSeek = RecordingChatSeek((recordingChatSeek?.sequence ?: 0) + 1, positionMs)
    }

    fun playRecording(recording: RecordedPlayback) {
        livePlaybackRequested = false
        recordingPositionMs = 0L
        recordingChatSeek = null
        this.recording = recording
        activeLiveAnnouncementId = null
        pendingAutoFullscreen = false
        if (mode == PlayerMode.Mini) mode = PlayerMode.Expanded
    }

    fun updateRecordingMetadata(id: String, title: String, durationMs: Long) {
        val current = recording?.takeIf { it.id == id } ?: return
        recording = current.copy(title = title, durationMs = durationMs)
    }

    fun playLive() {
        livePlaybackRequested = false
        recording = null
        activeLiveAnnouncementId = null
    }

    internal fun requestLivePlayback() {
        if (recording == null) playLive() else livePlaybackRequested = true
    }

    internal fun livePlaybackAccess(askBeforeMatureLive: Boolean?): LivePlaybackAccess {
        val stream = channel?.livestream ?: return LivePlaybackAccess.Ready
        if (recording != null && !livePlaybackRequested ||
            approvedMatureLivestreamId == stream.id || askBeforeMatureLive == false
        ) return LivePlaybackAccess.Ready
        if (!stream.isMaturityKnown || (stream.isMature && askBeforeMatureLive == null)) {
            return LivePlaybackAccess.CheckingRating
        }
        return if (stream.isMature) LivePlaybackAccess.NeedsConfirmation else LivePlaybackAccess.Ready
    }

    internal fun approveMatureLivestream(id: Long): Boolean {
        if (channel?.livestream?.id != id || isExiting || (recording != null && !livePlaybackRequested)) {
            return false
        }
        approvedMatureLivestreamId = id
        return true
    }

    internal fun declineMatureLivestream(id: Long) {
        if (channel?.livestream?.id != id) return
        if (recording == null) requestClose() else livePlaybackRequested = false
    }

    var isExiting by mutableStateOf(false)
        private set

    val isChannelVisible get() = (mode == PlayerMode.Expanded || mode == PlayerMode.Fullscreen) && !isExiting

    var dragOffsetY by mutableFloatStateOf(0f)

    var pendingAutoFullscreen by mutableStateOf(false)
        private set

    var isTheaterMode by mutableStateOf(false)

    var isChatVisible by mutableStateOf(true)

    internal val fullscreenChatOverlayAlpha: Float
        get() = if (mode == PlayerMode.Fullscreen) 1f - chatOpenProgress.value.coerceIn(0f, 1f) else 0f
    internal var isEditingFullscreenChatPosition by mutableStateOf(false)
        private set

    var isFullscreenNavigationVisible by mutableStateOf(false)
        private set
    var isTheaterNavigationVisible by mutableStateOf(false)
        private set
    val isPlayerNavigationVisible: Boolean
        get() = if (mode == PlayerMode.Fullscreen) isFullscreenNavigationVisible
        else mode == PlayerMode.Expanded && isTheaterMode && isTheaterNavigationVisible

    val navigationOpenProgress = Animatable(1f, visibilityThreshold = 0.0005f)
    var isDirectNavigationDrag by mutableStateOf(false)
    var navigationWidthPx by mutableIntStateOf(0)
    var navigationReleaseVelocity = 0f
    private var inlineChatVisible = true
    private var inlineTheaterMode = false

    fun updateFullscreenNavigationVisibility(visible: Boolean) {
        if (mode == PlayerMode.Fullscreen) isFullscreenNavigationVisible = visible
    }

    fun updatePlayerNavigationVisibility(visible: Boolean) {
        when (mode) {
            PlayerMode.Fullscreen -> isFullscreenNavigationVisible = visible
            PlayerMode.Expanded -> if (isTheaterMode) isTheaterNavigationVisible = visible
            else -> Unit
        }
    }

    suspend fun snapNavigationOpenProgress(progress: Float) {
        navigationOpenProgress.snapTo(progress.coerceIn(0f, 1f))
    }

    suspend fun animateNavigationOpenProgressTo(target: Float, initialVelocity: Float = 0f) {
        navigationOpenProgress.animateTo(target.coerceIn(0f, 1f), spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow,
            visibilityThreshold = 0.0005f
        ), initialVelocity)
    }

    var chatWidthFraction by mutableFloatStateOf(initialChatWidthFraction.coerceIn(0.18f, 0.60f))

    /**
     * Yan sohbet panelinin açılma oranı (0f = tamamen kapalı, 1f = tamamen açık).
     * Sadece layout ve draw fazlarında okunur -> sürükleme/animasyon sırasında recomposition olmaz,
     * PlayerHost ve ChannelScreen aynı karede aynı değeri görür (1 karelik SideEffect gecikmesi yok).
     */
    val chatOpenProgress = Animatable(0f, visibilityThreshold = 0.0005f)

    var isDirectChatDrag by mutableStateOf(false)

    var channelHeaderHeightPx by mutableIntStateOf(0)

    var isControlsVisible by mutableStateOf(false)
        private set

    /**
     * Phone chrome (channel header above the tabs and the chat header) shows and hides as one unit:
     * a player tap reveals it with the player controls, and touching chat reveals it on its own.
     */
    var isChatChromeVisible by mutableStateOf(false)
        private set
    var isChatTouching by mutableStateOf(false)
        private set
    var chatChromeRevision by mutableIntStateOf(0)
        private set
    private var chatReleasedAtMs = 0L

    val isChromeVisible: Boolean get() = isControlsVisible || isChatChromeVisible

    fun updateControlsVisibility(visible: Boolean) {
        // Hiding the player controls (tap or timeout) takes the chat chrome with it, unless chat
        // was just used and its own timer should finish first.
        if (!visible && !isChatTouching &&
            android.os.SystemClock.uptimeMillis() - chatReleasedAtMs >= CHAT_CHROME_TIMEOUT_MS
        ) isChatChromeVisible = false
        isControlsVisible = visible
    }

    fun onChatTouch(touching: Boolean) {
        isChatTouching = touching
        if (touching) isChatChromeVisible = true else chatReleasedAtMs = android.os.SystemClock.uptimeMillis()
        chatChromeRevision++
    }

    fun hideChatChrome() {
        if (!isChatTouching) isChatChromeVisible = false
    }

    fun effectiveChatFraction(hasSideChat: Boolean): Float {
        if (!hasSideChat) return 0f
        return (chatWidthFraction * chatOpenProgress.value.coerceIn(0f, 1f)).coerceIn(0f, 0.60f)
    }

    fun sideChatWidthPx(totalWidthPx: Int, hasSideChat: Boolean): Int {
        if (!hasSideChat || totalWidthPx <= 0) return 0
        return (totalWidthPx * effectiveChatFraction(hasSideChat = true)).roundToInt()
    }

    suspend fun snapChatOpenProgress(progress: Float) {
        chatOpenProgress.snapTo(progress.coerceIn(0f, 1f))
    }

    suspend fun animateChatOpenProgressTo(target: Float, initialVelocity: Float = 0f) {
        chatOpenProgress.animateTo(
            targetValue = target.coerceIn(0f, 1f),
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioNoBouncy,
                stiffness = Spring.StiffnessMediumLow,
                visibilityThreshold = 0.0005f
            ),
            initialVelocity = initialVelocity
        )
    }

    fun isSideChatOpen(isWide: Boolean): Boolean {
        return if (mode == PlayerMode.Fullscreen) {
            isTheaterMode && isChatVisible
        } else {
            isWide && isChatVisible
        }
    }

    fun updateChatVisibility(visible: Boolean) {
        if (mode == PlayerMode.Fullscreen) {
            if (visible) {
                isEditingFullscreenChatPosition = false
                if (!isTheaterMode || !isChatVisible) {
                    isTheaterMode = true
                    isChatVisible = true
                }
            } else {
                if (isTheaterMode || isChatVisible) {
                    isChatVisible = false
                    isTheaterMode = false
                }
            }
        } else isChatVisible = visible
    }

    fun toggleTheaterMode() {
        if (mode == PlayerMode.Fullscreen) {
            updateChatVisibility(!isSideChatOpen(isWide = true))
            return
        }
        isTheaterMode = !isTheaterMode
        isTheaterNavigationVisible = false
        if (isTheaterMode) {
            isChatVisible = true
        }
    }

    fun toggleChatVisibility() {
        if (mode == PlayerMode.Fullscreen) {
            updateChatVisibility(!isSideChatOpen(isWide = true))
        } else {
            isChatVisible = !isChatVisible
        }
    }

    internal fun toggleFullscreenChatOverlay(enabled: Boolean): Boolean {
        if (mode != PlayerMode.Fullscreen) return enabled
        val opening = !enabled || isSideChatOpen(isWide = true)
        if (opening) updateChatVisibility(false)
        return opening
    }

    internal fun editFullscreenChatPosition(editing: Boolean) {
        if (editing && mode == PlayerMode.Fullscreen) updateChatVisibility(false)
        isEditingFullscreenChatPosition = editing && mode == PlayerMode.Fullscreen
    }

    fun updateChatWidthFraction(fraction: Float) {
        chatWidthFraction = fraction.coerceIn(0.18f, 0.60f)
    }

    fun channelMediaHeightLimit(viewportHeight: Int, tabSpace: Int): Int {
        val headerHeight = channelHeaderHeightPx.takeIf { it > 0 } ?: (viewportHeight * 0.24f).roundToInt()
        return (viewportHeight - headerHeight - tabSpace).coerceAtLeast(0)
    }

    var expansionSource by mutableStateOf<com.lechixy.kick.components.ExpansionSource?>(null)
        private set

    var activeLiveAnnouncementId by mutableStateOf<Long?>(null)
        private set

    fun triggerLiveAnnouncement(announcementId: Long) {
        if (recording == null) activeLiveAnnouncementId = announcementId
    }

    fun clearLiveAnnouncement(announcementId: Long) {
        if (activeLiveAnnouncementId == announcementId) {
            activeLiveAnnouncementId = null
        }
    }

    fun open(slug: String, source: com.lechixy.kick.components.ExpansionSource? = null) {
        preloadedChannel = null
        if (mode == PlayerMode.Fullscreen) setFullscreen(false)
        if (this.slug != slug) {
            recording = null
            livePlaybackRequested = false
            approvedMatureLivestreamId = null
            channel = null
            openingChannelIsLive = source?.isLive
            channelHeaderHeightPx = 0
            activeLiveAnnouncementId = null
        }
        this.slug = slug
        pageSlug = slug
        this.expansionSource = if (mode == PlayerMode.Hidden) source else null
        isExiting = false
        mode = PlayerMode.Expanded
        dragOffsetY = 0f
        pendingAutoFullscreen = true
    }

    fun clearExpansionSource() {
        expansionSource = null
    }

    fun onChannelLoaded(slug: String, detail: ChannelDetail) {
        if (slug != this.slug) return
        if (channel != detail) {
            channel = detail
        }
        if (detail.livestream == null) livePlaybackRequested = false
        if (detail.livestream == null && recording == null) {            // Canlı veya kayıt yoksa player/mini olmasın
            pendingAutoFullscreen = false
            activeLiveAnnouncementId = null
            when (mode) {
                PlayerMode.Fullscreen -> setFullscreen(false)
                PlayerMode.Mini -> close()
                else -> Unit
            }
            isTheaterMode = false
            isFullscreenNavigationVisible = false
        }
    }

    fun consumeAutoFullscreen(enterFullscreen: Boolean) {
        if (!pendingAutoFullscreen) return
        pendingAutoFullscreen = false
        if (enterFullscreen && mode == PlayerMode.Expanded && channel?.livestream != null) {
            setFullscreen(true)
        }
    }

    fun setFullscreen(enabled: Boolean) {
        pendingAutoFullscreen = false
        isDirectNavigationDrag = false
        isTheaterNavigationVisible = false
        if (enabled && mode == PlayerMode.Expanded) {
            inlineChatVisible = isChatVisible
            inlineTheaterMode = isTheaterMode
            isChatVisible = false
            isTheaterMode = false
            isFullscreenNavigationVisible = false
            isDirectChatDrag = false
            mode = PlayerMode.Fullscreen
        } else if (!enabled && mode == PlayerMode.Fullscreen) {
            mode = PlayerMode.Expanded
            isEditingFullscreenChatPosition = false
            isChatVisible = inlineChatVisible
            isTheaterMode = inlineTheaterMode
            isFullscreenNavigationVisible = false
            isDirectChatDrag = false
        }
    }

    fun requestClose() {
        if (mode == PlayerMode.Hidden || isExiting) return
        isExiting = true
    }

    fun finishClose() {
        isExiting = false
        close()
    }

    fun minimize() {
        pendingAutoFullscreen = false
        isDirectNavigationDrag = false
        isTheaterNavigationVisible = false
        if (slug == null || mode == PlayerMode.Hidden) return
        if (mode == PlayerMode.Fullscreen) setFullscreen(false)
        clearExpansionSource()
        isDirectChatDrag = false
        val offline = recording == null && (channel == null || channel?.livestream == null)
        if (offline) requestClose() else mode = PlayerMode.Mini   // Oynatılacak içerik yoksa kapat
    }

    fun expand() {
        clearExpansionSource()
        if (slug != null) mode = PlayerMode.Expanded
        dragOffsetY = 0f
    }

    fun close() {
        preloadedChannel = null
        isEditingFullscreenChatPosition = false
        isExiting = false
        dragOffsetY = 0f
        pendingAutoFullscreen = false
        activeLiveAnnouncementId = null
        mode = PlayerMode.Hidden
        slug = null
        channel = null
        openingChannelIsLive = null
        channelHeaderHeightPx = 0
        recording = null
        livePlaybackRequested = false
        approvedMatureLivestreamId = null
        pageSlug = null
        isTheaterMode = false
        isFullscreenNavigationVisible = false
        isTheaterNavigationVisible = false
        isDirectNavigationDrag = false
        isChatVisible = true
        isDirectChatDrag = false
        expansionSource = null
    }

    companion object {
        /** How long the shared phone chrome stays up after the last chat touch. */
        const val CHAT_CHROME_TIMEOUT_MS = 3_500L

        val Saver = listSaver<PlayerHostState, Any?>(
            save = {
                listOf(it.mode.name, it.slug, it.chatWidthFraction,
                    it.recording?.let { recording -> Json.encodeToString(recording) },
                    it.approvedMatureLivestreamId, it.livePlaybackRequested)
            },
            restore = {
                PlayerHostState(
                    initialMode = PlayerMode.valueOf(it[0] as String),
                    initialSlug = it[1] as String?,
                    initialChatWidthFraction = (it.getOrNull(2) as? Float) ?: CHAT_WIDTH_FRACTION
                ).apply {
                    recording = (it.getOrNull(3) as? String)?.let { saved ->
                        runCatching { Json.decodeFromString<RecordedPlayback>(saved) }.getOrNull()
                    }
                    approvedMatureLivestreamId = it.getOrNull(4) as? Long
                    livePlaybackRequested = recording != null && it.getOrNull(5) == true
                }
            }
        )
    }
}

@Composable
fun rememberPlayerHostState(initialChatWidthFraction: Float = CHAT_WIDTH_FRACTION): PlayerHostState =
    rememberSaveable(saver = PlayerHostState.Saver) { PlayerHostState(initialChatWidthFraction = initialChatWidthFraction) }
