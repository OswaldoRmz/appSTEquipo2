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
