package com.itsjc.applenguas_extranjeras.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.itsjc.applenguas_extranjeras.R
import com.itsjc.applenguas_extranjeras.data.ActividadData

class ActividadAdapter(
    private var actividades: List<ActividadData>,
    private val onEdit: (ActividadData) -> Unit,
    private val onDelete: (ActividadData) -> Unit
) : RecyclerView.Adapter<ActividadAdapter.ActividadViewHolder>() {

    fun updateData(newList: List<ActividadData>) {
        actividades = newList
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ActividadViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_actividad, parent, false)
        return ActividadViewHolder(view)
    }

    override fun onBindViewHolder(holder: ActividadViewHolder, position: Int) {
        val actividad = actividades[position]
        holder.bind(actividad, onEdit, onDelete)
    }

    override fun getItemCount(): Int = actividades.size

    class ActividadViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        private val tvTitulo = view.findViewById<TextView>(R.id.tvTituloItemAct)
        private val tvFecha = view.findViewById<TextView>(R.id.tvFechaItemAct)
        private val btnEdit = view.findViewById<View>(R.id.btnEditAct)
        private val btnDelete = view.findViewById<View>(R.id.btnDeleteAct)

        fun bind(actividad: ActividadData, onEdit: (ActividadData) -> Unit, onDelete: (ActividadData) -> Unit) {
            tvTitulo.text = actividad.titulo
            tvFecha.text = "Entrega: ${actividad.fecha_entrega ?: "Sin fecha"}"
            
            btnEdit.setOnClickListener { onEdit(actividad) }
            btnDelete.setOnClickListener { onDelete(actividad) }
        }
    }
}