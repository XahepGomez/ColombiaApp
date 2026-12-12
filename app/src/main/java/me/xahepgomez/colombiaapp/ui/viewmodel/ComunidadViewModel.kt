package me.xahepgomez.colombiaapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import me.xahepgomez.colombiaapp.data.network.NetworkMonitor
import me.xahepgomez.colombiaapp.data.repository.PlacesRepository
import me.xahepgomez.colombiaapp.ui.model.CommunityPost
import javax.inject.Inject

data class ComunidadUiState(
    val posts: List<CommunityPost> = emptyList(),
    val filteredPosts: List<CommunityPost> = emptyList(),
    val searchQuery: String = "",
    val isOnline: Boolean = true,
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)

sealed interface ComunidadEvent {
    data class SearchQueryChanged(val query: String) : ComunidadEvent
    data class ToggleLike(val post: CommunityPost) : ComunidadEvent
    data class ToggleBookmark(val postId: String) : ComunidadEvent
    data object RetryConnection : ComunidadEvent
}

@HiltViewModel
class ComunidadViewModel @Inject constructor(
    private val placesRepository: PlacesRepository,
    private val networkMonitor: NetworkMonitor
) : ViewModel() {

    private val searchQuery = MutableStateFlow("")
    private val bookmarkedIds = MutableStateFlow<Set<String>>(emptySet())
    private val manualOnlineOverride = MutableStateFlow<Boolean?>(null)

    val uiState: StateFlow<ComunidadUiState> = combine(
        placesRepository.observeCommunityPosts(),
        searchQuery,
        bookmarkedIds,
        networkMonitor.isOnline,
        manualOnlineOverride
    ) { result, query, bookmarks, systemOnline, overrideOnline ->
        val isOnline = overrideOnline ?: systemOnline
        if (!isOnline) {
            ComunidadUiState(
                searchQuery = query,
                isOnline = false,
                isLoading = false
            )
        } else {
            val rawPosts = result.getOrElse { emptyList() }.map { post ->
                post.copy(isBookmarked = bookmarks.contains(post.id))
            }
            val filtered = if (query.isBlank()) {
                rawPosts
            } else {
                rawPosts.filter { post ->
                    post.placeName.contains(query, ignoreCase = true) ||
                        post.locationLabel.contains(query, ignoreCase = true) ||
                        post.authorName.contains(query, ignoreCase = true)
                }
            }
            ComunidadUiState(
                posts = rawPosts,
                filteredPosts = filtered,
                searchQuery = query,
                isOnline = true,
                isLoading = false,
                errorMessage = result.exceptionOrNull()?.localizedMessage
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ComunidadUiState(isOnline = networkMonitor.checkIsOnlineNow())
    )

    fun onEvent(event: ComunidadEvent) {
        when (event) {
            is ComunidadEvent.SearchQueryChanged -> {
                searchQuery.value = event.query
            }
            is ComunidadEvent.ToggleLike -> {
                if (!uiState.value.isOnline) return
                viewModelScope.launch {
                    placesRepository.toggleCommunityLike(event.post)
                }
            }
            is ComunidadEvent.ToggleBookmark -> {
                bookmarkedIds.update { current ->
                    if (current.contains(event.postId)) current - event.postId else current + event.postId
                }
            }
            ComunidadEvent.RetryConnection -> {
                manualOnlineOverride.value = networkMonitor.checkIsOnlineNow()
            }
        }
    }
}
