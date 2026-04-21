package com.itsjc.applenguas_extranjeras.data

import okhttp3.MultipartBody
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.*

interface ApiService {
    @POST("profesores/login")
    suspend fun loginProfesor(@Body loginRequest: LoginRequest): Response<LoginResponse>
    @POST("alumnos/login")
    suspend fun loginAlumno(@Body loginRequest: LoginRequest): Response<LoginResponse>

    @GET("profesores")
    suspend fun getProfesores(): Response<List<ProfesorData>>
    @POST("profesores")
    suspend fun crearProfesor(@Body profesor: ProfesorCreateRequest): Response<ProfesorCreateResponse>
    @PUT("profesores/{id}")
    suspend fun actualizarProfesor(
        @Path("id") id: Int,
        @Body profesor: ProfesorUpdateRequest
    ): Response<ApiMessageResponse>

    @DELETE("profesores/{id}")
    suspend fun eliminarProfesor(@Path("id") id: Int): Response<ApiMessageResponse>

    @GET("alumnos")
    suspend fun getAlumnos(): Response<List<AlumnoData>>

    @POST("alumnos")
    suspend fun crearAlumno(@Body alumno: AlumnoCreateRequest): Response<AlumnoCreateResponse>

    @PUT("alumnos/{id}")
    suspend fun actualizarAlumno(
        @Path("id") id: Int,
        @Body alumno: AlumnoUpdateRequest
    ): Response<ApiMessageResponse>

    @DELETE("alumnos/{id}")
    suspend fun eliminarAlumno(@Path("id") id: Int): Response<ApiMessageResponse>


    @GET("cursos")
    suspend fun getCursos(): Response<List<CursoData>>

    @POST("cursos")
    suspend fun crearCurso(@Body curso: CursoCreateRequest): Response<CursoCreateResponse>

    @PUT("cursos/{id}")
    suspend fun actualizarCurso(
        @Path("id") id: Int,
        @Body curso: CursoCreateRequest
    ): Response<ApiMessageResponse>

    @DELETE("cursos/{id}")
    suspend fun eliminarCurso(@Path("id") id: Int): Response<ApiMessageResponse>


    @GET("actividades")
    suspend fun getActividades(): Response<List<ActividadData>>

    @POST("actividades")
    suspend fun crearActividad(@Body actividad: ActividadCreateRequest): Response<ActividadCreateResponse>

    @PUT("actividades/{id}")
    suspend fun actualizarActividad(
        @Path("id") id: Int,
        @Body actividad: ActividadCreateRequest
    ): Response<ApiMessageResponse>

    @DELETE("actividades/{id}")
    suspend fun eliminarActividad(@Path("id") id: Int): Response<ApiMessageResponse>

    @Multipart
    @POST("actividades/{id}/upload")
    suspend fun subirArchivoActividad(
        @Path("id") id: Int,
        @Part archivo: MultipartBody.Part
    ): Response<ApiMessageResponse>

    @GET("actividades/{id}/descargar")
    @Streaming
    suspend fun descargarArchivoActividad(@Path("id") id: Int): Response<ResponseBody>


    @GET("entregas")
    suspend fun getEntregas(): Response<List<EntregaData>>

    @POST("entregas")
    suspend fun crearEntrega(@Body entrega: EntregaCreateRequest): Response<EntregaCreateResponse>

    @DELETE("entregas/{id}")
    suspend fun eliminarEntrega(@Path("id") id: Int): Response<ApiMessageResponse>

    @PUT("entregas/{id}/calificacion")
    suspend fun calificarEntrega(
        @Path("id") id: Int,
        @Body body: CalificacionRequest
    ): Response<ApiMessageResponse>

    @GET("reportes")
    suspend fun getReportes(): Response<List<ReporteData>>

    @POST("reportes/generar")
    suspend fun generarReporte(@Body body: GenerarReporteRequest): Response<GenerarReporteResponse>

    @GET("inscripciones")
    suspend fun getInscripciones(): Response<List<InscripcionData>>

    @POST("inscripciones")
    suspend fun crearInscripcion(@Body inscripcion: InscripcionRequest): Response<InscripcionResponse>

    @DELETE("inscripciones/{id}")
    suspend fun eliminarInscripcion(@Path("id") id: Int): Response<ApiMessageResponse>
}