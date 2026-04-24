package com.example.myapplication.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.model.HeritageSite
import com.example.myapplication.data.repository.HeritageRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * UI state for the Hidden Gems Map screen.
 */
data class MapUiState(
    val isLoading: Boolean = false,
    val sites: List<HeritageSite> = emptyList(),
    val error: String? = null
)

@HiltViewModel
class MapViewModel @Inject constructor(
    private val heritageRepository: HeritageRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(MapUiState(isLoading = true))
    val uiState: StateFlow<MapUiState> = _uiState.asStateFlow()

    // Keep for backward compatibility with AppNavigation
    val heritageSites: StateFlow<List<HeritageSite>> get() = MutableStateFlow(_uiState.value.sites)

    init {
        observeSites()
        refreshSites()
    }

    /**
     * Observe local Room cache — updates UI reactively whenever DB changes.
     */
    private fun observeSites() {
        viewModelScope.launch {
            heritageRepository.getHiddenGems().collect { sites ->
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    sites = sites,
                    error = if (sites.isEmpty() && _uiState.value.error == null) null else _uiState.value.error
                )
            }
        }
    }

    /**
     * Refresh from OpenStreetMap Overpass API.
     * Called on init and can be triggered by user via pull-to-refresh.
     */
    fun refreshSites() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            try {
                heritageRepository.refreshFromNetwork()
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Could not load fresh data. Showing cached results."
                )
            }
        }
    }
}
