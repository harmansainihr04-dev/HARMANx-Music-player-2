package com.example.data.network

import android.content.Context
import com.example.data.model.Track
import java.util.concurrent.ConcurrentHashMap

object OnlineArtworkCache {
    private const val PREFS_NAME = "online_playlist_artwork_cache"
    private val cache = ConcurrentHashMap<String, String>()

    fun put(streamUrl: String, artworkUrl: String?) {
        if (!artworkUrl.isNullOrBlank() && (artworkUrl.startsWith("http://") || artworkUrl.startsWith("https://"))) {
            cache[streamUrl] = artworkUrl
        }
    }

    fun get(streamUrl: String): String? = cache[streamUrl]

    fun persist(context: Context, streamUrl: String) {
        val artworkUrl = cache[streamUrl] ?: return
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(streamUrl, artworkUrl)
            .apply()
    }

    fun loadPersisted(context: Context) {
        val prefs = context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.all.forEach { (key, value) ->
            val url = value as? String
            if (!url.isNullOrBlank() && (url.startsWith("http://") || url.startsWith("https://"))) {
                cache[key] = url
            }
        }
    }
}

val Track.isOnlineStream: Boolean
    get() = audioPath.startsWith("http://") || audioPath.startsWith("https://")

val Track.isLiveRadio: Boolean
    get() = isOnlineStream && durationMs <= 0L
