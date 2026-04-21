package com.itsjc.applenguas_extranjeras.adapter

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.itsjc.applenguas_extranjeras.R
import com.itsjc.applenguas_extranjeras.data.ActividadData
import com.itsjc.applenguas_extranjeras.data.CursoData
import com.itsjc.applenguas_extranjeras.data.EntregaData

class CursoAlumnoAdapter(
    private val cursos: List<CursoData>,
    private val todasLasActividades: List<ActividadData>,
    private val todasLasEntregas: List<EntregaData>,
    private val onTareaClick: (CursoData, ActividadData) -> Unit
) : RecyclerView.Adapter<CursoAlumnoAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvNombre: TextView = view.findViewById(R.id.tvNombreCursoAlumno)
        val tvDesc: TextView = view.findViewById(R.id.tvDescCursoAlumno)
        val rvTareas: RecyclerView = view.findViewById(R.id.rvTareasCurso)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_curso_alumno, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val curso = cursos[position]
        holder.tvNombre.text = curso.nombre
        holder.tvDesc.text = curso.descripcion

        // Filtrar actividades de este curso
        val actividadesCurso = todasLasActividades.filter { it.id_curso == curso.id_curso }

        if (actividadesCurso.isNotEmpty()) {
            holder.rvTareas.visibility = View.VISIBLE
            holder.rvTareas.layoutManager = LinearLayoutManager(holder.itemView.context)
            holder.rvTareas.adapter = TareaAlumnoAdapter(actividadesCurso, todasLasEntregas) { actividad ->
                onTareaClick(curso, actividad)
            }
        } else {
            holder.rvTareas.visibility = View.GONE
        }
    }

    override fun getItemCount() = cursos.size
}

class TareaAlumnoAdapter(
    private val tareas: List<ActividadData>,
    private val entregas: List<EntregaData>,
    private val onClick: (ActividadData) -> Unit
) : RecyclerView.Adapter<TareaAlumnoAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvNombre: TextView = view.findViewById(R.id.tvNombreTarea)
        val tvEstado: TextView = view.findViewById(R.id.tvEstadoTarea)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_tarea_alumno, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val tarea = tareas[position]
        holder.tvNombre.text = tarea.titulo
        
        // Verificar si ya se envió
        val yaEnviada = entregas.any { it.id_actividad == tarea.id_actividad }
        
        if (yaEnviada) {
            holder.tvEstado.text = "ENVIADO"
            holder.tvEstado.setTextColor(Color.parseColor("#4CAF50")) // Verde
        } else {
            holder.tvEstado.text = "PENDIENTE"
            holder.tvEstado.setTextColor(Color.parseColor("#1A237E")) // Azul
        }

        holder.itemView.setOnClickListener { onClick(tarea) }
    }

    override fun getItemCount() = tareas.size
}
