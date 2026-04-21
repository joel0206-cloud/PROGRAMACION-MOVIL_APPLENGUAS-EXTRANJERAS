package com.itsjc.applenguas_extranjeras

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.itsjc.applenguas_extranjeras.adapter.MenuAdapter
import com.itsjc.applenguas_extranjeras.adapter.MenuItemModel
import com.itsjc.applenguas_extranjeras.adapter.ModuleType

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setupRecyclerView()
        setupLogout()
        setupUserData()
    }

    private fun setupUserData() {
        val tvProfesorName = findViewById<android.widget.TextView>(R.id.tvProfesorName)
        val name = intent.getStringExtra("PROFESOR_NAME")
        
        if (!name.isNullOrEmpty() && name != "null") {
            tvProfesorName.text = name
        } else {
            // Si el nombre no llega, dejamos un mensaje genérico
            tvProfesorName.text = "Docente Activo"
        }
    }

    private fun setupLogout() {
        // El logout ahora se maneja dentro de setupRecyclerView a través del adaptador
    }

    private fun setupRecyclerView() {
        val rvDashboard = findViewById<RecyclerView>(R.id.rvDashboard)
        
        val menuItems = listOf(
            MenuItemModel(getString(R.string.menu_alumnos), android.R.drawable.ic_menu_myplaces, ModuleType.ALUMNOS),
            MenuItemModel(getString(R.string.menu_cursos), android.R.drawable.ic_menu_agenda, ModuleType.CURSOS),
            MenuItemModel(getString(R.string.menu_actividades), android.R.drawable.ic_menu_edit, ModuleType.ACTIVIDADES),
            MenuItemModel(getString(R.string.menu_calificar), android.R.drawable.ic_menu_send, ModuleType.CALIFICAR),
            MenuItemModel(getString(R.string.menu_configuracion), android.R.drawable.ic_menu_preferences, ModuleType.CONFIGURACION),
            MenuItemModel("Cerrar Sesión", R.drawable.salir, ModuleType.SALIR)
        )

        val adapter = MenuAdapter(menuItems) { item ->
            handleMenuClick(item)
        }

        rvDashboard.layoutManager = GridLayoutManager(this, 2)
        rvDashboard.adapter = adapter
    }

    private fun handleMenuClick(item: MenuItemModel) {
        val idProfesor = intent.getIntExtra("PROFESOR_ID", -1)
        when (item.moduleType) {
            ModuleType.CURSOS -> {
                val intent = Intent(this, CrearCursoActivity::class.java)
                intent.putExtra("PROFESOR_ID", idProfesor)
                startActivity(intent)
            }
            ModuleType.ALUMNOS -> {
                val intent = Intent(this, AlumnosActivity::class.java)
                intent.putExtra("PROFESOR_ID", idProfesor)
                startActivity(intent)
            }
            ModuleType.ACTIVIDADES -> {
                val intent = Intent(this, ActividadesActivity::class.java)
                intent.putExtra("PROFESOR_ID", idProfesor)
                startActivity(intent)
            }
            ModuleType.CALIFICAR -> {
                val intent = Intent(this, CalificarActivity::class.java)
                intent.putExtra("PROFESOR_ID", idProfesor)
                startActivity(intent)
            }
            ModuleType.CONFIGURACION -> {
                val intent = Intent(this, ConfiguracionActivity::class.java)
                intent.putExtra("PROFESOR_ID", idProfesor)
                startActivity(intent)
            }
            ModuleType.SALIR -> {
                val intent = Intent(this, LoginActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                finish()
            }
            else -> {
                Toast.makeText(this, "Módulo no implementado aún", Toast.LENGTH_SHORT).show()
            }
        }
    }
}