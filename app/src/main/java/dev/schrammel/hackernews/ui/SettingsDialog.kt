package dev.schrammel.hackernews.ui

import android.app.Dialog
import android.content.Context
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import dev.schrammel.hackernews.prefs.PreferenceClamp

class SettingsDialog(
    context: Context,
    private val current: SettingsSnapshot,
    private val onSave: (SettingsSnapshot) -> Unit
) : Dialog(context) {

    data class SettingsSnapshot(val minPoints: Int, val pageSize: Int)

    private var isShowing = false

    override fun onCreate(savedInstanceState: android.os.Bundle?) {
        super.onCreate(savedInstanceState)
        setCanceledOnTouchOutside(true)
        val container = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 24, 32, 24)
            fitsSystemWindows = true
        }
        val minPointsField = editField("Minimum points", current.minPoints)
        val pageSizeField = editField("Page size", current.pageSize)
        container.addView(label("Minimum points"))
        container.addView(minPointsField)
        container.addView(label("Page size"))
        container.addView(pageSizeField)
        val row = LinearLayout(context).apply { orientation = LinearLayout.HORIZONTAL }
        row.addView(Button(context).apply { text = "Cancel"; setOnClickListener { dismiss() } })
        row.addView(Button(context).apply { text = "OK"; setOnClickListener { save(minPointsField, pageSizeField) } })
        container.addView(row)
        setContentView(container)
    }

    private fun label(text: String): TextView = TextView(context).apply {
        this.text = text
        textSize = 14f
    }

    private fun editField(label: String, value: Int): EditText = EditText(context).apply {
        setText(value.toString())
        inputType = android.text.InputType.TYPE_CLASS_NUMBER
        this.hint = label
    }

    private fun save(minPointsField: EditText, pageSizeField: EditText) {
        val minPoints = PreferenceClamp.minPoints(
            minPointsField.text.toString().toIntOrNull() ?: current.minPoints
        )
        val pageSize = PreferenceClamp.pageSize(
            pageSizeField.text.toString().toIntOrNull() ?: current.pageSize
        )
        onSave(SettingsSnapshot(minPoints, pageSize))
        dismiss()
    }
}
