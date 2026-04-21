package com.itsjc.applenguas_extranjeras

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.itsjc.applenguas_extranjeras.adapter.AlumnoMenuAdapter
import com.itsjc.applenguas_extranjeras.adapter.AlumnoMenuItem
import com.itsjc.applenguas_extranjeras.adapter.AlumnoModuleType

class AlumnoMainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_alumno_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.mainAlumno)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setupUserData()
        setupRecyclerView()
    }

    private fun setupUserData() {
        val tvName = findViewById<TextView>(R.id.tvAlumnoName)
        val name = intent.getStringExtra("ALUMNO_NAME")
        tvName.text = name ?: "Estudiante Activo"
    }

    private fun setupRecyclerView() {
        val rv = findViewById<RecyclerView>(R.id.rvDashboardAlumno)
        
        val items = listOf(
            AlumnoMenuItem("Mis Cursos", "Ver mis clases y actividades", android.R.drawable.ic_menu_agenda, AlumnoModuleType.MIS_CURSOS),
            AlumnoMenuItem("Configuración", "Editar mi perfil y contraseña", android.R.drawable.ic_menu_preferences, AlumnoModuleType.CONFIGURACION),
            AlumnoMenuItem("Cerrar Sesión", "Salir de mi cuenta", R.drawable.salir, AlumnoModuleType.SALIR)
        )

        val adapter = AlumnoMenuAdapter(items) { item ->
            handleItemClick(item)
        }

        rv.layoutManager = LinearLayoutManager(this)
        rv.adapter = adapter
    }

    private fun handleItemClick(item: AlumnoMenuItem) {
        val idAlumno = intent.getIntExtra("ALUMNO_ID", -1)
        val nombreAlumno = intent.getStringExtra("ALUMNO_NAME") ?: "Estudiante"
        
        when (item.type) {
            AlumnoModuleType.MIS_CURSOS -> {
                val intent = Intent(this, MisCursosAlumnoActivity::class.java)
                intent.putExtra("ALUMNO_ID", idAlumno)
                startActivity(intent)
            }
            AlumnoModuleType.ENTREGAR_ACTIVIDAD -> {
                // Navegar a Entregas (podemos crear esta Activity después)
                Toast.makeText(this, "Preparando plataforma de entregas...", Toast.LENGTH_SHORT).show()
            }
            AlumnoModuleType.CONFIGURACION -> {
                val intent = Intent(this, ConfiguracionActivity::class.java)
                intent.putExtra("ALUMNO_ID", idAlumno)
                intent.putExtra("ALUMNO_NAME", nombreAlumno)
                startActivity(intent)
            }
            AlumnoModuleType.SALIR -> {
                val intent = Intent(this, LoginActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                finish()
            }
        }
    }
}