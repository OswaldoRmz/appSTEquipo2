package com.example.appstequipo2.Modelo
import com.example.appstequipo2.Redes.RetrofitCliente
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
class clsServicioModelo {

    // Sirve para leer el mensaje que manda la API cuando responde con error (400, 500...)
    private val json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
    }

    // Solo las categorías de servicios (las de equipos van en Inicio)
    suspend fun obtenerCategorias(): List<dataCategoria> = withContext(Dispatchers.IO) {
        try {
            val response = RetrofitCliente.apiService.obtenerCategorias().execute()
            if (response.isSuccessful) {
                val categorias = response.body() ?: emptyList()
                categorias.filter { it.tipo == "Servicio" }
            } else {
                emptyList()
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    // Todos los servicios activos (el filtro por categoría y búsqueda lo hace el presentador)
    suspend fun obtenerServicios(): dataServicioResponse = withContext(Dispatchers.IO) {
        try {
            val response = RetrofitCliente.apiService.obtenerServicios().execute()
            if (response.isSuccessful) {
                response.body() ?: dataServicioResponse(ok = false, mensaje = "Sin respuesta del servidor")
            } else {
                dataServicioResponse(ok = false, mensaje = "No se pudieron cargar los servicios (código ${response.code()})")
            }
        } catch (e: Exception) {
            dataServicioResponse(ok = false, mensaje = "Error de conexión: ${e.localizedMessage}")
        }
    }

    // Manda la orden de servicio a solicitar_servicio.php
    suspend fun solicitarServicio(orden: dataOrdenServicio): dataOrdenResponse = withContext(Dispatchers.IO) {
        try {
            val response = RetrofitCliente.apiService.solicitarServicio(orden).execute()
            if (response.isSuccessful) {
                response.body() ?: dataOrdenResponse(ok = false, mensaje = "Sin respuesta del servidor")
            } else {
                // Ejemplo: "Debes indicar el equipo y la falla reportada"
                try {
                    json.decodeFromString<dataOrdenResponse>(response.errorBody()?.string() ?: "")
                } catch (e: Exception) {
                    dataOrdenResponse(ok = false, mensaje = "No se pudo enviar la solicitud (código ${response.code()})")
                }
            }
        } catch (e: Exception) {
            dataOrdenResponse(ok = false, mensaje = "Error de conexión: ${e.localizedMessage}")
        }
    }
}

