package dev.schrammel.hackernews.prefs

import android.content.Context

class Preferences(context: Context) {
    private val sp = context.getSharedPreferences("hn_prefs", Context.MODE_PRIVATE)

    var minPoints: Int
        get() = PreferenceClamp.minPoints(sp.getInt(KEY_MIN_POINTS, DEFAULT_MIN_POINTS))
        set(v) = sp.edit().putInt(KEY_MIN_POINTS, PreferenceClamp.minPoints(v)).apply()

    var pageSize: Int
        get() = PreferenceClamp.pageSize(sp.getInt(KEY_PAGE_SIZE, DEFAULT_PAGE_SIZE))
        set(v) = sp.edit().putInt(KEY_PAGE_SIZE, PreferenceClamp.pageSize(v)).apply()

    var sortMode: String
        get() = PreferenceClamp.sortMode(sp.getString(KEY_SORT, DEFAULT_SORT))
        set(v) = sp.edit().putString(KEY_SORT, PreferenceClamp.sortMode(v)).apply()

    var query: String
        get() = PreferenceClamp.query(sp.getString(KEY_QUERY, ""))
        set(v) = sp.edit().putString(KEY_QUERY, PreferenceClamp.query(v)).apply()

    companion object {
        const val DEFAULT_MIN_POINTS = 100
        const val DEFAULT_PAGE_SIZE = 30
        const val DEFAULT_SORT = "NEWEST"
        private const val KEY_MIN_POINTS = "min_points"
        private const val KEY_PAGE_SIZE = "page_size"
        private const val KEY_SORT = "sort_mode"
        private const val KEY_QUERY = "query"
    }
}