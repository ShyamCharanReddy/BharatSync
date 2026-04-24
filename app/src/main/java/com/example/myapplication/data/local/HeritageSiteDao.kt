package com.example.myapplication.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.myapplication.data.model.HeritageSite
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for caching Heritage Sites fetched from OpenStreetMap.
 */
@Dao
interface HeritageSiteDao {

    @Query("SELECT * FROM heritage_sites")
    fun getAllSites(): Flow<List<HeritageSite>>

    @Query("SELECT COUNT(*) FROM heritage_sites")
    suspend fun getCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(sites: List<HeritageSite>)

    @Query("DELETE FROM heritage_sites")
    suspend fun clearAll()

    /**
     * Inserts seed data only if the table is currently empty.
     * This ensures immediate map content on first launch with no network call.
     */
    @Transaction
    suspend fun insertSeedsIfEmpty(seeds: List<HeritageSite>) {
        if (getCount() == 0) {
            insertAll(seeds)
        }
    }
}
