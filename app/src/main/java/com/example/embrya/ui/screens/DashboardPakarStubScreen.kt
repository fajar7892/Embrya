package com.example.embrya.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.embrya.ui.components.EmbryaCard
import com.example.embrya.ui.components.EmbryaTopBar
import com.example.embrya.ui.theme.EmbryaTheme
import com.example.embrya.ui.theme.NavyPrimary

@Composable
fun DashboardPakarStubScreen(
    modifier: Modifier = Modifier,
    onLogout: () -> Unit
) {
    Scaffold(
        topBar = {
            EmbryaTopBar(
                title = "EMBRYA KLINIS",
                subtitle = "Dashboard Pakar — dr. Andini, Sp.OG",
                isNavy = true,
                onLogoutClick = onLogout
            )
        },
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(20.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            EmbryaCard {
                Text(
                    text = "Dashboard Pakar (Layar 6)",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = NavyPrimary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                Text(
                    text = "Layar ini akan berisi statistik pasien (Total 24, Risiko Merah 2, Belum Lapor 3), filter chip risiko, dan daftar pasien terpantau.",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Stub Tahap A — Akan diimplementasikan pada tahap berikutnya.",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.outline,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 393, heightDp = 852)
@Composable
fun DashboardPakarStubScreenPreview() {
    EmbryaTheme {
        DashboardPakarStubScreen(onLogout = {})
    }
}
