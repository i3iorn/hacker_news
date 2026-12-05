package dev.schrammel.hackernews

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.app.Activity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import dev.schrammel.hackernews.api.HnApi
import dev.schrammel.hackernews.api.Story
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
    private lateinit var queryInput: EditText
    private lateinit var statusView: TextView
    private lateinit var listView: RecyclerView
    private val executor = Executors.newSingleThreadExecutor()
    private val main = Handler(Looper.getMainLooper())
    private var isLoading = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        installCrashHandler()
        prefs = Preferences(this)
        setContentView(buildLayout())
        loadStories()
    }

    override fun onDestroy() {
        // Stop pending work before the activity dies so callbacks never run on a dead context.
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
        }
        val go = Button(this).apply { text = "Go"; setOnClickListener { loadStories() } }
        val settings = Button(this).apply { text = "Settings"; setOnClickListener { showSettings() } }
        val bar = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        bar.addView(queryInput, LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT, 1f))
        bar.addView(go)
        bar.addView(settings)
        statusView = TextView(this).apply { textSize = 12f }
        listView = RecyclerView(this).apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
        }
        root.addView(bar)
        root.addView(statusView)
        root.addView(listView, LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT, 1f))
        return root
    }

    private fun showSettings() {
        val snapshot = SettingsDialog.SettingsSnapshot(prefs.minPoints, prefs.pageSize)
        SettingsDialog(this, snapshot) { updated ->
            prefs.minPoints = updated.minPoints
            prefs.pageSize = updated.pageSize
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
                val url = if (query.isEmpty()) HnApi.frontPageUrl(0, prefs.pageSize)
                else HnApi.searchUrl(query, 0, prefs.pageSize)
                val stories = try {
                    HnApi.parse(fetch(url))
                } catch (e: Exception) {
                    main.post { statusView.text = "Error: ${e.message ?: "unknown error"}" }
                    isLoading = false
                    return@execute
                }
                val filtered = stories
                    .filter { it.points >= prefs.minPoints }
                    .let { if (prefs.sortMode == "POINTS") it.sortedByDescending(Story::points) else it }
                main.post {
                    try {
                        statusView.text = "${stories.size} fetched · ${filtered.size} shown"
                        listView.adapter = StoryAdapter(filtered)
                    } finally {
                        isLoading = false
                    }
                }
            } catch (e: Exception) {
                main.post {
                    try {
                        statusView.text = "Error: ${e.message ?: "unknown error"}"
                    } finally {
                        isLoading = false
                    }
                }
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

    private fun installCrashHandler() {
        Thread.setDefaultUncaughtExceptionHandler { _, throwable ->
            try {
                main.post {
                    try {
                        statusView.text = "Fatal: ${throwable.message ?: "unknown"}"
                    } catch (_: Exception) {
                        // UI may already be torn down; nothing more we can do safely.
                    }
                }
            } catch (_: Exception) {
                // UI thread may not be available.
            }
        }
    }
}
