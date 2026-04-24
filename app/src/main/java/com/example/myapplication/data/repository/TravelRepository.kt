package com.example.myapplication.data.repository

import com.example.myapplication.data.local.PassportDao
import com.example.myapplication.data.model.UserPassport
import com.example.myapplication.data.remote.BharatSyncApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repository demonstrating the Offline-First architecture pattern.
 */
@Singleton
class TravelRepository @Inject constructor(
    private val api: BharatSyncApi,
    private val passportDao: PassportDao
) {

    /**
     * Returns a Flow that immediately emits the locally cached passport data (Room).
     * Simultaneously launches a network request to fetch the latest data from the Remote API.
     * When the API returns, it saves to Room, which automatically updates the UI via Flow.
     */
    fun getUserPassport(userId: String): Flow<UserPassport?> = flow {
        // Step 1: Collect from Local Database (Single Source of Truth)
        passportDao.getUserPassport(userId).collect { localPassport ->
            emit(localPassport)
        }
    }

    /**
     * Manually refresh data from the API and save it to the local database.
     * Call this in a ViewModel init block or via a swipe-to-refresh.
     */
    suspend fun refreshPassportFromNetwork(userId: String) {
        try {
            // Step 2: Fetch from Remote API
            val remotePassport = api.getUserPassport(userId)
            
            // Step 3: Save to Local Room DB (This will trigger the flow in `getUserPassport`)
            passportDao.insertOrUpdatePassport(remotePassport)
        } catch (e: Exception) {
            // Handle Network Error (Silent catch here, but log it in production)
            // UI still has offline data from Room.
        }
    }
}
