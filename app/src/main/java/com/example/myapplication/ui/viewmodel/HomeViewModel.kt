package com.example.myapplication.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.model.HeritageSite
import com.example.myapplication.data.repository.HeritageRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val heritageRepository: HeritageRepository
) : ViewModel() {

    private val _gemOfTheDay = MutableStateFlow<HeritageSite?>(null)
    val gemOfTheDay: StateFlow<HeritageSite?> = _gemOfTheDay.asStateFlow()

    init {
        loadGem()
    }

    private fun loadGem() {
        viewModelScope.launch {
            heritageRepository.getHiddenGems()
                .collect { sites ->
                    if (sites.isNotEmpty()) {
                        // Pick a deterministic-but-daily gem (changes by day-of-year)
                        val dayIndex = java.util.Calendar.getInstance().get(java.util.Calendar.DAY_OF_YEAR)
                        _gemOfTheDay.value = sites[dayIndex % sites.size]
                    }
                }
        }
    }
}
