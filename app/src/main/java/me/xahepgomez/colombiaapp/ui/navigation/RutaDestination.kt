package me.xahepgomez.colombiaapp.ui.navigation

import kotlinx.serialization.Serializable

sealed interface RutaDestination {
    @Serializable
    data object Login : RutaDestination

    @Serializable
    data object Registro : RutaDestination

    @Serializable
    data object MisLugares : RutaDestination

    @Serializable
    data object Comunidad : RutaDestination

    @Serializable
    data class RegistrarLugar(val placeId: String? = null) : RutaDestination
}
