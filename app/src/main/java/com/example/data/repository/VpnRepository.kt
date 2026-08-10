package com.example.data.repository

import com.example.data.local.VpnLogDao
import com.example.data.local.VpnProfileDao
import com.example.data.model.LogLevel
import com.example.data.model.VpnLog
import com.example.data.model.VpnProfile
import com.example.data.model.VpnProtocol
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class VpnRepository(
    private val profileDao: VpnProfileDao,
    private val logDao: VpnLogDao
) {
    val allProfiles: Flow<List<VpnProfile>> = profileDao.getAllProfiles()
    val allLogs: Flow<List<VpnLog>> = logDao.getAllLogs()

    suspend fun getProfileById(id: Long): VpnProfile? = profileDao.getProfileById(id)

    suspend fun addProfile(profile: VpnProfile): Long {
        val id = profileDao.insertProfile(profile)
        addLog(LogLevel.INFO, "Импортирован новый профиль: ${profile.name} [${profile.protocol.displayName}]")
        return id
    }

    suspend fun updateProfile(profile: VpnProfile) {
        profileDao.updateProfile(profile)
    }

    suspend fun deleteProfile(profile: VpnProfile) {
        profileDao.deleteProfile(profile)
        addLog(LogLevel.INFO, "Удален профиль: ${profile.name}")
    }

    suspend fun addLog(level: LogLevel, message: String) {
        logDao.insertLog(VpnLog(level = level, message = message))
    }

    suspend fun clearLogs() {
        logDao.clearLogs()
    }

    suspend fun ensureDefaultPresetsExist() {
        // No default mock presets added — user imports their own configuration
    }
}
