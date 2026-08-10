package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class VpnProtocol(val displayName: String, val description: String) {
    AMNEZIA_WG("AmneziaWG", "WireGuard + Obfuscation against DPI & blocking"),
    WIREGUARD("WireGuard", "High-speed modern UDP tunnel"),
    OPENVPN("OpenVPN", "Classic versatile UDP/TCP protocol"),
    SHADOWSOCKS("Shadowsocks", "Encrypted proxy protocol with obfs"),
    V2RAY_VLESS("V2Ray (VLESS)", "Next-gen obfuscated transport protocol"),
    TROJAN("Trojan", "TLS-encrypted HTTPS camouflage protocol"),
    IKEV2("IKEv2 / IPsec", "Fast and stable mobile connection")
}

@Entity(tableName = "vpn_profiles")
data class VpnProfile(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val protocol: VpnProtocol = VpnProtocol.AMNEZIA_WG,
    val serverAddress: String,
    val locationCountryCode: String, // e.g. "NL", "DE", "US"
    val locationName: String,       // e.g. "Amsterdam, Netherlands"
    val flagEmoji: String,          // e.g. "🇳🇱"
    val configContent: String,      // Raw config (.conf, .ovpn, uri, json)
    val isCustom: Boolean = false,   // User imported or preset
    val isFavorite: Boolean = false,
    val pingMs: Int = 32,
    
    // AmneziaWG Obfuscation Parameters
    val junkPacketCount: Int = 3,       // Jc
    val junkPacketMinSize: Int = 40,     // Jmin
    val junkPacketMaxSize: Int = 70,     // Jmax
    val initPacketMagicHeader: Long = 12345678L,  // S1
    val responseMagicHeader: Long = 87654321L,    // S2
    val cookieMagicHeader: Long = 11223344L,      // H1
    val transportMagicHeader: Long = 44332211L,   // H2
    
    val createdAt: Long = System.currentTimeMillis()
)
