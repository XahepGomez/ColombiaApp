package me.xahepgomez.colombiaapp.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import me.xahepgomez.colombiaapp.ui.model.VisitedPlace

@Entity(tableName = "visited_places")
data class VisitedPlaceEntity(
    @PrimaryKey val id: String,
    val name: String,
    val city: String,
    val department: String,
    val rating: Double,
    val latitude: Double,
    val longitude: Double,
    val visitDate: String,
    val review: String,
    val isSharedInCommunity: Boolean,
    val imageRes: Int,
    val imageUri: String?,
    val createdAt: Long
)

fun VisitedPlaceEntity.toDomain(): VisitedPlace = VisitedPlace(
    id = id,
    name = name,
    city = city,
    department = department,
    rating = rating,
    latitude = latitude,
    longitude = longitude,
    visitDate = visitDate,
    review = review,
    isSharedInCommunity = isSharedInCommunity,
    imageRes = imageRes,
    imageUri = imageUri
)

fun VisitedPlace.toEntity(createdAt: Long = System.currentTimeMillis()): VisitedPlaceEntity =
    VisitedPlaceEntity(
        id = id,
        name = name,
        city = city,
        department = department,
        rating = rating,
        latitude = latitude,
        longitude = longitude,
        visitDate = visitDate,
        review = review,
        isSharedInCommunity = isSharedInCommunity,
        imageRes = imageRes,
        imageUri = imageUri,
        createdAt = createdAt
    )
