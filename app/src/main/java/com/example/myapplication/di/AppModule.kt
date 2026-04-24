package com.example.myapplication.di

import android.content.Context
import androidx.room.Room
import com.example.myapplication.data.local.AppDatabase
import com.example.myapplication.data.local.HeritageSiteDao
import com.example.myapplication.data.local.PassportDao
import com.example.myapplication.data.remote.BharatSyncApi
import com.example.myapplication.data.remote.OverpassApi
import com.example.myapplication.BuildConfig
import com.example.myapplication.data.remote.GroqApi
import com.google.firebase.auth.FirebaseAuth
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton


@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "bharatsync_db"
        )
        .fallbackToDestructiveMigration() // Safe for dev; use migrations in production
        .build()
    }

    @Provides
    @Singleton
    fun providePassportDao(database: AppDatabase): PassportDao {
        return database.passportDao()
    }

    @Provides
    @Singleton
    fun provideHeritageSiteDao(database: AppDatabase): HeritageSiteDao {
        return database.heritageSiteDao()
    }

    // --- BharatSync internal API (kept for other features) ---
    @Provides
    @Singleton
    fun provideBharatSyncApi(): BharatSyncApi {
        return Retrofit.Builder()
            .baseUrl("https://api.bharatsync.com/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(BharatSyncApi::class.java)
    }

    // --- OpenStreetMap Overpass API (free, no key needed) ---
    @Provides
    @Singleton
    fun provideOverpassApi(): OverpassApi {
        return Retrofit.Builder()
            .baseUrl("https://overpass-api.de/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(OverpassApi::class.java)
    }

    @Provides
    @Singleton
    fun provideGroqApi(): GroqApi {
        return Retrofit.Builder()
            .baseUrl("https://api.groq.com/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(GroqApi::class.java)
    }

    @Provides
    @Singleton
    fun provideFirebaseAuth(): FirebaseAuth = FirebaseAuth.getInstance()
}
