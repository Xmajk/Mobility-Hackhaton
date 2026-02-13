package cz.cvut.fel.zan.trive.ui.screens

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import cz.cvut.fel.zan.trive.data.local.UserGrade
import cz.cvut.fel.zan.trive.ui.navigation.BottomNavigationItem
import cz.cvut.fel.zan.trive.ui.viewmodels.GradeViewModel

@SuppressLint("StateFlowValueCalledInComposition")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GradeScreen(
    mainBottomNavigationItems: List<BottomNavigationItem>,
    userGrade: UserGrade,
    currentDestination: String?,
    setTimer: () -> Unit,
    viewModel: GradeViewModel = viewModel(),
){
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text (text = "Grading form"); },
                actions = {
                    Button(onClick = setTimer, modifier = Modifier.padding(end = 20.dp)){
                        Text("Edit");
                    }
                }
            )},
        bottomBar = {
            MainBottomNavigation(mainBottomNavigationItems, currentDestination)
        },
        modifier = Modifier.fillMaxSize(),
    ){
            innerPadding -> if (viewModel.notInitialized(userGrade)) {
                ShowForm(viewModel.userGrade, modifier = Modifier.padding(innerPadding))
            } else {
                ShowForm(userGrade, modifier = Modifier.padding(innerPadding))
            }
    }
}

@Composable
fun ShowForm(
    userGrade: UserGrade,
    modifier: Modifier = Modifier,
){
    val scrollable = rememberScrollState();
    Column(modifier = modifier.fillMaxSize().verticalScroll(scrollable).padding(start = 30.dp),){
        Text("Overview of previously written values");
        Text("(0 means very low, 100 very high");
        Text("\n");

        Text(text = "Population density", fontWeight = FontWeight.Bold);
        Text("How densely populated should the country be:");
        Text("${userGrade.popDensity}", fontWeight = FontWeight.Bold);
        Text("How much is population density important to me:");
        Text("${userGrade.popDensityImpor}\n", fontWeight = FontWeight.Bold);

        Text(text = "Country safety", fontWeight = FontWeight.Bold);
        Text("How safe should the country be:");
        Text("${userGrade.safety}", fontWeight = FontWeight.Bold);
        Text("How much is country safety important to me:");
        Text("${userGrade.safetyImpor}\n", fontWeight = FontWeight.Bold);

        Text(text = "Food price", fontWeight = FontWeight.Bold);
        Text("How high should be the price of food:");
        Text("${userGrade.foodPrice}", fontWeight = FontWeight.Bold);
        Text("How much is food price important to me:");
        Text("${userGrade.foodPriceImpor}\n", fontWeight = FontWeight.Bold);

        Text(text = "Knowledge of english", fontWeight = FontWeight.Bold);
        Text("How high should be the ability of locals to speak english:");
        Text("${userGrade.knowEnglish}", fontWeight = FontWeight.Bold);
        Text("How much is knowledge of english important to me:");
        Text("${userGrade.knowEnglishImpor}\n", fontWeight = FontWeight.Bold);

        Text(text = "Water safety", fontWeight = FontWeight.Bold);
        Text("How safe should water in the country be:");
        Text("${userGrade.safeWater}", fontWeight = FontWeight.Bold);
        Text("How much is water safety important to me:");
        Text("${userGrade.safeWaterImpor}\n", fontWeight = FontWeight.Bold);
    }
}