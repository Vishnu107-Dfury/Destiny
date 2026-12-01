package com.viznu.destiny.feature.home

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.viznu.destiny.data.repository.DestinationPersonalizationRepository
import com.viznu.destiny.domain.model.ActiveDestinationTripState
import com.viznu.destiny.domain.model.DestinationPersonalizationBundle
import com.viznu.destiny.domain.model.PopularDestination
import com.viznu.destiny.domain.model.SavedTripBookmark
import com.viznu.destiny.domain.model.SurpriseRecommendation
import com.viznu.destiny.domain.model.TravelInterest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DestinationPersonalizationUiState(
    val activeTripState: ActiveDestinationTripState = ActiveDestinationTripState(),
    val bundle: DestinationPersonalizationBundle? = null,
    val standaloneWeather: com.viznu.destiny.domain.model.LiveDestinationWeather? = null,
    val popularDestinations: List<PopularDestination> = emptyList(),
    val bookmarks: List<SavedTripBookmark> = emptyList(),
    val surprise: SurpriseRecommendation? = null,
    val isLoading: Boolean = false,
    val isSurpriseLoading: Boolean = false,
    val errorMessage: String? = null
)

class DestinationPersonalizationViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = DestinationPersonalizationRepository(application.applicationContext)

    private val _uiState = MutableStateFlow(
        DestinationPersonalizationUiState(
            activeTripState = repository.loadActiveTripState(),
            popularDestinations = repository.popularDestinations,
            bookmarks = repository.loadBookmarks()
        )
    )
    val uiState: StateFlow<DestinationPersonalizationUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val cloudState = repository.syncTripStateFromCloud()
            if (cloudState != null) {
                _uiState.update { it.copy(activeTripState = cloudState) }
            }
            val current = _uiState.value.activeTripState
            if (current.isActive && current.destination.isNotBlank()) {
                loadPersonalization(current.destination, current.interests)
            } else {
                val weather = repository.fetchLiveWeather("New Delhi")
                if (weather != null) {
                    _uiState.update { it.copy(standaloneWeather = weather) }
                }
            }
        }
    }

    fun activateDestination(
        destination: String,
        startDate: String = "",
        endDate: String = ""
    ) {
        val clean = destination.trim()
        if (clean.isBlank()) return
        val newState = _uiState.value.activeTripState.copy(
            isActive = true,
            destination = clean,
            startDate = startDate,
            endDate = endDate,
            updatedAtMillis = System.currentTimeMillis()
        )
        // Immediately clear previous bundle so old destination (e.g. Goa) never lingers
        _uiState.update {
            it.copy(
                activeTripState = newState,
                bundle = null,
                surprise = null,
                errorMessage = null,
                isLoading = true
            )
        }
        viewModelScope.launch {
            launch { repository.saveActiveTripState(newState) }
            launch {
                val live = repository.fetchLiveWeather(clean)
                if (live != null) {
                    _uiState.update { it.copy(standaloneWeather = live) }
                }
            }
            loadPersonalization(clean, newState.interests, forceRefresh = true)
        }
    }

    fun refreshWeather(destination: String) {
        val target = destination.trim().ifBlank { "New Delhi" }
        viewModelScope.launch {
            val live = repository.fetchLiveWeather(target)
            if (live != null) {
                _uiState.update { it.copy(standaloneWeather = live) }
            }
        }
    }

    fun toggleInterest(interest: TravelInterest) {
        val current = _uiState.value.activeTripState
        val updatedInterests = if (interest in current.interests) {
            current.interests - interest
        } else {
            current.interests + interest
        }
        val newState = current.copy(interests = updatedInterests)
        _uiState.update { it.copy(activeTripState = newState) }
        viewModelScope.launch {
            repository.saveActiveTripState(newState)
            if (newState.isActive && newState.destination.isNotBlank()) {
                loadPersonalization(newState.destination, updatedInterests, forceRefresh = true)
            }
        }
    }

    fun refreshPersonalization() {
        val current = _uiState.value.activeTripState
        if (current.isActive && current.destination.isNotBlank()) {
            viewModelScope.launch {
                loadPersonalization(current.destination, current.interests, forceRefresh = true)
            }
        }
    }

    fun cancelActiveTrip() {
        val cleared = ActiveDestinationTripState(isActive = false, destination = "")
        _uiState.update {
            it.copy(
                activeTripState = cleared,
                bundle = null,
                surprise = null,
                errorMessage = null
            )
        }
        viewModelScope.launch {
            repository.saveActiveTripState(cleared)
        }
    }

    fun toggleBookmark(title: String, category: String, subtitle: String) {
        val dest = _uiState.value.activeTripState.destination
        val id = "${dest.lowercase()}_${title.lowercase()}".replace(" ", "_")
        val current = _uiState.value.bookmarks
        val updated = if (current.any { it.id == id }) {
            current.filterNot { it.id == id }
        } else {
            current + SavedTripBookmark(
                id = id,
                destination = dest,
                title = title,
                category = category,
                subtitle = subtitle
            )
        }
        _uiState.update { it.copy(bookmarks = updated) }
        viewModelScope.launch {
            repository.saveBookmarks(updated)
        }
    }

    fun triggerSurpriseMe() {
        val current = _uiState.value.activeTripState
        if (!current.isActive || current.destination.isBlank()) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSurpriseLoading = true) }
            val result = repository.fetchSurprise(current.destination, current.interests)
            _uiState.update { it.copy(isSurpriseLoading = false, surprise = result) }
        }
    }

    fun clearPersonalization() {
        _uiState.value = DestinationPersonalizationUiState(
            popularDestinations = repository.popularDestinations
        )
        viewModelScope.launch {
            repository.saveActiveTripState(ActiveDestinationTripState())
        }
    }

    private suspend fun loadPersonalization(
        destination: String,
        interests: List<TravelInterest>,
        forceRefresh: Boolean = false
    ) {
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        val result = runCatching {
            kotlinx.coroutines.withTimeoutOrNull(14000L) {
                repository.fetchDestinationBundle(destination, interests, forceRefresh)
            }
        }
        val bundle = result.getOrNull()
        if (bundle != null) {
            _uiState.update { it.copy(isLoading = false, bundle = bundle) }
        } else {
            _uiState.update {
                it.copy(
                    isLoading = false,
                    errorMessage = result.exceptionOrNull()?.localizedMessage ?: "Could not load $destination."
                )
            }
        }
    }
}
