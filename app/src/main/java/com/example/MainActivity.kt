package com.example

import android.content.Intent
import android.net.VpnService
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import com.example.data.local.VpnDatabase
import com.example.data.repository.VpnRepository
import com.example.ui.AmneziaNavGraph
import com.example.ui.theme.AmneziaVpnTheme
import com.example.viewmodel.VpnViewModel

class MainActivity : ComponentActivity() {

    private val database by lazy { VpnDatabase.getDatabase(this) }
    private val repository by lazy { VpnRepository(database.vpnProfileDao(), database.vpnLogDao()) }
    private val viewModel: VpnViewModel by viewModels { VpnViewModel.Factory(repository) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Prepare system VPN service permission
        val vpnIntent = VpnService.prepare(this)
        if (vpnIntent != null) {
            startActivityForResult(vpnIntent, 0)
        }

        setContent {
            AmneziaVpnTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    AmneziaNavGraph(
                        viewModel = viewModel,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}
