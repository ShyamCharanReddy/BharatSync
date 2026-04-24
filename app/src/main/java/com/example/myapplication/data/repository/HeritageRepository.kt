package com.example.myapplication.data.repository

import com.example.myapplication.data.local.HeritageSiteDao
import com.example.myapplication.data.model.HeritageSite
import com.example.myapplication.data.remote.OverpassApi
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repository for Heritage Sites.
 * Strategy:
 *   1. Pre-seeds well-known gems so the map is NEVER empty on first launch.
 *   2. Fetches from OpenStreetMap only if the cache is older than 7 days.
 *   3. Uses a focused, quality-filtered query (max 50) to avoid slow full-India scans.
 */
@Singleton
class HeritageRepository @Inject constructor(
    private val overpassApi: OverpassApi,
    private val heritageSiteDao: HeritageSiteDao
) {
    companion object {
        private const val CACHE_TTL_MS = 7 * 24 * 60 * 60 * 1000L // 7 days

        // Track the last network fetch time (in-memory, reset on app restart is fine)
        private var lastFetchTime = 0L

        /**
         * Focused Overpass QL query — only fetches UNESCO/protected heritage nodes
         * that have a name AND a wikidata/heritage tag. This keeps results tight (<50).
         * Timeout reduced to 15s to fail fast rather than hang.
         */
        private val INDIA_GEMS_QUERY = """
            [out:json][timeout:15];
            (
              node["historic"~"monument|fort|castle|ruins|archaeological_site|tomb"]
                ["name"]["heritage"="1"]
                (8.06,68.11,37.10,97.41);
              node["historic"~"monument|fort|castle"]
                ["name"]["wikidata"]
                (8.06,68.11,37.10,97.41);
            );
            out body 50;
        """.trimIndent()

        /** 15 curated Indian heritage gems — seeded instantly with zero network calls. */
        private val SEED_SITES = listOf(
            HeritageSite("seed_1", "Taj Mahal", 27.1751, 78.0421,
                "An ivory-white marble mausoleum built by Mughal Emperor Shah Jahan.", "Taj Mahotsav", ""),
            HeritageSite("seed_2", "Hawa Mahal", 26.9239, 75.8267,
                "Palace of Winds — 953-windowed sandstone palace in Jaipur.", "Teej Festival", ""),
            HeritageSite("seed_3", "Qutub Minar", 28.5245, 77.1855,
                "UNESCO World Heritage minaret in Delhi, built in 1193 AD.", null, ""),
            HeritageSite("seed_4", "Ajanta Caves", 20.5519, 75.7033,
                "Rock-cut Buddhist cave monuments dating from the 2nd century BCE.", null, ""),
            HeritageSite("seed_5", "Hampi Ruins", 15.3350, 76.4600,
                "UNESCO site — ancient capital of the Vijayanagara Empire.", "Hampi Utsav", ""),
            HeritageSite("seed_6", "Khajuraho Temples", 24.8318, 79.9199,
                "Hindu & Jain temples famed for Nagara-style architecture and sculptures.", null, ""),
            HeritageSite("seed_7", "Ellora Caves", 20.0268, 75.1793,
                "Rock-cut cave temples representing Buddhist, Hindu and Jain traditions.", null, ""),
            HeritageSite("seed_8", "Fatehpur Sikri", 27.0945, 77.6659,
                "Abandoned Mughal imperial city built by Emperor Akbar in 1571.", null, ""),
            HeritageSite("seed_9", "Konark Sun Temple", 19.8876, 86.0945,
                "13th-century Sun Temple designed as a colossal chariot for the Sun God.", "Konark Dance Festival", ""),
            HeritageSite("seed_10", "Mehrangarh Fort", 26.2979, 73.0185,
                "One of India's largest forts, overlooking the Blue City of Jodhpur.", null, ""),
            HeritageSite("seed_11", "Golconda Fort", 17.3833, 78.4011,
                "Former capital of the Qutb Shahi dynasty, historically famous for diamonds.", null, ""),
            HeritageSite("seed_12", "Mahabodhi Temple", 24.6961, 84.9914,
                "UNESCO World Heritage site — where Siddhartha attained enlightenment.", "Buddha Purnima", ""),
            HeritageSite("seed_13", "Amer Fort", 26.9855, 75.8513,
                "Majestic 16th-century Rajput fort overlooking Maota Lake, Jaipur.", "Gangaur Festival", ""),
            HeritageSite("seed_14", "Virupaksha Temple", 15.3356, 76.4620,
                "Functioning temple dedicated to Lord Shiva at Hampi since the 7th century.", null, ""),
            HeritageSite("seed_15", "Nalanda University Ruins", 25.1355, 85.4438,
                "Ancient seat of learning — one of the great universities of the ancient world.", null, "")
        )
    }

    fun getHiddenGems(): Flow<List<HeritageSite>> = heritageSiteDao.getAllSites()

    /**
     * Call once per session: seeds built-in data immediately, then
     * refreshes from OpenStreetMap only if the cache is older than 7 days.
     */
    suspend fun refreshFromNetwork() {
        // Step 1: Seed known gems instantly so the map is never blank
        heritageSiteDao.insertSeedsIfEmpty(SEED_SITES)

        // Step 2: Skip network if cache is fresh
        val now = System.currentTimeMillis()
        if (now - lastFetchTime < CACHE_TTL_MS) return

        // Step 3: Try to fetch higher-quality OSM data in background
        try {
            val response = overpassApi.fetchHiddenGems(INDIA_GEMS_QUERY)
            val osmSites = response.elements
                .filter { it.lat != 0.0 && it.lon != 0.0 }
                .filter { it.tags["name"] != null || it.tags["name:en"] != null }
                .map { it.toHeritageSite() }
                .distinctBy { it.name }

            if (osmSites.isNotEmpty()) {
                val merged = (SEED_SITES + osmSites).distinctBy { it.name }
                heritageSiteDao.clearAll()
                heritageSiteDao.insertAll(merged)
                lastFetchTime = now
            }
        } catch (e: Exception) {
            // Network failed — seeds are still visible on the map
            e.printStackTrace()
        }
    }
}
