package com.itsjc.applenguas_extranjeras

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.itsjc.applenguas_extranjeras.data.LoginRequest
import com.itsjc.applenguas_extranjeras.data.RetroFitClient
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_login)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val etCorreo = findViewById<EditText>(R.id.editTextText)
        val etContrasena = findViewById<EditText>(R.id.editTextTextPassword)
        val btnAcceder = findViewById<Button>(R.id.button2)
        val btnRegistrar = findViewById<Button>(R.id.button)

        btnRegistrar.setOnClickListener {
            val intent = Intent(this, RegistroActivity::class.java)
            startActivity(intent)
        }

        btnAcceder.setOnClickListener {
            val correo = etCorreo.text.toString().trim()
            val contrasena = etContrasena.text.toString().trim()

            if (correo.isEmpty() || contrasena.isEmpty()) {
                Toast.makeText(this, "Por favor llena todos los campos", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            lifecycleScope.launch {
                try {
                    val loginReq = LoginRequest(correo, contrasena)
                    val res = RetroFitClient.apiService.loginProfesor(loginReq)
                    
                    if (res.isSuccessful && res.body()?.data != null) {
                        val userData = res.body()!!.data!!
                        val idRecibido = userData.id_profesor ?: -1
                        
                        if (idRecibido == -1) {
                            Toast.makeText(this@LoginActivity, "Error: El servidor no envió el ID del profesor", Toast.LENGTH_LONG).show()
                        } else {
                            Toast.makeText(this@LoginActivity, "¡Bienvenido Profesor!", Toast.LENGTH_SHORT).show()
                            val intent = Intent(this@LoginActivity, MainActivity::class.java)
                            intent.putExtra("PROFESOR_NAME", userData.nombre ?: "Docente")
                            intent.putExtra("PROFESOR_ID", idRecibido)
                            startActivity(intent)
                            finish()
                        }
                    } else {
                        // Intento como alumno si falla profesor
                        val resAlumno = RetroFitClient.apiService.loginAlumno(loginReq)
                        if (resAlumno.isSuccessful && resAlumno.body()?.data != null) {
                            val userData = resAlumno.body()!!.data!!
                            val idRecibido = userData.id_alumno ?: -1

                            if (idRecibido == -1) {
                                Toast.makeText(this@LoginActivity, "Error: El servidor no envió el ID del alumno", Toast.LENGTH_LONG).show()
                            } else {
                                Toast.makeText(this@LoginActivity, "¡Bienvenido Estudiante!", Toast.LENGTH_SHORT).show()
                                val intent = Intent(this@LoginActivity, AlumnoMainActivity::class.java)
                                intent.putExtra("ALUMNO_NAME", userData.nombre ?: "Estudiante")
                                intent.putExtra("ALUMNO_ID", idRecibido)
                                startActivity(intent)
                                finish()
                            }
                        } else {
                            Toast.makeText(this@LoginActivity, "Correo o contraseña incorrectos", Toast.LENGTH_SHORT).show()
                        }
                    }
                } catch (e: Exception) {
                    val errorMsg = e.localizedMessage ?: "Error desconocido"
                    Toast.makeText(this@LoginActivity, "Error: $errorMsg", Toast.LENGTH_LONG).show()
                }
            }
        }
    }
}