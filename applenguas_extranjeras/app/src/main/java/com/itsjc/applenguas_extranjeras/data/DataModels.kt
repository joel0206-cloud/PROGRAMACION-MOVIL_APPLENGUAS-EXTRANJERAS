package com.itsjc.applenguas_extranjeras.data

import com.google.gson.annotations.SerializedName

// ==========================
// MODELOS DE LECTURA (GET)
// ==========================

data class ProfesorData(
    val id_profesor: Int,
    val nombre: String,
    val correo: String,
    val especialidad: String?
)

data class AlumnoData(
    val id_alumno: Int,
    val nombre: String,
    val correo: String,
    val matricula: String,
    val nivel_ingles: String?
)

data class CursoData(
    val id_curso: Int,
    val nombre: String,
    val descripcion: String?,
    val nivel: String?,
    val id_profesor: Int,
    val profesor: String?
)

data class ActividadData(
    val id_actividad: Int,
    val id_curso: Int,
    val curso: String?,
    val titulo: String,
    val descripcion: String?,
    val fecha_entrega: String?,
    val material_url: String?
)

data class EntregaData(
    val id_entrega: Int,
    val id_actividad: Int,
    val actividad: String?,
    val id_alumno: Int,
    val alumno: String?,
    val archivo_url: String?,
    val calificacion: Double?,
    val fecha_entrega: String?
)

data class ReporteData(
    val id_reporte: Int,
    val id_curso: Int,
    val curso: String?,
    val id_profesor: Int,
    val profesor: String?,
    val contenido: String,
    val fecha_generacion: String?
)

// ==========================
// REQUESTS
// ==========================

data class LoginRequest(
    val correo: String,
    val contrasena: String
)

data class LoginResponse(
    val message: String?,
    val rol: String?,
    val data: UserData?
)

data class UserData(
    @SerializedName("id_profesor") val id_profesor: Int?,
    @SerializedName("id_alumno") val id_alumno: Int?,
    val nombre: String?,
    val correo: String?,
    val especialidad: String?,
    val matricula: String?,
    val nivel_ingles: String?,
    val rol: String?
)

data class ProfesorCreateRequest(
    val nombre: String,
    val correo: String,
    val contrasena: String,
    val especialidad: String?
)

data class ProfesorUpdateRequest(
    val nombre: String,
    val correo: String,
    val contrasena: String,
    val especialidad: String?
)

data class AlumnoCreateRequest(
    val nombre: String,
    val correo: String,
    val contrasena: String,
    val matricula: String,
    val nivel_ingles: String?
)

data class AlumnoUpdateRequest(
    val nombre: String,
    val correo: String,
    val contrasena: String,
    val matricula: String,
    val nivel_ingles: String?
)

data class CursoCreateRequest(
    val nombre: String,
    val descripcion: String?,
    val nivel: String?,
    val id_profesor: Int
)

data class ActividadCreateRequest(
    val id_curso: Int,
    val titulo: String,
    val descripcion: String?,
    val fecha_entrega: String?,
    val material_url: String?
)

data class EntregaCreateRequest(
    val id_actividad: Int,
    val id_alumno: Int,
    val archivo_url: String?,
    val calificacion: Double?,
    val fecha_entrega: String?
)

data class CalificacionRequest(
    val calificacion: Double
)

data class GenerarReporteRequest(
    val id_curso: Int,
    val id_profesor: Int
)

// ==========================
// RESPONSES
// ==========================

data class InscripcionData(
    val id_inscripcion: Int,
    val id_alumno: Int,
    val alumno: String?,
    val id_curso: Int,
    val curso: String?,
    val fecha_inscripcion: String?
)

data class InscripcionRequest(
    val id_alumno: Int,
    val id_curso: Int,
    val fecha_inscripcion: String? = null
)

data class InscripcionResponse(
    val message: String,
    val id_inscripcion: Int
)

data class ApiMessageResponse(
    val message: String
)

data class ProfesorCreateResponse(
    val message: String,
    val id_profesor: Int
)

data class AlumnoCreateResponse(
    val message: String,
    val id_alumno: Int
)

data class CursoCreateResponse(
    val message: String,
    val id_curso: Int
)

data class ActividadCreateResponse(
    val message: String,
    val id_actividad: Int
)

data class EntregaCreateResponse(
    val message: String,
    val id_entrega: Int
)

data class GenerarReporteResponse(
    val message: String,
    val id_reporte: Int,
    val contenido: String
)
