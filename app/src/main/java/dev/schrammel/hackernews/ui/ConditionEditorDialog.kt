package dev.schrammel.hackernews.ui

import android.app.Dialog
import android.content.Context
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.TextView
import dev.schrammel.hackernews.filter.Field
import dev.schrammel.hackernews.filter.Filter
import dev.schrammel.hackernews.filter.Operator

class ConditionEditorDialog(
    context: Context,
    private val initial: Filter.Condition?,
    private val onSave: (Filter.Condition) -> Unit
) : Dialog(context) {

    private val fieldSpinner: Spinner
    private val operatorSpinner: Spinner
    private val valueField: EditText

    init {
        val container = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 24, 32, 24)
        }

        container.addView(label(context, "Field"))
        fieldSpinner = spinner(context, Field.values().map { it.name }, initial?.field?.name ?: Field.TITLE.name)

        container.addView(label(context, "Operator"))
        operatorSpinner = spinner(context, Operator.values().map { it.name }, initial?.operator?.name ?: Operator.CONTAINS.name)

        container.addView(label(context, "Value"))
        valueField = EditText(context).apply {
            setText(initial?.value ?: "")
            hint = "Enter value"
        }
        container.addView(valueField)

        val row = LinearLayout(context).apply { orientation = LinearLayout.HORIZONTAL }
        row.addView(styledButton(context, "Cancel") { dismiss() })
        row.addView(styledButton(context, "Save") {
            onSave(Filter.Condition(
                field = Field.valueOf(fieldSpinner.selectedItem.toString()),
                operator = Operator.valueOf(operatorSpinner.selectedItem.toString()),
                value = valueField.text.toString()
            ))
            dismiss()
        })
        container.addView(row)

        setContentView(container)
        setTitle("Edit Filter Condition")
    }

    private fun label(context: Context, text: String): TextView =
        TextView(context).apply {
            this.text = text
            textSize = 14f
            setPadding(0, 8, 0, 4)
        }

    private fun spinner(context: Context, items: List<String>, selected: String): Spinner =
        Spinner(context).apply {
            val adapter = ArrayAdapter(context, android.R.layout.simple_spinner_item, items)
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            this.adapter = adapter
            setSelection(items.indexOf(selected).coerceAtLeast(0))
        }

    private fun styledButton(context: Context, text: String, onClick: () -> Unit): Button =
        Button(context).apply {
            this.text = text
            setOnClickListener { onClick() }
            setPadding(16, 8, 16, 8)
            textSize = 14f
        }
}
