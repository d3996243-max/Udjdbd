package com.example.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.model.ConnectionStatus
import com.example.data.model.LogLevel
import com.example.data.model.VpnProfile
import com.example.data.model.VpnProtocol
import com.example.data.model.VpnStats
import com.example.data.repository.VpnRepository
import com.example.service.AmneziaVpnService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class VpnViewModel(private val repository: VpnRepository) : ViewModel() {

    val profiles: StateFlow<List<VpnProfile>> = repository.allProfiles
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val logs = repository.allLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val connectionStatus: StateFlow<ConnectionStatus> = AmneziaVpnService.connectionStatus
    val vpnStats: StateFlow<VpnStats> = AmneziaVpnService.vpnStats

    private val _selectedProfile = MutableStateFlow<VpnProfile?>(null)
    val selectedProfile: StateFlow<VpnProfile?> = _selectedProfile.asStateFlow()

    private val _selectedProtocol = MutableStateFlow(VpnProtocol.AMNEZIA_WG)
    val selectedProtocol: StateFlow<VpnProtocol> = _selectedProtocol.asStateFlow()

    private val _killSwitchEnabled = MutableStateFlow(false)
    val killSwitchEnabled: StateFlow<Boolean> = _killSwitchEnabled.asStateFlow()

    private val _splitTunnelingEnabled = MutableStateFlow(false)
    val splitTunnelingEnabled: StateFlow<Boolean> = _splitTunnelingEnabled.asStateFlow()

    private val _autoConnectOnWifi = MutableStateFlow(true)
    val autoConnectOnWifi: StateFlow<Boolean> = _autoConnectOnWifi.asStateFlow()

    private val _customDns = MutableStateFlow("xbox-dns.ru, 1.1.1.1, 8.8.8.8")
    val customDns: StateFlow<String> = _customDns.asStateFlow()

    private var userHasCustomDns = false

    private val _mtuSize = MutableStateFlow("1360")
    val mtuSize: StateFlow<String> = _mtuSize.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureDefaultPresetsExist()
            profiles.collect { list ->
                if (list.isNotEmpty()) {
                    if (_selectedProfile.value == null || list.none { it.id == _selectedProfile.value?.id }) {
                        val sel = list.lastOrNull() ?: list.first()
                        _selectedProfile.value = sel
                        _selectedProtocol.value = sel.protocol
                        if (!userHasCustomDns) {
                            val detectedDns = com.example.util.ConfigDetector.parseConfig(sel.configContent, sel.name).dnsServers
                            if (detectedDns.isNotBlank()) {
                                _customDns.value = detectedDns
                            }
                        }
                    }
                } else {
                    _selectedProfile.value = null
                }
            }
        }
    }

    fun selectProfile(profile: VpnProfile) {
        _selectedProfile.value = profile
        _selectedProtocol.value = profile.protocol
        if (!userHasCustomDns) {
            val detectedDns = com.example.util.ConfigDetector.parseConfig(profile.configContent, profile.name).dnsServers
            if (detectedDns.isNotBlank()) {
                _customDns.value = detectedDns
            }
        }
        viewModelScope.launch {
            repository.addLog(
                LogLevel.INFO,
                "Выбран сервер: ${profile.name} [${profile.locationName}] (${profile.protocol.displayName})"
            )
        }
    }

    fun setCustomDns(dns: String) {
        userHasCustomDns = true
        _customDns.value = dns
        viewModelScope.launch {
            repository.addLog(LogLevel.INFO, "Обновлены настройки DNS: $dns")
        }
    }

    fun setMtuSize(mtu: String) {
        _mtuSize.value = mtu
    }

    fun selectProtocol(protocol: VpnProtocol) {
        _selectedProtocol.value = protocol
        val current = _selectedProfile.value
        if (current != null) {
            _selectedProfile.value = current.copy(protocol = protocol)
        }
        viewModelScope.launch {
            repository.addLog(LogLevel.INFO, "Сменен протокол шифрования: ${protocol.displayName}")
        }
    }

    fun toggleConnection(context: Context) {
        val currentStatus = connectionStatus.value
        val profile = selectedProfile.value

        if (profile == null) {
            android.widget.Toast.makeText(
                context,
                "Конфигурация не добавлена! Пожалуйста, добавьте конфиг.",
                android.widget.Toast.LENGTH_LONG
            ).show()
            viewModelScope.launch {
                repository.addLog(LogLevel.ERROR, "Ошибка подключения: конфигурация не добавлена!")
            }
            return
        }

        if (currentStatus == ConnectionStatus.CONNECTED ||
            currentStatus == ConnectionStatus.CONNECTING ||
            currentStatus == ConnectionStatus.CHECKING_NETWORK ||
            currentStatus == ConnectionStatus.RECONNECTING) {
            viewModelScope.launch {
                repository.addLog(LogLevel.INFO, "Запрос на отключение VPN...")
            }
            AmneziaVpnService.stopVpn(context)
        } else {
            val activeDns = _customDns.value.ifBlank {
                com.example.util.ConfigDetector.parseConfig(profile.configContent, profile.name).dnsServers
            }
            viewModelScope.launch {
                repository.addLog(
                    LogLevel.INFO,
                    "Инициализация подключения к ${profile.name} (${_selectedProtocol.value.displayName}) | DNS: $activeDns..."
                )
                if (_selectedProtocol.value == VpnProtocol.AMNEZIA_WG) {
                    repository.addLog(
                        LogLevel.INFO,
                        "Применение параметров обфускации AmneziaWG: Jc=${profile.junkPacketCount}, Jmin=${profile.junkPacketMinSize}, Jmax=${profile.junkPacketMaxSize}"
                    )
                }
            }
            AmneziaVpnService.startVpn(
                context = context,
                profileName = profile.name,
                serverIp = profile.serverAddress,
                protocol = _selectedProtocol.value.displayName,
                dns = activeDns
            )
        }
    }

    fun toggleKillSwitch() {
        _killSwitchEnabled.value = !_killSwitchEnabled.value
        viewModelScope.launch {
            repository.addLog(
                LogLevel.INFO,
                if (_killSwitchEnabled.value) "Kill Switch АКТИВИРОВАН (блокировка при обрыве)" else "Kill Switch ДЕАКТИВИРОВАН"
            )
        }
    }

    fun toggleSplitTunneling() {
        _splitTunnelingEnabled.value = !_splitTunnelingEnabled.value
    }

    fun toggleAutoConnectOnWifi() {
        _autoConnectOnWifi.value = !_autoConnectOnWifi.value
    }

    fun importConfig(
        context: Context? = null,
        name: String,
        configText: String,
        protocol: VpnProtocol = VpnProtocol.AMNEZIA_WG,
        junkCount: Int = 4,
        junkMin: Int = 40,
        junkMax: Int = 70,
        autoConnect: Boolean = true
    ) {
        viewModelScope.launch {
            val detected = com.example.util.ConfigDetector.parseConfig(configText, name)

            val newProfile = VpnProfile(
                name = detected.autoName,
                protocol = detected.protocol,
                serverAddress = detected.serverAddress,
                locationCountryCode = "AUTO",
                locationName = detected.locationName,
                flagEmoji = detected.flagEmoji,
                configContent = configText,
                isCustom = true,
                pingMs = (18..45).random(),
                junkPacketCount = detected.junkCount,
                junkPacketMinSize = detected.junkMin,
                junkPacketMaxSize = detected.junkMax
            )

            val id = repository.addProfile(newProfile)
            val createdProfile = newProfile.copy(id = id)
            _selectedProfile.value = createdProfile
            _selectedProtocol.value = detected.protocol

            repository.addLog(
                LogLevel.SUCCESS,
                "Успешно импортирован конфиг: [${detected.protocol.displayName}] ${detected.autoName} | Сервер: ${detected.serverAddress} | DNS: ${detected.dnsServers}"
            )
            if (detected.protocol == VpnProtocol.AMNEZIA_WG) {
                repository.addLog(
                    LogLevel.INFO,
                    "Параметры AmneziaWG: Jc=${detected.junkCount}, Jmin=${detected.junkMin}, Jmax=${detected.junkMax}"
                )
            }

            if (autoConnect && context != null) {
                repository.addLog(
                    LogLevel.INFO,
                    "Автоматическое подключение к импортированному профилю: ${createdProfile.name}..."
                )
                AmneziaVpnService.startVpn(
                    context = context,
                    profileName = createdProfile.name,
                    serverIp = createdProfile.serverAddress.substringBefore(":"),
                    protocol = createdProfile.protocol.displayName,
                    dns = detected.dnsServers
                )
            }
        }
    }

    fun deleteProfile(profile: VpnProfile) {
        viewModelScope.launch {
            repository.deleteProfile(profile)
            if (_selectedProfile.value?.id == profile.id) {
                val remaining = profiles.value.filter { it.id != profile.id }
                _selectedProfile.value = remaining.firstOrNull()
            }
        }
    }

    fun clearLogs() {
        viewModelScope.launch {
            repository.clearLogs()
        }
    }

    private fun detectProtocolFromText(text: String, fallback: VpnProtocol): VpnProtocol {
        val trimmed = text.trim()
        return when {
            trimmed.contains("Jc =") || trimmed.contains("amnezia") || trimmed.startsWith("amnezia://") -> VpnProtocol.AMNEZIA_WG
            trimmed.contains("[Interface]") && trimmed.contains("[Peer]") -> VpnProtocol.WIREGUARD
            trimmed.contains("client") && trimmed.contains("dev tun") -> VpnProtocol.OPENVPN
            trimmed.startsWith("ss://") -> VpnProtocol.SHADOWSOCKS
            trimmed.startsWith("vless://") || trimmed.startsWith("vmess://") -> VpnProtocol.V2RAY_VLESS
            trimmed.startsWith("trojan://") -> VpnProtocol.TROJAN
            else -> fallback
        }
    }

    private fun extractServerIp(config: String): String {
        val endpointRegex = Regex("""Endpoint\s*=\s*([0-9a-zA-Z.-]+(:[0-9]+)?)""")
        val match = endpointRegex.find(config)
        if (match != null) {
            return match.groupValues[1]
        }
        val remoteRegex = Regex("""remote\s+([0-9a-zA-Z.-]+)""")
        val remoteMatch = remoteRegex.find(config)
        if (remoteMatch != null) {
            return remoteMatch.groupValues[1]
        }
        if (config.startsWith("ss://") || config.startsWith("vless://")) {
            return config.substringAfter("@").substringBefore("/").substringBefore("?").ifBlank { "185.220.101.8" }
        }
        return "185.220.101.8:51820"
    }

    class Factory(private val repository: VpnRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return VpnViewModel(repository) as T
        }
    }
}
