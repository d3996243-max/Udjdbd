package com.example.data.local

import androidx.room.TypeConverter
import com.example.data.model.LogLevel
import com.example.data.model.VpnProtocol

class Converters {
    @TypeConverter
    fun fromVpnProtocol(protocol: VpnProtocol): String = protocol.name

    @TypeConverter
    fun toVpnProtocol(value: String): VpnProtocol = try {
        VpnProtocol.valueOf(value)
    } catch (e: Exception) {
        VpnProtocol.AMNEZIA_WG
    }

    @TypeConverter
    fun fromLogLevel(level: LogLevel): String = level.name

    @TypeConverter
    fun toLogLevel(value: String): LogLevel = try {
        LogLevel.valueOf(value)
    } catch (e: Exception) {
        LogLevel.INFO
    }
}
