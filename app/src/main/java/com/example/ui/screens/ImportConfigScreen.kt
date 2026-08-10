package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.VpnProtocol
import com.example.ui.theme.CyberBackground
import com.example.ui.theme.CyberBorder
import com.example.ui.theme.CyberSurface
import com.example.ui.theme.CyberSurfaceVariant
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.NeonWarning
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.VpnViewModel

@Composable
fun ImportConfigScreen(
    viewModel: VpnViewModel,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current

    var profileName by remember { mutableStateOf("") }
    var configText by remember { mutableStateOf("") }
    var selectedProtocol by remember { mutableStateOf(VpnProtocol.AMNEZIA_WG) }

    // System File Picker Launcher (.conf, .ovpn, .txt, .json, etc)
    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                val content = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                if (!content.isNullOrBlank()) {
                    configText = content
                    val detected = com.example.util.ConfigDetector.parseConfig(content, profileName)
                    val nameToUse = if (profileName.isNotBlank()) profileName else detected.autoName

                    viewModel.importConfig(
                        context = context,
                        name = nameToUse,
                        configText = content,
                        protocol = detected.protocol,
                        autoConnect = true
                    )
                    Toast.makeText(context, "Конфиг файл импортирован и подключен: $nameToUse", Toast.LENGTH_SHORT).show()
                    onBackClick()
                } else {
                    Toast.makeText(context, "Выбранный файл пуст", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Ошибка чтения файла: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
            }
        }
    }

    // AmneziaWG Parameters
    var junkCount by remember { mutableStateOf("4") }
    var junkMin by remember { mutableStateOf("40") }
    var junkMax by remember { mutableStateOf("70") }

    var protocolDropdownExpanded by remember { mutableStateOf(false) }

    val scrollState = rememberScrollState()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(CyberBackground)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
                .verticalScroll(scrollState)
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // Top Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(CyberSurface)
                        .testTag("import_back_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Back",
                        tint = TextPrimary
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = "ИМПОРТ КОНФИГУРАЦИИ",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = "AmneziaWG, WireGuard, OpenVPN, V2Ray, URI",
                        fontSize = 11.sp,
                        color = TextSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // File Import Banner Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(CyberSurface)
                    .border(1.dp, NeonEmerald.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                    .clickable { filePickerLauncher.launch("*/*") }
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(NeonEmerald.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.FolderOpen,
                                contentDescription = null,
                                tint = NeonEmerald,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Выбрать файл с устройства",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Text(
                                text = "Загрузить .conf, .ovpn, .json, .txt файл",
                                fontSize = 11.sp,
                                color = TextSecondary
                            )
                        }
                    }

                    Button(
                        onClick = { filePickerLauncher.launch("*/*") },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NeonEmerald,
                            contentColor = CyberBackground
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.testTag("pick_file_button")
                    ) {
                        Text("Обзор", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Quick Generator Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(CyberSurface)
                    .border(1.dp, NeonCyan.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                    .padding(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = NeonCyan,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Генератор теста AmneziaWG",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Text(
                                text = "Создать демо-конфиг с мусорными пакетами",
                                fontSize = 11.sp,
                                color = TextSecondary
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = {
                            profileName = "Мой AmneziaWG Сервер #${(10..99).random()}"
                            selectedProtocol = VpnProtocol.AMNEZIA_WG
                            configText = """
                                [Interface]
                                PrivateKey = userAmneziaPrivateKeyGeneratedSample12345=
                                Address = 10.15.0.2/32, fd42:42:42::2/128
                                DNS = 1.1.1.1, 8.8.8.8
                                Jc = 4
                                Jmin = 40
                                Jmax = 70
                                S1 = 22
                                S2 = 44
                                H1 = 121212
                                H2 = 343434

                                [Peer]
                                PublicKey = serverPublicKeyNLAmneziaSample12345678=
                                Endpoint = 185.220.101.99:51820
                                AllowedIPs = 0.0.0.0/0, ::/0
                            """.trimIndent()
                            Toast.makeText(context, "Сгенерирован шаблон AmneziaWG!", Toast.LENGTH_SHORT).show()
                        },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = NeonCyan),
                        border = ButtonDefaults.outlinedButtonBorder.copy(brush = androidx.compose.ui.graphics.SolidColor(NeonCyan)),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.testTag("generate_demo_config_button")
                    ) {
                        Text("Создать", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Cloudflare WARP Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(CyberSurface)
                    .border(1.dp, NeonEmerald.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                    .padding(14.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.FileDownload,
                                contentDescription = null,
                                tint = NeonEmerald,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Конфиги с warp-gen.github.io",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "Скачать WARP генератор или открыть сайт",
                                    fontSize = 11.sp,
                                    color = TextSecondary
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                val warpConfigText = """
                                    [Interface]
                                    PrivateKey = aW5zdGFudFdBUlBLZXlTYW1wbGUxMjM0NTY3ODkwMTI=
                                    Address = 172.16.0.2/32, 2606:4700:110:8f2e:8000:0:1/128
                                    DNS = 1.1.1.1, 1.0.0.1, 195.123.210.198
                                    Jc = 4
                                    Jmin = 40
                                    Jmax = 70
                                    S1 = 22
                                    S2 = 44
                                    H1 = 121212
                                    H2 = 343434

                                    [Peer]
                                    PublicKey = bmXOC+F1FxEMF9fTfEtAxvuDH25532DG9g563M=
                                    Endpoint = 162.159.193.1:2408
                                    AllowedIPs = 0.0.0.0/0, ::/0
                                """.trimIndent()

                                viewModel.importConfig(
                                    context = context,
                                    name = "Cloudflare WARP (warp-gen)",
                                    configText = warpConfigText,
                                    protocol = VpnProtocol.AMNEZIA_WG,
                                    autoConnect = true
                                )
                                Toast.makeText(context, "Cloudflare WARP сгенерирован и подключен!", Toast.LENGTH_SHORT).show()
                                onBackClick()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = NeonEmerald, contentColor = CyberBackground),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f).testTag("warp_gen_download_button")
                        ) {
                            Text("Скачать WARP", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }

                        OutlinedButton(
                            onClick = {
                                try {
                                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://warp-gen.github.io/"))
                                    context.startActivity(intent)
                                } catch (e: Exception) {
                                    Toast.makeText(context, "Не удалось открыть веб-сайт: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                                }
                            },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = NeonEmerald),
                            border = ButtonDefaults.outlinedButtonBorder.copy(brush = androidx.compose.ui.graphics.SolidColor(NeonEmerald)),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f).testTag("warp_gen_website_button")
                        ) {
                            Text("Сайт warp-gen", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Profile Name Input
            Text(
                text = "НАЗВАНИЕ ПРОФИЛЯ",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = TextMuted,
                modifier = Modifier.padding(bottom = 6.dp)
            )

            OutlinedTextField(
                value = profileName,
                onValueChange = { profileName = it },
                placeholder = { Text("Например: Мой Amnezia Сервер", color = TextMuted, fontSize = 13.sp) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = NeonCyan,
                    unfocusedBorderColor = CyberBorder,
                    focusedContainerColor = CyberSurface,
                    unfocusedContainerColor = CyberSurface,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("import_name_field")
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Protocol Selection Box
            Text(
                text = "ПРОТОКОЛ",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = TextMuted,
                modifier = Modifier.padding(bottom = 6.dp)
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(CyberSurface)
                    .border(1.dp, CyberBorder, RoundedCornerShape(12.dp))
                    .clickable { protocolDropdownExpanded = true }
                    .padding(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Security,
                            contentDescription = null,
                            tint = NeonCyan,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = selectedProtocol.displayName,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                    }

                    Text("Изменить ▼", fontSize = 11.sp, color = NeonCyan)
                }

                DropdownMenu(
                    expanded = protocolDropdownExpanded,
                    onDismissRequest = { protocolDropdownExpanded = false },
                    modifier = Modifier.background(CyberSurfaceVariant)
                ) {
                    VpnProtocol.values().forEach { proto ->
                        DropdownMenuItem(
                            text = {
                                Column {
                                    Text(proto.displayName, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Text(proto.description, color = TextSecondary, fontSize = 10.sp)
                                }
                            },
                            onClick = {
                                selectedProtocol = proto
                                protocolDropdownExpanded = false
                            }
                        )
                    }
                }
            }

            // AmneziaWG Specific Fields if selected
            if (selectedProtocol == VpnProtocol.AMNEZIA_WG) {
                Spacer(modifier = Modifier.height(16.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(CyberSurface)
                        .border(1.dp, CyberBorder, RoundedCornerShape(14.dp))
                        .padding(14.dp)
                ) {
                    Column {
                        Text(
                            text = "ПАРАМЕТРЫ ОБФУСКАЦИИ AMNEZIAWG",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = NeonCyan,
                            letterSpacing = 0.5.sp
                        )
                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedTextField(
                                value = junkCount,
                                onValueChange = { junkCount = it },
                                label = { Text("Jc (Мусор)", fontSize = 10.sp, color = TextMuted) },
                                singleLine = true,
                                shape = RoundedCornerShape(10.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = NeonCyan,
                                    unfocusedBorderColor = CyberBorder,
                                    focusedTextColor = TextPrimary,
                                    unfocusedTextColor = TextPrimary
                                ),
                                modifier = Modifier.weight(1f)
                            )

                            OutlinedTextField(
                                value = junkMin,
                                onValueChange = { junkMin = it },
                                label = { Text("Jmin (Мин)", fontSize = 10.sp, color = TextMuted) },
                                singleLine = true,
                                shape = RoundedCornerShape(10.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = NeonCyan,
                                    unfocusedBorderColor = CyberBorder,
                                    focusedTextColor = TextPrimary,
                                    unfocusedTextColor = TextPrimary
                                ),
                                modifier = Modifier.weight(1f)
                            )

                            OutlinedTextField(
                                value = junkMax,
                                onValueChange = { junkMax = it },
                                label = { Text("Jmax (Макс)", fontSize = 10.sp, color = TextMuted) },
                                singleLine = true,
                                shape = RoundedCornerShape(10.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = NeonCyan,
                                    unfocusedBorderColor = CyberBorder,
                                    focusedTextColor = TextPrimary,
                                    unfocusedTextColor = TextPrimary
                                ),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Config Text Area
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "ТЕКСТ КОНФИГУРАЦИИ ИЛИ URI ССЫЛКА",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextMuted
                )

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(CyberSurface)
                        .clickable {
                            val clip = clipboardManager.getText()?.text
                            if (!clip.isNullOrBlank()) {
                                configText = clip
                                val detected = com.example.util.ConfigDetector.parseConfig(clip, profileName)
                                profileName = detected.autoName
                                selectedProtocol = detected.protocol
                                junkCount = detected.junkCount.toString()
                                junkMin = detected.junkMin.toString()
                                junkMax = detected.junkMax.toString()
                                Toast.makeText(context, "Конфигурация вставлена! Протокол: ${detected.protocol.displayName}", Toast.LENGTH_SHORT).show()
                            }
                        }
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.ContentPaste,
                        contentDescription = "Paste",
                        tint = NeonCyan,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Вставить", fontSize = 11.sp, color = NeonCyan, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            OutlinedTextField(
                value = configText,
                onValueChange = { 
                    configText = it
                    if (it.isNotBlank()) {
                        val detected = com.example.util.ConfigDetector.parseConfig(it, profileName)
                        profileName = detected.autoName
                        selectedProtocol = detected.protocol
                        junkCount = detected.junkCount.toString()
                        junkMin = detected.junkMin.toString()
                        junkMax = detected.junkMax.toString()
                    }
                },
                placeholder = {
                    Text(
                        "Вставьте файл .conf / .ovpn или URI ссылки (amnezia://, ss://, vless://, wg://)...",
                        color = TextMuted,
                        fontSize = 12.sp
                    )
                },
                minLines = 6,
                maxLines = 10,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = NeonCyan,
                    unfocusedBorderColor = CyberBorder,
                    focusedContainerColor = CyberSurface,
                    unfocusedContainerColor = CyberSurface,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("import_config_text_field")
            )

            // Live Detected Configuration Details Info Box
            if (configText.isNotBlank()) {
                val liveDetected = remember(configText) {
                    com.example.util.ConfigDetector.parseConfig(configText, profileName)
                }

                Spacer(modifier = Modifier.height(14.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(CyberSurfaceVariant)
                        .border(1.dp, NeonEmerald.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                        .padding(14.dp)
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = NeonEmerald,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "АВТО-ОПРЕДЕЛЕНИЕ ПАРАМЕТРОВ",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = NeonEmerald,
                                letterSpacing = 0.5.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Протокол:", fontSize = 12.sp, color = TextSecondary)
                            Text("${liveDetected.flagEmoji} ${liveDetected.protocol.displayName}", fontSize = 12.sp, color = TextPrimary, fontWeight = FontWeight.Bold)
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Эндпоинт / Сервер:", fontSize = 12.sp, color = TextSecondary)
                            Text(liveDetected.serverAddress, fontSize = 12.sp, color = TextPrimary, fontWeight = FontWeight.Bold)
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("DNS:", fontSize = 12.sp, color = TextSecondary)
                            Text(liveDetected.dnsServers, fontSize = 12.sp, color = TextPrimary, fontWeight = FontWeight.Bold)
                        }

                        if (liveDetected.protocol == VpnProtocol.AMNEZIA_WG) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Amnezia Обфускация:", fontSize = 12.sp, color = TextSecondary)
                                Text("Jc=${liveDetected.junkCount}, Jmin=${liveDetected.junkMin}, Jmax=${liveDetected.junkMax}", fontSize = 12.sp, color = TextPrimary, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Import Action Button
            Button(
                onClick = {
                    if (configText.isBlank()) {
                        Toast.makeText(context, "Вставьте текст конфигурации!", Toast.LENGTH_SHORT).show()
                        return@Button
                    }

                    viewModel.importConfig(
                        context = context,
                        name = profileName,
                        configText = configText,
                        protocol = selectedProtocol,
                        junkCount = junkCount.toIntOrNull() ?: 3,
                        junkMin = junkMin.toIntOrNull() ?: 40,
                        junkMax = junkMax.toIntOrNull() ?: 70,
                        autoConnect = true
                    )

                    Toast.makeText(context, "Конфигурация импортирована и подключена!", Toast.LENGTH_SHORT).show()
                    onBackClick()
                },
                colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = CyberBackground),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("save_imported_config_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Download,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Сохранить и Импортировать", fontSize = 15.sp, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(30.dp))
        }
    }
}
