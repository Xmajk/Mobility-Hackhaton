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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import cz.cvut.fel.zan.trive.R
import cz.cvut.fel.zan.trive.data.local.Country
import cz.cvut.fel.zan.trive.ui.navigation.BottomNavigationItem
import cz.cvut.fel.zan.trive.ui.viewmodels.ToVisitViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ToVisitScreen(
    mainBottomNavigationItems: List<BottomNavigationItem>,
    currentDestination: String?,
    viewModel: ToVisitViewModel = viewModel(),
){
    val toVisitList by viewModel.countryList.collectAsStateWithLifecycle();

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text (text = "Countries to visit") },
                actions = {
                    CustomIconButton({ viewModel.visitedAllToVisit(); },
                        painterResource(R.drawable.visited), "Visited");
            })},
        bottomBar = {
            MainBottomNavigation(mainBottomNavigationItems, currentDestination)
        },
        modifier = Modifier.fillMaxSize(),
    ){
            innerPadding -> ShowToVisit(viewModel, toVisitList, modifier = Modifier.padding(innerPadding))
    }
}

@Composable
fun ShowToVisit(
    viewModel: ToVisitViewModel,
    toVisitList: List<Country>,
    modifier: Modifier = Modifier
){
    LazyColumn (
        modifier = modifier
    ) {
        items(toVisitList){ item -> ShowToVisitCountry(item, viewModel)}
    }
}

@Composable
fun ShowToVisitCountry(
    toVisitCountry: Country,
    viewModel: ToVisitViewModel
){
    Row (
        modifier = Modifier.padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(
            painter = painterResource(toVisitCountry.imageId),
            contentDescription = toVisitCountry.name,
            modifier = Modifier.width(80.dp).height(48.dp).padding(start = 30.dp),
        )
        Column(
            modifier = Modifier.width(180.dp).padding(start = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = toVisitCountry.name, overflow = TextOverflow.Ellipsis, maxLines = 1,)
        }
        Column(modifier = Modifier.width(80.dp).padding(start = 20.dp)) {
            CustomIconButton({ viewModel.removeToVisit(toVisitCountry.id) },
                Icons.Filled.Delete, "Visited")
        }
        if (!toVisitCountry.visited) {
            CustomIconButton({ viewModel.addVisited(toVisitCountry.id) },
                    painterResource(R.drawable.visited), "Visited")
            }
        /*
        if (!toVisitCountry.visited) {
            Column(modifier = Modifier.width(70.dp).padding(start = 10.dp, end = 30.dp)) {
                CustomIconButton({ viewModel.addVisited(toVisitCountry.id) },
                    painterResource(R.drawable.visited), "Visited")
            }
        }
         */
    }
}