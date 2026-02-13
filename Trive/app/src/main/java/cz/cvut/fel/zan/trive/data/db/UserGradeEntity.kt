package cz.cvut.fel.zan.trive.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "userGrade")
data class UserGradeEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val popDensity: Int,
    val popDensityImpor: Int,
    val safety: Int,
    val safetyImpor: Int,
    val foodPrice: Int,
    val foodPriceImpor: Int,
    val knowEnglish: Int,
    val knowEnglishImpor: Int,
    val safeWater: Int,
    val safeWaterImpor: Int,
)
