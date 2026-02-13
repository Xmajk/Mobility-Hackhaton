package cz.cvut.fel.zan.trive.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cz.cvut.fel.zan.trive.AppContainer
import cz.cvut.fel.zan.trive.data.datasource.CountryDbDataSource
import cz.cvut.fel.zan.trive.data.datasource.WeatherRemoteDataSource
import cz.cvut.fel.zan.trive.data.local.City
import cz.cvut.fel.zan.trive.data.local.cities
import cz.cvut.fel.zan.trive.data.remote.WeatherWebApi
import cz.cvut.fel.zan.trive.data.repository.CountryRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class WeatherViewModel: ViewModel(){
    private val countryRepository = CountryRepository(
        countryDbDataSource = CountryDbDataSource(
            countryDao = AppContainer.countryDb.countryDao()
        ),
        weatherRemoteDataSource = WeatherRemoteDataSource(
            weatherWebApi = WeatherWebApi.getWeatherApiService()
        )
    )

    private val _citiesList: MutableStateFlow<List<City>> = MutableStateFlow(emptyList());
    val citiesList = _citiesList.asStateFlow();


    init {
        viewModelScope.launch {
            try {
                _citiesList.value = countryRepository.getAllCities().first();
                if (_citiesList.value.isEmpty()){
                    initInsertCities();
                }
            } catch (e: NullPointerException){
                initInsertCities();
            }

        }
    }

    private suspend fun initInsertCities(){
        countryRepository.insertCities(cities);
        try {
            _citiesList.value = countryRepository.getAllCities().first();
        } catch (e: NullPointerException){
            _citiesList.value = cities;
        }
    }

    fun downloadCitiesFromApi() {
        viewModelScope.launch{
            for (city in cities){
                countryRepository.downloadUpdateTemperature(city.id, city.latitude, city.longitude);
            }
            _citiesList.value = countryRepository.getAllCities().first();
        }
    }
}