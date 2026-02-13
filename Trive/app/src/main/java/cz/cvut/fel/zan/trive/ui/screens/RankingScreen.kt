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
fun RankingScreen(
    mainBottomNavigationItems: List<BottomNavigationItem>,
    currentDestination: String?,
    viewModel: RankingViewModel = viewModel(),
){
    val countryList by viewModel.countryList.collectAsStateWithLifecycle();

    Scaffold(
        topBar = {Title("Ranking")},
        bottomBar = {
            MainBottomNavigation(mainBottomNavigationItems, currentDestination)
        },
        modifier = Modifier.fillMaxSize(),
    ){
            innerPadding -> ShowRanking(viewModel, countryList, modifier = Modifier.padding(innerPadding))
    }
}


@Composable
fun FilterByContinent(viewModel : RankingViewModel, modifier: Modifier){
        Row (
            modifier = Modifier.padding(vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.padding(start = 20.dp)){Text("Filter by continent: ")}
            Button(modifier = Modifier.padding(end = 30.dp),
                onClick = { viewModel.getAllCountries()}) {
                Text("Discard filter") }
            }
        Row (
            modifier = Modifier.padding(vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Button(modifier = Modifier.padding(start = 20.dp),
                onClick = { viewModel.filterByContinent(Continent.NORTH_AMERICA)}) {
                Text("North America") }
            Button(modifier = Modifier.padding(start = 10.dp),
                onClick = { viewModel.filterByContinent(Continent.EUROPE)}) {
                Text("Europe") }
            Button(modifier = Modifier.padding(start = 20.dp),
                onClick = { viewModel.filterByContinent(Continent.ASIA)}) {
                Text("Asia") }
        }
        Row (
            modifier = Modifier.padding(vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Button(modifier = Modifier.padding(start = 20.dp),
                onClick = { viewModel.filterByContinent(Continent.SOUTH_AMERICA)}) {
                Text("South America") }
            Button(modifier = Modifier.padding(start = 10.dp),
                onClick = { viewModel.filterByContinent(Continent.OCEANIA)}) {
                Text("Oceania") }
            Button(modifier = Modifier.padding(start = 10.dp),
                onClick = { viewModel.filterByContinent(Continent.AFRICA)}) {
                Text("Africa") }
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
            FilterByContinent(viewModel, modifier)
        };
        LazyColumn (
            modifier = Modifier.fillMaxWidth().padding(top = 20.dp)
        ) {
            items(countryList){ item -> PrintCountry(item, viewModel)}
        }
    }
}

@Composable
fun PrintCountry(country: Country, viewModel: RankingViewModel){
    Row (
        modifier = Modifier.padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(
            painter = painterResource(country.imageId),
            contentDescription = country.name,
            modifier = Modifier.width(80.dp).height(48.dp).padding(start = 30.dp),
        )
        Column(modifier = Modifier.width(180.dp).padding(start = 20.dp), horizontalAlignment = Alignment.CenterHorizontally){
            Text(text = country.name, overflow = TextOverflow.Ellipsis, maxLines = 1,)
        }
        Column(modifier = Modifier.width(80.dp).padding(start = 20.dp)){
            Text(text = country.score.roundToInt().toString() + "%")
        }
        if (!country.toVisit) {
            CustomIconButton(
                { viewModel.addToVisit(country.id) },
                painterResource(R.drawable.to_visit),
                "To visit"
            );
        }

        /*
        if (!country.toVisit){
            Column(modifier = Modifier.width(70.dp).padding(start = 10.dp, end = 30.dp)) {
                CustomIconButton( { viewModel.addToVisit(country.id) }, painterResource(R.drawable.to_visit), "To visit" );
            }
        }
         */
    }
}