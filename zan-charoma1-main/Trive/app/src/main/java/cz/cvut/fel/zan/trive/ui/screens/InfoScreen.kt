package cz.cvut.fel.zan.trive.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import cz.cvut.fel.zan.trive.data.local.City
import cz.cvut.fel.zan.trive.data.local.Country
import cz.cvut.fel.zan.trive.data.local.countries
import cz.cvut.fel.zan.trive.ui.navigation.BottomNavigationItem
import cz.cvut.fel.zan.trive.ui.viewmodels.VisitedViewModel
import cz.cvut.fel.zan.trive.ui.viewmodels.WeatherViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InfoScreen(
    mainBottomNavigationItems: List<BottomNavigationItem>,
    currentDestination: String?,
    viewModel: WeatherViewModel = viewModel(),
){
    val citiesList by viewModel.citiesList.collectAsStateWithLifecycle();
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text (text = "Info") },
            )
        },
        bottomBar = {
            MainBottomNavigation(mainBottomNavigationItems, currentDestination)
        },
        modifier = Modifier.fillMaxSize(),
    ){
            innerPadding -> ShowEvents(citiesList, modifier = Modifier.padding(innerPadding))
    }
}

@Composable
fun ShowEvents(
    citiesList: List<City>,
    modifier: Modifier = Modifier,
) {
    LazyColumn (
        modifier = modifier
    ) {
        items(citiesList){ item -> ShowCity(item)}
    }
}

@Composable
fun ShowCity (
    city: City,
){
    Row (
        modifier = Modifier.padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(
            painter = painterResource(city.imageId),
            contentDescription = city.name,
            modifier = Modifier.width(80.dp).height(48.dp).padding(start = 30.dp),
        )
        Column(
            modifier = Modifier.width(180.dp).padding(start = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = city.name, overflow = TextOverflow.Ellipsis, maxLines = 1,)
        }
        Column(
            modifier = Modifier.width(80.dp).padding(start = 20.dp),
            horizontalAlignment = Alignment.End
        ) {
            Text(text = city.temperature.toString() + "°C")
        }
    }
}