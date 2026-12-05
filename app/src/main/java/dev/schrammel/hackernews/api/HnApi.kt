package dev.schrammel.hackernews.api

import org.json.JSONArray
import org.json.JSONObject
import java.net.URLEncoder

object HnApi {
    private const val BASE = "https://hn.algolia.com/api/v1"

    fun frontPageUrl(page: Int, hitsPerPage: Int): String =
        "$BASE/search?tags=front_page&page=$page&hitsPerPage=$hitsPerPage"

    fun searchUrl(query: String, page: Int, hitsPerPage: Int): String {
        val q = URLEncoder.encode(query, "UTF-8")
        return "$BASE/search?query=$q&tags=story&page=$page&hitsPerPage=$hitsPerPage"
    }

    fun parse(json: String): List<Story> {
        val root = JSONObject(json)
        val hits = root.optJSONArray("hits") ?: JSONArray()
        return (0 until hits.length()).map { i ->
            val h = hits.getJSONObject(i)
            Story(
                id = h.optString("objectID"),
                title = h.optString("title"),
                url = h.optString("url").ifEmpty { null },
                author = h.optString("author").ifEmpty { null },
                points = h.optInt("points"),
                comments = h.optInt("num_comments"),
                createdAt = h.optString("created_at").ifEmpty { null }
            )
        }
    }
}