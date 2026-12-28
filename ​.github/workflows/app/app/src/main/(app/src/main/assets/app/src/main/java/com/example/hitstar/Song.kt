package com.example.hitstar

import android.content.Context
import org.json.JSONArray

data class Song(
    val id: String,
    val year: Int,
    val decade: Int,
    val artist: String,
    val title: String,
    val isGroup: Boolean,
    val youtubeId: String,
    val startSec: Int,
    val durationSec: Int
)

fun loadSongsFromAssets(context: Context): List<Song> {
    return try {
        val text = context.assets.open("songs.json").bufferedReader().use { it.readText() }
        val arr = JSONArray(text)
        List(arr.length()) { i ->
            val obj = arr.getJSONObject(i)
            val year = obj.getInt("year")
            Song(
                id = obj.optString("id", "track_$i"),
                year = year,
                decade = obj.optInt("decade", (year / 10) * 10),
                artist = obj.optString("artist", ""),
                title = obj.optString("title", ""),
                isGroup = obj.optBoolean("isGroup", false),
                youtubeId = obj.optString("youtubeId", ""),
                startSec = obj.optInt("startSec", 30),
                durationSec = obj.optInt("durationSec", 20)
            )
        }
    } catch (_: Exception) {
        emptyList()
    }
}
