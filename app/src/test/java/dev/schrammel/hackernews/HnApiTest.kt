package dev.schrammel.hackernews

import dev.schrammel.hackernews.api.HnApi
import dev.schrammel.hackernews.prefs.PreferenceClamp
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class HnApiTest {

    @Test
    fun frontPageUrl_containsTagsAndPaging() {
        val url = HnApi.frontPageUrl(2, 30)
        assertTrue(url.contains("tags=front_page"))
        assertTrue(url.contains("page=2"))
        assertTrue(url.contains("hitsPerPage=30"))
    }

    @Test
    fun searchUrl_encodesQuery() {
        val url = HnApi.searchUrl("hello world", 0, 20)
        assertTrue(url.contains("query=hello+world"))
        assertTrue(url.contains("tags=story"))
    }

    @Test
    fun parse_readsHitsArray() {
        val hits = JSONArray().apply {
            put(JSONObject().apply {
                put("objectID", "1")
                put("title", "T")
                put("url", "https://x")
                put("author", "a")
                put("points", 5)
                put("num_comments", 2)
                put("created_at", "2026-01-01")
            })
        }
        val json = JSONObject().apply { put("hits", hits) }
        val result = HnApi.parse(json.toString())
        assertEquals(1, result.stories.size)
        assertEquals("T", result.stories[0].title)
        assertEquals(5, result.stories[0].points)
    }
}

class PreferenceClampTest {

    @Test
    fun minPoints_clampsToRange() {
        assertEquals(0, PreferenceClamp.minPoints(-5))
        assertEquals(1000, PreferenceClamp.minPoints(5000))
        assertEquals(42, PreferenceClamp.minPoints(42))
    }

    @Test
    fun pageSize_clampsToRange() {
        assertEquals(10, PreferenceClamp.pageSize(1))
        assertEquals(50, PreferenceClamp.pageSize(999))
    }

    @Test
    fun sortMode_normalizesAndDefaults() {
        assertEquals("POINTS", PreferenceClamp.sortMode("points"))
        assertEquals("NEWEST", PreferenceClamp.sortMode("garbage"))
        assertEquals("NEWEST", PreferenceClamp.sortMode(null))
    }

    @Test
    fun query_trimsAndLimits() {
        assertEquals("hi", PreferenceClamp.query("  hi  "))
        assertEquals("", PreferenceClamp.query(null))
        assertEquals(100, PreferenceClamp.query("x".repeat(200)).length)
    }

    @Test
    fun themeMode_normalizesAndDefaults() {
        assertEquals("LIGHT", PreferenceClamp.themeMode("light"))
        assertEquals("DARK", PreferenceClamp.themeMode("DARK"))
        assertEquals("LIGHT", PreferenceClamp.themeMode("garbage"))
        assertEquals("LIGHT", PreferenceClamp.themeMode(null))
    }

    @Test
    fun fontSize_clampsToRange() {
        assertEquals(10, PreferenceClamp.fontSize(5))
        assertEquals(32, PreferenceClamp.fontSize(999))
        assertEquals(16, PreferenceClamp.fontSize(16))
    }
}
