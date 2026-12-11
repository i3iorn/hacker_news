package dev.schrammel.hackernews.ui

import android.content.Intent
import android.net.Uri
import android.view.Gravity
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import dev.schrammel.hackernews.api.Story

private const val MATCH_PARENT = -1
private const val WRAP_CONTENT = -2

class StoryAdapter : ListAdapter<Story, StoryAdapter.VH>(storyDiff) {

    companion object {
        private val storyDiff = object : DiffUtil.ItemCallback<Story>() {
            override fun areItemsTheSame(oldItem: Story, newItem: Story): Boolean =
                oldItem.id == newItem.id

            override fun areContentsTheSame(oldItem: Story, newItem: Story): Boolean =
                oldItem == newItem
        }
    }

    class VH(val container: LinearLayout, val title: TextView, val meta: TextView) : RecyclerView.ViewHolder(container)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val ctx = parent.context
        val container = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = RecyclerView.LayoutParams(
                MATCH_PARENT,
                WRAP_CONTENT
            )
            setPadding(24, 16, 24, 16)
            isClickable = true
        }
        val title = TextView(ctx).apply {
            textSize = 16f
            setTextColor(0xFF1A1A1A.toInt())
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
        return VH(container, title, meta)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val s = getItem(position)
        holder.title.text = s.title
        holder.meta.text = buildString {
            append("${s.points} pts")
            if (s.author != null) append(" · ${s.author}")
            if (s.comments > 0) append(" · ${s.comments} comments")
        }
        val ctx = holder.itemView.context
        holder.itemView.setOnClickListener {
            s.url?.let { url ->
                ctx.startActivity(Intent(Intent.ACTION_VIEW).apply { data = Uri.parse(url) })
            }
        }
    }
}