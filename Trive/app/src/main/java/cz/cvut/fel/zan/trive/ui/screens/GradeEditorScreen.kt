package cz.cvut.fel.zan.trive.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Done
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cz.cvut.fel.zan.trive.data.local.UserGrade
import cz.cvut.fel.zan.trive.ui.viewmodels.gradeEditor.GradeEditorViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.rememberPermissionState
import com.google.accompanist.permissions.shouldShowRationale
import cz.cvut.fel.zan.trive.ui.notifications.showNotification
import cz.cvut.fel.zan.trive.ui.viewmodels.gradeEditor.GradeEditorEvent
import cz.cvut.fel.zan.trive.ui.viewmodels.gradeEditor.UserGradeUiState
import kotlinx.coroutines.launch

@Composable
fun GradeEditorScreen(
    saveUserGrade: (UserGrade) -> Unit,
    cancelEditing: () -> Unit,
    viewModel: GradeEditorViewModel = viewModel(),
){
    val userGrade by viewModel.userGrade.collectAsStateWithLifecycle();
    val x = rememberCoroutineScope();
    val remainingTime by viewModel.remainingTime.collectAsStateWithLifecycle();

    ShowNotification(remainingTime);

    Scaffold(
        topBar = { GradeEditorAppBar(
            cancelEditing = cancelEditing,
            saveUserGrade = {
                x.launch { saveUserGrade(viewModel.saveUserGrade(userGrade))}
                            },
            remainingTime,
        ) },
        modifier = Modifier.fillMaxSize(),
    ) { innerPadding ->
        GradeForm(
            userGrade,
            {event -> viewModel.onGradeEvent(event)},
            modifier = Modifier.padding(innerPadding),
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalPermissionsApi::class)
@Composable
fun GradeEditorAppBar(
    cancelEditing: () -> Unit,
    saveUserGrade: () -> Unit,
    remainingTime: Int,
){
    TopAppBar(
        title = {
            Row(){
                Column(){
                    Text(text = "Edit Grade");
                }
                Column(modifier = Modifier.width(180.dp).padding(start = 50.dp)){
                    Text(text = formatTime(remainingTime), color = getColor(remainingTime));
                }
            }
        },
        navigationIcon = {
            CustomIconButton(cancelEditing, Icons.Filled.Close, "Navigation back");
        },
        actions = {
            CustomIconButton(saveUserGrade, Icons.Filled.Done, "Save user grade");
        },
    )
}

@Composable
fun GradeForm(
    userGrade: UserGradeUiState,
    onScreenEvent: (GradeEditorEvent) -> Unit,
    modifier: Modifier = Modifier,
){
    val scrollable = rememberScrollState();

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollable),
    ) {
        Text(text = "Population density", fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 20.dp));
        OutlinedTextField(
            value = userGrade.popDensity,
            onValueChange = {onScreenEvent(GradeEditorEvent.PopDensityChanged(it))},
            label = { Text("How densely populated should the country be:") },
        )
        OutlinedTextField(
            value = userGrade.popDensityImpor,
            onValueChange = {onScreenEvent(GradeEditorEvent.PopDensityImporChanged(it))},
            label = { Text("How much is population density important to me:") },
        )

        Text(text = "Country safety", fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 20.dp));
        OutlinedTextField(
            value = userGrade.safety,
            onValueChange = {onScreenEvent(GradeEditorEvent.SafetyChanged(it))},
            label = { Text("How safe should the country be:") },
        )
        OutlinedTextField(
            value = userGrade.safetyImpor,
            onValueChange = {onScreenEvent(GradeEditorEvent.SafetyImporChanged(it))},
            label = { Text("How much is country safety important to me:") },
        )

        Text(text = "Food price", fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 20.dp));
        OutlinedTextField(
            value = userGrade.foodPrice,
            onValueChange = {onScreenEvent(GradeEditorEvent.FoodPriceChanged(it))},
            label = { Text("How high should be the price of food:") },
        )
        OutlinedTextField(
            value = userGrade.foodPriceImpor,
            onValueChange = {onScreenEvent(GradeEditorEvent.FoodPriceImporChanged(it))},
            label = { Text("How much is food price important to me:") },
        )

        Text(text = "Knowledge of english", fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 20.dp));
        OutlinedTextField(
            value = userGrade.knowEnglish,
            onValueChange = {onScreenEvent(GradeEditorEvent.KnowEnglishChanged(it))},
            label = { Text("How high should be the ability of locals to speak english:") },
        )
        OutlinedTextField(
            value = userGrade.knowEnglishImpor,
            onValueChange = {onScreenEvent(GradeEditorEvent.KnowEnglishImporChanged(it))},
            label = { Text("How much is knowledge of english important to me:") },
        )

        Text(text = "Water safety", fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 20.dp));
        OutlinedTextField(
            value = userGrade.safeWater,
            onValueChange = {onScreenEvent(GradeEditorEvent.SafeWaterChanged(it))},
            label = { Text("How safe should water in the country be:") },
        )
        OutlinedTextField(
            value = userGrade.safeWaterImpor,
            onValueChange = {onScreenEvent(GradeEditorEvent.SafeWaterImporChanged(it))},
            label = { Text("How much is water safety important to me:") },
        )

    }
}

fun formatTime(remainingTime: Int): String{
    if (remainingTime == 0) {
        return "Time is up!";
    }
    val seconds: Int = remainingTime % 60;
    val minutes: Int = (remainingTime - seconds) / 60;
    if (seconds < 10){
        return "$minutes:0$seconds";
    }
    return "$minutes:$seconds";
}

fun getColor(remainingTime: Int): Color{
    return if (remainingTime > 60){
        Color.Green;
    } else {
        if (remainingTime > 20){
            Color(0xFFFFA500);
        } else {
            Color.Red;
        }
    }
}

@Composable
@OptIn(ExperimentalPermissionsApi::class)
private fun ShowNotification(remainingTime: Int){
    var canPostNotification by remember {
        mutableStateOf(Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) };
    if (Build.VERSION.SDK_INT > Build.VERSION_CODES.TIRAMISU){
        val canPostNotificationLocal = rememberPermissionState(
            Manifest.permission.POST_NOTIFICATIONS
        ) { permission -> canPostNotification = permission }
        var shouldShowRationaleDialog by remember {
            mutableStateOf(true)
        }
        if (canPostNotificationLocal.status.shouldShowRationale && shouldShowRationaleDialog){
            AlertDialog(
                onDismissRequest = {},
                title = { Text("I need permission") },
                text = { Text("I want to show notifications") },
                confirmButton = {
                    TextButton(
                        onClick = { shouldShowRationaleDialog = false}
                    ) {
                        Text("Ok");
                    }
                },
            )
        } else {
            LaunchedEffect(Unit){
                canPostNotificationLocal.launchPermissionRequest();
            }
        }
    }

    val localContext = LocalContext.current;
    var checkedPostNotificationPermission by remember {
        mutableStateOf(true);
    }
    if (ContextCompat.checkSelfPermission(
            localContext,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED){
        checkedPostNotificationPermission = true;
    }

    if (remainingTime == 0){
        if (checkedPostNotificationPermission){
            localContext.showNotification(
                title = "Trive app",
                content = "Time for your decision is up!",
            )
        }
    }
}