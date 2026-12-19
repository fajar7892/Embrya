package com.example.embrya.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.embrya.ui.components.EmbryaCard
import com.example.embrya.ui.components.PrimaryButton
import com.example.embrya.ui.theme.EmbryaTheme
import com.example.embrya.ui.theme.NavyPrimary
import com.example.embrya.ui.theme.TealPrimary

enum class UserRole {
    IBU_HAMIL,
    PAKAR
}

@Composable
fun LoginScreen(
    onLoginSuccess: (UserRole) -> Unit,
    modifier: Modifier = Modifier
) {
    var email by remember { mutableStateOf("siti.aminah@email.com") }
    var password by remember { mutableStateOf("password123") }
    var isPasswordVisible by remember { mutableStateOf(false) }
    var selectedRole by remember { mutableStateOf(UserRole.IBU_HAMIL) }
    var showDemoDialog by remember { mutableStateOf(false) }

    val scrollState = rememberScrollState()

    if (showDemoDialog) {
        AlertDialog(
            onDismissRequest = { showDemoDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = "Info Akun Demo",
                    tint = TealPrimary,
                    modifier = Modifier.size(32.dp)
                )
            },
            title = {
                Text(
                    text = "Akun Demo Embrya",
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Aplikasi ini berjalan dalam mode simulasi/prototipe tanpa backend external.",
                        fontSize = 14.sp
                    )
                    Text(
                        text = "• Ibu Hamil / Pendamping:\n  Email: siti.aminah@email.com\n  Profil: Ibu Siti (28 Mg)",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "• Pakar / Nakes:\n  Email: dr.andini@email.com\n  Profil: dr. Andini, Sp.OG",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showDemoDialog = false }) {
                    Text("Mengerti", color = TealPrimary, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = 20.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(12.dp))

            // Logo Perisai-Lokasi
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(TealPrimary.copy(alpha = 0.12f))
            ) {
                Icon(
                    imageVector = Icons.Default.Shield,
                    contentDescription = "Logo Embrya",
                    tint = TealPrimary,
                    modifier = Modifier.size(48.dp)
                )
                Icon(
                    imageVector = Icons.Default.LocationOn,
                    contentDescription = "Lokasi",
                    tint = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Judul & Subjudul
            Text(
                text = "Embrya",
                fontSize = 28.sp,
                fontWeight = FontWeight.ExtraBold,
                color = TealPrimary
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Sistem Pendukung Keputusan Klinis Pemantauan Kesehatan Ibu Hamil",
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                lineHeight = 18.sp,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            TextButton(
                onClick = { showDemoDialog = true },
                modifier = Modifier.height(36.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = "Info Akun Demo",
                    modifier = Modifier.size(16.dp),
                    tint = TealPrimary
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Info Akun Demo Embrya",
                    fontSize = 12.sp,
                    color = TealPrimary,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Kartu "Masuk ke Akun Anda"
            EmbryaCard {
                Text(
                    text = "Masuk ke Akun Anda",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Input Email / No. HP
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email / No. HP") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Input Kata Sandi
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Kata Sandi") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    visualTransformation = if (isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { isPasswordVisible = !isPasswordVisible }) {
                            Icon(
                                imageVector = if (isPasswordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = if (isPasswordVisible) "Sembunyikan Kata Sandi" else "Tampilkan Kata Sandi"
                            )
                        }
                    }
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Section Pilih Peran Akun
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Pilih Peran Akun",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer,
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(
                            text = "Wajib dipilih",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Radio Card 1: Ibu Hamil / Keluarga Pendamping
                val isIbuHamilSelected = selectedRole == UserRole.IBU_HAMIL
                RoleRadioCard(
                    title = "Masuk sebagai Ibu Hamil / Keluarga Pendamping",
                    subtitle = "Pemantauan harian, pengingat suplemen, dan laporan kesehatan.",
                    isSelected = isIbuHamilSelected,
                    accentColor = TealPrimary,
                    onClick = {
                        selectedRole = UserRole.IBU_HAMIL
                        if (email == "dr.andini@email.com") {
                            email = "siti.aminah@email.com"
                        }
                    }
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Radio Card 2: Pakar / Tenaga Kesehatan
                val isPakarSelected = selectedRole == UserRole.PAKAR
                RoleRadioCard(
                    title = "Masuk sebagai Pakar / Tenaga Kesehatan (Sp.OG / Bidan)",
                    subtitle = "Pengelolaan basis pengetahuan SPKK dan pemantauan rekap pasien.",
                    isSelected = isPakarSelected,
                    accentColor = NavyPrimary,
                    onClick = {
                        selectedRole = UserRole.PAKAR
                        if (email == "siti.aminah@email.com") {
                            email = "dr.andini@email.com"
                        }
                    }
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Tombol "Masuk →"
                PrimaryButton(
                    text = "Masuk →",
                    onClick = { onLoginSuccess(selectedRole) },
                    containerColor = if (selectedRole == UserRole.PAKAR) NavyPrimary else TealPrimary
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Footer Text
            Text(
                text = "Aplikasi Embrya • Terhubung dengan Puskesmas & Sp.OG",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.outline,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun RoleRadioCard(
    title: String,
    subtitle: String,
    isSelected: Boolean,
    accentColor: Color,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) accentColor.copy(alpha = 0.08f) else MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(
            width = if (isSelected) 2.dp else 1.dp,
            color = if (isSelected) accentColor else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.Top
        ) {
            RadioButton(
                selected = isSelected,
                onClick = onClick,
                colors = RadioButtonDefaults.colors(
                    selectedColor = accentColor,
                    unselectedColor = MaterialTheme.colorScheme.outline
                )
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = title,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                    if (isSelected) {
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Terpilih",
                            tint = accentColor,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = subtitle,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 16.sp
                )
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 393, heightDp = 852)
@Composable
fun LoginScreenPreview() {
    EmbryaTheme {
        LoginScreen(onLoginSuccess = {})
    }
}
