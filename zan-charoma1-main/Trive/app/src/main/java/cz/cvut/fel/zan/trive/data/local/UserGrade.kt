package cz.cvut.fel.zan.trive.data.local

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

@Parcelize
@Serializable
data class UserGrade (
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
) : Parcelable