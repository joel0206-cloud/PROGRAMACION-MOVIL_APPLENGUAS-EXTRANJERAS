package com.itsjc.applenguas_extranjeras.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.itsjc.applenguas_extranjeras.R
import com.itsjc.applenguas_extranjeras.data.AlumnoData

class AlumnoInscripcionAdapter(
    private var alumnos: List<AlumnoData>,
    private var idsEnEsteCurso: Set<Int>,
    private var idsEnOtrosCursos: Set<Int>,
    private val onInscribir: (AlumnoData) -> Unit,
    private val onEliminar: (AlumnoData) -> Unit
) : RecyclerView.Adapter<AlumnoInscripcionAdapter.AlumnoViewHolder>() {

    fun updateData(newAlumnos: List<AlumnoData>, enEste: Set<Int>, enOtros: Set<Int>) {
        alumnos = newAlumnos.sortedBy { it.matricula }
        idsEnEsteCurso = enEste
        idsEnOtrosCursos = enOtros
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AlumnoViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_alumno_inscripcion, parent, false)
        return AlumnoViewHolder(view)
    }

    override fun onBindViewHolder(holder: AlumnoViewHolder, position: Int) {
        val alumno = alumnos[position]
        val estado = when {
            idsEnEsteCurso.contains(alumno.id_alumno) -> "ESTE_CURSO"
            idsEnOtrosCursos.contains(alumno.id_alumno) -> "OTRO_CURSO"
            else -> "LIBRE"
        }
        holder.bind(alumno, estado, onInscribir, onEliminar)
    }

    override fun getItemCount(): Int = alumnos.size

    class AlumnoViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        private val tvMatricula = view.findViewById<TextView>(R.id.tvMatriculaItem)
        private val tvNombre = view.findViewById<TextView>(R.id.tvNombreAlumnoItem)
        private val btnAdd = view.findViewById<View>(R.id.btnAddInscripcion)
        private val ivCheck = view.findViewById<ImageView>(R.id.ivInscritoCheck)

        fun bind(alumno: AlumnoData, estado: String, onInscribir: (AlumnoData) -> Unit, onEliminar: (AlumnoData) -> Unit) {
            tvMatricula.text = alumno.matricula
            tvNombre.text = alumno.nombre
            
            when (estado) {
                "ESTE_CURSO" -> {
                    btnAdd.visibility = View.GONE
                    ivCheck.visibility = View.VISIBLE
                    ivCheck.setOnClickListener { onEliminar(alumno) }
                }
                "OTRO_CURSO" -> {
                    // Si está en otro curso, no puede inscribirse en este
                    btnAdd.visibility = View.GONE
                    ivCheck.visibility = View.GONE
                }
                else -> {
                    // LIBRE: Mostrar botón para inscribir
                    btnAdd.visibility = View.VISIBLE
                    ivCheck.visibility = View.GONE
                    btnAdd.setOnClickListener { onInscribir(alumno) }
                }
            }
        }
    }
}