package com.itsjc.applenguas_extranjeras

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.ImageButton
import android.widget.Spinner
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.itsjc.applenguas_extranjeras.adapter.EntregaAdapter
import com.itsjc.applenguas_extranjeras.data.ActividadData
import com.itsjc.applenguas_extranjeras.data.CalificacionRequest
import com.itsjc.applenguas_extranjeras.data.CursoData
import com.itsjc.applenguas_extranjeras.data.EntregaData
import com.itsjc.applenguas_extranjeras.data.RetroFitClient
import kotlinx.coroutines.launch

class CalificarActivity : AppCompatActivity() {

    private lateinit var spinnerCursos: Spinner
    private lateinit var spinnerActividades: Spinner
    private lateinit var rvEntregas: RecyclerView
    private lateinit var adapter: EntregaAdapter

    private var idProfesor: Int = -1
    private var cursosProfesor: List<CursoData> = emptyList()
    private var actividadesCurso: List<ActividadData> = emptyList()
    private var todasLasEntregas: List<EntregaData> = emptyList()

    private var cursoSeleccionadoId: Int? = null
    private var actividadSeleccionadaId: Int? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_calificar)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.headerCalificar)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        idProfesor = intent.getIntExtra("PROFESOR_ID", -1)

        initViews()
        cargarCursos()
    }

    private fun initViews() {
        spinnerCursos = findViewById(R.id.spinnerCursosCal)
        spinnerActividades = findViewById(R.id.spinnerActividadesCal)
        rvEntregas = findViewById(R.id.rvEntregas)
        
        findViewById<ImageButton>(R.id.btnExitCalificar).setOnClickListener { finish() }

        adapter = EntregaAdapter(
            entregas = emptyList(),
            onVerArchivo = { entrega -> verArchivo(entrega.archivo_url) },
            onCalificar = { idEntrega, nota -> guardarCalificacion(idEntrega, nota) },
            onEliminar = { idEntrega -> eliminarEntrega(idEntrega) }
        )
        rvEntregas.layoutManager = LinearLayoutManager(this)
        rvEntregas.adapter = adapter

        spinnerCursos.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                cursoSeleccionadoId = cursosProfesor[position].id_curso
                cargarActividades()
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        spinnerActividades.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                actividadSeleccionadaId = actividadesCurso[position].id_actividad
                filtrarEntregas()
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    private fun cargarCursos() {
        lifecycleScope.launch {
            try {
                val resp = RetroFitClient.apiService.getCursos()
                if (resp.isSuccessful) {
                    cursosProfesor = resp.body()?.filter { it.id_profesor == idProfesor } ?: emptyList()
                    val nombres = cursosProfesor.map { it.nombre }
                    val spinnerAdapter = ArrayAdapter(this@CalificarActivity, android.R.layout.simple_spinner_item, nombres)
                    spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                    spinnerCursos.adapter = spinnerAdapter
                }
            } catch (e: Exception) {
                Toast.makeText(this@CalificarActivity, "Error al cargar cursos", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun cargarActividades() {
        val idCurso = cursoSeleccionadoId ?: return
        lifecycleScope.launch {
            try {
                val resp = RetroFitClient.apiService.getActividades()
                if (resp.isSuccessful) {
                    actividadesCurso = resp.body()?.filter { it.id_curso == idCurso } ?: emptyList()
                    val nombres = actividadesCurso.map { it.titulo }
                    val spinnerAdapter = ArrayAdapter(this@CalificarActivity, android.R.layout.simple_spinner_item, nombres)
                    spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                    spinnerActividades.adapter = spinnerAdapter
                    
                    if (actividadesCurso.isNotEmpty()) {
                        cargarEntregas()
                    } else {
                        adapter.updateData(emptyList())
                    }
                }
            } catch (e: Exception) {
                Toast.makeText(this@CalificarActivity, "Error al cargar actividades", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun cargarEntregas() {
        lifecycleScope.launch {
            try {
                val resp = RetroFitClient.apiService.getEntregas()
                if (resp.isSuccessful) {
                    todasLasEntregas = resp.body() ?: emptyList()
                    filtrarEntregas()
                }
            } catch (e: Exception) {
                Toast.makeText(this@CalificarActivity, "Error al cargar entregas", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun filtrarEntregas() {
        val idAct = actividadSeleccionadaId ?: return
        val filtradas = todasLasEntregas.filter { it.id_actividad == idAct }
        adapter.updateData(filtradas)
    }

    private fun verArchivo(url: String?) {
        if (url.isNullOrEmpty()) {
            Toast.makeText(this, "No hay archivo adjunto", Toast.LENGTH_SHORT).show()
            return
        }
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        startActivity(intent)
    }

    private fun guardarCalificacion(idEntrega: Int, nota: Double) {
        lifecycleScope.launch {
            try {
                val response = RetroFitClient.apiService.calificarEntrega(idEntrega, CalificacionRequest(nota))
                if (response.isSuccessful) {
                    Toast.makeText(this@CalificarActivity, "Calificación guardada", Toast.LENGTH_SHORT).show()
                    cargarEntregas()
                } else {
                    Toast.makeText(this@CalificarActivity, "Error al calificar", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@CalificarActivity, "Error de red", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun eliminarEntrega(idEntrega: Int) {
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Eliminar Entrega")
            .setMessage("¿Estás seguro de que deseas eliminar esta entrega duplicada? Esta acción no se puede deshacer.")
            .setPositiveButton("Eliminar") { _, _ ->
                lifecycleScope.launch {
                    try {
                        val response = RetroFitClient.apiService.eliminarEntrega(idEntrega)
                        if (response.isSuccessful) {
                            Toast.makeText(this@CalificarActivity, "Entrega eliminada correctamente", Toast.LENGTH_SHORT).show()
                            cargarEntregas() // Refrescar lista
                        } else {
                            val errorMsg = response.errorBody()?.string() ?: "Error del servidor"
                            Toast.makeText(this@CalificarActivity, "Servidor: $errorMsg", Toast.LENGTH_LONG).show()
                        }
                    } catch (e: Exception) {
                        Toast.makeText(this@CalificarActivity, "Error de red: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }
}