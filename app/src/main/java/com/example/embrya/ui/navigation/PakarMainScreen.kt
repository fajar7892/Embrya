package com.example.embrya.ui.navigation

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
    var currentPakar by remember { mutableStateOf<UserEntity?>(null) }

    LaunchedEffect(Unit) {
        val userId = appContainer.sessionManager.currentUserIdFlow.firstOrNull()
        if (userId != null) {
            currentPakar = appContainer.dao.getUserById(userId)
        }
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
                        selectedTabItem = 1
                        selectedPatientDetail = null
                    },
                    icon = {
                        Icon(
                            imageVector = Icons.Default.Psychology,
                            contentDescription = "Kelola SPKK"
                        )
                    },
                    label = {
                        Text(
                            text = "Kelola SPKK",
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
        val screenModifier = Modifier.padding(innerPadding)
        when (selectedTabItem) {
            0 -> {
                if (selectedPatientDetail != null) {
                    DetailRekapPasienScreen(
                        patientUser = selectedPatientDetail!!,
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
            1 -> KelolaSpkkScreen(
                onLogout = onLogout,
                modifier = screenModifier
            )
        }
    }
}
