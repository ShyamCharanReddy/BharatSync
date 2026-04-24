package com.example.myapplication.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Data model for Hidden Gems and Heritage Sites to show on the Map.
 * Cached locally for offline access.
 */
@Entity(tableName = "heritage_sites")
data class HeritageSite(
    @PrimaryKey val id: String,
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val historicalSignificance: String,
    val relatedFestival: String?,
    val imageUrl: String
)
