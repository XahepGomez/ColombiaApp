package me.xahepgomez.colombiaapp.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.map
import me.xahepgomez.colombiaapp.R
import me.xahepgomez.colombiaapp.data.local.VisitedPlaceDao
import me.xahepgomez.colombiaapp.data.local.toDomain
import me.xahepgomez.colombiaapp.data.local.toEntity
import me.xahepgomez.colombiaapp.data.network.NetworkMonitor
import me.xahepgomez.colombiaapp.data.remote.awaitResult
import me.xahepgomez.colombiaapp.ui.model.CommunityPost
import me.xahepgomez.colombiaapp.ui.model.VisitedPlace
import javax.inject.Inject
import javax.inject.Singleton

data class SavePlaceOutcome(
    val savedLocally: Boolean,
    val publishedToCommunity: Boolean,
    val offlineCommunityPending: Boolean = false
)

interface PlacesRepository {
    fun observeMyPlaces(): Flow<List<VisitedPlace>>
    suspend fun getMyPlaceById(id: String): VisitedPlace?
    suspend fun savePlace(place: VisitedPlace): Result<SavePlaceOutcome>
    suspend fun deleteMyPlace(id: String)

    fun observeCommunityPosts(): Flow<Result<List<CommunityPost>>>
    suspend fun toggleCommunityLike(post: CommunityPost): Result<Unit>
}

@Singleton
class HybridPlacesRepository @Inject constructor(
    private val visitedPlaceDao: VisitedPlaceDao,
    private val firestore: FirebaseFirestore,
    private val authRepository: AuthRepository,
    private val networkMonitor: NetworkMonitor
) : PlacesRepository {

    private val communityCollection = firestore.collection("community_places")

    override fun observeMyPlaces(): Flow<List<VisitedPlace>> =
        visitedPlaceDao.observeAll().map { entities ->
            entities.map { it.toDomain() }
        }

    override suspend fun getMyPlaceById(id: String): VisitedPlace? =
        visitedPlaceDao.getById(id)?.toDomain()

    override suspend fun savePlace(place: VisitedPlace): Result<SavePlaceOutcome> = runCatching {
        visitedPlaceDao.upsert(place.toEntity())

        if (!place.isSharedInCommunity) {
            return@runCatching SavePlaceOutcome(
                savedLocally = true,
                publishedToCommunity = false
            )
        }

        if (!networkMonitor.checkIsOnlineNow()) {
            return@runCatching SavePlaceOutcome(
                savedLocally = true,
                publishedToCommunity = false,
                offlineCommunityPending = true
            )
        }

        val currentUid = authRepository.currentUserId.orEmpty()
        val payload = hashMapOf(
            "placeId" to place.id,
            "authorId" to currentUid,
            "authorName" to authRepository.currentUserName,
            "locationLabel" to place.locationLabel,
            "rating" to place.rating,
            "placeName" to place.name,
            "description" to place.review.ifBlank {
                "Nuevo lugar descubierto en ${place.locationLabel}."
            },
            "imageKey" to imageKeyFromRes(place.imageRes),
            "likesCount" to 1L,
            "likedBy" to if (currentUid.isNotBlank()) listOf(currentUid) else emptyList<String>(),
            "createdAt" to System.currentTimeMillis()
        )
        communityCollection.document(place.id).set(payload).awaitResult()

        SavePlaceOutcome(
            savedLocally = true,
            publishedToCommunity = true
        )
    }

    override suspend fun deleteMyPlace(id: String) {
        visitedPlaceDao.deleteById(id)
    }

    override fun observeCommunityPosts(): Flow<Result<List<CommunityPost>>> = callbackFlow {
        val currentUid = authRepository.currentUserId
        val registration = communityCollection
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(Result.failure(error))
                    return@addSnapshotListener
                }
                val docs = snapshot?.documents.orEmpty()
                val posts = docs.map { doc ->
                    val authorId = doc.getString("authorId").orEmpty()
                    val likedBy = (doc.get("likedBy") as? List<*>)
                        ?.filterIsInstance<String>()
                        .orEmpty()
                    val isCurrentUser = currentUid != null && authorId == currentUid
                    val isLiked = currentUid != null && likedBy.contains(currentUid)
                    CommunityPost(
                        id = doc.id,
                        authorName = doc.getString("authorName") ?: "Viajero Colombia",
                        authorAvatarRes = if (isCurrentUser) {
                            R.drawable.img_avatar_camila
                        } else {
                            R.drawable.img_avatar_mateo
                        },
                        isCurrentUser = isCurrentUser,
                        locationLabel = doc.getString("locationLabel") ?: "Colombia",
                        rating = doc.getDouble("rating") ?: 5.0,
                        placeName = doc.getString("placeName") ?: "Lugar en Colombia",
                        description = doc.getString("description") ?: "",
                        timeAgo = "En comunidad",
                        likesCount = (doc.getLong("likesCount") ?: likedBy.size.toLong()).toInt(),
                        isLiked = isLiked,
                        isBookmarked = false,
                        imageRes = imageResFromKey(doc.getString("imageKey"))
                    )
                }
                trySend(Result.success(posts))
            }
        awaitClose { registration.remove() }
    }

    override suspend fun toggleCommunityLike(post: CommunityPost): Result<Unit> = runCatching {
        val uid = authRepository.currentUserId ?: return@runCatching
        val docRef = communityCollection.document(post.id)
        firestore.runTransaction { transaction ->
            val snapshot = transaction.get(docRef)
            val currentLikedBy = (snapshot.get("likedBy") as? List<*>)
                ?.filterIsInstance<String>()
                ?.toMutableList()
                ?: mutableListOf()
            if (currentLikedBy.contains(uid)) {
                currentLikedBy.remove(uid)
            } else {
                currentLikedBy.add(uid)
            }
            transaction.update(
                docRef,
                mapOf(
                    "likedBy" to currentLikedBy,
                    "likesCount" to currentLikedBy.size.toLong()
                )
            )
        }.awaitResult()
        Unit
    }

    private fun imageKeyFromRes(resId: Int): String = when (resId) {
        R.drawable.img_ciudad_amurallada -> "ciudad_amurallada"
        R.drawable.img_piedra_penol -> "piedra_penol"
        R.drawable.img_cabo_san_juan -> "cabo_san_juan"
        R.drawable.img_villa_de_leyva -> "villa_de_leyva"
        else -> "valle_cocora"
    }

    private fun imageResFromKey(key: String?): Int = when (key) {
        "ciudad_amurallada" -> R.drawable.img_ciudad_amurallada
        "piedra_penol" -> R.drawable.img_piedra_penol
        "cabo_san_juan" -> R.drawable.img_cabo_san_juan
        "villa_de_leyva" -> R.drawable.img_villa_de_leyva
        else -> R.drawable.img_valle_cocora
    }
}
