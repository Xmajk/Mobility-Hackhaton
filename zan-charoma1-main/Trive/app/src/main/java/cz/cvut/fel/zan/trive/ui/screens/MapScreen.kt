package cz.cvut.fel.zan.trive.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cz.cvut.fel.zan.trive.R
import androidx.lifecycle.viewmodel.compose.viewModel
import cz.cvut.fel.zan.trive.data.db.Continent
import cz.cvut.fel.zan.trive.data.local.Country
import cz.cvut.fel.zan.trive.ui.navigation.BottomNavigationItem
import cz.cvut.fel.zan.trive.ui.viewmodels.RankingViewModel
import kotlin.math.roundToInt

@Composable
fun MapScreen(
    mainBottomNavigationItems: List<BottomNavigationItem>,
    currentDestination: String?,
    viewModel: RankingViewModel = viewModel(),
){
    val countryList by viewModel.countryList.collectAsStateWithLifecycle();

    Scaffold(
        topBar = {Title("Map")},
        bottomBar = {
            MainBottomNavigation(mainBottomNavigationItems, currentDestination)
        },
        modifier = Modifier.fillMaxSize(),
    ){
            innerPadding -> ShowRanking(viewModel, countryList, modifier = Modifier.padding(innerPadding))
    }
}

@Composable
fun ShowRanking(
    viewModel: RankingViewModel,
    countryList: List<Country>,
    modifier: Modifier = Modifier
){
    Column(modifier.fillMaxSize()){
        Column (
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Whatever")
        };
    }
}