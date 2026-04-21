package com.itsjc.applenguas_extranjeras

import android.app.DatePickerDialog
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.itsjc.applenguas_extranjeras.adapter.ActividadAdapter
import com.itsjc.applenguas_extranjeras.data.ActividadCreateRequest
import com.itsjc.applenguas_extranjeras.data.ActividadData
import com.itsjc.applenguas_extranjeras.data.CursoData
import com.itsjc.applenguas_extranjeras.data.RetroFitClient
import kotlinx.coroutines.launch
import okhttp3.MediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody
import java.io.File
import java.io.FileOutputStream
import java.util.Calendar

class ActividadesActivity : AppCompatActivity() {

    private lateinit var spinnerCursos: Spinner
    private lateinit var etTitulo: EditText
    private lateinit var etDesc: EditText
    private lateinit var etFecha: EditText
    private lateinit var etUrl: EditText
    private lateinit var btnGuardar: Button
    private lateinit var btnAdjuntar: Button
    private lateinit var tvNombreArchivo: TextView
    private lateinit var tvSubtitle: TextView
    private lateinit var adapter: ActividadAdapter

    private var idProfesor: Int = -1
    private var cursosProfesor: List<CursoData> = emptyList()
    private var cursoSeleccionadoId: Int? = null
    private var actividadIdEdicion: Int? = null
    private var selectedFileUri: Uri? = null

    private val selectFileLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let {
            selectedFileUri = it
            tvNombreArchivo.text = getFileName(it)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_actividades)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.headerActividades)) { v, insets ->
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
        spinnerCursos = findViewById(R.id.spinnerCursosAct)
        etTitulo = findViewById(R.id.etTituloAct)
        etDesc = findViewById(R.id.etDescAct)
        etFecha = findViewById(R.id.etFechaAct)
        etUrl = findViewById(R.id.etUrlAct)
        btnGuardar = findViewById(R.id.btnGuardarAct)
        btnAdjuntar = findViewById(R.id.btnAdjuntarAct)
        tvNombreArchivo = findViewById(R.id.tvNombreArchivo)
        tvSubtitle = findViewById(R.id.tvSubtitleAct)
        
        val btnExit = findViewById<ImageButton>(R.id.btnExitActividades)
        btnExit.setOnClickListener { finish() }

        etFecha.setOnClickListener { mostrarDatePicker() }
        btnGuardar.setOnClickListener { guardarActividad() }
        btnAdjuntar.setOnClickListener { selectFileLauncher.launch("*/*") }

        spinnerCursos.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                cursoSeleccionadoId = cursosProfesor[position].id_curso
                cargarActividades()
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    private fun getFileName(uri: Uri): String {
        var result: String? = null
        if (uri.scheme == "content") {
            val cursor = contentResolver.query(uri, null, null, null, null)
            try {
                if (cursor != null && cursor.moveToFirst()) {
                    val index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (index != -1) result = cursor.getString(index)
                }
            } finally {
                cursor?.close()
            }
        }
        if (result == null) {
            result = uri.path
            val cut = result?.lastIndexOf('/') ?: -1
            if (cut != -1) {
                result = result?.substring(cut + 1)
            }
        }
        return result ?: "Archivo seleccionado"
    }

    private fun setupRecyclerView() {
        val rv = findViewById<RecyclerView>(R.id.rvActividades)
        adapter = ActividadAdapter(
            actividades = emptyList(),
            onEdit = { actividad -> prepararEdicion(actividad) },
            onDelete = { actividad -> eliminarActividad(actividad.id_actividad) }
        )
        rv.layoutManager = LinearLayoutManager(this)
        rv.adapter = adapter
    }

    private fun cargarCursos() {
        lifecycleScope.launch {
            try {
                val resp = RetroFitClient.apiService.getCursos()
                if (resp.isSuccessful) {
                    cursosProfesor = resp.body()?.filter { it.id_profesor == idProfesor } ?: emptyList()
                    setupSpinner()
                }
            } catch (e: Exception) {
                Toast.makeText(this@ActividadesActivity, "Error al cargar cursos", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun setupSpinner() {
        val nombres = cursosProfesor.map { it.nombre }
        val spinnerAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, nombres)
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerCursos.adapter = spinnerAdapter
        
        if (cursosProfesor.isNotEmpty()) {
            cursoSeleccionadoId = cursosProfesor[0].id_curso
            cargarActividades()
        }
    }

    private fun cargarActividades() {
        val idCurso = cursoSeleccionadoId ?: return
        lifecycleScope.launch {
            try {
                val resp = RetroFitClient.apiService.getActividades()
                if (resp.isSuccessful) {
                    val lista = resp.body()?.filter { it.id_curso == idCurso } ?: emptyList()
                    adapter.updateData(lista)
                }
            } catch (e: Exception) {
                Toast.makeText(this@ActividadesActivity, "Error al cargar actividades", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun mostrarDatePicker() {
        val calendar = Calendar.getInstance()
        DatePickerDialog(this, { _, year, month, day ->
            val fecha = "$year-${month + 1}-$day"
            etFecha.setText(fecha)
        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show()
    }

    private fun guardarActividad() {
        val idCurso = cursoSeleccionadoId ?: return
        val titulo = etTitulo.text.toString().trim()
        val desc = etDesc.text.toString().trim()
        val fecha = etFecha.text.toString().trim()
        val url = etUrl.text.toString().trim()

        if (titulo.isEmpty() || fecha.isEmpty()) {
            Toast.makeText(this, "Título y Fecha son obligatorios", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {
            try {
                val request = ActividadCreateRequest(idCurso, titulo, desc, fecha, url)
                
                if (actividadIdEdicion == null) {
                    val response = RetroFitClient.apiService.crearActividad(request)
                    if (response.isSuccessful) {
                        val idActividad = response.body()?.id_actividad
                        if (idActividad != null && selectedFileUri != null) {
                            subirArchivo(idActividad)
                        } else {
                            Toast.makeText(this@ActividadesActivity, "Actividad creada", Toast.LENGTH_SHORT).show()
                            limpiarFormulario()
                            cargarActividades()
                        }
                    } else {
                        Toast.makeText(this@ActividadesActivity, "Error al crear", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    val response = RetroFitClient.apiService.actualizarActividad(actividadIdEdicion!!, request)
                    if (response.isSuccessful) {
                        if (selectedFileUri != null) {
                            subirArchivo(actividadIdEdicion!!)
                        } else {
                            Toast.makeText(this@ActividadesActivity, "Actividad actualizada", Toast.LENGTH_SHORT).show()
                            limpiarFormulario()
                            cargarActividades()
                        }
                    } else {
                        Toast.makeText(this@ActividadesActivity, "Error al actualizar", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                Toast.makeText(this@ActividadesActivity, "Error de red", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun subirArchivo(idActividad: Int) {
        val uri = selectedFileUri ?: return
        lifecycleScope.launch {
            try {
                val file = uriToFile(uri)
                val mimeType = contentResolver.getType(uri) ?: "application/octet-stream"
                val mediaType = MediaType.parse(mimeType)
                val requestFile = RequestBody.create(mediaType, file)
                val body = MultipartBody.Part.createFormData("archivo", file.name, requestFile)
                
                val response = RetroFitClient.apiService.subirArchivoActividad(idActividad, body)
                if (response.isSuccessful) {
                    Toast.makeText(this@ActividadesActivity, "Archivo subido con éxito", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this@ActividadesActivity, "Error al subir el archivo", Toast.LENGTH_SHORT).show()
                }
                limpiarFormulario()
                cargarActividades()
            } catch (e: Exception) {
                Toast.makeText(this@ActividadesActivity, "Error al procesar el archivo", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun uriToFile(uri: Uri): File {
        val inputStream = contentResolver.openInputStream(uri)
        val file = File(cacheDir, getFileName(uri))
        val outputStream = FileOutputStream(file)
        inputStream?.copyTo(outputStream)
        inputStream?.close()
        outputStream.close()
        return file
    }

    private fun eliminarActividad(id: Int) {
        lifecycleScope.launch {
            try {
                val response = RetroFitClient.apiService.eliminarActividad(id)
                if (response.isSuccessful) {
                    Toast.makeText(this@ActividadesActivity, "Actividad eliminada", Toast.LENGTH_SHORT).show()
                    cargarActividades()
                }
            } catch (e: Exception) {
                Toast.makeText(this@ActividadesActivity, "Error al eliminar", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun prepararEdicion(act: ActividadData) {
        actividadIdEdicion = act.id_actividad
        etTitulo.setText(act.titulo)
        etDesc.setText(act.descripcion)
        etFecha.setText(act.fecha_entrega)
        etUrl.setText(act.material_url)
        tvSubtitle.text = "Editando Actividad"
        btnGuardar.text = "ACTUALIZAR"
        tvNombreArchivo.text = "Material actual: ${act.material_url ?: "Ninguno"}"
        selectedFileUri = null
    }

    private fun limpiarFormulario() {
        actividadIdEdicion = null
        etTitulo.setText("")
        etDesc.setText("")
        etFecha.setText("")
        etUrl.setText("")
        selectedFileUri = null
        tvNombreArchivo.text = "Ningún archivo seleccionado"
        tvSubtitle.text = "Nueva Actividad"
        btnGuardar.text = "PUBLICAR ACTIVIDAD"
    }
}