package com.sportspot.app.core.location

/**
 * The distances "near me" can search within. 10 km covers a city neighbourhood-to-centre trip by car
 * or public transport; people in rural areas widen it, people in a dense centre narrow it.
 */
object NearMeRadius {
    val OPTIONS_KM: List<Int> = listOf(2, 5, 10, 25, 50)
    const val DEFAULT_KM: Int = 10

    /** Any stored or received value outside the options falls back to the default. */
    fun sanitize(km: Int?): Int = km?.takeIf { it in OPTIONS_KM } ?: DEFAULT_KM

    /** The next larger option, or null when the radius is already the widest. */
    fun wider(km: Int): Int? = OPTIONS_KM.firstOrNull { it > km }
}
