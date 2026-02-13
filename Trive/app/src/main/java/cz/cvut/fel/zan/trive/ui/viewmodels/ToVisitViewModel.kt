package cz.cvut.fel.zan.trive.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cz.cvut.fel.zan.trive.AppContainer
import cz.cvut.fel.zan.trive.data.datasource.CountryDbDataSource
import cz.cvut.fel.zan.trive.data.local.Country
import cz.cvut.fel.zan.trive.data.repository.CountryRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ToVisitViewModel : ViewModel() {
    private val countryRepository = CountryRepository(
        countryDbDataSource = CountryDbDataSource(
            countryDao = AppContainer.countryDb.countryDao()
        ),
        null,
    )

    var countryList: StateFlow<List<Country>> = countryRepository.getToVisit().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = emptyList(),
    )

    fun removeToVisit(id: Int){
        viewModelScope.launch {
            countryRepository.removeToVisit(id);
        }
    }

    fun addVisited(id: Int){
        viewModelScope.launch{
            countryRepository.addVisited(id);
        }
    }

    fun visitedAllToVisit(){
        viewModelScope.launch{
            countryRepository.visitedAllToVisit();
        }
    }
}