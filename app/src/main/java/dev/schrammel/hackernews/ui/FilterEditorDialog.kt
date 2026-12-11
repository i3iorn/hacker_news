package dev.schrammel.hackernews.ui

import android.app.Dialog
import android.content.Context
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Spinner
import android.widget.TextView
import dev.schrammel.hackernews.filter.Filter
import dev.schrammel.hackernews.filter.FilterList
import dev.schrammel.hackernews.filter.Logic

class FilterEditorDialog(
    context: Context,
    private val initial: FilterList,
    private val onSave: (FilterList) -> Unit
) : Dialog(context) {

    private val filters = initial.all.toMutableList()
    private var logic = initial.logic

    init {
        val container = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 24, 24, 24)
        }

        container.addView(makeLabel(context, "Filter Logic"))
        val logicSpinner = Spinner(context).apply {
            val adapter = ArrayAdapter(context, android.R.layout.simple_spinner_item, Logic.values().map { it.name })
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            this.adapter = adapter
            setSelection(Logic.values().indexOf(logic))
        }
        logicSpinner.onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: android.widget.AdapterView<*>, view: android.view.View?, position: Int, id: Long) {
                logic = Logic.values()[position]
            }
            override fun onNothingSelected(parent: android.widget.AdapterView<*>) {}
        }
        container.addView(logicSpinner)

        val scroll = ScrollView(context)
        val listContainer = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL }
        scroll.addView(listContainer)
        container.addView(scroll)

        fun refresh() {
            listContainer.removeAllViews()
            for (i in filters.indices) {
                listContainer.addView(buildFilterRow(i, container.context, ::refresh))
            }
        }

        refresh()

        container.addView(styledButton(context, "+ Add Condition") {
            ConditionEditorDialog(context, null) { updated ->
                filters.add(updated)
                refresh()
            }.show()
        })

        val row = LinearLayout(context).apply { orientation = LinearLayout.HORIZONTAL }
        row.addView(styledButton(context, "Cancel") { dismiss() })
        row.addView(styledButton(context, "Save") {
            onSave(FilterList(logic, filters))
            dismiss()
        })
        container.addView(row)

        setContentView(container)
        setTitle("Manage Filters")
    }

    private fun buildFilterRow(index: Int, ctx: Context, refreshFn: () -> Unit): LinearLayout {
        val f = filters[index]
        val row = LinearLayout(ctx).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(8, 8, 8, 8)
        }
        val summary = TextView(ctx).apply {
            text = when (f) {
                is Filter.Condition -> "${f.field.name} ${f.operator.name} '${f.value}'"
                is Filter.Group -> "Group(${f.logic.name}) [${f.children.size}]"
            }
            textSize = 14f
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }
        row.addView(summary)

        val moveUp = styledButton(ctx, "\u25B2") {
            if (index > 0) {
                val item = filters.removeAt(index)
                filters.add(index - 1, item)
                refreshFn()
            }
        }
        val moveDown = styledButton(ctx, "\u25BC") {
            if (index < filters.size - 1) {
                val item = filters.removeAt(index)
                filters.add(index + 1, item)
                refreshFn()
            }
        }
        val editBtn = styledButton(ctx, "Edit") {
            ConditionEditorDialog(ctx, if (f is Filter.Condition) f else null) { updated ->
                filters[index] = updated
                refreshFn()
            }.show()
        }
        val delBtn = styledButton(ctx, "Del") {
            filters.removeAt(index)
            refreshFn()
        }
        row.addView(moveUp)
        row.addView(moveDown)
        row.addView(editBtn)
        row.addView(delBtn)
        return row
    }

    private fun makeLabel(context: Context, text: String): TextView =
        TextView(context).apply {
            this.text = text
            textSize = 14f
            setPadding(0, 8, 0, 4)
        }

    private fun styledButton(context: Context, text: String, onClick: () -> Unit): Button =
        Button(context).apply {
            this.text = text
            setOnClickListener { onClick() }
            setPadding(12, 6, 12, 6)
            textSize = 13f
        }
}
