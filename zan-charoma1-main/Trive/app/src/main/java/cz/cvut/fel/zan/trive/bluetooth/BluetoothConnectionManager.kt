package cz.cvut.fel.zan.trive.bluetooth

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothServerSocket
import android.bluetooth.BluetoothSocket
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.util.UUID

class BluetoothConnectionManager(
    private val bluetoothAdapter: BluetoothAdapter?,
    private val onMessageReceived: (String, String) -> Unit, // deviceAddress, message
    private val onDeviceConnected: (String, String) -> Unit, // deviceName, deviceAddress
    private val onDeviceDisconnected: (String) -> Unit // deviceAddress
) {
    companion object {
        private const val TAG = "BluetoothManager"
        private const val TRIVE_PREFIX = "TRIVE-"
        private const val HELLO_INTERVAL_MS = 1000L
        
        // Generate UUID from MAC address
        // Uses a fixed Trive namespace prefix with MAC address embedded
        fun generateServiceUUID(macAddress: String): UUID {
            // Remove colons from MAC address
            val cleanMac = macAddress.replace(":", "")
            // Pad MAC if needed (should be 12 chars)
            val paddedMac = cleanMac.padEnd(12, '0')
            
            // Create valid UUID: first 8 chars = A5 (Trive marker) + first 6 of MAC
            // This ensures all Trive devices have UUIDs starting with A5
            val uuidString = "A5${paddedMac.substring(0, 6)}-0000-1000-8000-${paddedMac.substring(6, 12)}000000"
            return UUID.fromString(uuidString)
        }
        
        fun getServiceName(macAddress: String): String {
            return "$TRIVE_PREFIX$macAddress"
        }
        
        fun isTriveDevice(serviceName: String?): Boolean {
            return serviceName?.startsWith(TRIVE_PREFIX) == true
        }
    }

    private var serverSocket: BluetoothServerSocket? = null
    private val connectedSockets = mutableMapOf<String, BluetoothSocket>()
    private val connectionJobs = mutableMapOf<String, Job>()
    private val helloJobs = mutableMapOf<String, Job>()
    private val scope = CoroutineScope(Dispatchers.IO)
    private var serverJob: Job? = null

    @SuppressLint("MissingPermission")
    fun startServer() {
        serverJob?.cancel()
        serverJob = scope.launch {
            try {
                val myMacAddress = bluetoothAdapter?.address ?: "00:00:00:00:00:00"
                val serviceName = getServiceName(myMacAddress)
                val serviceUUID = generateServiceUUID(myMacAddress)
                
                serverSocket = bluetoothAdapter?.listenUsingRfcommWithServiceRecord(serviceName, serviceUUID)
                Log.d(TAG, "Bluetooth server started: $serviceName with UUID: $serviceUUID")

                while (true) {
                    try {
                        val socket = serverSocket?.accept()
                        socket?.let {
                            val deviceAddress = it.remoteDevice.address
                            val deviceName = it.remoteDevice.name ?: "Unknown"
                            
                            connectedSockets[deviceAddress] = it
                            onDeviceConnected(deviceName, deviceAddress)
                            
                            handleConnection(it, deviceAddress)
                            startHelloMessages(deviceAddress)
                        }
                    } catch (e: IOException) {
                        Log.e(TAG, "Server socket accept failed", e)
                        break
                    }
                }
            } catch (e: IOException) {
                Log.e(TAG, "Failed to start server", e)
            }
        }
    }

    @SuppressLint("MissingPermission")
    fun connectToDevice(deviceAddress: String) {
        scope.launch {
            try {
                val device = bluetoothAdapter?.getRemoteDevice(deviceAddress)
                // Generate UUID from target device's MAC address
                val targetServiceUUID = generateServiceUUID(deviceAddress)
                val socket = device?.createRfcommSocketToServiceRecord(targetServiceUUID)
                
                socket?.let {
                    try {
                        bluetoothAdapter?.cancelDiscovery()
                        it.connect()
                        
                        connectedSockets[deviceAddress] = it
                        onDeviceConnected(device.name ?: "Unknown", deviceAddress)
                        
                        handleConnection(it, deviceAddress)
                        startHelloMessages(deviceAddress)
                    } catch (e: IOException) {
                        Log.e(TAG, "Failed to connect to device $deviceAddress", e)
                        it.close()
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error connecting to device", e)
            }
        }
    }

    private fun startHelloMessages(deviceAddress: String) {
        helloJobs[deviceAddress]?.cancel()
        helloJobs[deviceAddress] = scope.launch {
            while (isConnected(deviceAddress)) {
                try {
                    sendMessage(deviceAddress, "hello")
                    delay(HELLO_INTERVAL_MS)
                } catch (e: Exception) {
                    Log.e(TAG, "Error sending hello message", e)
                    break
                }
            }
        }
    }

    private fun handleConnection(socket: BluetoothSocket, deviceAddress: String) {
        val job = scope.launch {
            try {
                val inputStream = socket.inputStream
                val buffer = ByteArray(1024)

                while (socket.isConnected) {
                    try {
                        val bytes = inputStream.read(buffer)
                        if (bytes > 0) {
                            val message = String(buffer, 0, bytes).trim()
                            if (message.isNotEmpty()) {
                                onMessageReceived(deviceAddress, message)
                            }
                        }
                    } catch (e: IOException) {
                        Log.e(TAG, "Error reading from socket", e)
                        break
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error in connection handler", e)
            } finally {
                disconnectDevice(deviceAddress)
            }
        }
        connectionJobs[deviceAddress] = job
    }

    fun sendMessage(deviceAddress: String, message: String): Boolean {
        val socket = connectedSockets[deviceAddress]
        return try {
            socket?.outputStream?.write(message.toByteArray())
            socket?.outputStream?.flush()
            true
        } catch (e: IOException) {
            Log.e(TAG, "Failed to send message", e)
            disconnectDevice(deviceAddress)
            false
        }
    }

    fun disconnectDevice(deviceAddress: String) {
        helloJobs[deviceAddress]?.cancel()
        helloJobs.remove(deviceAddress)
        
        connectionJobs[deviceAddress]?.cancel()
        connectionJobs.remove(deviceAddress)
        
        try {
            connectedSockets[deviceAddress]?.close()
        } catch (e: IOException) {
            Log.e(TAG, "Error closing socket", e)
        }
        
        connectedSockets.remove(deviceAddress)
        onDeviceDisconnected(deviceAddress)
    }

    fun stopServer() {
        serverJob?.cancel()
        try {
            serverSocket?.close()
        } catch (e: IOException) {
            Log.e(TAG, "Error closing server socket", e)
        }
        
        // Close all connections
        connectedSockets.keys.toList().forEach { address ->
            disconnectDevice(address)
        }
    }

    fun isConnected(deviceAddress: String): Boolean {
        return connectedSockets[deviceAddress]?.isConnected == true
    }
}
