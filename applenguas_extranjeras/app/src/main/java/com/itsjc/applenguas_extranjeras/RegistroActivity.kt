package com.itsjc.applenguas_extranjeras

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.itsjc.applenguas_extranjeras.data.ProfesorCreateRequest
import com.itsjc.applenguas_extranjeras.data.RetroFitClient
import kotlinx.coroutines.launch

class RegistroActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_registro)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.ivLogoReg)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val etNombre = findViewById<EditText>(R.id.etNombreReg)
        val etCorreo = findViewById<EditText>(R.id.etCorreoReg)
        val etPass = findViewById<EditText>(R.id.etPassReg)
        val etEspecialidad = findViewById<EditText>(R.id.etEspecialidadReg)
        val btnRegistrar = findViewById<Button>(R.id.btnFinalizarReg)
        val tvBackLogin = findViewById<TextView>(R.id.tvBackLogin)

        tvBackLogin.setOnClickListener { finish() }

        btnRegistrar.setOnClickListener {
            val nombre = etNombre.text.toString().trim()
            val correo = etCorreo.text.toString().trim()
            val pass = etPass.text.toString().trim()
            val especialidad = etEspecialidad.text.toString().trim()

            if (nombre.isEmpty() || correo.isEmpty() || pass.isEmpty()) {
                Toast.makeText(this, "Por favor llena los campos obligatorios", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val request = ProfesorCreateRequest(nombre, correo, pass, especialidad)

            lifecycleScope.launch {
                try {
                    val response = RetroFitClient.apiService.crearProfesor(request)
                    if (response.isSuccessful) {
                        Toast.makeText(this@RegistroActivity, "¡Registro exitoso! Ya puedes iniciar sesión", Toast.LENGTH_LONG).show()
                        finish()
                    } else {
                        Toast.makeText(this@RegistroActivity, "Error al registrar: ${response.message()}", Toast.LENGTH_SHORT).show()
                    }
                } catch (e: Exception) {
                    Toast.makeText(this@RegistroActivity, "Error de red: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}