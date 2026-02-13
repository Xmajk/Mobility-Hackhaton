package cz.cvut.fel.zan.trive.data.local

import androidx.annotation.DrawableRes
import cz.cvut.fel.zan.trive.data.db.Continent

data class Country(
    val id: Int = 0,
    val name: String,
    val continent: Continent,
    @DrawableRes val imageId: Int,
    val visited: Boolean = false,
    val toVisit: Boolean = false,

    val score: Double = 0.0,
    //Indicators:
    val popDensity: Double,
    val safety: Double,
    val foodPrice: Double,
    val knowEnglish: Double,
    val safeWater: Double,
)
