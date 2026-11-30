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