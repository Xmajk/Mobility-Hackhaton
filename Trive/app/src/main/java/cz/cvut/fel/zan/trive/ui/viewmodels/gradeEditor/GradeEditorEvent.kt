package cz.cvut.fel.zan.trive.ui.viewmodels.gradeEditor

sealed class GradeEditorEvent {
    data class PopDensityChanged(val newPopDensity: String): GradeEditorEvent();
    data class PopDensityImporChanged(val newPopDensityImpor: String): GradeEditorEvent();
    data class SafetyChanged(val newSafety: String): GradeEditorEvent();
    data class SafetyImporChanged(val newSafetyImpor: String): GradeEditorEvent();
    data class FoodPriceChanged(val newFoodPrice: String): GradeEditorEvent();
    data class FoodPriceImporChanged(val newFoodPriceImpor: String): GradeEditorEvent();
    data class KnowEnglishChanged(val newKnowEnglish: String): GradeEditorEvent();
    data class KnowEnglishImporChanged(val newKnowEnglishImpor: String): GradeEditorEvent();
    data class SafeWaterChanged(val newSafeWater: String): GradeEditorEvent();
    data class SafeWaterImporChanged(val newSafeWaterImpor: String): GradeEditorEvent();
}