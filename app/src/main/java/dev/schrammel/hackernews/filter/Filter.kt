package dev.schrammel.hackernews.filter

import dev.schrammel.hackernews.api.Story
import java.util.regex.Pattern

interface ReadTracker {
    fun isRead(storyId: String): Boolean
    fun toggleRead(storyId: String): Boolean
}

sealed class Filter {
    abstract fun matches(story: Story, readTracker: ReadTracker? = null): Boolean

    data class Condition(
        val field: Field,
        val operator: Operator,
        val value: String
    ) : Filter() {
        override fun matches(story: Story, readTracker: ReadTracker?): Boolean {
            return when (operator) {
                Operator.IS_READ -> readTracker?.isRead(story.id) ?: false
                Operator.IS_NOT_READ -> readTracker?.isRead(story.id) != true
                else -> fieldMatch(story)
            }
        }

        private fun fieldMatch(story: Story): Boolean {
            val fieldValue = fieldValue(story)
            return when (operator) {
                Operator.EQUALS -> fieldValue.equals(value, ignoreCase = true)
                Operator.CONTAINS -> fieldValue.contains(value, ignoreCase = true)
                Operator.NOT_CONTAINS -> !fieldValue.contains(value, ignoreCase = true)
                Operator.GREATER_THAN -> toInt(fieldValue) > toInt(value)
                Operator.LESS_THAN -> toInt(fieldValue) < toInt(value)
                Operator.GREATER_EQUAL -> toInt(fieldValue) >= toInt(value)
                Operator.LESS_EQUAL -> toInt(fieldValue) <= toInt(value)
                Operator.IS_EMPTY -> fieldValue.isBlank()
                Operator.IS_NOT_EMPTY -> fieldValue.isNotBlank()
                Operator.URL_REGEX -> {
                    val url = story.url ?: ""
                    Pattern.matches(value, url)
                }
                Operator.IS_READ, Operator.IS_NOT_READ -> false
            }
        }

        private fun fieldValue(story: Story): String = when (field) {
            Field.TITLE -> story.title
            Field.AUTHOR -> story.author ?: ""
            Field.URL -> story.url ?: ""
            Field.ID -> story.id
            Field.POINTS -> story.points.toString()
            Field.COMMENTS -> story.comments.toString()
            Field.CREATED_AT -> story.createdAt ?: ""
        }

        private fun toInt(s: String): Int = s.toIntOrNull() ?: 0
    }

    data class Group(
        val logic: Logic,
        val children: List<Filter>
    ) : Filter() {
        override fun matches(story: Story, readTracker: ReadTracker?): Boolean {
            val results = children.map { it.matches(story, readTracker) }
            return when (logic) {
                Logic.AND -> results.all { it }
                Logic.OR -> results.any { it }
                Logic.XOR -> results.count { it } == 1
            }
        }
    }
}

enum class Field { TITLE, AUTHOR, URL, ID, POINTS, COMMENTS, CREATED_AT }

enum class Operator { EQUALS, CONTAINS, NOT_CONTAINS, GREATER_THAN, LESS_THAN, GREATER_EQUAL, LESS_EQUAL, IS_EMPTY, IS_NOT_EMPTY, IS_READ, IS_NOT_READ, URL_REGEX }

enum class Logic { AND, OR, XOR }
