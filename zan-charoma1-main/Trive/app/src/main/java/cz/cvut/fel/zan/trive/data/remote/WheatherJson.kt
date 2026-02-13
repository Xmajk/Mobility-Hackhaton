package cz.cvut.fel.zan.trive.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class WeatherJson(
    @SerialName("latitude") val latitude: Double,
    @SerialName("longitude") val longitude: Double,
    @SerialName("generationtime_ms") val generationTimeMs: Double,
    @SerialName("utc_offset_seconds") val utcOffsetSeconds: Long,
    @SerialName("timezone") val timezone: String,
    @SerialName("timezone_abbreviation") val timezoneAbbreviation: String,
    @SerialName("elevation") val elevation: Double,
    @SerialName("current_units") val currentUnits: CurrentUnits,
    @SerialName("current") val current: CurrentTemperature,
)

@Serializable
data class CurrentUnits(
    @SerialName("time") val time: String,
    @SerialName("interval") val interval: String,
    @SerialName("temperature_2m") val temperature: String,
)

@Serializable
data class CurrentTemperature(
    @SerialName("time") val time: String,
    @SerialName("interval") val interval: Int,
    @SerialName("temperature_2m") val temperature: Double,
)