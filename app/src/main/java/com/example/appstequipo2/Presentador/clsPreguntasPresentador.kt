package com.example.appstequipo2.Presentador

import com.example.appstequipo2.Modelo.clsPreguntasModelo
import com.example.appstequipo2.Vista.PreguntasFrecuentesActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class clsPreguntasPresentador(private val vista: PreguntasFrecuentesActivity) {
    private val modelo = clsPreguntasModelo()

    fun iniciar() {
        CoroutineScope(Dispatchers.Main).launch {
            try {
                val preguntas = modelo.obtenerPreguntas()
                if (preguntas != null) {
                    vista.mostrarPreguntas(preguntas)
                } else {
                    vista.mostrarPreguntas(emptyList())
                    vista.mostrarError("No se pudieron cargar las preguntas, revisa tu conexión")
                }
            } catch (e: Exception) {
                vista.mostrarError("Error al cargar las preguntas: " + e.localizedMessage)
            }
        }
    }
}