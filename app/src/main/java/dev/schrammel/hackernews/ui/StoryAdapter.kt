package dev.schrammel.hackernews.ui

import android.view.Gravity
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import dev.schrammel.hackernews.api.Story

private const val MATCH_PARENT = -1
private const val WRAP_CONTENT = -2

class StoryAdapter(private val stories: List<Story>) :
    RecyclerView.Adapter<StoryAdapter.VH>() {

    class VH(val title: TextView, val meta: TextView) : RecyclerView.ViewHolder(title)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val ctx = parent.context
        val container = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = RecyclerView.LayoutParams(
                MATCH_PARENT,
                WRAP_CONTENT
            )
            setPadding(24, 16, 24, 16)
        }
        val title = TextView(ctx).apply {
            textSize = 16f
            setTextColor(0xFF1A1A1Au.toInt())
            layoutParams = LinearLayout.LayoutParams(
                MATCH_PARENT,
                WRAP_CONTENT
            )
        }
        val meta = TextView(ctx).apply {
            textSize = 12f
            gravity = Gravity.START
            setTextColor(0xFF666666.toInt())
        }
        container.addView(title)
        container.addView(meta)
        return VH(title, meta)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val s = stories[position]
        holder.title.text = s.title
        holder.meta.text = buildString {
            append("${s.points} pts")
            if (s.author != null) append(" · ${s.author}")
            if (s.comments > 0) append(" · ${s.comments} comments")
        }
    }

    override fun getItemCount(): Int = stories.size
}