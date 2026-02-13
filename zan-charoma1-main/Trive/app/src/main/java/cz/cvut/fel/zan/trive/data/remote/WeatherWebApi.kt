package cz.cvut.fel.zan.trive.data.remote

import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.Path
import retrofit2.http.Query

private const val BASE_URL = "https://api.open-meteo.com/v1/";

val json = Json {
    ignoreUnknownKeys = true
}

private val retrofit = Retrofit.Builder()
    .baseUrl(BASE_URL)
    .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
    .build()

interface WeatherWebApi {

    @GET("forecast")
    suspend fun getTemperature(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("current") current: String = "temperature_2m",
    ) : Response<WeatherJson>;


    companion object {
        @Volatile
        private var INSTANCE: WeatherWebApi? = null

        fun getWeatherApiService(): WeatherWebApi {
            return INSTANCE ?: synchronized(this) {
                val instance = retrofit.create(WeatherWebApi::class.java)
                INSTANCE = instance
                instance
            }
        }
    }

}