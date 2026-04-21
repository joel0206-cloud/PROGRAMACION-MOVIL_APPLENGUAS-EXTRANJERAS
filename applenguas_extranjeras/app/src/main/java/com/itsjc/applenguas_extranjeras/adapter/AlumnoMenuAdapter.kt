package com.itsjc.applenguas_extranjeras.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.itsjc.applenguas_extranjeras.R

data class AlumnoMenuItem(
    val title: String,
    val description: String,
    val iconResId: Int,
    val type: AlumnoModuleType
)

enum class AlumnoModuleType {
    MIS_CURSOS,
    ENTREGAR_ACTIVIDAD,
    CONFIGURACION,
    SALIR
}

class AlumnoMenuAdapter(
    private val items: List<AlumnoMenuItem>,
    private val onItemClick: (AlumnoMenuItem) -> Unit
) : RecyclerView.Adapter<AlumnoMenuAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val ivIcon: ImageView = view.findViewById(R.id.ivMenuIconAlumno)
        val tvTitle: TextView = view.findViewById(R.id.tvMenuTitleAlumno)
        val tvDesc: TextView = view.findViewById(R.id.tvMenuDescAlumno)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_menu_alumno, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        holder.tvTitle.text = item.title
        holder.tvDesc.text = item.description
        holder.ivIcon.setImageResource(item.iconResId)
        
        holder.itemView.setOnClickListener { onItemClick(item) }
    }

    override fun getItemCount() = items.size
}