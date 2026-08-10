package com.example.data.model

enum class ConnectionStatus {
    DISCONNECTED,
    CHECKING_NETWORK,
    CONNECTING,
    CONNECTED,
    RECONNECTING,
    DISCONNECTING,
    ERROR
}

data class VpnStats(
    val downloadSpeedMbps: Float = 0f,
    val uploadSpeedMbps: Float = 0f,
    val totalRxBytes: Long = 0L,
    val totalTxBytes: Long = 0L,
    val durationSeconds: Long = 0L,
    val securedIp: String = "185.220.101.5",
    val originalIp: String = "94.25.180.12",
    val currentPingMs: Int = 24
) {
    fun formattedDuration(): String {
        val hours = durationSeconds / 3600
        val minutes = (durationSeconds % 3600) / 60
        val seconds = durationSeconds % 60
        return if (hours > 0) {
            String.format("%02d:%02d:%02d", hours, minutes, seconds)
        } else {
            String.format("%02d:%02d", minutes, seconds)
        }
    }

    fun formattedDownloadSpeed(): String = String.format("%.1f Mbps", downloadSpeedMbps)
    fun formattedUploadSpeed(): String = String.format("%.1f Mbps", uploadSpeedMbps)
    fun formattedTotalRx(): String = formatDataAmount(totalRxBytes)
    fun formattedTotalTx(): String = formatDataAmount(totalTxBytes)

    private fun formatDataAmount(bytes: Long): String {
        val kb = bytes / 1024f
        val mb = kb / 1024f
        val gb = mb / 1024f
        return when {
            gb >= 1.0f -> String.format("%.2f GB", gb)
            mb >= 1.0f -> String.format("%.1f MB", mb)
            else -> String.format("%.0f KB", kb)
        }
    }
}
