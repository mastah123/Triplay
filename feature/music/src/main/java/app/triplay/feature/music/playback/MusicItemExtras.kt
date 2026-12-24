package app.triplay.feature.music.playback

/** Keys of the extra data stored on every queued item, used to resume it later. */
internal object MusicItemExtras {
    const val URI = "triplay.uri"
    const val ONLINE_URL = "triplay.online_url"
    const val ONLINE_SERVICE = "triplay.online_service"
    const val AUDIO_URL = "triplay.audio_url"
    const val AUDIO_IS_HLS = "triplay.audio_is_hls"
    const val VIDEO_HEIGHTS = "triplay.video_heights"
    const val VIDEO_URLS = "triplay.video_urls"
    const val VIDEO_IS_HLS = "triplay.video_is_hls"
    const val VIDEO_NEEDS_AUDIO = "triplay.video_needs_audio"
    const val VIDEO_HEIGHT = "triplay.video_height"
    const val MERGE_AUDIO_URL = "triplay.merge_audio_url"
}
