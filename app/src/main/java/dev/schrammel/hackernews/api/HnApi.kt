package dev.schrammel.hackernews.api

import org.json.JSONArray
import org.json.JSONObject
import java.net.URLEncoder

object HnApi {
    private const val BASE = "https://hn.algolia.com/api/v1"

    data class ApiResult(
        val stories: List<Story>,
        val totalPages: Int
    )

    fun frontPageUrl(page: Int, hitsPerPage: Int): String =
        "$BASE/search?tags=front_page&page=$page&hitsPerPage=$hitsPerPage"

    fun searchUrl(query: String, page: Int, hitsPerPage: Int): String {
        val q = URLEncoder.encode(query, "UTF-8")
        return "$BASE/search?query=$q&tags=story&page=$page&hitsPerPage=$hitsPerPage"
    }

    fun parse(json: String): ApiResult {
        val root = JSONObject(json)
        val hits = root.optJSONArray("hits") ?: JSONArray()
        val stories = mutableListOf<Story>()
        for (i in 0 until hits.length()) {
            val h = hits.optJSONObject(i) ?: continue
            try {
                stories.add(
                    Story(
                        id = h.optString("objectID"),
                        title = h.optString("title").ifEmpty { "(untitled)" },
                        url = h.optString("url").ifEmpty { null },
                        author = h.optString("author").ifEmpty { null },
                        points = h.optInt("points", 0),
                        comments = h.optInt("num_comments", 0),
                        createdAt = h.optString("created_at").ifEmpty { null }
                    )
                )
            } catch (_: Exception) {
                // Skip malformed entries rather than failing the whole list.
            }
        }
        val totalPages = root.optInt("nbPages", 1)
        return ApiResult(stories = stories, totalPages = totalPages)
    }
}
