package dev.schrammel.hackernews

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.app.AlertDialog
import android.app.Activity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import dev.schrammel.hackernews.api.HnApi
import dev.schrammel.hackernews.api.Story
import dev.schrammel.hackernews.cache.TopicCache
import dev.schrammel.hackernews.filter.Field
import dev.schrammel.hackernews.filter.Filter
import dev.schrammel.hackernews.filter.Filter.Condition
import dev.schrammel.hackernews.filter.FilterList
import dev.schrammel.hackernews.filter.Logic
import dev.schrammel.hackernews.filter.Operator
import dev.schrammel.hackernews.prefs.PreferenceClamp
import dev.schrammel.hackernews.prefs.Preferences
import dev.schrammel.hackernews.ui.SettingsDialog
import dev.schrammel.hackernews.ui.StoryAdapter
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.Executors

private const val MATCH_PARENT = -1
private const val WRAP_CONTENT = -2

class MainActivity : Activity() {

    private lateinit var prefs: Preferences
    private lateinit var cache: TopicCache
    private lateinit var queryInput: EditText
    private lateinit var statusView: TextView
    private lateinit var listView: RecyclerView
    private lateinit var storyAdapter: StoryAdapter
    private val executor = Executors.newSingleThreadExecutor()
    private val main = Handler(Looper.getMainLooper())
    private var isLoading = false
    private val unknownError = "unknown error"

    override fun onCreate(savedInstanceState: Bundle?) {
        val sp = getSharedPreferences("hn_prefs", Context.MODE_PRIVATE)
        val themeMode = PreferenceClamp.themeMode(sp.getString("theme_mode", PreferenceClamp.DEFAULT_THEME_MODE))
        when (themeMode) {
            "DARK" -> setTheme(R.style.Theme_HackerNews_Dark)
            else -> setTheme(R.style.Theme_HackerNews_Light)
        }
        super.onCreate(savedInstanceState)
        try {
            prefs = Preferences(this)
            cache = TopicCache(this, prefs)
            setContentView(buildLayout())
            loadStories()
        } catch (e: Exception) {
            main.post {
                try {
                    statusView.text = "Error loading stories: ${e.message ?: unknownError}"
                } finally {
                    isLoading = false
                }
            }
        }
        showPreviousCrashIfAny()
    }

    private fun showPreviousCrashIfAny() {
        val crash = App.lastCrashOnPreviousRun
        if (crash.isNullOrBlank()) return
        AlertDialog.Builder(this)
            .setTitle("Previous crash detected")
            .setMessage("The app crashed last time it started:\n$crash")
            .setPositiveButton("OK") { _, _ -> }
            .setCancelable(false)
            .show()
    }

    override fun onDestroy() {
        main.removeCallbacksAndMessages(null)
        executor.shutdownNow()
        super.onDestroy()
    }

    private fun buildLayout(): LinearLayout {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            fitsSystemWindows = true
        }
        queryInput = EditText(this).apply {
            hint = "Search stories…"
            setText(prefs.query)
            textSize = prefs.fontSize.toFloat()
        }
        val go = Button(this).apply { text = "Go"; setOnClickListener { loadStories() } }
        val settings = Button(this).apply { text = "Settings"; setOnClickListener { showSettings() } }
        val bar = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        bar.addView(queryInput, LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT, 1f))
        bar.addView(go)
        bar.addView(settings)
        statusView = TextView(this).apply {
            textSize = prefs.fontSize.toFloat()
        }
        listView = RecyclerView(this).apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
        }
        storyAdapter = StoryAdapter(cache, prefs.fontSize, { _ -> loadStories() })
        listView.adapter = storyAdapter
        root.addView(bar)
        root.addView(statusView)
        root.addView(listView, LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT, 1f))
        return root
    }

    private fun showSettings() {
        val snapshot = SettingsDialog.SettingsSnapshot(
            prefs.minPoints,
            prefs.pageSize,
            prefs.cacheDurationMinutes,
            prefs.cacheMaxSize,
            prefs.themeMode,
            prefs.fontSize
        )
        SettingsDialog(this, snapshot) { updated ->
            prefs.minPoints = updated.minPoints
            prefs.pageSize = updated.pageSize
            prefs.cacheDurationMinutes = updated.cacheDurationMinutes
            prefs.cacheMaxSize = updated.cacheMaxSize
            prefs.themeMode = updated.themeMode
            prefs.fontSize = updated.fontSize
            cache.evict()
            recreate()
            loadStories()
        }.show()
    }

    private fun loadStories() {
        if (isLoading) return
        isLoading = true

        val query = PreferenceClamp.query(queryInput.text.toString())
        prefs.query = query
        statusView.text = "Loading…"

        executor.execute {
            try {
                val firstUrl = if (query.isEmpty()) HnApi.frontPageUrl(0, prefs.pageSize)
                else HnApi.searchUrl(query, 0, prefs.pageSize)
                val first = HnApi.parse(fetch(firstUrl))
                val totalPages = first.totalPages
                val accumulated = mutableListOf<Story>()
                accumulated.addAll(first.stories)
                publishStories(accumulated)
                for (page in 1 until totalPages) {
                    try {
                        val u = if (query.isEmpty()) HnApi.frontPageUrl(page, prefs.pageSize)
                        else HnApi.searchUrl(query, page, prefs.pageSize)
                        val pageResult = HnApi.parse(fetch(u))
                        accumulated.addAll(pageResult.stories)
                        publishStories(accumulated)
                    } catch (e: Exception) {
                        break
                    }
                }
                cache.evict()
                main.post {
                    try {
                        statusView.text = "${accumulated.size} loaded · ${totalPages} page(s)"
                    } finally {
                        isLoading = false
                    }
                }
            } catch (e: Exception) {
                main.post {
                    try {
                        statusView.text = "Error: ${e.message ?: unknownError}"
                    } finally {
                        isLoading = false
                    }
                }
            }
        }
    }

    private fun publishStories(all: List<Story>) {
        val now = System.currentTimeMillis()
        for (s in all) cache.recordSeen(s.id, now)

        val readFilter = FilterList(
            logic = Logic.AND,
            filters = mutableListOf(
                Condition(Field.POINTS, Operator.GREATER_EQUAL, prefs.minPoints.toString()),
                Condition(Field.TITLE, Operator.IS_NOT_READ, "")
            )
        )

        val filtered = all
            .filter { readFilter.matches(it, cache) }
            .let { if (prefs.sortMode == "POINTS") it.sortedByDescending(Story::points) else it }

        main.post {
            try {
                storyAdapter.submitList(filtered)
            } catch (_: Exception) {
            }
        }
    }

    private fun fetch(url: String): String {
        val conn = (URL(url).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 15000
            readTimeout = 15000
            instanceFollowRedirects = true
        }
        try {
            if (conn.responseCode == HttpURLConnection.HTTP_OK) {
                return conn.inputStream.bufferedReader().use { it.readText() }
            } else {
                val errorMsg = conn.errorStream?.bufferedReader()?.use { it.readText() } ?: "HTTP ${conn.responseCode}"
                throw IOException("HTTP ${conn.responseCode}: $errorMsg")
            }
        } finally {
            conn.disconnect()
        }
    }
}
