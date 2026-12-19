package com.example.embrya.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.embrya.model.PatientRecord
import com.example.embrya.model.RiskLevel
import com.example.embrya.ui.theme.EmbryaTheme
import com.example.embrya.ui.theme.LocalRiskColors
import com.example.embrya.ui.theme.NavyPrimary

@Composable
fun PatientRowCard(
    patient: PatientRecord,
    onClick: () -> Unit,
    onRemindClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val riskColors = LocalRiskColors.current

    EmbryaCard(
        modifier = modifier.clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = patient.name,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "${patient.pregnancyAgeWeeks} Mg",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = NavyPrimary
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = patient.summary,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Laporan: ${patient.lastReportDate}",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.outline
                )
            }

            RiskBadge(level = patient.riskLevel)
        }

        if (patient.hasNotReportedWeekly) {
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = riskColors.yellowContainer,
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = "Belum mengisi laporan mingguan",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = riskColors.yellow,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                SecondaryButton(
                    text = "Ingatkan Pasien",
                    onClick = onRemindClick,
                    modifier = Modifier.width(130.dp),
                    borderColor = riskColors.yellow,
                    contentColor = riskColors.yellow
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PatientRowCardPreview() {
    val dummyPatient = PatientRecord(
        id = "1",
        name = "Ibu Siti Aminah",
        pregnancyAgeWeeks = 28,
        riskLevel = RiskLevel.RED,
        summary = "Pusing & bengkak wajah/jari",
        hasNotReportedWeekly = true,
        lastReportDate = "Hari ini, 08:30"
    )
    EmbryaTheme {
        PatientRowCard(
            patient = dummyPatient,
            onClick = {},
            onRemindClick = {}
        )
    }
}
