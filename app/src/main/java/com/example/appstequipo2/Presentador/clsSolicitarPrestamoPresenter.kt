package com.example.appstequipo2.Presentador

import com.example.appstequipo2.Vista.SolicitarPrestamoActivity
import com.example.appstequipo2.Modelo.clsPrestamoModelo
import com.example.appstequipo2.Modelo.dataPrestamoRequest
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class clsSolicitarPrestamoPresenter(private val vista: SolicitarPrestamoActivity) {
    private val modelo = clsPrestamoModelo()

    // Botón "Continuar": el cliente solo manda el equipo y el motivo.
    // La fecha de solicitud la pone la API y la fecha límite la asigna el administrador al aprobar.
    fun enviarSolicitud(idUsuario: Int, idEquipo: Int, motivo: String) {
        if (idUsuario <= 0 || idEquipo <= 0) {
            vista.mostrarError("No se recibió el equipo o el usuario")
            return
        }

        if (motivo.isEmpty()) {
            vista.mostrarError("Escribe para qué necesitas el equipo")
            return
        }

        vista.mostrarCargando(true)
        CoroutineScope(Dispatchers.Main).launch {
            try {
                val request = dataPrestamoRequest(
                    idCliente = idUsuario,
                    idEquipo = idEquipo,
                    motivo = motivo
                )
                val respuesta = modelo.solicitarPrestamo(request)
                if (respuesta.ok) {
                    vista.solicitudEnviada(respuesta.mensaje, respuesta.datos?.folio ?: "")
                } else {
                    vista.mostrarError(respuesta.mensaje)
                }
            } catch (e: Exception) {
                vista.mostrarError("Error al enviar la solicitud: " + e.localizedMessage)
            } finally {
                vista.mostrarCargando(false)
            }
        }
    }
}