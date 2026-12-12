package me.xahepgomez.colombiaapp.ui.model

import androidx.annotation.DrawableRes
import me.xahepgomez.colombiaapp.R

data class VisitedPlace(
    val id: String,
    val name: String,
    val city: String,
    val department: String,
    val rating: Double,
    val latitude: Double,
    val longitude: Double,
    val visitDate: String,
    val review: String,
    val isSharedInCommunity: Boolean,
    @DrawableRes val imageRes: Int,
    val imageUri: String? = null
) {
    val locationLabel: String get() = "$city, $department"
    val coordinatesLabel: String
        get() = String.format(
            java.util.Locale.US,
            "%.4f° N, %.4f° W",
            latitude,
            kotlin.math.abs(longitude)
        )
}

data class CommunityPost(
    val id: String,
    val authorName: String,
    @DrawableRes val authorAvatarRes: Int,
    val isCurrentUser: Boolean,
    val locationLabel: String,
    val rating: Double,
    val placeName: String,
    val description: String,
    val timeAgo: String,
    val likesCount: Int,
    val isLiked: Boolean,
    val isBookmarked: Boolean,
    @DrawableRes val imageRes: Int,
    val imageUri: String? = null
)

object SampleData {
    val initialVisitedPlaces = listOf(
        VisitedPlace(
            id = "1",
            name = "Valle de Cocora",
            city = "Salento",
            department = "Quindío",
            rating = 5.0,
            latitude = 4.6375,
            longitude = -75.4892,
            visitDate = "10 dic 2026",
            review = "Caminata temprana entre palmas de cera gigantes. Recomiendo llevar impermeable.",
            isSharedInCommunity = true,
            imageRes = R.drawable.img_valle_cocora
        ),
        VisitedPlace(
            id = "2",
            name = "Ciudad Amurallada",
            city = "Cartagena",
            department = "Bolívar",
            rating = 4.8,
            latitude = 10.4236,
            longitude = -75.5511,
            visitDate = "28 nov 2026",
            review = "Calles coloniales llenas de historia, balcones floridos y atardeceres en la muralla.",
            isSharedInCommunity = false,
            imageRes = R.drawable.img_ciudad_amurallada
        ),
        VisitedPlace(
            id = "3",
            name = "Piedra del Peñol",
            city = "Guatapé",
            department = "Antioquia",
            rating = 4.9,
            latitude = 6.2219,
            longitude = -75.1789,
            visitDate = "14 nov 2026",
            review = "Más de 700 escalones con la mejor vista panorámica del embalse.",
            isSharedInCommunity = false,
            imageRes = R.drawable.img_piedra_penol
        ),
        VisitedPlace(
            id = "4",
            name = "Cabo San Juan",
            city = "Santa Marta",
            department = "Magdalena",
            rating = 4.7,
            latitude = 11.3315,
            longitude = -73.9662,
            visitDate = "02 oct 2026",
            review = "Sendero por el Tayrona hasta llegar a la playa más icónica del Caribe.",
            isSharedInCommunity = false,
            imageRes = R.drawable.img_cabo_san_juan
        )
    )

    val initialCommunityPosts = listOf(
        CommunityPost(
            id = "c1",
            authorName = "Mateo Restrepo",
            authorAvatarRes = R.drawable.img_avatar_mateo,
            isCurrentUser = false,
            locationLabel = "Villa de Leyva, Boyacá",
            rating = 4.9,
            placeName = "Plaza Mayor de Villa de Leyva",
            description = "Atardecer inolvidable sobre la plaza empedrada con vista a las montañas de Boyacá.",
            timeAgo = "Hace 2 horas",
            likesCount = 34,
            isLiked = false,
            isBookmarked = false,
            imageRes = R.drawable.img_villa_de_leyva
        ),
        CommunityPost(
            id = "c2",
            authorName = "Camila Gómez",
            authorAvatarRes = R.drawable.img_avatar_camila,
            isCurrentUser = true,
            locationLabel = "Salento, Quindío",
            rating = 5.0,
            placeName = "Valle de Cocora",
            description = "Caminata temprana entre palmas de cera gigantes. Recomiendo llevar impermeable.",
            timeAgo = "Ayer",
            likesCount = 52,
            isLiked = true,
            isBookmarked = false,
            imageRes = R.drawable.img_valle_cocora
        )
    )
}
