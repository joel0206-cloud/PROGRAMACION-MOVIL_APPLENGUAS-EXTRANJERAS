package com.itsjc.applenguas_extranjeras

import android.os.Bundle
import android.widget.Button
import android.widget.ImageButton
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import com.itsjc.applenguas_extranjeras.data.ProfesorUpdateRequest
import com.itsjc.applenguas_extranjeras.data.AlumnoUpdateRequest
import com.itsjc.applenguas_extranjeras.data.RetroFitClient
import kotlinx.coroutines.launch

class ConfiguracionActivity : AppCompatActivity() {

    private lateinit var etNombre: TextInputEditText
    private lateinit var etCorreo: TextInputEditText
    private lateinit var etPass: TextInputEditText
    private lateinit var etEspecialidad: TextInputEditText
    private lateinit var btnGuardar: Button
    private lateinit var btnExit: ImageButton

    private var idProfesor: Int = -1
    private var idAlumno: Int = -1
    private var matriculaAlumno: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_configuracion)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.headerConfig)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        idProfesor = intent.getIntExtra("PROFESOR_ID", -1)
        idAlumno = intent.getIntExtra("ALUMNO_ID", -1)

        initViews()
        cargarDatosActuales()
    }

    private fun initViews() {
        etNombre = findViewById(R.id.etNombreConfig)
        etCorreo = findViewById(R.id.etCorreoConfig)
        etPass = findViewById(R.id.etPassConfig)
        etEspecialidad = findViewById(R.id.etEspecialidadConfig)
        btnGuardar = findViewById(R.id.btnGuardarConfig)
        btnExit = findViewById(R.id.btnExitConfig)

        if (idAlumno != -1) {
            findViewById<TextInputLayout>(R.id.tilEspecialidad)?.hint = "Nivel de Inglés"
        }

        btnExit.setOnClickListener { finish() }

        btnGuardar.setOnClickListener {
            actualizarPerfil()
        }
    }

    private fun cargarDatosActuales() {
        lifecycleScope.launch {
            try {
                if (idProfesor != -1) {
                    val response = RetroFitClient.apiService.getProfesores()
                    if (response.isSuccessful) {
                        val profesor = response.body()?.find { it.id_profesor == idProfesor }
                        profesor?.let {
                            etNombre.setText(it.nombre)
                            etCorreo.setText(it.correo)
                            etEspecialidad.setText(it.especialidad)
                        }
                    }
                } else if (idAlumno != -1) {
                    val response = RetroFitClient.apiService.getAlumnos()
                    if (response.isSuccessful) {
                        val alumno = response.body()?.find { it.id_alumno == idAlumno }
                        alumno?.let {
                            etNombre.setText(it.nombre)
                            etCorreo.setText(it.correo)
                            etEspecialidad.setText(it.nivel_ingles)
                            matriculaAlumno = it.matricula
                        }
                    }
                }
            } catch (e: Exception) {
                Toast.makeText(this@ConfiguracionActivity, "Error al cargar datos", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun actualizarPerfil() {
        val nombre = etNombre.text.toString().trim()
        val correo = etCorreo.text.toString().trim()
        val pass = etPass.text.toString().trim()
        val especialidad = etEspecialidad.text.toString().trim()

        if (nombre.isEmpty() || correo.isEmpty() || pass.isEmpty()) {
            Toast.makeText(this, "Nombre, Correo y Contraseña son obligatorios", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {
            try {
                val response = if (idProfesor != -1) {
                    val updateRequest = ProfesorUpdateRequest(nombre, correo, pass, especialidad)
                    RetroFitClient.apiService.actualizarProfesor(idProfesor, updateRequest)
                } else {
                    val updateRequest = AlumnoUpdateRequest(nombre, correo, pass, matriculaAlumno, especialidad)
                    RetroFitClient.apiService.actualizarAlumno(idAlumno, updateRequest)
                }

                if (response.isSuccessful) {
                    Toast.makeText(this@ConfiguracionActivity, "Perfil actualizado correctamente", Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    Toast.makeText(this@ConfiguracionActivity, "Error al actualizar", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@ConfiguracionActivity, "Error de red", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
