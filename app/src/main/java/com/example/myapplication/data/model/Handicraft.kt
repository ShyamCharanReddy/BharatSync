package com.example.myapplication.data.model

/**
 * Data model for local GI-tagged products in the Swadeshi Marketplace.
 */
data class Handicraft(
    val id: String,
    val name: String,
    val description: String,
    val giTag: String,
    val artisanId: String,
    val price: Double,
    val imageUrl: String,
    val isVerifiedSwadeshi: Boolean = true
)
