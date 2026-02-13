package cz.cvut.fel.zan.trive.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cz.cvut.fel.zan.trive.AppContainer
import cz.cvut.fel.zan.trive.data.datasource.CountryDbDataSource
import cz.cvut.fel.zan.trive.data.local.UserGrade
import cz.cvut.fel.zan.trive.data.repository.CountryRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class GradeViewModel(): ViewModel() {

    private val countryRepository = CountryRepository(
        countryDbDataSource = CountryDbDataSource(
            countryDao = AppContainer.countryDb.countryDao()
        ),
        null,
    )

    var userGrade: UserGrade = UserGrade(
        popDensity=0,
        popDensityImpor=0,
        safety=0,
        safetyImpor=0,
        foodPrice=0,
        foodPriceImpor=0,
        knowEnglish=0,
        knowEnglishImpor=0,
        safeWater=0,
        safeWaterImpor = 0,
    );

    init{
        viewModelScope.launch {
            try {
                userGrade = countryRepository.getUserGrade().first();
            } catch (e: NullPointerException){
                userGrade = UserGrade(
                    popDensity=0,
                    popDensityImpor=0,
                    safety=0,
                    safetyImpor=0,
                    foodPrice=0,
                    foodPriceImpor=0,
                    knowEnglish=0,
                    knowEnglishImpor=0,
                    safeWater=0,
                    safeWaterImpor = 0,
                );
            }
        }
    }

    fun notInitialized(userGrade: UserGrade): Boolean {
        if ((userGrade.popDensity == 0) && (userGrade.popDensityImpor == 0)
            && (userGrade.safety == 0) && (userGrade.safetyImpor == 0)
            && (userGrade.foodPrice == 0) && (userGrade.foodPriceImpor == 0)
            && (userGrade.knowEnglish == 0) && (userGrade.knowEnglishImpor == 0)
            && (userGrade.safeWater == 0) && (userGrade.safeWaterImpor == 0)){
            return true;
        } else {
            return false;
        }
    }
}