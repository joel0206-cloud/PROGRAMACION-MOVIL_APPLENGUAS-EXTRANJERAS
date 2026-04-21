package com.itsjc.applenguas_extranjeras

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
import com.itsjc.applenguas_extranjeras.adapter.AlumnoInscripcionAdapter
import com.itsjc.applenguas_extranjeras.data.AlumnoData
import com.itsjc.applenguas_extranjeras.data.CursoData
import com.itsjc.applenguas_extranjeras.data.InscripcionData
import com.itsjc.applenguas_extranjeras.data.InscripcionRequest
import com.itsjc.applenguas_extranjeras.data.RetroFitClient
import kotlinx.coroutines.launch

class AlumnosActivity : AppCompatActivity() {

    private lateinit var spinnerCursos: Spinner
    private lateinit var rvAlumnos: RecyclerView
    private lateinit var adapter: AlumnoInscripcionAdapter
    
    private var idProfesor: Int = -1
    private var cursosProfesor: List<CursoData> = emptyList()
    private var todosLosAlumnos: List<AlumnoData> = emptyList()
    private var inscripcionesActuales: List<InscripcionData> = emptyList()
    
    private var cursoSeleccionadoId: Int? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_alumnos)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.headerAlumnos)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        idProfesor = intent.getIntExtra("PROFESOR_ID", -1)

        initViews()
        setupRecyclerView()
        cargarDatosIniciales()
    }

    private fun initViews() {
        spinnerCursos = findViewById(R.id.spinnerCursos)
        rvAlumnos = findViewById(R.id.rvAlumnosInscripcion)
        val btnExit = findViewById<ImageButton>(R.id.btnExitAlumnos)
        btnExit.setOnClickListener { finish() }

        spinnerCursos.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                cursoSeleccionadoId = cursosProfesor[position].id_curso
                actualizarTablaInscritos()
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    private fun setupRecyclerView() {
        adapter = AlumnoInscripcionAdapter(
            alumnos = emptyList(),
            idsEnEsteCurso = emptySet(),
            idsEnOtrosCursos = emptySet(),
            onInscribir = { alumno -> inscribirAlumno(alumno.id_alumno) },
            onEliminar = { alumno -> desinscribirAlumno(alumno.id_alumno) }
        )
        rvAlumnos.layoutManager = LinearLayoutManager(this)
        rvAlumnos.adapter = adapter
    }

    private fun desinscribirAlumno(idAlumno: Int) {
        val idCurso = cursoSeleccionadoId ?: return
        
        // Buscar el ID de la inscripción para este alumno en este curso
        val inscripcion = inscripcionesActuales.find { it.id_alumno == idAlumno && it.id_curso == idCurso }
        val idInscripcion = inscripcion?.id_inscripcion ?: return

        lifecycleScope.launch {
            try {
                val response = RetroFitClient.apiService.eliminarInscripcion(idInscripcion)
                if (response.isSuccessful) {
                    Toast.makeText(this@AlumnosActivity, "Inscripción cancelada", Toast.LENGTH_SHORT).show()
                    cargarInscripciones() // Recargar para quitar la palomita
                } else {
                    Toast.makeText(this@AlumnosActivity, "Error al eliminar", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@AlumnosActivity, "Error de red", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun cargarDatosIniciales() {
        lifecycleScope.launch {
            try {
                // 1. Cargar Cursos del Profesor
                val respCursos = RetroFitClient.apiService.getCursos()
                if (respCursos.isSuccessful) {
                    cursosProfesor = respCursos.body()?.filter { it.id_profesor == idProfesor } ?: emptyList()
                    setupSpinner()
                }

                // 2. Cargar Todos los Alumnos
                val respAlumnos = RetroFitClient.apiService.getAlumnos()
                if (respAlumnos.isSuccessful) {
                    todosLosAlumnos = respAlumnos.body() ?: emptyList()
                }

                // 3. Cargar Inscripciones
                cargarInscripciones()

            } catch (e: Exception) {
                Toast.makeText(this@AlumnosActivity, "Error de red", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private suspend fun cargarInscripciones() {
        val respInsc = RetroFitClient.apiService.getInscripciones()
        if (respInsc.isSuccessful) {
            inscripcionesActuales = respInsc.body() ?: emptyList()
            actualizarTablaInscritos()
        }
    }

    private fun setupSpinner() {
        val nombresCursos = cursosProfesor.map { it.nombre }
        val spinnerAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, nombresCursos)
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerCursos.adapter = spinnerAdapter
        
        if (cursosProfesor.isNotEmpty()) {
            cursoSeleccionadoId = cursosProfesor[0].id_curso
        }
    }

    private fun actualizarTablaInscritos() {
        if (cursoSeleccionadoId == null) return
        
        // 1. Alumnos en EL CURSO SELECCIONADO (Palomita azul)
        val inscritosEnEsteCurso = inscripcionesActuales
            .filter { it.id_curso == cursoSeleccionadoId }
            .map { it.id_alumno }
            .toSet()

        // 2. Alumnos en CUALQUIER OTRO CURSO (Ocultar botón)
        val inscritosEnOtrosCursos = inscripcionesActuales
            .filter { it.id_curso != cursoSeleccionadoId }
            .map { it.id_alumno }
            .toSet()
            
        adapter.updateData(todosLosAlumnos, inscritosEnEsteCurso, inscritosEnOtrosCursos)
    }

    private fun inscribirAlumno(idAlumno: Int) {
        val idCurso = cursoSeleccionadoId ?: return
        
        lifecycleScope.launch {
            try {
                val request = InscripcionRequest(idAlumno, idCurso)
                val response = RetroFitClient.apiService.crearInscripcion(request)
                if (response.isSuccessful) {
                    Toast.makeText(this@AlumnosActivity, "¡Alumno inscrito!", Toast.LENGTH_SHORT).show()
                    cargarInscripciones() // Recargar para ver la palomita
                } else {
                    Toast.makeText(this@AlumnosActivity, "Error al inscribir", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@AlumnosActivity, "Error de conexión", Toast.LENGTH_SHORT).show()
            }
        }
    }
}