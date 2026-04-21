package com.itsjc.applenguas_extranjeras.adapter

data class MenuItemModel(
    val title: String,
    val iconResId: Int,
    val moduleType: ModuleType
)

enum class ModuleType {
    PROFESORES,
    ALUMNOS,
    CURSOS,
    ACTIVIDADES,
    ENTREGAS,
    CALIFICAR,
    REPORTES,
    CONFIGURACION,
    SALIR
}