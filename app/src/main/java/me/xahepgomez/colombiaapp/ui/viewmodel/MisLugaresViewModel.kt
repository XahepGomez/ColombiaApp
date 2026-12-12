package me.xahepgomez.colombiaapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import me.xahepgomez.colombiaapp.data.network.NetworkMonitor
import me.xahepgomez.colombiaapp.data.repository.PlacesRepository
import me.xahepgomez.colombiaapp.ui.model.VisitedPlace
import javax.inject.Inject

data class MisLugaresUiState(
    val places: List<VisitedPlace> = emptyList(),
    val filteredPlaces: List<VisitedPlace> = emptyList(),
    val searchQuery: String = "",
    val isOnline: Boolean = true
) {
    val totalCount: Int get() = places.size
}

sealed interface MisLugaresEvent {
    data class SearchQueryChanged(val query: String) : MisLugaresEvent
    data class DeletePlace(val placeId: String) : MisLugaresEvent
}

@HiltViewModel
class MisLugaresViewModel @Inject constructor(
    private val placesRepository: PlacesRepository,
    networkMonitor: NetworkMonitor
) : ViewModel() {

    private val searchQuery = MutableStateFlow("")

    val uiState: StateFlow<MisLugaresUiState> = combine(
        placesRepository.observeMyPlaces(),
        searchQuery,
        networkMonitor.isOnline
    ) { places, query, isOnline ->
        val filtered = if (query.isBlank()) {
            places
        } else {
            places.filter { place ->
                place.name.contains(query, ignoreCase = true) ||
                    place.city.contains(query, ignoreCase = true) ||
                    place.department.contains(query, ignoreCase = true)
            }
        }
        MisLugaresUiState(
            places = places,
            filteredPlaces = filtered,
            searchQuery = query,
            isOnline = isOnline
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = MisLugaresUiState()
    )

    fun onEvent(event: MisLugaresEvent) {
        when (event) {
            is MisLugaresEvent.SearchQueryChanged -> {
                searchQuery.value = event.query
            }
            is MisLugaresEvent.DeletePlace -> {
                viewModelScope.launch {
                    placesRepository.deleteMyPlace(event.placeId)
                }
            }
        }
    }
}
