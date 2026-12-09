package com.sportspot.app.core.model

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonNamingStrategy
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class RecommendationDecodingTest {

    // Same settings as the app's network Json.
    private val json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
        namingStrategy = JsonNamingStrategy.SnakeCase
    }

    @Test
    fun `decodes a reason with its sport`() {
        val value = json.decodeFromString(Recommendation.serializer(), """{"reason":"your_sport","sport":"padel"}""")
        assertEquals(Recommendation(RecommendationReason.YOUR_SPORT, Sport.PADEL), value)
    }

    @Test
    fun `reasons from newer servers decode as null instead of failing`() {
        val value = json.decodeFromString(Recommendation.serializer(), """{"reason":"friends_play_here","sport":null}""")
        assertNull(value.reason)
    }
}
