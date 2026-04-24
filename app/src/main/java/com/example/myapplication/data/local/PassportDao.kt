package com.example.myapplication.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.myapplication.data.model.UserPassport
import kotlinx.coroutines.flow.Flow

@Dao
interface PassportDao {

    @Query("SELECT * FROM user_passport WHERE userId = :userId LIMIT 1")
    fun getUserPassport(userId: String): Flow<UserPassport?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdatePassport(passport: UserPassport)

    @Query("UPDATE user_passport SET accumulatedPoints = accumulatedPoints + :points WHERE userId = :userId")
    suspend fun addPoints(userId: String, points: Int)
}
