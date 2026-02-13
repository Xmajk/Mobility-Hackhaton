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
import cz.cvut.fel.zan.trive.ui.screens.MapScreen
import cz.cvut.fel.zan.trive.ui.screens.SetTimerScreen
import cz.cvut.fel.zan.trive.ui.screens.ToVisitScreen
import cz.cvut.fel.zan.trive.ui.screens.InfoScreen
import cz.cvut.fel.zan.trive.ui.screens.SettingsScreen
import cz.cvut.fel.zan.trive.ui.screens.WelcomeScreen
import cz.cvut.fel.zan.trive.ui.screens.BluetoothLogScreen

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
                route = Routes.Info.toString(),
                label = "Info",
                iconId = R.drawable.info_icon,
                contentDescription = "Info nav bar item",
                onClick = {
                    navigateToBottomNavItem(navController, Routes.Info)
                }
            ),
            BottomNavigationItem(
                route = Routes.Map.toString(),
                label = "Map",
                iconId = R.drawable.ranking,
                contentDescription = "Ranking nav bar item",
                onClick = {
                    navigateToBottomNavItem(navController, Routes.Map)
                }
            ),
            BottomNavigationItem(
                route = Routes.Settings.toString(),
                label = "Settings",
                iconId = R.drawable.settings_icon,
                contentDescription = "Settings nav bar item",
                onClick = {
                    navigateToBottomNavItem(navController, Routes.Settings)
                }
            ),
            BottomNavigationItem(
                route = Routes.BluetoothLog.toString(),
                label = "Bluetooth",
                iconId = R.drawable.bluetooth_icon,
                contentDescription = "Bluetooth nav bar item",
                onClick = {
                    navigateToBottomNavItem(navController, Routes.BluetoothLog)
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
        startDestination = Routes.Info,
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
        composable<Routes.Map>() {
            MapScreen(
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
        composable<Routes.Info>() {
            InfoScreen(
                mainBottomNavigationItems,
                currentBackStackEntry.value?.destination?.route,
            )
        }
        composable<Routes.Settings>() {
            SettingsScreen(
                mainBottomNavigationItems,
                currentBackStackEntry.value?.destination?.route,
            )
        }
        composable<Routes.Welcome>(){
            WelcomeScreen(
                onNavigate = {
                    navController.navigate(Routes.Map) {
                        popUpTo(Routes.Welcome){
                            inclusive = true;
                        }
                    }
                }
            )
        }
        composable<Routes.BluetoothLog>() {
            BluetoothLogScreen(
                mainBottomNavigationItems,
                currentBackStackEntry.value?.destination?.route,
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