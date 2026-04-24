package com.example.myapplication.data.remote

import com.example.myapplication.data.model.OverpassResponse
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * Retrofit interface for the OpenStreetMap Overpass API.
 * Base URL: https://overpass-api.de/
 *
 * This API is completely free with no API key or billing required.
 */
interface OverpassApi {

    /**
     * Fetches points of interest (hidden gems) near a given location using an
     * Overpass QL query encoded as a URL parameter.
     *
     * Example query to find historic sites in India:
     *   [out:json][timeout:25];
     *   node["historic"~"monument|castle|archaeological_site|ruins|fort"]
     *     (8.06,68.11,37.10,97.41);
     *   out body;
     *
     * @param data The Overpass QL query string.
     */
    @GET("api/interpreter")
    suspend fun fetchHiddenGems(@Query("data") data: String): OverpassResponse
}
