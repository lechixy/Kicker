package com.lechixy.kick.data.player.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject

import com.lechixy.kick.data.channel.model.ChannelVideo
import com.lechixy.kick.data.channel.model.playbackId
import com.lechixy.kick.data.common.model.Category

@Serializable
data class PlaybackRequest(
    @SerialName("video_player") val videoPlayer: PlaybackPlayer = PlaybackPlayer(),
    @SerialName("video_session") val videoSession: JsonObject = JsonObject(emptyMap()),
    @SerialName("user_session") val userSession: PlaybackUser = PlaybackUser()
)
@Serializable
data class PlaybackPlayer(val player: JsonObject = JsonObject(emptyMap()))
@Serializable
data class PlaybackUser(@SerialName("non_personalised_ads") val nonPersonalisedAds: Boolean = true)
@Serializable
data class PlaybackResponse(
    @SerialName("playback_url") val playbackUrl: PlaybackUrls,
    @SerialName("video_session") val videoSession: PlaybackVideoSession = PlaybackVideoSession()
)
@Serializable
data class PlaybackUrls(val vod: String = "")

@Serializable
data class LivePlaybackDetails(val data: LivePlaybackData = LivePlaybackData())

@Serializable
data class LivePlaybackData(val livestream: LivePlaybackIdentity? = null)

@Serializable
data class LivePlaybackIdentity(val id: String)
@Serializable
data class PlaybackVideoSession(
    @SerialName("video_duration") val durationSeconds: Long = 0,
    @SerialName("video_title") val title: String = ""
)
@Serializable
data class RecordedPlayback(
    val id: String,
    val title: String,
    val durationMs: Long,
    val thumbnail: String? = null,
    val startTime: String? = null,
    val views: Long = 0,
    val categories: List<Category> = emptyList(),
    val language: String? = null,
    val directUrl: String? = null,
    // The v2 video UUID must be resolved to livestream.vod_id before stream playback.
    val videoUuid: String? = null,
    val progressId: String = id,
    val vodId: String? = null,
    val channelName: String? = null,
    val channelSlug: String? = null,
    val channelAvatar: String? = null,
    val tags: List<String> = emptyList(),
    val livestreamId: Long? = null,
)
/** True for saved recordings that only know the v2 video UUID, which can no longer be resolved directly. */
fun RecordedPlayback.needsVodLookup(): Boolean =
    vodId.isNullOrBlank() && directUrl.isNullOrBlank() && !id.startsWith("clip_")

/** The kick.com v2 video list started returning the channel banner as every video's thumbnail. */
fun RecordedPlayback.hasChannelThumbnail(): Boolean =
    thumbnail?.let { CHANNEL_THUMBNAIL.containsMatchIn(it) } == true

private val CHANNEL_THUMBNAIL = Regex("/api/v1/channels/[^/]+/thumbnail\\.")

/** True for saved recordings that should be refreshed from the channel's current video list. */
fun RecordedPlayback.needsRefresh(): Boolean =
    !id.startsWith("clip_") && (needsVodLookup() || hasChannelThumbnail())

/** Copies the VOD id and per-video thumbnail from a freshly listed copy of the same broadcast. */
fun RecordedPlayback.withVodFrom(fresh: List<RecordedPlayback>): RecordedPlayback {
    val match = fresh.firstOrNull { candidate ->
        !candidate.vodId.isNullOrBlank() && (
            (livestreamId != null && candidate.livestreamId == livestreamId) ||
                candidate.progressId == progressId ||
                (!vodId.isNullOrBlank() && candidate.vodId == vodId))
    } ?: return this
    val freshThumbnail = match.thumbnail?.takeUnless { match.hasChannelThumbnail() }
    val upgraded = copy(
        vodId = vodId?.takeIf { it.isNotBlank() } ?: match.vodId,
        videoUuid = if (vodId.isNullOrBlank()) null else videoUuid,
        thumbnail = freshThumbnail ?: thumbnail,
    )
    return if (upgraded == this) this else upgraded
}

fun ChannelVideo.toRecording(): RecordedPlayback? =playbackId?.let { id ->
    RecordedPlayback(
        id = id, title = sessionTitle.orEmpty(), durationMs = duration,
        thumbnail = thumbnail?.src, startTime = startTime ?: createdAt,
        views = views, categories = categories, language = language,
        videoUuid = if (vodId.isNullOrBlank()) id else null,
        progressId = video?.uuid ?: uuid ?: id,
        vodId = vodId?.takeIf(String::isNotBlank),
        tags = tags,
        livestreamId = this.id,
    )
}

