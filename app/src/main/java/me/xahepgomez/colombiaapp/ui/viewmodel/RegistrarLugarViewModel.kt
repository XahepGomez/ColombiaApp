package me.xahepgomez.colombiaapp.ui.viewmodel

import androidx.annotation.DrawableRes
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import me.xahepgomez.colombiaapp.R
import me.xahepgomez.colombiaapp.data.repository.PlacesRepository
import me.xahepgomez.colombiaapp.ui.model.VisitedPlace
import me.xahepgomez.colombiaapp.ui.navigation.RutaDestination
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import kotlin.math.roundToInt

data class RegistrarLugarUiState(
    val placeId: String? = null,
    val isEditing: Boolean = false,
    val department: String = "Quindío",
    val city: String = "Salento",
    val placeName: String = "",
    val latitude: Double = 4.6375,
    val longitude: Double = -75.4892,
    val pinXFraction: Float = 0.5f,
    val pinYFraction: Float = 0.5f,
    val rating: Int = 5,
    val review: String = "",
    val shareInCommunity: Boolean = true,
    @DrawableRes val fallbackImageRes: Int = R.drawable.img_valle_cocora,
    val selectedImageUri: String? = null,
    val existingVisitDate: String? = null,
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
    val isSaved: Boolean = false
)

sealed interface RegistrarLugarEvent {
    data class DepartmentChanged(val value: String) : RegistrarLugarEvent
    data class CityChanged(val value: String) : RegistrarLugarEvent
    data class PlaceNameChanged(val value: String) : RegistrarLugarEvent
    data class MapTapped(val xFraction: Float, val yFraction: Float) : RegistrarLugarEvent
    data object UseGpsClicked : RegistrarLugarEvent
    data class PhotoSelected(val uriString: String?) : RegistrarLugarEvent
    data class RatingChanged(val stars: Int) : RegistrarLugarEvent
    data class ReviewChanged(val value: String) : RegistrarLugarEvent
    data class ShareInCommunityChanged(val share: Boolean) : RegistrarLugarEvent
    data object SaveClicked : RegistrarLugarEvent
    data object DismissError : RegistrarLugarEvent
}

@HiltViewModel
class RegistrarLugarViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val placesRepository: PlacesRepository
) : ViewModel() {

    private val route = savedStateHandle.toRoute<RutaDestination.RegistrarLugar>()

    private val _uiState = MutableStateFlow(
        RegistrarLugarUiState(
            placeId = route.placeId,
            isEditing = route.placeId != null
        )
    )
    val uiState: StateFlow<RegistrarLugarUiState> = _uiState.asStateFlow()

    init {
        val editId = route.placeId
        if (editId != null) {
            viewModelScope.launch {
                val place = placesRepository.getMyPlaceById(editId)
                if (place != null) {
                    _uiState.update {
                        it.copy(
                            placeId = place.id,
                            isEditing = true,
                            department = place.department,
                            city = place.city,
                            placeName = place.name,
                            latitude = place.latitude,
                            longitude = place.longitude,
                            rating = place.rating.roundToInt().coerceIn(1, 5),
                            review = place.review,
                            shareInCommunity = place.isSharedInCommunity,
                            fallbackImageRes = place.imageRes,
                            selectedImageUri = place.imageUri,
                            existingVisitDate = place.visitDate
                        )
                    }
                }
            }
        }
    }

    fun onEvent(event: RegistrarLugarEvent) {
        when (event) {
            is RegistrarLugarEvent.DepartmentChanged -> {
                _uiState.update { it.copy(department = event.value, errorMessage = null) }
            }
            is RegistrarLugarEvent.CityChanged -> {
                _uiState.update { it.copy(city = event.value, errorMessage = null) }
            }
            is RegistrarLugarEvent.PlaceNameChanged -> {
                _uiState.update { it.copy(placeName = event.value, errorMessage = null) }
            }
            is RegistrarLugarEvent.MapTapped -> {
                val xPct = event.xFraction.coerceIn(0.10f, 0.90f)
                val yPct = event.yFraction.coerceIn(0.25f, 0.85f)
                _uiState.update {
                    it.copy(
                        pinXFraction = xPct,
                        pinYFraction = yPct,
                        latitude = 4.6 + (0.5f - yPct) * 1.2,
                        longitude = -(75.5 + (0.5f - xPct) * 1.5)
                    )
                }
            }
            RegistrarLugarEvent.UseGpsClicked -> {
                _uiState.update {
                    it.copy(
                        latitude = 4.6375,
                        longitude = -75.4892,
                        department = "Quindío",
                        city = "Salento",
                        pinXFraction = 0.5f,
                        pinYFraction = 0.5f
                    )
                }
            }
            is RegistrarLugarEvent.PhotoSelected -> {
                _uiState.update { it.copy(selectedImageUri = event.uriString) }
            }
            is RegistrarLugarEvent.RatingChanged -> {
                _uiState.update { it.copy(rating = event.stars.coerceIn(1, 5)) }
            }
            is RegistrarLugarEvent.ReviewChanged -> {
                _uiState.update { it.copy(review = event.value) }
            }
            is RegistrarLugarEvent.ShareInCommunityChanged -> {
                _uiState.update { it.copy(shareInCommunity = event.share) }
            }
            RegistrarLugarEvent.DismissError -> {
                _uiState.update { it.copy(errorMessage = null) }
            }
            RegistrarLugarEvent.SaveClicked -> savePlace()
        }
    }

    private fun savePlace() {
        val state = _uiState.value
        if (state.placeName.isBlank()) {
            _uiState.update {
                it.copy(errorMessage = "Ingresa el nombre del lugar que visitaste.")
            }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessage = null) }
            val formattedDate = state.existingVisitDate ?: SimpleDateFormat(
                "dd MMM yyyy",
                Locale("es", "CO")
            ).format(Date())

            val place = VisitedPlace(
                id = state.placeId ?: System.currentTimeMillis().toString(),
                name = state.placeName.trim(),
                city = state.city.ifBlank { "Salento" }.trim(),
                department = state.department.ifBlank { "Quindío" }.trim(),
                rating = state.rating.toDouble(),
                latitude = state.latitude,
                longitude = state.longitude,
                visitDate = formattedDate,
                review = state.review.trim(),
                isSharedInCommunity = state.shareInCommunity,
                imageRes = state.fallbackImageRes,
                imageUri = state.selectedImageUri
            )

            placesRepository.savePlace(place)
                .onSuccess {
                    _uiState.update { it.copy(isSaving = false, isSaved = true) }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            errorMessage = error.localizedMessage
                                ?: "No se pudo guardar el lugar."
                        )
                    }
                }
        }
    }
}
