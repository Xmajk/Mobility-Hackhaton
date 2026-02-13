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

class VisitedViewModel : ViewModel() {
    private val countryRepository = CountryRepository(
        countryDbDataSource = CountryDbDataSource(
            countryDao = AppContainer.countryDb.countryDao()
        ),
        null,
    )

    var countryList: StateFlow<List<Country>> = countryRepository.getVisited().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = emptyList(),
    )

    fun removeVisited(id: Int){
        viewModelScope.launch {
            countryRepository.removeVisited(id);
        }
    }

    fun addToVisit(id: Int){
        viewModelScope.launch{
            countryRepository.addToVisit(id);
        }
    }

    fun visitSelected(checked: BooleanArray){
        var i: Int = 0;
        for (check: Boolean in checked){
            if (check){
                addToVisit(i);
            }
            i++;
        }
    }
}