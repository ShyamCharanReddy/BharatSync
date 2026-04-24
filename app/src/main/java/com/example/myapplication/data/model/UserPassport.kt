package com.example.myapplication.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entity for tracking the user's gamified progress offline.
 * This represents the "Digital Heritage Passport".
 */
@Entity(tableName = "user_passport")
data class UserPassport(
    @PrimaryKey val userId: String,
    val accumulatedPoints: Int,
    val unlockedBadges: List<String>, // Example: ["Taj_Mahal_Explorer", "Kanjeevaram_Scan"]
    val visitedSitesCount: Int,
    val scanCount: Int,
    val lastSyncedTimestamp: Long
)
