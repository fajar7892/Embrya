package com.example.embrya.ui.screens

import android.app.DatePickerDialog
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.embrya.ui.components.EmbryaCard
import com.example.embrya.ui.components.EmbryaTopBar
import com.example.embrya.ui.components.PrimaryButton
import com.example.embrya.ui.theme.TealPrimary
import com.example.embrya.ui.viewmodel.AuthUiState
import com.example.embrya.ui.viewmodel.AuthViewModel
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(
    authViewModel: AuthViewModel,
    onRegisterSuccess: (String) -> Unit,
    onBackToLogin: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val authState by authViewModel.uiState.collectAsState()
    val pakarList by authViewModel.pakarList.collectAsState()

    var role by remember { mutableStateOf("IBU_HAMIL") }
    var namaLengkap by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var isPasswordVisible by remember { mutableStateOf(false) }

    // Ibu Hamil fields
    val todayMillis = System.currentTimeMillis()
    val todayEpoch = todayMillis / 86400000L
    var hphtEpoch by remember { mutableLongStateOf(todayEpoch - (28 * 7)) } // default 28 minggu lalu
    var selectedPakarId by remember { mutableStateOf<Long?>(null) }
    var expandedPakarDropdown by remember { mutableStateOf(false) }

    // Pakar fields
    var invitationCode by remember { mutableStateOf("") }
    var noWhatsApp by remember { mutableStateOf("") }

    var errorMessage by remember { mutableStateOf<String?>(null) }

    when (authState) {
        is AuthUiState.Success -> {
            val roleStr = (authState as AuthUiState.Success).role
            onRegisterSuccess(roleStr)
        }
        is AuthUiState.Error -> {
            errorMessage = (authState as AuthUiState.Error).message
        }
        else -> {}
    }

    val scrollState = rememberScrollState()

    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            EmbryaTopBar(
                title = "Pendaftaran Akun Baru",
                subtitle = "Bergabung dengan Sistem Embrya",
                onBackClick = onBackToLogin
            )

            Spacer(modifier = Modifier.height(16.dp))

            EmbryaCard {
                Text(
                    text = "Pilih Peran Akun",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { role = "IBU_HAMIL" }
                    ) {
                        RadioButton(
                            selected = role == "IBU_HAMIL",
                            onClick = { role = "IBU_HAMIL" }
                        )
                        Text(text = "Ibu Hamil", fontWeight = FontWeight.SemiBold)
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { role = "PAKAR" }
                    ) {
                        RadioButton(
                            selected = role == "PAKAR",
                            onClick = { role = "PAKAR" }
                        )
                        Text(text = "Pakar / Nakes", fontWeight = FontWeight.SemiBold)
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                OutlinedTextField(
                    value = namaLengkap,
                    onValueChange = { namaLengkap = it },
                    label = { Text("Nama Lengkap") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Kata Sandi (Min 8 karakter)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    visualTransformation = if (isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation()
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = confirmPassword,
                    onValueChange = { confirmPassword = it },
                    label = { Text("Konfirmasi Kata Sandi") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    visualTransformation = if (isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation()
                )

                if (role == "IBU_HAMIL") {
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "Tanggal HPHT (Hari Pertama Haid Terakhir)",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))

                    val cal = Calendar.getInstance().apply { timeInMillis = hphtEpoch * 86400000L }
                    val formattedHpht = String.format("%02d/%02d/%d", cal.get(Calendar.DAY_OF_MONTH), cal.get(Calendar.MONTH) + 1, cal.get(Calendar.YEAR))

                    OutlinedTextField(
                        value = formattedHpht,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Pilih Tanggal HPHT") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                DatePickerDialog(
                                    context,
                                    { _, year, month, dayOfMonth ->
                                        val chosenCal = Calendar.getInstance().apply {
                                            set(year, month, dayOfMonth, 0, 0, 0)
                                            set(Calendar.MILLISECOND, 0)
                                        }
                                        hphtEpoch = chosenCal.timeInMillis / 86400000L
                                    },
                                    cal.get(Calendar.YEAR),
                                    cal.get(Calendar.MONTH),
                                    cal.get(Calendar.DAY_OF_MONTH)
                                ).apply {
                                    datePicker.maxDate = System.currentTimeMillis()
                                    datePicker.minDate = System.currentTimeMillis() - (42L * 7 * 24 * 60 * 60 * 1000)
                                }.show()
                            },
                        trailingIcon = {
                            IconButton(onClick = {}) {
                                Icon(Icons.Default.CalendarMonth, contentDescription = "Pilih Tanggal HPHT")
                            }
                        },
                        shape = RoundedCornerShape(12.dp)
                    )

                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "Pilih Pakar Pemantau",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))

                    ExposedDropdownMenuBox(
                        expanded = expandedPakarDropdown,
                        onExpandedChange = { expandedPakarDropdown = !expandedPakarDropdown }
                    ) {
                        OutlinedTextField(
                            value = pakarList.firstOrNull { it.id == selectedPakarId }?.namaLengkap ?: "Pilih Dokter / Bidan",
                            onValueChange = {},
                            readOnly = true,
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedPakarDropdown) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(),
                            shape = RoundedCornerShape(12.dp)
                        )
                        ExposedDropdownMenu(
                            expanded = expandedPakarDropdown,
                            onDismissRequest = { expandedPakarDropdown = false }
                        ) {
                            pakarList.forEach { pakar ->
                                DropdownMenuItem(
                                    text = { Text(pakar.namaLengkap) },
                                    onClick = {
                                        selectedPakarId = pakar.id
                                        expandedPakarDropdown = false
                                    }
                                )
                            }
                        }
                    }
                } else {
                    Spacer(modifier = Modifier.height(14.dp))
                    OutlinedTextField(
                        value = noWhatsApp,
                        onValueChange = { noWhatsApp = it },
                        label = { Text("No. WhatsApp (opsional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
                    )

                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = invitationCode,
                        onValueChange = { invitationCode = it },
                        label = { Text("Kode Undangan Pakar") },
                        placeholder = { Text("Masukkan kode undangan") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                }

                if (errorMessage != null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = errorMessage!!,
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                PrimaryButton(
                    text = "Daftar Akun",
                    onClick = {
                        errorMessage = null
                        authViewModel.register(
                            role = role,
                            namaLengkap = namaLengkap,
                            email = email,
                            password = password,
                            confirmPassword = confirmPassword,
                            noWhatsApp = noWhatsApp.ifBlank { null },
                            hpht = if (role == "IBU_HAMIL") hphtEpoch else null,
                            pakarId = if (role == "IBU_HAMIL") selectedPakarId else null,
                            invitationCode = invitationCode
                        )
                    }
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            TextButton(onClick = onBackToLogin) {
                Text("Sudah punya akun? Masuk", color = TealPrimary, fontWeight = FontWeight.Bold)
            }
        }
    }
}
