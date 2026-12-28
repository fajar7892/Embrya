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
    var selectedTabItem by androidx.compose.runtime.saveable.rememberSaveable { mutableIntStateOf(0) }
    var currentRiskAnalysis by remember { mutableStateOf<RiskLevel?>(null) }
    var currentUser by remember { mutableStateOf<UserEntity?>(null) }

    LaunchedEffect(Unit) {
        val userId = appContainer.sessionManager.currentUserIdFlow.firstOrNull()
        if (userId != null) {
            currentUser = appContainer.dao.getUserById(userId)
        }
    }

    val mother = currentUser ?: return
    var page by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf("") }
    var week by androidx.compose.runtime.saveable.rememberSaveable {
        mutableIntStateOf(mother.hpht?.let { com.example.embrya.util.PregnancyUtils.pregnancyWeeks(it) } ?: 28)
    }
    androidx.activity.compose.BackHandler(page.isEmpty() && (selectedTabItem != 0 || currentRiskAnalysis != null)) {
        if (currentRiskAnalysis != null) currentRiskAnalysis = null
        else selectedTabItem = if (selectedTabItem == 3) 1 else 0
    }
    if (page.isNotEmpty()) {
        com.example.embrya.ui.screens.MotherTools(mother, appContainer, page, week,
            { week = it }, { page = it }, { page = ""; currentRiskAnalysis = null; selectedTabItem = it })
        return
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
                        indicatorColor = Color(0xFFF2B9C6),
                        unselectedIconColor = Color.Gray,
                        unselectedTextColor = Color.Gray
                    )
                )
                NavigationBarItem(
                    selected = selectedTabItem == 1 || selectedTabItem == 3 || currentRiskAnalysis != null,
                    onClick = {
                        selectedTabItem = 1
                        currentRiskAnalysis = null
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
                            fontWeight = if (selectedTabItem == 1 || selectedTabItem == 3 || currentRiskAnalysis != null) FontWeight.Bold else FontWeight.Normal
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = TealPrimary,
                        selectedTextColor = TealPrimary,
                        indicatorColor = Color(0xFFF2B9C6),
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
                        indicatorColor = Color(0xFFF2B9C6),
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
                emergency = { page = "Darurat" },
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
                    onNavigateToCekKeluhan = { selectedTabItem = 3 },
                    openTool = { page = it },
                    onLogout = onLogout,
                    modifier = screenModifier
                )
                1 -> com.example.embrya.ui.screens.MotherTools(mother, appContainer, "Cek Harian", week,
                    { week = it }, { page = it }, { selectedTabItem = it }, screenModifier)
                3 -> CekKeluhanScreen(
                    initialWeek = week,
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
                    onProfileClick = { page = "RS Rujukan" },
                    modifier = screenModifier
                )
            }
        }
    }
}
