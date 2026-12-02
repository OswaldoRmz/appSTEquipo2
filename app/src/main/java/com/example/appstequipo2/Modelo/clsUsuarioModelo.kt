package com.example.appstequipo2.Modelo

import com.example.appstequipo2.Redes.RetrofitCliente
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

class clsUsuarioModelo {
    // Sirve para leer el mensaje que manda la API cuando responde con error (400, 401, 409...)
    private val json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
    }

    suspend fun crearCuenta(request: dataCrearCuentaRequest): dataCrearCuentaResponse = withContext(Dispatchers.IO) {
        try {
            val response = RetrofitCliente.apiService.crearCuenta(request).execute()
            if (response.isSuccessful) {
                response.body() ?: dataCrearCuentaResponse(ok = false, mensaje = "Sin respuesta del servidor")
            } else {
                // Ejemplo: "El correo ya está registrado."
                try {
                    json.decodeFromString<dataCrearCuentaResponse>(response.errorBody()?.string() ?: "")
                } catch (e: Exception) {
                    dataCrearCuentaResponse(ok = false, mensaje = "No se pudo crear la cuenta (código ${response.code()})")
                }
            }
        } catch (e: Exception) {
            dataCrearCuentaResponse(ok = false, mensaje = "Error de conexión: ${e.localizedMessage}")
        }
    }

    suspend fun iniciarSesion(request: dataLoginRequest): dataLoginResponse = withContext(Dispatchers.IO) {
        try {
            val response = RetrofitCliente.apiService.iniciarSesion(request).execute()
            if (response.isSuccessful) {
                response.body() ?: dataLoginResponse(ok = false, mensaje = "Sin respuesta del servidor")
            } else {
                // Ejemplo: "Credenciales incorrectas"
                try {
                    json.decodeFromString<dataLoginResponse>(response.errorBody()?.string() ?: "")
                } catch (e: Exception) {
                    dataLoginResponse(ok = false, mensaje = "No se pudo iniciar sesión (código ${response.code()})")
                }
            }
        } catch (e: Exception) {
            dataLoginResponse(ok = false, mensaje = "Error de conexión: ${e.localizedMessage}")
        }
    }

    // Trae los datos personales del usuario para mostrarlos en Mi cuenta
    suspend fun obtenerPerfil(idUsuario: Int): dataPerfilUsuario? = withContext(Dispatchers.IO) {
        try {
            val response = RetrofitCliente.apiService.obtenerPerfil(idUsuario).execute()
            if (response.isSuccessful) {
                response.body()
            } else {
                null
            }
        } catch (e: Exception) {
            null
        }
    }

    // Lista de preguntas secretas para el registro (vacía si no se pudo cargar)
    suspend fun obtenerPreguntaSecreta(): List<dataPreguntaSecreta> = withContext(Dispatchers.IO) {
        try {
            val response = RetrofitCliente.apiService.obtenerPreguntasSecretas().execute()
            if (response.isSuccessful) {
                response.body()?.preguntas ?: emptyList()
            } else {
                emptyList()
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    // Recuperar contraseña, paso 1: trae la pregunta de la cuenta
    suspend fun obtenerPregunta(correo: String): dataObtenerPreguntaResponse = withContext(Dispatchers.IO) {
        try {
            val response = RetrofitCliente.apiService.obtenerPregunta(dataCorreoRequest(correo)).execute()
            if (response.isSuccessful) {
                response.body() ?: dataObtenerPreguntaResponse(ok = false, mensaje = "Sin respuesta del servidor")
            } else {
                // Ejemplo: "No existe una cuenta con ese correo"
                try {
                    json.decodeFromString<dataObtenerPreguntaResponse>(response.errorBody()?.string() ?: "")
                } catch (e: Exception) {
                    dataObtenerPreguntaResponse(ok = false, mensaje = "No se pudo buscar la cuenta (código ${response.code()})")
                }
            }
        } catch (e: Exception) {
            dataObtenerPreguntaResponse(ok = false, mensaje = "Error de conexión: ${e.localizedMessage}")
        }
    }

    // Recuperar contraseña, paso 2: revisa la respuesta y guarda la contraseña nueva
    suspend fun restablecerPassword(request: dataRestablecerRequest): dataRestablecerResponse = withContext(Dispatchers.IO) {
        try {
            val response = RetrofitCliente.apiService.restablecerPassword(request).execute()
            if (response.isSuccessful) {
                response.body() ?: dataRestablecerResponse(ok = false, mensaje = "Sin respuesta del servidor")
            } else {
                // Ejemplo: "La respuesta no es correcta"
                try {
                    json.decodeFromString<dataRestablecerResponse>(response.errorBody()?.string() ?: "")
                } catch (e: Exception) {
                    dataRestablecerResponse(ok = false, mensaje = "No se pudo cambiar la contraseña (código ${response.code()})")
                }
            }
        } catch (e: Exception) {
            dataRestablecerResponse(ok = false, mensaje = "Error de conexión: ${e.localizedMessage}")
        }
    }
}