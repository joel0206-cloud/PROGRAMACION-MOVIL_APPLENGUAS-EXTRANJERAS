package com.itsjc.applenguas_extranjeras.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.itsjc.applenguas_extranjeras.R
import com.itsjc.applenguas_extranjeras.data.EntregaData

class EntregaAdapter(
    private var entregas: List<EntregaData>,
    private val onVerArchivo: (EntregaData) -> Unit,
    private val onCalificar: (Int, Double) -> Unit,
    private val onEliminar: (Int) -> Unit
) : RecyclerView.Adapter<EntregaAdapter.EntregaViewHolder>() {

    class EntregaViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvAlumno: TextView = view.findViewById(R.id.tvNombreAlumno)
        val tvActividad: TextView = view.findViewById(R.id.tvNombreActividad)
        val tvFecha: TextView = view.findViewById(R.id.tvFechaEntrega)
        val etCalificacion: EditText = view.findViewById(R.id.etCalificacion)
        val btnVer: Button = view.findViewById(R.id.btnVerArchivo)
        val btnGuardar: Button = view.findViewById(R.id.btnGuardarNota)
        val btnEliminar: android.widget.ImageButton = view.findViewById(R.id.btnEliminarEntrega)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EntregaViewHolder {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_entrega, parent, false)
        return EntregaViewHolder(v)
    }

    override fun onBindViewHolder(holder: EntregaViewHolder, position: Int) {
        val entrega = entregas[position]
        holder.tvAlumno.text = entrega.alumno ?: "ID Alumno: ${entrega.id_alumno}"
        holder.tvActividad.text = "Actividad: ${entrega.actividad ?: "ID: ${entrega.id_actividad}"}"
        holder.tvFecha.text = "Entregado el: ${entrega.fecha_entrega ?: "Sin fecha"}"
        
        holder.etCalificacion.setText(entrega.calificacion?.toString() ?: "")

        holder.btnVer.setOnClickListener { onVerArchivo(entrega) }
        
        holder.btnGuardar.setOnClickListener {
            val notaStr = holder.etCalificacion.text.toString()
            val nota = notaStr.toDoubleOrNull()
            if (nota != null) {
                onCalificar(entrega.id_entrega, nota)
            }
        }

        holder.btnEliminar.setOnClickListener {
            onEliminar(entrega.id_entrega)
        }
    }

    override fun getItemCount() = entregas.size

    fun updateData(newList: List<EntregaData>) {
        entregas = newList
        notifyDataSetChanged()
    }
}