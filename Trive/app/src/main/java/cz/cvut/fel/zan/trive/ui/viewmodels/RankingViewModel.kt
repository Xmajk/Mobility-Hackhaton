package cz.cvut.fel.zan.trive.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cz.cvut.fel.zan.trive.AppContainer
import cz.cvut.fel.zan.trive.data.datasource.CountryDbDataSource
import cz.cvut.fel.zan.trive.data.db.Continent
import cz.cvut.fel.zan.trive.data.local.Country
import cz.cvut.fel.zan.trive.data.local.countries
import cz.cvut.fel.zan.trive.data.repository.CountryRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class RankingViewModel : ViewModel() {
    private var filter: Continent = Continent.NONE;

    private val countryRepository = CountryRepository(
        countryDbDataSource = CountryDbDataSource(
            countryDao = AppContainer.countryDb.countryDao()
        ),
        null,
    )

    private val _countryList: MutableStateFlow<List<Country>> = MutableStateFlow(emptyList());
    val countryList = _countryList.asStateFlow();

    init {
        viewModelScope.launch {
            try {
                _countryList.value = countryRepository.getAllCountries().first();
                if (_countryList.value.isEmpty()){
                    initInsertCountries();
                }
            } catch (e: NullPointerException){
                initInsertCountries();
            }
        }
    }

    private suspend fun initInsertCountries(){
        countryRepository.insertCountries(countries);
        try {
            _countryList.value = countryRepository.getAllCountries().first();
        } catch (e: NullPointerException){
            _countryList.value = countries;
        }
    }

    fun downloadCountries() {
        viewModelScope.launch {
            countryRepository.insertCountries(countries);
        }
    }

    fun getAllCountries(){
        filter = Continent.NONE;
        ///*
        viewModelScope.launch {
            _countryList.value = countryRepository.getAllCountries().first();
        }
    }

    fun filterByContinent(continent: Continent){
        filter = continent;
        viewModelScope.launch {
            _countryList.value = countryRepository.getCountriesByContinent(continent).first();
        }
    }

    fun addToVisit(id: Int){
        viewModelScope.launch {
            countryRepository.addToVisit(id);
        }
        if (filter == Continent.NONE){
            viewModelScope.launch {
                _countryList.value = countryRepository.getAllCountries().first();
            }
        } else {
            viewModelScope.launch {
                _countryList.value = countryRepository.getCountriesByContinent(filter).first();
            }
        }
    }
}