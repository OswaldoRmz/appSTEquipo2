package com.example.appstequipo2.Modelo

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
@Serializable
data class dataPreguntaSecreta(
    @SerialName("id_pregunta") val idPregunta: Int = 0,
    @SerialName("pregunta") val pregunta: String = ""
)
