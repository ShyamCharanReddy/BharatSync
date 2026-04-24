package com.example.myapplication.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.domain.service.AiTravelService
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TravelViewModel @Inject constructor(
    private val aiTravelService: AiTravelService
) : ViewModel() {

    private val _itineraryState = MutableStateFlow<ItineraryUiState>(ItineraryUiState.Idle)
    val itineraryState: StateFlow<ItineraryUiState> = _itineraryState.asStateFlow()

    fun generateItinerary(location: String, interests: List<String>, days: Int) {
        viewModelScope.launch {
            _itineraryState.value = ItineraryUiState.Loading
            try {
                // Call the Gemini service
                val result = aiTravelService.generateItinerary(location, interests, days)
                _itineraryState.value = ItineraryUiState.Success(result)
            } catch (e: Exception) {
                _itineraryState.value = ItineraryUiState.Error(e.message ?: "Unknown error")
            }
        }
    }
}

sealed class ItineraryUiState {
    object Idle : ItineraryUiState()
    object Loading : ItineraryUiState()
    data class Success(val itinerary: String) : ItineraryUiState()
    data class Error(val message: String) : ItineraryUiState()
}
