package com.example.myapplication.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.local.PassportDao
import com.example.myapplication.data.model.UserPassport
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PassportViewModel @Inject constructor(
    private val passportDao: PassportDao,
    private val firebaseAuth: FirebaseAuth
) : ViewModel() {

    private val userId: String
        get() = firebaseAuth.currentUser?.uid ?: "guest"

    val passport: StateFlow<UserPassport?> = passportDao
        .getUserPassport(userId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    init {
        ensurePassportExists()
    }

    private fun ensurePassportExists() {
        viewModelScope.launch {
            val existing = passportDao.getUserPassport(userId)
            // Insert a default passport if none exists
            passportDao.insertOrUpdatePassport(
                UserPassport(
                    userId = userId,
                    accumulatedPoints = 0,
                    unlockedBadges = emptyList(),
                    visitedSitesCount = 0,
                    scanCount = 0,
                    lastSyncedTimestamp = System.currentTimeMillis()
                )
            )
        }
    }

    fun awardScanPoints() {
        viewModelScope.launch {
            passportDao.addPoints(userId, 50)
        }
    }

    fun recordSiteVisit(siteName: String) {
        viewModelScope.launch {
            val current = passport.value ?: return@launch
            val badgeId = siteName.replace(" ", "_") + "_Explorer"
            val updatedBadges = (current.unlockedBadges + badgeId).distinct()
            passportDao.insertOrUpdatePassport(
                current.copy(
                    accumulatedPoints = current.accumulatedPoints + 100,
                    unlockedBadges = updatedBadges,
                    visitedSitesCount = current.visitedSitesCount + 1,
                    lastSyncedTimestamp = System.currentTimeMillis()
                )
            )
        }
    }
}
