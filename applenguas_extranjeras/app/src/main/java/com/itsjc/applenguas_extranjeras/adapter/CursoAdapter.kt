package com.itsjc.applenguas_extranjeras.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.itsjc.applenguas_extranjeras.R
import com.itsjc.applenguas_extranjeras.data.CursoData

class CursoAdapter(
    private var cursos: List<CursoData>,
    private val onEdit: (CursoData) -> Unit,
    private val onDelete: (CursoData) -> Unit
) : RecyclerView.Adapter<CursoAdapter.CursoViewHolder>() {

    fun updateCursos(newCursos: List<CursoData>) {
        cursos = newCursos
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CursoViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_curso, parent, false)
        return CursoViewHolder(view)
    }

    override fun onBindViewHolder(holder: CursoViewHolder, position: Int) {
        val curso = cursos[position]
        holder.bind(curso, onEdit, onDelete)
    }

    override fun getItemCount(): Int = cursos.size

    class CursoViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        private val tvNombre = view.findViewById<TextView>(R.id.tvNombreItem)
        private val tvDesc = view.findViewById<TextView>(R.id.tvDescItem)
        private val btnEdit = view.findViewById<View>(R.id.btnEditItem)
        private val btnDelete = view.findViewById<View>(R.id.btnDeleteItem)

        fun bind(curso: CursoData, onEdit: (CursoData) -> Unit, onDelete: (CursoData) -> Unit) {
            tvNombre.text = curso.nombre
            tvDesc.text = curso.descripcion ?: "Sin descripción"
            btnEdit.setOnClickListener { onEdit(curso) }
            btnDelete.setOnClickListener { onDelete(curso) }
        }
    }
}