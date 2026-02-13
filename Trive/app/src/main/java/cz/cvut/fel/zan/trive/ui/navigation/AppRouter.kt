package cz.cvut.fel.zan.trive.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import cz.cvut.fel.zan.trive.R
import cz.cvut.fel.zan.trive.data.local.UserGrade
import cz.cvut.fel.zan.trive.ui.screens.GradeEditorScreen
import cz.cvut.fel.zan.trive.ui.screens.GradeScreen
import cz.cvut.fel.zan.trive.ui.screens.RankingScreen
import cz.cvut.fel.zan.trive.ui.screens.SetTimerScreen
import cz.cvut.fel.zan.trive.ui.screens.ToVisitScreen
import cz.cvut.fel.zan.trive.ui.screens.VisitedScreen
import cz.cvut.fel.zan.trive.ui.screens.WeatherScreen
import cz.cvut.fel.zan.trive.ui.screens.WelcomeScreen

@Composable
fun AppRouter() {
    val navController = rememberNavController()

    MainAppRouter(
        navController = navController,
    )
}

@Composable
fun MainAppRouter(navController: NavHostController) {
    val currentBackStackEntry = navController.currentBackStackEntryAsState()

    val mainBottomNavigationItems = remember {
        listOf(
            BottomNavigationItem(
                route = Routes.Visited.toString(),
                label = "Visited",
                iconId = R.drawable.visited,
                contentDescription = "Visited nav bar item",
                onClick = {
                    navigateToBottomNavItem(navController, Routes.Visited)
                }
            ),
            BottomNavigationItem(
                route = Routes.ToVisit.toString(),
                label = "To visit",
                iconId = R.drawable.to_visit,
                contentDescription = "To visit nav bar item",
                onClick = {
                    navigateToBottomNavItem(navController, Routes.ToVisit)
                }
            ),
            BottomNavigationItem(
                route = Routes.Ranking.toString(),
                label = "Ranking",
                iconId = R.drawable.ranking,
                contentDescription = "Ranking nav bar item",
                onClick = {
                    navigateToBottomNavItem(navController, Routes.Ranking)
                }
            ),
            BottomNavigationItem(
                route = Routes.Grade.toString(),
                label = "Grade",
                iconId = R.drawable.grade,
                contentDescription = "Grade nav bar item",
                onClick = {
                    navigateToBottomNavItem(navController, Routes.Grade)
                }
            ),
            BottomNavigationItem(
                route = Routes.Weather.toString(),
                label = "Weather",
                iconId = R.drawable.weather,
                contentDescription = "Weather nav bar item",
                onClick = {
                    navigateToBottomNavItem(navController, Routes.Weather)
                }
            ),
            )
    }

    var userGrade by rememberSaveable { mutableStateOf(
        UserGrade (
            popDensity=0,
            popDensityImpor=0,
            safety=0,
            safetyImpor=0,
            foodPrice=0,
            foodPriceImpor=0,
            knowEnglish=0,
            knowEnglishImpor=0,
            safeWater=0,
            safeWaterImpor = 0,
        )
    ) }

    NavHost (
        navController = navController,
        startDestination = Routes.Welcome,
    ) {
        composable<Routes.Grade>() {
            GradeScreen(
                mainBottomNavigationItems,
                userGrade,
                currentBackStackEntry.value?.destination?.route,
                {
                    navController.navigate(Routes.SetTimer)
                },
            )
        }
        composable<Routes.GradeEditor>() {
            GradeEditorScreen(
                saveUserGrade = {
                    userGrade = it;
                    navController.popBackStack();
                },
                cancelEditing = {
                    navController.popBackStack()
                },
            )
        }
        composable<Routes.Ranking>() {
            RankingScreen(
                mainBottomNavigationItems,
                currentBackStackEntry.value?.destination?.route,
            )
        }
        composable<Routes.SetTimer>() {
            SetTimerScreen(
                mainBottomNavigationItems,
                currentBackStackEntry.value?.destination?.route,
                editGrade = {
                    navController.popBackStack();
                    navController.navigate(Routes.GradeEditor(it));
                },
            )
        }
        composable<Routes.ToVisit>() {
            ToVisitScreen(
                mainBottomNavigationItems,
                currentBackStackEntry.value?.destination?.route,
            )
        }
        composable<Routes.Visited>() {
            VisitedScreen(
                mainBottomNavigationItems,
                currentBackStackEntry.value?.destination?.route,
            )
        }
        composable<Routes.Weather>() {
            WeatherScreen(
                mainBottomNavigationItems,
                currentBackStackEntry.value?.destination?.route,
            )
        }
        composable<Routes.Welcome>(){
            WelcomeScreen(
                onNavigate = {
                    navController.navigate(Routes.Ranking) {
                        popUpTo(Routes.Welcome){
                            inclusive = true;
                        }
                    }
                }
            )
        }
    }
}

fun navigateToBottomNavItem(navController: NavHostController, route: Routes) {
    navController.navigate(route) {
        popUpTo(navController.graph.startDestinationId) {
            saveState = true
        }
        launchSingleTop = true
        restoreState = true
    }
}