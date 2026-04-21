package com.itsjc.applenguas_extranjeras

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.itsjc.applenguas_extranjeras.adapter.CursoAdapter
import com.itsjc.applenguas_extranjeras.data.CursoCreateRequest
import com.itsjc.applenguas_extranjeras.data.CursoData
import com.itsjc.applenguas_extranjeras.data.RetroFitClient
import kotlinx.coroutines.launch

class CrearCursoActivity : AppCompatActivity() {

    private lateinit var etNombre: EditText
    private lateinit var etDescripcion: EditText
    private lateinit var etNivel: EditText
    private lateinit var btnGuardar: Button
    private lateinit var tvFormSubtitle: TextView
    private lateinit var cursoAdapter: CursoAdapter
    
    private var idProfesor: Int = -1
    private var cursoIdEnEdicion: Int? = null // Para saber si estamos editando

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_crear_curso)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.headerCrear)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        idProfesor = intent.getIntExtra("PROFESOR_ID", -1)

        initViews()
        setupRecyclerView()
        cargarCursos()
    }

    private fun initViews() {
        etNombre = findViewById(R.id.etNombreCurso)
        etDescripcion = findViewById(R.id.etDescripcionCurso)
        etNivel = findViewById(R.id.etNivelCurso)
        btnGuardar = findViewById(R.id.btnGuardarCurso)
        tvFormSubtitle = findViewById(R.id.tvFormSubtitle)
        
        val btnExit = findViewById<ImageButton>(R.id.btnExit)
        btnExit.setOnClickListener { finish() }

        btnGuardar.setOnClickListener { guardarOCargarCurso() }
    }

    private fun setupRecyclerView() {
        val rvCursos = findViewById<RecyclerView>(R.id.rvCursos)
        cursoAdapter = CursoAdapter(
            cursos = emptyList(),
            onEdit = { curso -> prepararEdicion(curso) },
            onDelete = { curso -> eliminarCurso(curso.id_curso) }
        )
        rvCursos.layoutManager = LinearLayoutManager(this)
        rvCursos.adapter = cursoAdapter
    }

    private fun cargarCursos() {
        lifecycleScope.launch {
            try {
                val response = RetroFitClient.apiService.getCursos()
                if (response.isSuccessful) {
                    // Filtrar solo los cursos de este profesor
                    val todosLosCursos = response.body() ?: emptyList()
                    val misCursos = todosLosCursos.filter { it.id_profesor == idProfesor }
                    cursoAdapter.updateCursos(misCursos)
                }
            } catch (e: Exception) {
                Toast.makeText(this@CrearCursoActivity, "Error al cargar lista", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun guardarOCargarCurso() {
        val nombre = etNombre.text.toString().trim()
        val descripcion = etDescripcion.text.toString().trim()
        val nivel = etNivel.text.toString().trim()

        if (nombre.isEmpty() || nivel.isEmpty()) {
            Toast.makeText(this, "Nombre y Nivel son obligatorios", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {
            try {
                val request = CursoCreateRequest(nombre, descripcion, nivel, idProfesor)
                
                val response = if (cursoIdEnEdicion == null) {
                    RetroFitClient.apiService.crearCurso(request)
                } else {
                    // En tu ApiService definimos actualizarCurso
                    RetroFitClient.apiService.actualizarCurso(cursoIdEnEdicion!!, request)
                }

                if (response.isSuccessful) {
                    Toast.makeText(this@CrearCursoActivity, "Curso Actualizado", Toast.LENGTH_SHORT).show()
                    limpiarFormulario()
                    cargarCursos() // Refrescar la tabla
                } else {
                    val errorBody = response.errorBody()?.string()
                    Toast.makeText(this@CrearCursoActivity, "Error ${response.code()}: $errorBody", Toast.LENGTH_LONG).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@CrearCursoActivity, "Error de red: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun eliminarCurso(id: Int) {
        lifecycleScope.launch {
            try {
                val response = RetroFitClient.apiService.eliminarCurso(id)
                if (response.isSuccessful) {
                    Toast.makeText(this@CrearCursoActivity, "Curso Eliminado", Toast.LENGTH_SHORT).show()
                    cargarCursos()
                } else {
                    val errorBody = response.errorBody()?.string()
                    Toast.makeText(this@CrearCursoActivity, "Error al eliminar (${response.code()}): $errorBody", Toast.LENGTH_LONG).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@CrearCursoActivity, "Error de conexión: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun prepararEdicion(curso: CursoData) {
        cursoIdEnEdicion = curso.id_curso
        etNombre.setText(curso.nombre)
        etDescripcion.setText(curso.descripcion)
        etNivel.setText(curso.nivel)
        tvFormSubtitle.text = "Editando Curso: ${curso.nombre}"
        btnGuardar.text = "ACTUALIZAR DATOS"
    }

    private fun limpiarFormulario() {
        cursoIdEnEdicion = null
        etNombre.setText("")
        etDescripcion.setText("")
        etNivel.setText("")
        tvFormSubtitle.text = "Crear Nuevo Curso"
        btnGuardar.text = "GUARDAR CURSO"
    }
}