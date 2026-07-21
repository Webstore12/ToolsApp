package com.toolsapp.ui

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.toolsapp.R

class ToolAdapter(private val tools: List<ToolItem>) :
    RecyclerView.Adapter<ToolAdapter.ToolViewHolder>() {

    class ToolViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val name: TextView = view.findViewById(R.id.txtToolName)
        val subtitle: TextView = view.findViewById(R.id.txtToolSubtitle)
        val icon: ImageView = view.findViewById(R.id.imgToolIcon)
        val badge: FrameLayout = view.findViewById(R.id.badgeContainer)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ToolViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_tool_card, parent, false)
        return ToolViewHolder(view)
    }

    override fun onBindViewHolder(holder: ToolViewHolder, position: Int) {
        val tool = tools[position]
        holder.name.text = tool.name
        holder.subtitle.text = tool.subtitle
        holder.icon.setImageResource(tool.iconRes)

        val badgeRes = when (tool.badgeStyle) {
            BadgeStyle.PURPLE -> R.drawable.bg_badge_purple
            BadgeStyle.TEAL -> R.drawable.bg_badge_teal
            BadgeStyle.AMBER -> R.drawable.bg_badge_amber
            BadgeStyle.ROSE -> R.drawable.bg_badge_rose
        }
        holder.badge.setBackgroundResource(badgeRes)

        holder.itemView.setOnClickListener {
            val context = holder.itemView.context
            context.startActivity(Intent(context, tool.targetClass))
        }
    }

    override fun getItemCount(): Int = tools.size
}
