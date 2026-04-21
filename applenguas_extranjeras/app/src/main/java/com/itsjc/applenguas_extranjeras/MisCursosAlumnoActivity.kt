package com.itsjc.applenguas_extranjeras

import android.os.Bundle
import android.widget.Button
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
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.itsjc.applenguas_extranjeras.adapter.CursoAlumnoAdapter
import com.itsjc.applenguas_extranjeras.data.RetroFitClient
import com.itsjc.applenguas_extranjeras.data.CursoData
import com.itsjc.applenguas_extranjeras.data.ActividadData
import com.itsjc.applenguas_extranjeras.data.EntregaData
import kotlinx.coroutines.launch

class MisCursosAlumnoActivity : AppCompatActivity() {

    private lateinit var rvCursos: RecyclerView
    private var idAlumno: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_mis_cursos_alumno)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.headerCursosAlumno)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        idAlumno = intent.getIntExtra("ALUMNO_ID", -1)
        rvCursos = findViewById(R.id.rvCursosAlumno)
        rvCursos.layoutManager = LinearLayoutManager(this)

        findViewById<ImageButton>(R.id.btnBackCursos).setOnClickListener {
            finish()
        }

        cargarDatos()
    }

    private fun cargarDatos() {
        lifecycleScope.launch {
            try {
                val resCursos = RetroFitClient.apiService.getCursos()
                val resActividades = RetroFitClient.apiService.getActividades()
                val resEntregas = RetroFitClient.apiService.getEntregas() // Para saber el estado de la tarea

                if (resCursos.isSuccessful && resActividades.isSuccessful && resEntregas.isSuccessful) {
                    val cursos = resCursos.body() ?: emptyList()
                    val actividades = resActividades.body() ?: emptyList()
                    // Filtrar entregas solo de este alumno
                    val misEntregas = resEntregas.body()?.filter { it.id_alumno == idAlumno } ?: emptyList()

                    val adapter = CursoAlumnoAdapter(cursos, actividades, misEntregas) { curso, actividad ->
                        mostrarDialogoDetalle(curso, actividad)
                    }
                    rvCursos.adapter = adapter
                } else {
                    Toast.makeText(this@MisCursosAlumnoActivity, "Error al obtener datos", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@MisCursosAlumnoActivity, "Error de conexión", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun mostrarDialogoDetalle(curso: CursoData, actividad: ActividadData) {
        val dialog = BottomSheetDialog(this)
        val view = layoutInflater.inflate(R.layout.dialog_detalle_tarea, null)

        view.findViewById<TextView>(R.id.tvDetalleCurso).text = "CURSO: ${curso.nombre}"
        view.findViewById<TextView>(R.id.tvDetalleTareaTitulo).text = actividad.titulo
        view.findViewById<TextView>(R.id.tvDetalleTareaDesc).text = actividad.descripcion ?: "Sin instrucciones."

        view.findViewById<Button>(R.id.btnEnviarTarea).setOnClickListener {
            val request = com.itsjc.applenguas_extranjeras.data.EntregaCreateRequest(
                id_actividad = actividad.id_actividad,
                id_alumno = idAlumno,
                archivo_url = "archivo_simulado.pdf",
                calificacion = 0.0,
                fecha_entrega = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.getDefault()).format(java.util.Date())
            )

            lifecycleScope.launch {
                try {
                    val response = RetroFitClient.apiService.crearEntrega(request)
                    if (response.isSuccessful) {
                        Toast.makeText(this@MisCursosAlumnoActivity, "Tarea '${actividad.titulo}' enviada correctamente", Toast.LENGTH_SHORT).show()
                        dialog.dismiss()
                        cargarDatos() // Esto refrescará la lista y cambiará el color a VERDE
                    } else {
                        Toast.makeText(this@MisCursosAlumnoActivity, "Error al enviar la tarea", Toast.LENGTH_SHORT).show()
                    }
                } catch (e: Exception) {
                    Toast.makeText(this@MisCursosAlumnoActivity, "Error de red", Toast.LENGTH_SHORT).show()
                }
            }
        }

        view.findViewById<Button>(R.id.btnSeleccionarArchivo).setOnClickListener {
            Toast.makeText(this, "Seleccionando archivo...", Toast.LENGTH_SHORT).show()
        }

        dialog.setContentView(view)
        dialog.show()
    }
}
