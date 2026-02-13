package cz.cvut.fel.zan.trive.ui.viewmodels.gradeEditor

import cz.cvut.fel.zan.trive.data.local.UserGrade

data class UserGradeUiState(
    val popDensity: String,
    val popDensityImpor: String,
    val safety: String,
    val safetyImpor: String,
    val foodPrice: String,
    val foodPriceImpor: String,
    val knowEnglish: String,
    val knowEnglishImpor: String,
    val safeWater: String,
    val safeWaterImpor: String,
) {
    constructor(userGrade: UserGrade) :this(
        popDensity = userGrade.popDensity.toString(),
        popDensityImpor = userGrade.popDensityImpor.toString(),
        safety = userGrade.safety.toString(),
        safetyImpor = userGrade.safetyImpor.toString(),
        foodPrice = userGrade.foodPrice.toString(),
        foodPriceImpor = userGrade.foodPriceImpor.toString(),
        knowEnglish = userGrade.knowEnglish.toString(),
        knowEnglishImpor = userGrade.knowEnglishImpor.toString(),
        safeWater = userGrade.safeWater.toString(),
        safeWaterImpor = userGrade.safeWaterImpor.toString(),
        )
}
