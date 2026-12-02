package com.example.appstequipo2.Modelo

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class dataPreguntaUsuario(
    @SerialName("pregunta") val pregunta: String = ""
)