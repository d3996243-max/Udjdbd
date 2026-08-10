package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.data.model.VpnLog
import com.example.data.model.VpnProfile

@Database(
    entities = [VpnProfile::class, VpnLog::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class VpnDatabase : RoomDatabase() {
    abstract fun vpnProfileDao(): VpnProfileDao
    abstract fun vpnLogDao(): VpnLogDao

    companion object {
        @Volatile
        private var INSTANCE: VpnDatabase? = null

        fun getDatabase(context: Context): VpnDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    VpnDatabase::class.java,
                    "amnezia_vpn_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
