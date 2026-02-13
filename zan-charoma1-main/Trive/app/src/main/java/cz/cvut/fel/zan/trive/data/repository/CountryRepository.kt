package cz.cvut.fel.zan.trive.data.repository

import cz.cvut.fel.zan.trive.data.datasource.CountryDbDataSource
import cz.cvut.fel.zan.trive.data.datasource.WeatherRemoteDataSource
import cz.cvut.fel.zan.trive.data.db.Continent
import cz.cvut.fel.zan.trive.data.local.City
import cz.cvut.fel.zan.trive.data.local.Country
import cz.cvut.fel.zan.trive.data.local.UserGrade
import kotlinx.coroutines.flow.Flow

class CountryRepository(
    private val countryDbDataSource: CountryDbDataSource,
    private val weatherRemoteDataSource: WeatherRemoteDataSource?,
) {
    suspend fun insertCountries(countries: List<Country>){
        countryDbDataSource.insertCountries(countries);
    }

    suspend fun insertUserGrade(userGrade: UserGrade){
        countryDbDataSource.insertUserGrade(userGrade);
    }

    fun getUserGrade(): Flow<UserGrade>{
        return countryDbDataSource.getUserGrade();
    }

    fun getAllCountries(): Flow<List<Country>> {
        return countryDbDataSource.getAllCountries();
    }

    fun getCountriesByContinent(continent: Continent): Flow<List<Country>> {
        return countryDbDataSource.getCountriesByContinent(continent);
    }

    fun getVisited(): Flow<List<Country>> {
        return countryDbDataSource.getVisited();
    }

    fun getToVisit(): Flow<List<Country>> {
        return countryDbDataSource.getToVisit();
    }

    suspend fun addVisited(id: Int){
        countryDbDataSource.addVisited(id);
    }

    suspend fun visitedAllToVisit(){
        countryDbDataSource.visitedAllToVisit();
    }

    suspend fun addToVisit(id: Int){
        countryDbDataSource.addToVisit(id);
    }

    suspend fun toVisitAllVisited(){
        countryDbDataSource.toVisitAllVisited();
    }

    suspend fun removeVisited(id: Int){
        countryDbDataSource.removeVisited(id);
    }

    suspend fun removeToVisit(id: Int){
        countryDbDataSource.removeToVisit(id);
    }

    suspend fun removeAllToVisit(){
        countryDbDataSource.removeAllToVisit();
    }

    suspend fun setScore(id: Int, score: Double){
        countryDbDataSource.setScore(id, score);
    }

    suspend fun setScoreToZero(){
        countryDbDataSource.setScoreToZero();
    }

    // City
    suspend fun insertCities(cities: List<City>){
        countryDbDataSource.insertCities(cities);
    }

    suspend fun downloadUpdateTemperature(id: Int, latitude: Double, longitude: Double) {
        if (weatherRemoteDataSource != null){
            val result = weatherRemoteDataSource.getTemperature(latitude, longitude);
            if (result is ApiCallResult.Success){
                countryDbDataSource.setTemperature(id, result.data);
            };
        }
    }

    fun getAllCities(): Flow<List<City>>{
        return countryDbDataSource.getAllCities();
    }

}