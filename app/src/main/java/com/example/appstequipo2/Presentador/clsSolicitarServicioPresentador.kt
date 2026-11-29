package com.example.appstequipo2.Presentador
import com.example.appstequipo2.Modelo.clsServicioModelo
import com.example.appstequipo2.Modelo.dataOrdenServicio
import com.example.appstequipo2.Vista.SolicitarServicioActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
class clsSolicitarServicioPresentador(private val vista: SolicitarServicioActivity) {
    private val modelo = clsServicioModelo()

    // Botón "Enviar solicitud de servicio"
    fun enviarSolicitud(idUsuario: Int, idServicio: Int, equipo: String, falla: String) {
        if (idUsuario <= 0) {
            vista.mostrarError("No se recibió el usuario, vuelve a iniciar sesión")
            return
        }

        if (equipo.isEmpty()) {
            vista.mostrarError("Indica qué equipo o cosa tiene el problema")
            return
        }

        // En la base, equipo_receptor es varchar(100)
        if (equipo.length > 100) {
            vista.mostrarError("El nombre del equipo es muy largo (máximo 100 caracteres)")
            return
        }

        if (falla.isEmpty()) {
            vista.mostrarError("Describe qué falla tiene")
            return
        }

        vista.mostrarCargando(true)
        CoroutineScope(Dispatchers.Main).launch {
            try {
                val orden = dataOrdenServicio(
                    id_cliente = idUsuario,
                    id_servicio = if (idServicio > 0) idServicio else null,
                    equipo_receptor = equipo,
                    falla_reportada = falla
                )
                val respuesta = modelo.solicitarServicio(orden)
                if (respuesta.ok) {
                    vista.ordenCreadaConExito(respuesta.mensaje, respuesta.datos?.folio ?: "")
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