package cz.cvut.fel.zan.trive.data.local

data class BluetoothLog(
    val deviceName: String,
    val deviceAddress: String,
    val connectionTime: Long,
    val isConnected: Boolean,
    val messages: List<String> = emptyList(),
    val lastMessageTime: Long? = null,
    val isTriveDevice: Boolean = false
)
