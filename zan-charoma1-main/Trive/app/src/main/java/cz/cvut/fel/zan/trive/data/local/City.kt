package cz.cvut.fel.zan.trive.data.local

import androidx.annotation.DrawableRes

data class City(
    val id: Int = 0,
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val temperature: Double,
    @DrawableRes val imageId: Int,
)