package com.example.embrya.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.embrya.model.RiskLevel
import com.example.embrya.ui.theme.EmbryaTheme
import com.example.embrya.ui.theme.LocalRiskColors

private data class BannerConfig(
    val containerColor: Color,
    val contentColor: Color,
    val icon: ImageVector,
    val titleText: String,
    val descText: String,
    val contentDescription: String
)

@Composable
fun RiskBanner(
    level: RiskLevel,
    modifier: Modifier = Modifier,
    customTitle: String? = null,
    customDesc: String? = null
) {
    val riskColors = LocalRiskColors.current

    val config = when (level) {
        RiskLevel.GREEN -> BannerConfig(
            containerColor = riskColors.greenContainer,
            contentColor = riskColors.green,
            icon = Icons.Default.CheckCircle,
            titleText = "RISIKO RENDAH",
            descText = "KLASIFIKASI RISIKO: HIJAU — Tidak ada tanda bahaya tercatat.",
            contentDescription = "Ikon risiko rendah"
        )
        RiskLevel.YELLOW -> BannerConfig(
            containerColor = riskColors.yellowContainer,
            contentColor = riskColors.yellow,
            icon = Icons.Default.Warning,
            titleText = "WASPADA",
            descText = "KLASIFIKASI RISIKO: KUNING — Terdeteksi gejala yang memerlukan perhatian dan konsultasi.",
            contentDescription = "Ikon Status Waspada"
        )
        RiskLevel.RED -> BannerConfig(
            containerColor = riskColors.redContainer,
            contentColor = riskColors.red,
            icon = Icons.Default.Error,
            titleText = "SEGERA KE IGD",
            descText = "KLASIFIKASI RISIKO: MERAH — Terdeteksi tanda bahaya kehamilan yang membutuhkan tindakan darurat!",
            contentDescription = "Ikon Status Bahaya / Darurat"
        )
    }

    val displayTitle = customTitle ?: config.titleText
    val displayDesc = customDesc ?: config.descText

    Box(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 44.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(config.containerColor)
            .padding(20.dp)
    ) {
        Column(horizontalAlignment = Alignment.Start) {
            Text(
                text = displayDesc,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = config.contentColor.copy(alpha = 0.9f)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = config.icon,
                    contentDescription = config.contentDescription,
                    tint = config.contentColor,
                    modifier = Modifier.size(32.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = displayTitle,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = config.contentColor
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun RiskBannerGreenPreview() {
    EmbryaTheme {
        RiskBanner(level = RiskLevel.GREEN)
    }
}

@Preview(showBackground = true)
@Composable
fun RiskBannerYellowPreview() {
    EmbryaTheme {
        RiskBanner(level = RiskLevel.YELLOW)
    }
}

@Preview(showBackground = true)
@Composable
fun RiskBannerRedPreview() {
    EmbryaTheme {
        RiskBanner(level = RiskLevel.RED)
    }
}
