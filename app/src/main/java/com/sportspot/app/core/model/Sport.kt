package com.sportspot.app.core.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
enum class Sport(val apiValue: String) {
    @SerialName("football") FOOTBALL("football"),
    @SerialName("basketball") BASKETBALL("basketball"),
    @SerialName("tennis") TENNIS("tennis"),
    @SerialName("padel") PADEL("padel"),
    @SerialName("volleyball") VOLLEYBALL("volleyball"),
}

@Serializable
enum class Surface {
    @SerialName("natural_grass") NATURAL_GRASS,
    @SerialName("artificial_turf") ARTIFICIAL_TURF,
    @SerialName("clay") CLAY,
    @SerialName("hard") HARD,
    @SerialName("parquet") PARQUET,
    @SerialName("sand") SAND,
    @SerialName("synthetic") SYNTHETIC,
    @SerialName("other") OTHER,
}

@Serializable
enum class Amenity {
    @SerialName("parking") PARKING,
    @SerialName("showers") SHOWERS,
    @SerialName("changing_rooms") CHANGING_ROOMS,
    @SerialName("lockers") LOCKERS,
    @SerialName("cafe") CAFE,
    @SerialName("equipment_rental") EQUIPMENT_RENTAL,
    @SerialName("wifi") WIFI,
    @SerialName("accessible") ACCESSIBLE,
    @SerialName("first_aid") FIRST_AID,
}
