package cz.cvut.fel.zan.trive.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import cz.cvut.fel.zan.trive.ui.navigation.BottomNavigationItem
import cz.cvut.fel.zan.trive.ui.viewmodels.timer.TimerEvent
import cz.cvut.fel.zan.trive.ui.viewmodels.timer.TimerUiState
import cz.cvut.fel.zan.trive.ui.viewmodels.timer.TimerViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SetTimerScreen(
    mainBottomNavigationItems: List<BottomNavigationItem>,
    currentDestination: String?,
    editGrade: (Int) -> Unit,
    viewModel: TimerViewModel = viewModel(),
) {
    val timer by viewModel.timer.collectAsStateWithLifecycle();
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text (text = "Set timer"); },
                actions = {
                    Button(onClick = { editGrade(viewModel.updateTimer()) }, modifier = Modifier.padding(end = 20.dp)) {
                        Text("Start editing");
                    };
                }
            )
        },
        bottomBar = {
            MainBottomNavigation(mainBottomNavigationItems, currentDestination)
        },
        modifier = Modifier.fillMaxSize(),
    ){
            innerPadding -> TimerForm(
                timer,
                {event -> viewModel.onTimerEvent(event)},
                modifier = Modifier.padding(innerPadding),
            )
    }
}

@Composable
fun TimerForm(
    timer: TimerUiState,
    onScreenEvent: (TimerEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(start = 30.dp),
    ) {
        Text("Set time limit for your decision = editing your grade:");
        Row(verticalAlignment = Alignment.Bottom) {
            Column(modifier = Modifier.width(80.dp)) {
                TextField(
                    value = timer.minutes,
                    onValueChange = { onScreenEvent(TimerEvent.onMinutesChanged(it)) }
                )
            }
            Box(
                modifier = Modifier
                    .padding(start = 20.dp, end = 20.dp)
                    .align(Alignment.Bottom)
            ) {
                Text("minutes")
            }
            Column(modifier = Modifier.width(80.dp)) {
                TextField(
                    value = timer.seconds,
                    onValueChange = { onScreenEvent(TimerEvent.onSecondsChanged(it)) }
                )
            }
            Box(
                modifier = Modifier
                    .padding(start = 20.dp)
                    .align(Alignment.Bottom)
            ) {
                Text("seconds")
            }
        }
        Spacer(modifier = Modifier.height(32.dp))
    }
}