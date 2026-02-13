package cz.cvut.fel.zan.trive.ui.viewmodels

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cz.cvut.fel.zan.trive.bluetooth.BluetoothConnectionManager
import cz.cvut.fel.zan.trive.data.local.BluetoothLog
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class BluetoothUiState(
    val logs: List<BluetoothLog> = emptyList(),
    val isScanning: Boolean = false,
    val hasPermission: Boolean = false,
    val isBluetoothEnabled: Boolean = false,
    val serverRunning: Boolean = false
)

class BluetoothViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(BluetoothUiState())
    val uiState: StateFlow<BluetoothUiState> = _uiState.asStateFlow()

    private val logs = mutableMapOf<String, BluetoothLog>()
    private var bluetoothAdapter: BluetoothAdapter? = null
    private var receiver: BroadcastReceiver? = null
    private var connectionManager: BluetoothConnectionManager? = null

    fun initialize(context: Context) {
        val bluetoothManager = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
        bluetoothAdapter = bluetoothManager?.adapter

        _uiState.value = _uiState.value.copy(
            isBluetoothEnabled = bluetoothAdapter?.isEnabled == true,
            hasPermission = checkBluetoothPermissions(context)
        )

        if (_uiState.value.hasPermission && _uiState.value.isBluetoothEnabled) {
            setupConnectionManager()
            loadBondedDevices(context)
            registerBluetoothReceiver(context)
            startBluetoothServer()
        }
    }

    private fun setupConnectionManager() {
        connectionManager = BluetoothConnectionManager(
            bluetoothAdapter = bluetoothAdapter,
            onMessageReceived = { deviceAddress, message ->
                viewModelScope.launch {
                    val log = logs[deviceAddress]
                    if (log != null) {
                        val updatedMessages = log.messages + message
                        logs[deviceAddress] = log.copy(
                            messages = updatedMessages,
                            lastMessageTime = System.currentTimeMillis()
                        )
                        updateLogsState()
                    }
                }
            },
            onDeviceConnected = { deviceName, deviceAddress ->
                viewModelScope.launch {
                    val existingLog = logs[deviceAddress]
                    if (existingLog != null) {
                        logs[deviceAddress] = existingLog.copy(isConnected = true)
                    } else {
                        logs[deviceAddress] = BluetoothLog(
                            deviceName = deviceName,
                            deviceAddress = deviceAddress,
                            connectionTime = System.currentTimeMillis(),
                            isConnected = true,
                            isTriveDevice = true
                        )
                    }
                    updateLogsState()
                }
            },
            onDeviceDisconnected = { deviceAddress ->
                viewModelScope.launch {
                    logs[deviceAddress]?.let {
                        logs[deviceAddress] = it.copy(isConnected = false)
                        updateLogsState()
                    }
                }
            }
        )
    }

    @SuppressLint("MissingPermission")
    private fun startBluetoothServer() {
        connectionManager?.startServer()
        _uiState.value = _uiState.value.copy(serverRunning = true)
    }

    @SuppressLint("MissingPermission")
    private fun loadBondedDevices(context: Context) {
        // Don't load bonded devices - we only show Trive devices that actively connect
    }

    @SuppressLint("MissingPermission")
    fun startScanning(context: Context) {
        if (!checkBluetoothPermissions(context)) return
        if (bluetoothAdapter?.isEnabled != true) return

        _uiState.value = _uiState.value.copy(isScanning = true)
        bluetoothAdapter?.startDiscovery()
    }

    @SuppressLint("MissingPermission")
    fun stopScanning() {
        bluetoothAdapter?.cancelDiscovery()
        _uiState.value = _uiState.value.copy(isScanning = false)
    }

    fun connectToDevice(deviceAddress: String) {
        connectionManager?.connectToDevice(deviceAddress)
    }

    fun disconnectDevice(deviceAddress: String) {
        connectionManager?.disconnectDevice(deviceAddress)
    }

    fun sendMessage(deviceAddress: String, message: String): Boolean {
        val success = connectionManager?.sendMessage(deviceAddress, message) ?: false
        if (success) {
            viewModelScope.launch {
                logs[deviceAddress]?.let { log ->
                    val updatedMessages = log.messages + "Me: $message"
                    logs[deviceAddress] = log.copy(
                        messages = updatedMessages,
                        lastMessageTime = System.currentTimeMillis()
                    )
                    updateLogsState()
                }
            }
        }
        return success
    }

    private fun registerBluetoothReceiver(context: Context) {
        receiver = object : BroadcastReceiver() {
            @SuppressLint("MissingPermission")
            override fun onReceive(context: Context?, intent: Intent?) {
                when (intent?.action) {
                    BluetoothDevice.ACTION_FOUND -> {
                        if (!checkBluetoothPermissions(context ?: return)) return

                        val device: BluetoothDevice? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE, BluetoothDevice::class.java)
                        } else {
                            @Suppress("DEPRECATION")
                            intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE)
                        }

                        device?.let {
                            // Check if device service name starts with TRIVE prefix
                            val serviceName = it.name
                            val isTriveDevice = BluetoothConnectionManager.isTriveDevice(serviceName)

                            // Only add Trive devices to the log
                            if (isTriveDevice && !logs.containsKey(it.address)) {
                                logs[it.address] = BluetoothLog(
                                    deviceName = serviceName ?: "Unknown Device",
                                    deviceAddress = it.address,
                                    connectionTime = System.currentTimeMillis(),
                                    isConnected = false,
                                    isTriveDevice = true
                                )
                                updateLogsState()
                            }
                        }
                    }
                    BluetoothAdapter.ACTION_DISCOVERY_FINISHED -> {
                        _uiState.value = _uiState.value.copy(isScanning = false)
                    }
                }
            }
        }

        val filter = IntentFilter().apply {
            addAction(BluetoothDevice.ACTION_FOUND)
            addAction(BluetoothAdapter.ACTION_DISCOVERY_FINISHED)
        }
        context.registerReceiver(receiver, filter)
    }

    fun unregisterReceiver(context: Context) {
        receiver?.let {
            try {
                context.unregisterReceiver(it)
            } catch (e: IllegalArgumentException) {
                // Receiver already unregistered
            }
        }
        receiver = null
        
        connectionManager?.stopServer()
        _uiState.value = _uiState.value.copy(serverRunning = false)
    }

    private fun checkBluetoothPermissions(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.BLUETOOTH_SCAN
            ) == PackageManager.PERMISSION_GRANTED &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.BLUETOOTH_CONNECT
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        }
    }

    fun updatePermissionStatus(context: Context) {
        _uiState.value = _uiState.value.copy(
            hasPermission = checkBluetoothPermissions(context)
        )
        if (_uiState.value.hasPermission) {
            loadBondedDevices(context)
        }
    }

    private fun updateLogsState() {
        _uiState.value = _uiState.value.copy(
            logs = logs.values.toList().sortedByDescending { it.lastMessageTime ?: it.connectionTime }
        )
    }

    override fun onCleared() {
        super.onCleared()
        stopScanning()
        connectionManager?.stopServer()
    }
}
