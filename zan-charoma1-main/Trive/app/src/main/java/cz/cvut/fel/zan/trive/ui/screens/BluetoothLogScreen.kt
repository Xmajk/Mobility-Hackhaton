package cz.cvut.fel.zan.trive.ui.screens

import android.Manifest
import android.os.Build
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.rememberMultiplePermissionsState
import cz.cvut.fel.zan.trive.data.local.BluetoothLog
import cz.cvut.fel.zan.trive.ui.navigation.BottomNavigationItem
import cz.cvut.fel.zan.trive.ui.viewmodels.BluetoothViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class, ExperimentalPermissionsApi::class)
@Composable
fun BluetoothLogScreen(
    mainBottomNavigationItems: List<BottomNavigationItem>,
    currentDestination: String?,
    viewModel: BluetoothViewModel = viewModel(),
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // Request Bluetooth permissions
    val permissions = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        listOf(
            Manifest.permission.BLUETOOTH_SCAN,
            Manifest.permission.BLUETOOTH_CONNECT,
            Manifest.permission.BLUETOOTH_ADVERTISE
        )
    } else {
        listOf(Manifest.permission.ACCESS_FINE_LOCATION)
    }

    val permissionsState = rememberMultiplePermissionsState(permissions) { result ->
        if (result.values.all { it }) {
            viewModel.updatePermissionStatus(context)
            viewModel.initialize(context)
        }
    }

    LaunchedEffect(Unit) {
        if (permissionsState.allPermissionsGranted) {
            viewModel.initialize(context)
        } else {
            permissionsState.launchMultiplePermissionRequest()
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            viewModel.unregisterReceiver(context)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Column {
                        Text(text = "Bluetooth Logs")
                        if (uiState.serverRunning) {
                            Text(
                                text = "Server running",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                },
            )
        },
        bottomBar = {
            MainBottomNavigation(mainBottomNavigationItems, currentDestination)
        },
        floatingActionButton = {
            if (uiState.hasPermission && uiState.isBluetoothEnabled) {
                FloatingActionButton(
                    onClick = {
                        if (uiState.isScanning) {
                            viewModel.stopScanning()
                        } else {
                            viewModel.startScanning(context)
                        }
                    }
                ) {
                    Text(if (uiState.isScanning) "Stop" else "Scan")
                }
            }
        },
        modifier = Modifier.fillMaxSize(),
    ) { innerPadding ->
        ShowBluetoothLogs(
            modifier = Modifier.padding(innerPadding),
            logs = uiState.logs,
            isScanning = uiState.isScanning,
            hasPermission = uiState.hasPermission,
            isBluetoothEnabled = uiState.isBluetoothEnabled,
            onRequestPermissions = {
                permissionsState.launchMultiplePermissionRequest()
            },
            onConnect = { deviceAddress ->
                viewModel.connectToDevice(deviceAddress)
            },
            onDisconnect = { deviceAddress ->
                viewModel.disconnectDevice(deviceAddress)
            },
            onSendMessage = { deviceAddress, message ->
                viewModel.sendMessage(deviceAddress, message)
            }
        )
    }
}

@Composable
fun ShowBluetoothLogs(
    modifier: Modifier = Modifier,
    logs: List<BluetoothLog>,
    isScanning: Boolean,
    hasPermission: Boolean,
    isBluetoothEnabled: Boolean,
    onRequestPermissions: () -> Unit,
    onConnect: (String) -> Unit,
    onDisconnect: (String) -> Unit,
    onSendMessage: (String, String) -> Boolean
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        when {
            !hasPermission -> {
                PermissionRequired(onRequestPermissions)
            }
            !isBluetoothEnabled -> {
                BluetoothDisabled()
            }
            logs.isEmpty() -> {
                EmptyLogsState(isScanning)
            }
            else -> {
                LogsList(
                    logs = logs,
                    isScanning = isScanning,
                    onConnect = onConnect,
                    onDisconnect = onDisconnect,
                    onSendMessage = onSendMessage
                )
            }
        }
    }
}

@Composable
fun PermissionRequired(onRequestPermissions: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            "Bluetooth permissions required",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(bottom = 16.dp)
        )
        Button(onClick = onRequestPermissions) {
            Text("Grant Permissions")
        }
    }
}

@Composable
fun BluetoothDisabled() {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            "Bluetooth is disabled",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        Text(
            "Please enable Bluetooth in your device settings",
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Composable
fun EmptyLogsState(isScanning: Boolean) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        if (isScanning) {
            CircularProgressIndicator(modifier = Modifier.padding(bottom = 16.dp))
            Text("Scanning for Trive devices...")
        } else {
            Text(
                "No devices found",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            Text(
                "Tap Scan to search for Trive devices",
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
fun LogsList(
    logs: List<BluetoothLog>,
    isScanning: Boolean,
    onConnect: (String) -> Unit,
    onDisconnect: (String) -> Unit,
    onSendMessage: (String, String) -> Boolean
) {
    Column {
        if (isScanning) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                CircularProgressIndicator(
                    modifier = Modifier
                        .size(20.dp)
                        .padding(end = 8.dp)
                )
                Text("Scanning for devices...")
            }
        }

        LazyColumn {
            items(logs) { log ->
                BluetoothLogItem(
                    log = log,
                    onConnect = { onConnect(log.deviceAddress) },
                    onDisconnect = { onDisconnect(log.deviceAddress) },
                    onSendMessage = { message -> onSendMessage(log.deviceAddress, message) }
                )
                HorizontalDivider()
            }
        }
    }
}

@Composable
fun BluetoothLogItem(
    log: BluetoothLog,
    onConnect: () -> Unit,
    onDisconnect: () -> Unit,
    onSendMessage: (String) -> Boolean
) {
    var expanded by remember { mutableStateOf(false) }
    var messageText by remember { mutableStateOf("") }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        onClick = { expanded = !expanded }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = log.deviceName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        if (log.isTriveDevice) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Surface(
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                shape = MaterialTheme.shapes.small
                            ) {
                                Text(
                                    text = "Trive App",
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = log.deviceAddress,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                
                if (log.isTriveDevice) {
                    Button(
                        onClick = { if (log.isConnected) onDisconnect() else onConnect() },
                        modifier = Modifier.padding(start = 8.dp)
                    ) {
                        Text(if (log.isConnected) "Disconnect" else "Connect")
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = formatTimestamp(log.connectionTime),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                
                if (log.isConnected) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = MaterialTheme.shapes.small
                    ) {
                        Text(
                            text = "Connected",
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
            }

            // Show messages when expanded and connected
            if (expanded && log.isConnected) {
                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider()
                Spacer(modifier = Modifier.height(12.dp))

                // Message history
                if (log.messages.isNotEmpty()) {
                    Text(
                        text = "Messages:",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp)
                    ) {
                        log.messages.takeLast(5).forEach { message ->
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                shape = MaterialTheme.shapes.small,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 2.dp)
                            ) {
                                Text(
                                    text = message,
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.padding(8.dp)
                                )
                            }
                        }
                    }
                }

                // Send message UI
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = messageText,
                        onValueChange = { messageText = it },
                        label = { Text("Message") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (messageText.isNotBlank()) {
                                if (onSendMessage(messageText)) {
                                    messageText = ""
                                }
                            }
                        },
                        enabled = messageText.isNotBlank()
                    ) {
                        Text("Send")
                    }
                }
            }
        }
    }
}

private fun formatTimestamp(timestamp: Long): String {
    val sdf = SimpleDateFormat("MMM dd, yyyy HH:mm:ss", Locale.getDefault())
    return sdf.format(Date(timestamp))
}
