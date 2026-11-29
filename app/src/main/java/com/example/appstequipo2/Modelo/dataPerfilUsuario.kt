package com.example.appstequipo2.Modelo

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Guarda los datos personales que se muestran en Mi cuenta
@Serializable
data class dataPerfilUsuario(
    @SerialName("nombres") val nombres: String = "",
    @SerialName("apellidos") val apellidos: String = "",
    @SerialName("usuario") val usuario: String = "",
    @SerialName("correo") val correo: String = "",
    @SerialName("rol") val rol: String = "",
    @SerialName("direccion") val direccion: String = "",
    @SerialName("telefono") val telefono: String = ""
)
