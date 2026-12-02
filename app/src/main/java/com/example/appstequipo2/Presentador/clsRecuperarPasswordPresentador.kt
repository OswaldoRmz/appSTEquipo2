package com.example.appstequipo2.Presentador

import com.example.appstequipo2.Vista.RecuperarContrasena
import android.util.Patterns
import com.example.appstequipo2.Modelo.clsUsuarioModelo
import com.example.appstequipo2.Modelo.dataRestablecerRequest
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
class clsRecuperarPasswordPresentador(private val vista: RecuperarContrasena){
    private val modelo = clsUsuarioModelo()

    // Paso 1: botón "Continuar" (buscar la cuenta y su pregunta)
    fun buscarCuenta(correo: String) {
        if (correo.isEmpty()) {
            vista.mostrarError("Escribe tu correo")
            return
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {
            vista.mostrarError("Escribe un correo electrónico válido")
            return
        }

        vista.mostrarCargandoBusqueda(true)
        CoroutineScope(Dispatchers.Main).launch {
            try {
                val respuesta = modelo.obtenerPregunta(correo)
                if (respuesta.ok && respuesta.datos != null) {
                    vista.mostrarPaso2(respuesta.datos.pregunta)
                } else {
                    vista.mostrarError(respuesta.mensaje)
                }
            } catch (e: Exception) {
                vista.mostrarError("Error al buscar la cuenta: " + e.localizedMessage)
            } finally {
                vista.mostrarCargandoBusqueda(false)
            }
        }
    }

    // Paso 2: botón "Cambiar contraseña"
    fun cambiarPassword(correo: String, respuesta: String, password: String, confirmar: String) {
        if (respuesta.isEmpty()) {
            vista.mostrarError("Escribe la respuesta a tu pregunta secreta")
            return
        }

        if (password.length < 8) {
            vista.mostrarError("La contraseña nueva debe tener al menos 8 caracteres")
            return
        }

        if (password != confirmar) {
            vista.mostrarError("Las contraseñas no coinciden")
            return
        }

        vista.mostrarCargandoCambio(true)
        CoroutineScope(Dispatchers.Main).launch {
            try {
                val request = dataRestablecerRequest(
                    correo = correo,
                    respuesta = respuesta,
                    password = password
                )
                val respuestaApi = modelo.restablecerPassword(request)
                if (respuestaApi.ok) {
                    vista.passwordCambiada(respuestaApi.mensaje, correo)
                } else {
                    vista.mostrarError(respuestaApi.mensaje)
                }
            } catch (e: Exception) {
                vista.mostrarError("Error al cambiar la contraseña: " + e.localizedMessage)
            } finally {
                vista.mostrarCargandoCambio(false)
            }
        }
    }

    // Enlace "Volver a iniciar sesión"
    fun irALogin(correo: String) {
        vista.abrirLogin(correo)
    }

}