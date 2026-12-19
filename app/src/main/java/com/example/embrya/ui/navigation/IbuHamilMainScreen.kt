package com.example.embrya.ui.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Home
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
import com.example.embrya.model.RiskLevel
import com.example.embrya.ui.screens.BerandaIbuHamilScreen
import com.example.embrya.ui.screens.CekKeluhanScreen
import com.example.embrya.ui.screens.HasilAnalisisScreen
import com.example.embrya.ui.screens.KontrolRutinScreen
import com.example.embrya.ui.theme.TealPrimary
import kotlinx.coroutines.flow.firstOrNull

@Composable
fun IbuHamilMainScreen(
    appContainer: AppContainer,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTabItem by remember { mutableIntStateOf(0) }
    var currentRiskAnalysis by remember { mutableStateOf<RiskLevel?>(null) }
    var currentUser by remember { mutableStateOf<UserEntity?>(null) }

    LaunchedEffect(Unit) {
        val userId = appContainer.sessionManager.currentUserIdFlow.firstOrNull()
        if (userId != null) {
            currentUser = appContainer.dao.getUserById(userId)
        }
    }

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = Color.White,
                contentColor = TealPrimary
            ) {
                NavigationBarItem(
                    selected = selectedTabItem == 0 && currentRiskAnalysis == null,
                    onClick = {
                        selectedTabItem = 0
                        currentRiskAnalysis = null
                    },
                    icon = {
                        Icon(
                            imageVector = Icons.Default.Home,
                            contentDescription = "Beranda"
                        )
                    },
                    label = {
                        Text(
                            text = "Beranda",
                            fontSize = 12.sp,
                            fontWeight = if (selectedTabItem == 0 && currentRiskAnalysis == null) FontWeight.Bold else FontWeight.Normal
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = TealPrimary,
                        selectedTextColor = TealPrimary,
                        indicatorColor = TealPrimary.copy(alpha = 0.15f),
                        unselectedIconColor = Color.Gray,
                        unselectedTextColor = Color.Gray
                    )
                )
                NavigationBarItem(
                    selected = selectedTabItem == 1 || currentRiskAnalysis != null,
                    onClick = {
                        selectedTabItem = 1
                    },
                    icon = {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Assignment,
                            contentDescription = "Cek Harian"
                        )
                    },
                    label = {
                        Text(
                            text = "Cek Harian",
                            fontSize = 12.sp,
                            fontWeight = if (selectedTabItem == 1 || currentRiskAnalysis != null) FontWeight.Bold else FontWeight.Normal
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = TealPrimary,
                        selectedTextColor = TealPrimary,
                        indicatorColor = TealPrimary.copy(alpha = 0.15f),
                        unselectedIconColor = Color.Gray,
                        unselectedTextColor = Color.Gray
                    )
                )
                NavigationBarItem(
                    selected = selectedTabItem == 2 && currentRiskAnalysis == null,
                    onClick = {
                        selectedTabItem = 2
                        currentRiskAnalysis = null
                    },
                    icon = {
                        Icon(
                            imageVector = Icons.Default.Event,
                            contentDescription = "Kontrol Rutin"
                        )
                    },
                    label = {
                        Text(
                            text = "Kontrol Rutin",
                            fontSize = 12.sp,
                            fontWeight = if (selectedTabItem == 2 && currentRiskAnalysis == null) FontWeight.Bold else FontWeight.Normal
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = TealPrimary,
                        selectedTextColor = TealPrimary,
                        indicatorColor = TealPrimary.copy(alpha = 0.15f),
                        unselectedIconColor = Color.Gray,
                        unselectedTextColor = Color.Gray
                    )
                )
            }
        },
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        val screenModifier = Modifier.padding(innerPadding)

        if (currentRiskAnalysis != null) {
            HasilAnalisisScreen(
                riskLevel = currentRiskAnalysis!!,
                onSaveSuccess = {
                    currentRiskAnalysis = null
                    selectedTabItem = 2
                },
                onBackClick = { currentRiskAnalysis = null },
                modifier = screenModifier
            )
        } else {
            when (selectedTabItem) {
                0 -> BerandaIbuHamilScreen(
                    currentUser = currentUser,
                    appContainer = appContainer,
                    onNavigateToCekKeluhan = { selectedTabItem = 1 },
                    onLogout = onLogout,
                    modifier = screenModifier
                )
                1 -> CekKeluhanScreen(
                    currentUser = currentUser,
                    appContainer = appContainer,
                    onAnalyzeResult = { evaluatedRisk, _ ->
                        currentRiskAnalysis = evaluatedRisk
                    },
                    onBackClick = { selectedTabItem = 0 },
                    modifier = screenModifier
                )
                2 -> KontrolRutinScreen(
                    currentUser = currentUser,
                    appContainer = appContainer,
                    onProfileClick = onLogout,
                    modifier = screenModifier
                )
            }
        }
    }
}
