package com.itsjc.applenguas_extranjeras.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.itsjc.applenguas_extranjeras.R

class MenuAdapter(
    private val menuItems: List<MenuItemModel>,
    private val onItemClick: (MenuItemModel) -> Unit
) : RecyclerView.Adapter<MenuAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val ivIcon: ImageView = view.findViewById(R.id.ivMenuIcon)
        val tvTitle: TextView = view.findViewById(R.id.tvMenuTitle)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_menu_card, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = menuItems[position]
        holder.tvTitle.text = item.title
        holder.ivIcon.setImageResource(item.iconResId)
        
        holder.itemView.setOnClickListener { onItemClick(item) }
    }

    override fun getItemCount() = menuItems.size
}