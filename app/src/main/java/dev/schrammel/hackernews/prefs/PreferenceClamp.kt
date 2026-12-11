package dev.schrammel.hackernews.prefs

object PreferenceClamp {
    private val SORTS = setOf("NEWEST", "POINTS")

    fun minPoints(v: Int): Int = v.coerceIn(0, 1000)

    fun pageSize(v: Int): Int = v.coerceIn(10, 50)

    fun sortMode(v: String?): String =
        v?.uppercase()?.takeIf { it in SORTS } ?: "NEWEST"

    fun query(v: String?): String = v?.trim()?.take(100) ?: ""

    fun cacheDurationMinutes(v: Int): Int = v.coerceIn(1, 525600)

    fun cacheMaxSize(v: Int): Int = v.coerceIn(10, 100000)
}