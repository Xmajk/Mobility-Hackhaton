package cz.cvut.fel.zan.trive.data.db

import androidx.annotation.DrawableRes
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "country")
data class CountryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val continent: Continent,
    @DrawableRes val imageId: Int,
    // Visited/To Visit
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
