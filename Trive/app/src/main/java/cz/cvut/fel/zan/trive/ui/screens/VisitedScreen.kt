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
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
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
import cz.cvut.fel.zan.trive.R
import cz.cvut.fel.zan.trive.data.local.Country
import cz.cvut.fel.zan.trive.data.local.countries
import cz.cvut.fel.zan.trive.ui.navigation.BottomNavigationItem
import cz.cvut.fel.zan.trive.ui.viewmodels.VisitedViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VisitedScreen(
    mainBottomNavigationItems: List<BottomNavigationItem>,
    currentDestination: String?,
    viewModel: VisitedViewModel = viewModel(),
){
    val visitedList by viewModel.countryList.collectAsStateWithLifecycle();
    var selecting by remember { mutableStateOf(false) };
    var checkedAll by remember { mutableStateOf(false) };
    val checked by remember { mutableStateOf(BooleanArray(countries.size+1))};

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text (text = "Visited countries")},
                actions = {
                    if (selecting) {
                        Checkbox(checkedAll, onCheckedChange = {
                            if (checkedAll){
                                checkedAll = false;
                                for (visitedC: Country in visitedList){
                                    checked[visitedC.id] = false;
                                }
                            } else {
                                checkedAll = true;
                                for (visitedC: Country in visitedList){
                                    checked[visitedC.id] = true;
                                }
                            }
                        },
                            colors = CheckboxDefaults.colors(
                                uncheckedColor = MaterialTheme.colorScheme.primary
                            )
                        )
                        CustomIconButton(
                            {
                                viewModel.visitSelected(checked);
                                for (visitedC: Country in visitedList){
                                    checked[visitedC.id] = false;
                                }
                                checkedAll = false;
                                selecting = false;
                            },
                            painterResource(R.drawable.to_visit),
                            "Select",
                            )
                    } else {
                        CustomIconButton({selecting = true;}, painterResource(R.drawable.select), "Start selecting")
                    }
                }
            ) },
        bottomBar = {
            MainBottomNavigation(mainBottomNavigationItems, currentDestination)
        },
        modifier = Modifier.fillMaxSize(),
    ){
            innerPadding -> ShowVisited(viewModel, visitedList, selecting, checked, checkedAll, modifier = Modifier.padding(innerPadding))
    }
}

@Composable
fun ShowVisited(
    viewModel: VisitedViewModel,
    visitedList: List<Country>,
    selecting: Boolean,
    checkedOrg: BooleanArray,
    checkedAll: Boolean,
    modifier: Modifier = Modifier
){
    val checked by remember { mutableStateOf(checkedOrg)};
    LazyColumn (
        modifier = modifier
    ) {
        items(visitedList){ item -> ShowVisitedCountry(item, viewModel, selecting, checked, checkedAll)}
    }
}

@Composable
fun ShowVisitedCountry(
    visitedCountry: Country,
    viewModel: VisitedViewModel,
    selecting: Boolean,
    checkedOrg: BooleanArray,
    checkedAll: Boolean,
){
    val checked by remember{ mutableStateOf(checkedOrg) };
    var check by remember { mutableStateOf(checked[visitedCountry.id]) };
    Row (
        modifier = Modifier.padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (selecting){
            Checkbox((check || checked[visitedCountry.id]), onCheckedChange = {
                check = !check;
                checked[visitedCountry.id] = check;
            },
                colors = CheckboxDefaults.colors(
                    uncheckedColor = MaterialTheme.colorScheme.primary
                ))
        }
        Image(
            painter = painterResource(visitedCountry.imageId),
            contentDescription = visitedCountry.name,
            modifier = Modifier
                .width(80.dp)
                .height(48.dp)
                .padding(start = 30.dp),
        )
        Column(modifier = Modifier
            .width(180.dp)
            .padding(start = 20.dp), horizontalAlignment = Alignment.CenterHorizontally){
            Text(text = visitedCountry.name, overflow = TextOverflow.Ellipsis, maxLines = 1,)
        }
        Column(modifier = Modifier
            .width(80.dp)
            .padding(start = 20.dp)){
            CustomIconButton({ viewModel.removeVisited(visitedCountry.id)},
                Icons.Filled.Delete, "Visited");
        }
        if (!visitedCountry.toVisit){
            CustomIconButton({ viewModel.addToVisit(visitedCountry.id) },
                painterResource(R.drawable.to_visit), "To Visit");
        }
        /*
        if (!visitedCountry.toVisit){
            Column(modifier = Modifier
                .width(70.dp)
                .padding(start = 10.dp, end = 30.dp)) {
                CustomIconButton({ viewModel.addToVisit(visitedCountry.id) },
                    painterResource(R.drawable.to_visit), "To Visit");
            }
        }
         */

    }
}