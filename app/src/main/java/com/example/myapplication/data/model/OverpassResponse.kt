package com.example.myapplication.data.model

import com.google.gson.annotations.SerializedName

/**
 * Response model for the OpenStreetMap Overpass API.
 * The API returns a list of "elements" which can be nodes (points) or other OSM types.
 */
data class OverpassResponse(
    val elements: List<OverpassElement> = emptyList()
)

data class OverpassElement(
    val id: Long = 0,
    val lat: Double = 0.0,
    val lon: Double = 0.0,
    val tags: Map<String, String> = emptyMap()
) {
    /**
     * Converts an Overpass API element into the app's HeritageSite model.
     */
    fun toHeritageSite(): HeritageSite {
        val name = tags["name"] ?: tags["name:en"] ?: "Unknown Site"
        val description = tags["description"]
            ?: tags["historic:description"]
            ?: tags["wikipedia"]
            ?: buildFallbackDescription(tags)
        val imageUrl = tags["image"]
            ?: tags["wikimedia_commons"]
            ?: ""

        return HeritageSite(
            id = id.toString(),
            name = name,
            latitude = lat,
            longitude = lon,
            historicalSignificance = description,
            relatedFestival = tags["event"] ?: tags["festival"],
            imageUrl = imageUrl
        )
    }

    private fun buildFallbackDescription(tags: Map<String, String>): String {
        val type = tags["historic"] ?: tags["tourism"] ?: tags["amenity"] ?: "site"
        val operator = tags["operator"]
        val heritage = tags["heritage:operator"]
        return buildString {
            append("A historic $type")
            if (operator != null) append(" operated by $operator")
            if (heritage != null) append(". Heritage: $heritage")
            append(".")
        }
    }
}
