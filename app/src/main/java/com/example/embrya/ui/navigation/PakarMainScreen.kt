package com.example.embrya.ui.navigation
import kotlinx.coroutines.launch
import androidx.compose.runtime.collectAsState
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.material.icons.filled.Settings
import androidx.compose.foundation.layout.Column
import androidx.compose.ui.unit.dp
import com.example.embrya.ui.screens.Action

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.embrya.data.AppContainer
import com.example.embrya.data.local.UserEntity
import com.example.embrya.ui.screens.DashboardPakarScreen
import com.example.embrya.ui.screens.DetailRekapPasienScreen
import com.example.embrya.ui.screens.KelolaSpkkScreen
import com.example.embrya.ui.theme.NavyPrimary
import kotlinx.coroutines.flow.firstOrNull

@Composable
fun PakarMainScreen(
    appContainer: AppContainer,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTabItem by remember { mutableIntStateOf(0) }
    var selectedPatientDetail by remember { mutableStateOf<UserEntity?>(null) }
    var rules by remember { mutableStateOf(false) }
    androidx.activity.compose.BackHandler(rules || selectedPatientDetail != null || selectedTabItem != 0) {
        if (rules) rules = false else { selectedPatientDetail = null; selectedTabItem = 0 }
    }
    var currentPakar by remember { mutableStateOf<UserEntity?>(null) }

    LaunchedEffect(Unit) {
        val userId = appContainer.sessionManager.currentUserIdFlow.firstOrNull()
        if (userId != null) {
            currentPakar = appContainer.dao.getUserById(userId)
        }
    }

    if (currentPakar == null) return
    val team by appContainer.cloud.team.collectAsState()
    val syncError by appContainer.cloud.status.collectAsState()
    LaunchedEffect(team.patients, syncError) {
        if (selectedPatientDetail?.id !in team.patients || syncError.isNotEmpty()) selectedPatientDetail = null
    }
    if (syncError.isNotEmpty()) {
        androidx.compose.foundation.layout.Column(Modifier.padding(24.dp)) {
            Text("Daftar pasien disembunyikan sampai izin dapat diperiksa kembali.")
            androidx.compose.material3.TextButton(onClick = onLogout) { Text("Keluar dari akun") }
        }
        return
    }
    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = NavyPrimary,
                contentColor = Color.White
            ) {
                NavigationBarItem(
                    selected = selectedTabItem == 0,
                    onClick = {
                        selectedTabItem = 0
                        selectedPatientDetail = null
                    },
                    icon = {
                        Icon(
                            imageVector = Icons.Default.People,
                            contentDescription = "Rekap Pasien"
                        )
                    },
                    label = {
                        Text(
                            text = "Rekap",
                            fontSize = 12.sp,
                            fontWeight = if (selectedTabItem == 0) FontWeight.Bold else FontWeight.Normal
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = NavyPrimary,
                        selectedTextColor = Color.White,
                        indicatorColor = Color.White,
                        unselectedIconColor = Color.White.copy(alpha = 0.6f),
                        unselectedTextColor = Color.White.copy(alpha = 0.6f)
                    )
                )
                NavigationBarItem(
                    selected = selectedTabItem == 1,
                    onClick = {
                        rules = false; selectedTabItem = 1
                        selectedPatientDetail = null
                    },
                    icon = {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Pengaturan"
                        )
                    },
                    label = {
                        Text(
                            text = "Pengaturan",
                            fontSize = 12.sp,
                            fontWeight = if (selectedTabItem == 1) FontWeight.Bold else FontWeight.Normal
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = NavyPrimary,
                        selectedTextColor = Color.White,
                        indicatorColor = Color.White,
                        unselectedIconColor = Color.White.copy(alpha = 0.6f),
                        unselectedTextColor = Color.White.copy(alpha = 0.6f)
                    )
                )
            }
        },
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        val screenModifier = Modifier.padding(innerPadding).consumeWindowInsets(innerPadding)
        when (selectedTabItem) {
            0 -> {
                if (selectedPatientDetail?.id in team.patients) {
                    DetailRekapPasienScreen(
                        patientUser = selectedPatientDetail!!,
                        pakarId = currentPakar!!.id,
                        appContainer = appContainer,
                        onBackClick = { selectedPatientDetail = null },
                        modifier = screenModifier
                    )
                } else {
                    DashboardPakarScreen(
                        currentPakar = currentPakar,
                        appContainer = appContainer,
                        onPatientClick = { patient ->
                            selectedPatientDetail = patient
                        },
                        onLogout = onLogout,
                        modifier = screenModifier
                    )
                }
            }
            1 -> if (!rules) {
                Column(screenModifier.padding(20.dp)) {
                    Text("Pengaturan pakar", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    androidx.compose.foundation.layout.Spacer(Modifier.padding(8.dp))
                    Action("Kelola aturan SPKK", NavyPrimary) { rules = true }
                    androidx.compose.material3.TextButton(onClick = onLogout) { Text("Keluar dari akun") }
                }
            } else KelolaSpkkScreen(
                pakarId = currentPakar!!.id,
                onLogout = onLogout,
                modifier = screenModifier
            )
        }
    }
}
