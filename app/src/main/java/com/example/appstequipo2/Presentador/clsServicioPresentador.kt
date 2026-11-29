package com.example.appstequipo2.Presentador

import com.example.appstequipo2.Modelo.clsServicioModelo
import com.example.appstequipo2.Modelo.dataCategoria
import com.example.appstequipo2.Modelo.dataServicio
import com.example.appstequipo2.Vista.ServiciosActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class clsServicioPresentador(private val vista: ServiciosActivity) {

    private val modelo = clsServicioModelo()

    // Todos los servicios que mandó la API (de aquí se filtra)
    private var listaCompleta: List<dataServicio> = emptyList()

    // Filtros actuales (0 = todas las categorías, "" = sin búsqueda)
    private var idCategoriaActual = 0
    private var textoBusqueda = ""

    fun iniciar() {
        CoroutineScope(Dispatchers.Main).launch {
            try {
                // 1. Categorías de servicios, con "Todos" al inicio (id 0)
                val categorias = modelo.obtenerCategorias()
                val listaConTodos = listOf(dataCategoria(idCategoria = 0, nombre = "Todos", tipo = "Servicio")) + categorias
                vista.mostrarCategorias(listaConTodos)

                // 2. Todos los servicios activos
                val respuesta = modelo.obtenerServicios()
                if (respuesta.ok) {
                    listaCompleta = respuesta.servicios
                    aplicarFiltros()
                } else {
                    vista.mostrarServicios(emptyList())
                    vista.mostrarError(respuesta.mensaje)
                }
            } catch (e: Exception) {
                vista.mostrarError("Error al cargar servicios: " + e.localizedMessage)
            }
        }
    }

    // Botón de categoría (fila deslizable)
    fun seleccionarCategoria(categoria: dataCategoria) {
        idCategoriaActual = categoria.idCategoria
        aplicarFiltros()
    }

    // Buscador
    fun buscar(texto: String) {
        textoBusqueda = texto
        aplicarFiltros()
    }

    // Tarjeta de servicio: abrir Solicitar servicio con ese servicio
    fun seleccionarServicio(servicio: dataServicio) {
        vista.abrirSolicitarServicio(servicio)
    }

    // Aplica la categoría y la búsqueda juntas sobre la lista completa
    private fun aplicarFiltros() {
        val filtrados = listaCompleta.filter { servicio ->
            val coincideCategoria = idCategoriaActual == 0 || servicio.id_categoria == idCategoriaActual
            val coincideTexto = textoBusqueda.isEmpty() ||
                    servicio.nombre.contains(textoBusqueda, ignoreCase = true) ||
                    servicio.descripcion.contains(textoBusqueda, ignoreCase = true)
            coincideCategoria && coincideTexto
        }
        vista.mostrarServicios(filtrados)
    }

}