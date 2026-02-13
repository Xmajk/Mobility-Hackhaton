package cz.cvut.fel.zan.trive.ui.navigation

import kotlinx.serialization.Serializable

@Serializable
sealed class Routes(val route: String){
    @Serializable
    data object Grade: Routes("Grade")
    @Serializable
    data class GradeEditor(
        val remainingTime: Int,
    ): Routes("GradeEditor")
    @Serializable
    data object Ranking: Routes("Ranking")
    @Serializable
    data object SetTimer: Routes("SetTimer")
    @Serializable
    data object ToVisit : Routes("ToVisit")
    @Serializable
    data object Visited: Routes("Visited")
    @Serializable
    data object Weather: Routes("Weather")
    @Serializable
    data object Welcome: Routes("Welcome")
}
