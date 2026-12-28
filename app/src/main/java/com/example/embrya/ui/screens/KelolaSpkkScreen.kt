package com.example.embrya.ui.screens

import android.widget.Toast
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.embrya.model.RiskLevel
import com.example.embrya.model.SpkkRule
import com.example.embrya.ui.components.EmbryaCard
import com.example.embrya.ui.components.EmbryaTopBar
import com.example.embrya.ui.components.PrimaryButton
import com.example.embrya.ui.components.RiskBadge
import com.example.embrya.ui.theme.EmbryaTheme
import com.example.embrya.ui.theme.NavyPrimary

@Composable
fun KelolaSpkkScreen(
    modifier: Modifier = Modifier,
    onLogout: () -> Unit
) {
    val context = LocalContext.current

    val rules = remember {
        mutableStateListOf(
            SpkkRule("1", "Tanda Bahaya Preeklamsia", "Sakit kepala hebat + Pandangan kabur", RiskLevel.RED),
            SpkkRule("2", "Hipertensi Kehamilan", "Tekanan Darah ≥ 140/90 mmHg", RiskLevel.RED),
            SpkkRule("3", "Hyperemesis Gravidarum", "Mual muntah berlebih", RiskLevel.YELLOW),
            SpkkRule("4", "Edema Gestasional", "Bengkak wajah/jari berulang", RiskLevel.YELLOW)
        )
    }

    var ruleToEdit by remember { mutableStateOf<SpkkRule?>(null) }
    var isAddingNewRule by remember { mutableStateOf(false) }
    var ruleToDelete by remember { mutableStateOf<SpkkRule?>(null) }

    // State form
    var formName by remember { mutableStateOf("") }
    var formCondition by remember { mutableStateOf("") }
    var formRiskLevel by remember { mutableStateOf(RiskLevel.YELLOW) }

    val scrollState = rememberScrollState()

    // Dialog Add/Edit
    if (isAddingNewRule || ruleToEdit != null) {
        AlertDialog(
            onDismissRequest = {
                isAddingNewRule = false
                ruleToEdit = null
            },
            title = {
                Text(
                    text = if (isAddingNewRule) "Tambah Aturan SPKK" else "Edit Aturan SPKK",
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = formName,
                        onValueChange = { formName = it },
                        label = { Text("Nama Aturan") },
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp)
                    )
                    OutlinedTextField(
                        value = formCondition,
                        onValueChange = { formCondition = it },
                        label = { Text("Kondisi / Gejala") },
                        placeholder = { Text("Misal: Demam tinggi > 38.5 C") },
                        shape = RoundedCornerShape(10.dp)
                    )

                    Text(
                        text = "Tingkat Risiko:",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        RiskLevel.values().forEach { level ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.clickable { formRiskLevel = level }
                            ) {
                                RadioButton(
                                    selected = formRiskLevel == level,
                                    onClick = { formRiskLevel = level }
                                )
                                Text(
                                    text = level.name,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (formName.isBlank() || formCondition.isBlank()) {
                            Toast.makeText(context, "Nama dan kondisi tidak boleh kosong", Toast.LENGTH_SHORT).show()
                            return@TextButton
                        }
                        if (isAddingNewRule) {
                            rules.add(
                                SpkkRule(
                                    id = System.currentTimeMillis().toString(),
                                    name = formName,
                                    condition = formCondition,
                                    riskLevel = formRiskLevel
                                )
                            )
                            Toast.makeText(context, "Aturan baru berhasil ditambahkan", Toast.LENGTH_SHORT).show()
                        } else if (ruleToEdit != null) {
                            val index = rules.indexOfFirst { it.id == ruleToEdit!!.id }
                            if (index != -1) {
                                rules[index] = SpkkRule(
                                    id = ruleToEdit!!.id,
                                    name = formName,
                                    condition = formCondition,
                                    riskLevel = formRiskLevel
                                )
                                Toast.makeText(context, "Aturan berhasil diperbarui", Toast.LENGTH_SHORT).show()
                            }
                        }
                        isAddingNewRule = false
                        ruleToEdit = null
                    }
                ) {
                    Text("Simpan", fontWeight = FontWeight.Bold, color = NavyPrimary)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        isAddingNewRule = false
                        ruleToEdit = null
                    }
                ) {
                    Text("Batal", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        )
    }

    // Dialog Konfirmasi Hapus
    if (ruleToDelete != null) {
        AlertDialog(
            onDismissRequest = { ruleToDelete = null },
            icon = {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Hapus Aturan",
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(36.dp)
                )
            },
            title = {
                Text(
                    text = "Hapus Aturan?",
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp
                )
            },
            text = {
                Text(
                    text = "Apakah Anda yakin ingin menghapus aturan '${ruleToDelete?.name}'?",
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        rules.removeIf { it.id == ruleToDelete?.id }
                        Toast.makeText(context, "Aturan berhasil dihapus", Toast.LENGTH_SHORT).show()
                        ruleToDelete = null
                    }
                ) {
                    Text("Hapus", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { ruleToDelete = null }) {
                    Text("Batal", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        )
    }

    Scaffold(
        topBar = {
            EmbryaTopBar(
                title = "EMBRYA KLINIS",
                subtitle = "Kelola Aturan Keputusan SPKK",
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
                .verticalScroll(scrollState)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            IntensitySettings()
            // Banner Info Simulasi
            Surface(
                color = NavyPrimary.copy(alpha = 0.08f),
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, NavyPrimary.copy(alpha = 0.3f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = "Info SPKK",
                            tint = NavyPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Aturan simulasi · Pengelolaan basis pengetahuan SPKK",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = NavyPrimary
                        )
                    }

                    TextButton(
                        onClick = {
                            formName = ""
                            formCondition = ""
                            formRiskLevel = RiskLevel.YELLOW
                            isAddingNewRule = true
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Tambah Aturan",
                            tint = NavyPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("+ Tambah", color = NavyPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }

            // Header Section
            Text(
                text = "Daftar Aturan Keputusan SPKK (${rules.size})",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            // Items Aturan
            rules.forEach { rule ->
                EmbryaCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = rule.name,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = rule.condition,
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        RiskBadge(level = rule.riskLevel)
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        IconButton(
                            onClick = {
                                ruleToEdit = rule
                                formName = rule.name
                                formCondition = rule.condition
                                formRiskLevel = rule.riskLevel
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Edit Aturan",
                                tint = NavyPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        IconButton(
                            onClick = { ruleToDelete = rule }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Hapus Aturan",
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(30.dp))
        }
    }
}

@Preview(showBackground = true, widthDp = 393, heightDp = 852)
@Composable
fun KelolaSpkkScreenPreview() {
    EmbryaTheme {
        KelolaSpkkScreen(onLogout = {})
    }
}
