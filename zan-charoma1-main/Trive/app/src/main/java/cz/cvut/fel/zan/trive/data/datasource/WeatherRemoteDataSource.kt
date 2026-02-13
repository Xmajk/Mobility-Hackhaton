package cz.cvut.fel.zan.trive.data.datasource

import cz.cvut.fel.zan.trive.data.remote.WeatherWebApi
import cz.cvut.fel.zan.trive.data.repository.ApiCallResult
import java.io.IOException

class WeatherRemoteDataSource (
    private val weatherWebApi: WeatherWebApi,
){
    suspend fun getTemperature(latitude: Double, longitude: Double): ApiCallResult<Double> {
        val response = weatherWebApi.getTemperature(latitude, longitude);
        return if (response.isSuccessful) {
            response.body()?.let { weather ->
                val temperature = weather.current.temperature
                ApiCallResult.Success(temperature)
            } ?: ApiCallResult.Error(IOException("WeatherJson is null"))
        } else {
            ApiCallResult.Error(IOException("Failed to get temperature from web"))
        }
    }
}