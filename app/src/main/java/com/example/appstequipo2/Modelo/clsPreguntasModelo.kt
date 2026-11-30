package com.example.appstequipo2.Modelo

import com.example.appstequipo2.Redes.RetrofitCliente
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class clsPreguntasModelo {
    // Preguntas activas ordenadas como las acomodó el admin (null = no se pudo cargar)
    suspend fun obtenerPreguntas(): List<dataPregunta>? = withContext(Dispatchers.IO) {
        try {
            val response = RetrofitCliente.apiService.obtenerPreguntas().execute()
            if (response.isSuccessful) {
                response.body() ?: emptyList()
            } else {
                null
            }
        } catch (e: Exception) {
            null
        }
    }
}