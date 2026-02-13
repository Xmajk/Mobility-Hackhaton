package cz.cvut.fel.zan.trive.data.local

class IndicatorValues {
    companion object {
        const val MIN_DENSITY: Double = 0.14;
        const val MAX_DENSITY: Double = 21946.0;
        const val DIFF_DENSITY: Double = MAX_DENSITY - MIN_DENSITY;

        const val MIN_SAFETY: Double = 1.112;
        const val MAX_SAFETY: Double = 3.397;
        const val DIFF_SAFETY: Double = MAX_SAFETY - MIN_SAFETY;

        const val MIN_FOOD: Double = 16.4;
        const val MAX_FOOD: Double = 143.6;
        const val DIFF_FOOD: Double = MAX_FOOD - MIN_FOOD;

        const val MIN_ENGLISH: Double = 385.0;
        const val MAX_ENGLISH: Double = 800.0;
        const val DIFF_ENGLISH: Double = MAX_ENGLISH - MIN_ENGLISH;

        const val MIN_WATER: Double = 4.5;
        const val MAX_WATER: Double = 100.0;
        const val DIFF_WATER: Double = MAX_WATER - MIN_WATER;
    }
}