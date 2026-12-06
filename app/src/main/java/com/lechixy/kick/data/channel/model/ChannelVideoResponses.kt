package com.lechixy.kick.data.channel.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject

@Serializable
data class VideoDetailResponse(val livestream: VideoDetailLivestream? = null)

@Serializable
data class VideoDetailLivestream(@SerialName("vod_id") val vodId: String? = null, val id: Long? = null)

/** web.kick.com channel video list; its `id` is the stream VOD id used by the playback endpoint. */
@Serializable
data class WebChannelVideosResponse(val data: List<WebChannelVideo> = emptyList())

@Serializable
data class WebChannelVideo(
    val id: String = "",
    @SerialName("start_time") val startTime: String? = null,
    val thumbnail: WebVideoThumbnail? = null,
)

@Serializable
data class WebVideoThumbnail(val src: String? = null)

/** Normalizes "2026-12-05 16:30:09" and "2026-12-05T16:30:09Z" to the same key. */
internal fun normalizeVideoStartTime(value: String?): String? =
    value?.trim()?.replace(' ', 'T')?.removeSuffix("Z")?.substringBefore('.')?.takeIf { it.isNotBlank() }

@Serializable
data class PopularClipsResponse(val data: PopularClipsData = PopularClipsData())

@Serializable
data class PopularClipsData(val clips: List<ChannelClip> = emptyList(), val cursor: String? = null)
