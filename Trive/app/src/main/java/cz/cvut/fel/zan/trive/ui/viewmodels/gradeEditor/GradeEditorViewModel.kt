package cz.cvut.fel.zan.trive.ui.viewmodels.gradeEditor

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import cz.cvut.fel.zan.trive.AppContainer
import cz.cvut.fel.zan.trive.data.datasource.CountryDbDataSource
import cz.cvut.fel.zan.trive.data.local.IndicatorValues
import cz.cvut.fel.zan.trive.data.datasource.toUserGradeUiState
import cz.cvut.fel.zan.trive.data.local.Country
import cz.cvut.fel.zan.trive.data.local.UserGrade
import cz.cvut.fel.zan.trive.data.local.countries
import cz.cvut.fel.zan.trive.data.repository.CountryRepository
import cz.cvut.fel.zan.trive.ui.navigation.Routes
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlin.math.abs

class GradeEditorViewModel(
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {
    private val route : Routes.GradeEditor = savedStateHandle.toRoute();

    private val _userGrade = MutableStateFlow(
        UserGradeUiState("0", "0", "0",
            "0", "0", "0", "0",
            "0", "0", "0")
    );

    val userGrade = _userGrade.asStateFlow();

    private val countryRepositoryG = CountryRepository(
        countryDbDataSource = CountryDbDataSource(
            countryDao = AppContainer.countryDb.countryDao()
        ),
        null,
    )

    private val _remainingTime = MutableStateFlow(route.remainingTime);
    val remainingTime = _remainingTime.asStateFlow();

    init {
        viewModelScope.launch {
            try {
                _userGrade.value = countryRepositoryG.getUserGrade().first().toUserGradeUiState();
                doCountdown();
            } catch (e: NullPointerException){
                _userGrade.value =UserGradeUiState("0", "0", "0",
                    "0", "0", "0", "0",
                    "0", "0", "0");
            }
        }
    }

    private suspend fun doCountdown() {
        while (_remainingTime.value > 0){
            delay(1000L)
            _remainingTime.value -= 1
        }
    }

    fun onGradeEvent(event: GradeEditorEvent): Unit{
        when(event) {
            is GradeEditorEvent.PopDensityChanged -> {
                _userGrade.value = _userGrade.value.copy(
                    popDensity = event.newPopDensity
                );
            }
            is GradeEditorEvent.PopDensityImporChanged -> {
                _userGrade.value = _userGrade.value.copy(
                    popDensityImpor = event.newPopDensityImpor
                );
            }
            is GradeEditorEvent.SafetyChanged -> {
                _userGrade.value = _userGrade.value.copy(
                    safety = event.newSafety
                );
            }
            is GradeEditorEvent.SafetyImporChanged -> {
                _userGrade.value = _userGrade.value.copy(
                    safetyImpor = event.newSafetyImpor
                );
            }

            is GradeEditorEvent.FoodPriceChanged -> {
                _userGrade.value = _userGrade.value.copy(
                    foodPrice = event.newFoodPrice
                );
            }
            is GradeEditorEvent.FoodPriceImporChanged -> {
                _userGrade.value = _userGrade.value.copy(
                    foodPriceImpor = event.newFoodPriceImpor
                );
            }
            is GradeEditorEvent.KnowEnglishChanged -> {
                _userGrade.value = _userGrade.value.copy(
                    knowEnglish = event.newKnowEnglish
                );
            }
            is GradeEditorEvent.KnowEnglishImporChanged -> {
                _userGrade.value = _userGrade.value.copy(
                    knowEnglishImpor = event.newKnowEnglishImpor
                );
            }
            is GradeEditorEvent.SafeWaterChanged -> {
                _userGrade.value = _userGrade.value.copy(
                    safeWater = event.newSafeWater
                );
            }
            is GradeEditorEvent.SafeWaterImporChanged -> {
                _userGrade.value = _userGrade.value.copy(
                    safeWaterImpor = event.newSafeWaterImpor
                );
            }

        }
    }

    suspend fun saveUserGrade(userGrade: UserGradeUiState): UserGrade {
        val toSaveUG: UserGrade = UserGrade(
            popDensity = convertToGrade(userGrade.popDensity),
            popDensityImpor = convertToGrade(userGrade.popDensityImpor),
            safety = convertToGrade(userGrade.safety),
            safetyImpor = convertToGrade(userGrade.safetyImpor),
            foodPrice = convertToGrade(userGrade.foodPrice),
            foodPriceImpor = convertToGrade(userGrade.foodPriceImpor),
            knowEnglish = convertToGrade(userGrade.knowEnglish),
            knowEnglishImpor = convertToGrade(userGrade.knowEnglishImpor),
            safeWater = convertToGrade(userGrade.safeWater),
            safeWaterImpor = convertToGrade(userGrade.safeWaterImpor),
        );
        calculateAndSaveScore(toSaveUG);
        return toSaveUG;
    }

    private fun convertToGrade(value: String): Int {
        val tmpInt: Int = value.toIntOrNull() ?: 0;
        return if (tmpInt > 100){
            100;
        } else if (tmpInt < 0){
            0;
        } else {
            tmpInt;
        }
    }

    private fun calculateIndicator(grade: Int, gradeWeight: Int, value: Double, max: Double, min: Double, dif: Double,): Double {
        return (1 - abs(((grade / 100) * dif + min - value) / dif)) * gradeWeight;
    }

    private suspend fun calculateAndSaveScore(userGrade: UserGrade){
        var score: Double;
        val sumGradeWeights: Int = userGrade.popDensityImpor + userGrade.safetyImpor +
                              userGrade.foodPriceImpor + userGrade.knowEnglishImpor +
                              userGrade.safeWaterImpor;
        if (sumGradeWeights == 0){
            setScoreToZero();
            return;
        }
            countryRepositoryG.insertUserGrade(userGrade);
            for (country: Country in countries) {
                score = 0.0;
                score += calculateIndicator(
                    userGrade.popDensity, userGrade.popDensityImpor,
                    country.popDensity, IndicatorValues.MAX_DENSITY,
                    IndicatorValues.MIN_DENSITY, IndicatorValues.DIFF_DENSITY
                );
                score += calculateIndicator(
                    (100 - userGrade.safety), userGrade.safetyImpor,
                    country.safety, IndicatorValues.MAX_SAFETY,
                    IndicatorValues.MIN_SAFETY, IndicatorValues.DIFF_SAFETY
                );
                score += calculateIndicator(
                    userGrade.foodPrice, userGrade.foodPriceImpor,
                    country.foodPrice, IndicatorValues.MAX_FOOD,
                    IndicatorValues.MIN_FOOD, IndicatorValues.DIFF_FOOD
                );
                score += calculateIndicator(
                    userGrade.knowEnglish, userGrade.knowEnglishImpor,
                    country.knowEnglish, IndicatorValues.MAX_ENGLISH,
                    IndicatorValues.MIN_ENGLISH, IndicatorValues.DIFF_ENGLISH
                );
                score += calculateIndicator(
                    userGrade.safeWater, userGrade.safeWaterImpor,
                    country.safeWater, IndicatorValues.MAX_WATER,
                    IndicatorValues.MIN_WATER, IndicatorValues.DIFF_WATER
                );
                score /= sumGradeWeights;
                score *= 100;
                countryRepositoryG.setScore(country.id, score);
            }
    }

    private fun setScoreToZero() {
        viewModelScope.launch {
            countryRepositoryG.setScoreToZero();
        }
    }
}