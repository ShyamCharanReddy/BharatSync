package com.example.myapplication.data.remote

import com.example.myapplication.data.model.Handicraft
import com.example.myapplication.data.model.HeritageSite
import com.example.myapplication.data.model.UserPassport
import retrofit2.http.GET
import retrofit2.http.Path

interface BharatSyncApi {
    @GET("api/v1/market/handicrafts")
    suspend fun getHandicrafts(): List<Handicraft>

    @GET("api/v1/travel/heritage-sites")
    suspend fun getHeritageSites(): List<HeritageSite>

    @GET("api/v1/passport/{userId}")
    suspend fun getUserPassport(@Path("userId") userId: String): UserPassport
}
