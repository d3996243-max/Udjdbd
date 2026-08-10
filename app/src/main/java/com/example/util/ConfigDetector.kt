package com.example.util

import com.example.data.model.VpnProtocol

data class DetectedConfig(
    val autoName: String,
    val protocol: VpnProtocol,
    val serverAddress: String,
    val locationName: String,
    val flagEmoji: String,
    val dnsServers: String,
    val junkCount: Int,
    val junkMin: Int,
    val junkMax: Int,
    val s1: Int,
    val s2: Int,
    val h1: String,
    val h2: String
)

object ConfigDetector {

    fun parseConfig(rawText: String, fallbackName: String = ""): DetectedConfig {
        val trimmed = rawText.trim()

        // 1. Precise Protocol Auto-Detection
        val protocol = when {
            // AmneziaWG: Check for Amnezia-specific obfuscation keys or scheme
            trimmed.contains("Jc =", ignoreCase = true) ||
                    trimmed.contains("Jc=", ignoreCase = true) ||
                    trimmed.contains("Jmin =", ignoreCase = true) ||
                    trimmed.contains("Jmin=", ignoreCase = true) ||
                    trimmed.contains("S1 =", ignoreCase = true) ||
                    trimmed.contains("H1 =", ignoreCase = true) ||
                    trimmed.contains("amnezia", ignoreCase = true) ||
                    trimmed.startsWith("amnezia://", ignoreCase = true) ||
                    trimmed.startsWith("awg://", ignoreCase = true) -> VpnProtocol.AMNEZIA_WG

            // Standard WireGuard: Interface + Peer without Amnezia keys
            (trimmed.contains("[Interface]", ignoreCase = true) && trimmed.contains("[Peer]", ignoreCase = true)) ||
                    trimmed.startsWith("wg://", ignoreCase = true) ||
                    trimmed.startsWith("wireguard://", ignoreCase = true) -> VpnProtocol.WIREGUARD

            // V2Ray / VLESS / VMess
            trimmed.startsWith("vless://", ignoreCase = true) ||
                    trimmed.startsWith("vmess://", ignoreCase = true) -> VpnProtocol.V2RAY_VLESS

            // Shadowsocks
            trimmed.startsWith("ss://", ignoreCase = true) -> VpnProtocol.SHADOWSOCKS

            // Trojan
            trimmed.startsWith("trojan://", ignoreCase = true) -> VpnProtocol.TROJAN

            // OpenVPN
            trimmed.contains("client", ignoreCase = true) &&
                    (trimmed.contains("dev tun", ignoreCase = true) ||
                     trimmed.contains("<ca>") ||
                     trimmed.contains("proto udp", ignoreCase = true) ||
                     trimmed.contains("proto tcp", ignoreCase = true)) -> VpnProtocol.OPENVPN

            // IKEv2
            trimmed.startsWith("ikev2://", ignoreCase = true) ||
                    trimmed.contains("ikev2", ignoreCase = true) -> VpnProtocol.IKEV2

            else -> VpnProtocol.AMNEZIA_WG
        }

        // 2. Extract Name / Fragment from URI (#Name) or Comments
        var extractedName = ""
        if (trimmed.contains("#")) {
            extractedName = trimmed.substringAfterLast("#").trim()
        }

        // 3. Extract Server Endpoint IP and Port
        var serverAddress = "188.114.97.3:2408"
        val endpointMatch = Regex("""Endpoint\s*=\s*([^\r\n,#\s]+)""", RegexOption.IGNORE_CASE).find(trimmed)
        if (endpointMatch != null) {
            serverAddress = endpointMatch.groupValues[1].trim()
        } else {
            val remoteMatch = Regex("""remote\s+([0-9a-zA-Z.-]+\s+[0-9]+)""", RegexOption.IGNORE_CASE).find(trimmed)
            if (remoteMatch != null) {
                serverAddress = remoteMatch.groupValues[1].replace(Regex("""\s+"""), ":")
            } else if (trimmed.contains("@")) {
                val hostPart = trimmed.substringAfter("@").substringBefore("/").substringBefore("?").substringBefore("#")
                if (hostPart.isNotBlank()) {
                    serverAddress = hostPart
                }
            }
        }

        // 4. Extract DNS
        var dnsServers = "176.99.11.77, 185.162.9.223, 1.1.1.1"
        val dnsMatch = Regex("""DNS\s*=\s*([^\r\n]+)""", RegexOption.IGNORE_CASE).find(trimmed)
        if (dnsMatch != null) {
            val rawDns = dnsMatch.groupValues[1].trim()
            if (rawDns.isNotBlank()) {
                dnsServers = rawDns
            }
        }

        // 5. Extract AmneziaWG Obfuscation Params
        val junkCount = Regex("""Jc\s*=\s*([0-9]+)""", RegexOption.IGNORE_CASE).find(trimmed)?.groupValues?.get(1)?.toIntOrNull() ?: 4
        val junkMin = Regex("""Jmin\s*=\s*([0-9]+)""", RegexOption.IGNORE_CASE).find(trimmed)?.groupValues?.get(1)?.toIntOrNull() ?: 40
        val junkMax = Regex("""Jmax\s*=\s*([0-9]+)""", RegexOption.IGNORE_CASE).find(trimmed)?.groupValues?.get(1)?.toIntOrNull() ?: 70
        val s1 = Regex("""S1\s*=\s*([0-9]+)""", RegexOption.IGNORE_CASE).find(trimmed)?.groupValues?.get(1)?.toIntOrNull() ?: 22
        val s2 = Regex("""S2\s*=\s*([0-9]+)""", RegexOption.IGNORE_CASE).find(trimmed)?.groupValues?.get(1)?.toIntOrNull() ?: 44
        val h1 = Regex("""H1\s*=\s*([0-9a-zA-Z]+)""", RegexOption.IGNORE_CASE).find(trimmed)?.groupValues?.get(1) ?: "121212"
        val h2 = Regex("""H2\s*=\s*([0-9a-zA-Z]+)""", RegexOption.IGNORE_CASE).find(trimmed)?.groupValues?.get(1) ?: "343434"

        // 6. Country & Flag auto-guessing
        val combinedText = "$extractedName $serverAddress $fallbackName".lowercase()
        val (locationName, flag) = when {
            combinedText.contains("nl") || combinedText.contains("amsterdam") || combinedText.contains("netherlands") -> "Нидерланды" to "🇳🇱"
            combinedText.contains("de") || combinedText.contains("frankfurt") || combinedText.contains("germany") -> "Германия" to "🇩🇪"
            combinedText.contains("us") || combinedText.contains("america") || combinedText.contains("new york") -> "США" to "🇺🇸"
            combinedText.contains("fi") || combinedText.contains("helsinki") || combinedText.contains("finland") -> "Финляндия" to "🇫🇮"
            combinedText.contains("tr") || combinedText.contains("istanbul") || combinedText.contains("turkey") -> "Турция" to "🇹🇷"
            combinedText.contains("gb") || combinedText.contains("uk") || combinedText.contains("london") -> "Великобритания" to "🇬🇧"
            combinedText.contains("jp") || combinedText.contains("tokyo") || combinedText.contains("japan") -> "Япония" to "🇯🇵"
            else -> "Быстрый Сервер" to "⚡"
        }

        val finalName = when {
            fallbackName.isNotBlank() -> fallbackName
            extractedName.isNotBlank() -> extractedName
            else -> "VPN $locationName [${protocol.displayName}]"
        }

        return DetectedConfig(
            autoName = finalName,
            protocol = protocol,
            serverAddress = serverAddress,
            locationName = locationName,
            flagEmoji = flag,
            dnsServers = dnsServers,
            junkCount = junkCount,
            junkMin = junkMin,
            junkMax = junkMax,
            s1 = s1,
            s2 = s2,
            h1 = h1,
            h2 = h2
        )
    }
}

