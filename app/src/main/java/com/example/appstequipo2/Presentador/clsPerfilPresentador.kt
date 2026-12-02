package com.example.appstequipo2.Presentador

import com.example.appstequipo2.Modelo.clsUsuarioModelo
import com.example.appstequipo2.Vista.MiCuentaActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class clsPerfilPresentador(private val vista: MiCuentaActivity) {
    private val modelo = clsUsuarioModelo()

    // Carga los datos del usuario al abrir la pantalla Mi cuenta
    fun cargarPerfil(idUsuario: Int) {
        CoroutineScope(Dispatchers.Main).launch {
            try {
                val perfil = modelo.obtenerPerfil(idUsuario)
                if (perfil != null && perfil.nombres.isNotEmpty()) {
                    vista.mostrarPerfil(perfil)
                } else {
                    vista.mostrarError("No se pudieron cargar los datos del perfil")
                }
            } catch (e: Exception) {
                vista.mostrarError("Error al cargar perfil: " + e.localizedMessage)
            }
        }
    }

    // Opción "Seguridad y contraseña"
    fun irACambiarPassword(correo: String) {
        if (correo.isEmpty()) {
            vista.mostrarError("Espera a que carguen tus datos")
            return
        }
        vista.abrirCambiarPassword(correo)
    }
}