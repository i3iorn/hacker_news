package dev.schrammel.hackernews.filter

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject

class FilterStorage(private val context: Context) {
    private val sp: SharedPreferences = context.getSharedPreferences("hn_filters", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_FILTERS = "filters"
        private const val KEY_LOGIC = "logic"
    }

    fun save(filterList: FilterList) {
        val editor = sp.edit()
        val array = JSONArray()
        for (filter in filterList.all) {
            array.put(toJson(filter))
        }
        editor.putString(KEY_FILTERS, array.toString())
        editor.putString(KEY_LOGIC, filterList.logic.name)
        editor.apply()
    }

    fun load(): FilterList {
        val json = sp.getString(KEY_FILTERS, "") ?: return FilterList()
        if (json.isBlank()) return FilterList()
        val logicName = sp.getString(KEY_LOGIC, Logic.AND.name) ?: Logic.AND.name
        val logic = Logic.valueOf(logicName)
        val array = JSONArray(json)
        val list = FilterList(logic)
        for (i in 0 until array.length()) {
            val obj = array.getJSONObject(i)
            list.add(fromJson(obj))
        }
        return list
    }

    fun clear() {
        sp.edit().remove(KEY_FILTERS).remove(KEY_LOGIC).apply()
    }

    private fun toJson(filter: Filter): JSONObject {
        return when (filter) {
            is Filter.Condition -> JSONObject().apply {
                put("type", "condition")
                put("field", filter.field.name)
                put("operator", filter.operator.name)
                put("value", filter.value)
            }
            is Filter.Group -> JSONObject().apply {
                put("type", "group")
                put("logic", filter.logic.name)
                val children = JSONArray()
                for (child in filter.children) {
                    children.put(toJson(child))
                }
                put("children", children)
            }
        }
    }

    private fun fromJson(obj: JSONObject): Filter {
        return when (obj.getString("type")) {
            "condition" -> Filter.Condition(
                field = Field.valueOf(obj.getString("field")),
                operator = Operator.valueOf(obj.getString("operator")),
                value = obj.getString("value")
            )
            "group" -> Filter.Group(
                logic = Logic.valueOf(obj.getString("logic")),
                children = (0 until obj.getJSONArray("children").length()).map {
                    fromJson(obj.getJSONArray("children").getJSONObject(it))
                }
            )
            else -> throw IllegalArgumentException("Unknown filter type")
        }
    }
}
