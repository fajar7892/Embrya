package com.example.embrya.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.embrya.model.RiskLevel
import com.example.embrya.ui.theme.LocalRiskColors

private data class RiskConfig(
    val containerColor: Color,
    val contentColor: Color,
    val icon: ImageVector,
    val defaultText: String,
    val contentDescription: String
)

@Composable
fun RiskBadge(
    level: RiskLevel,
    modifier: Modifier = Modifier,
    customText: String? = null
) {
    val riskColors = LocalRiskColors.current

    val config = when (level) {
        RiskLevel.GREEN -> RiskConfig(
            containerColor = riskColors.greenContainer,
            contentColor = riskColors.green,
            icon = Icons.Default.CheckCircle,
            defaultText = "AMAN",
            contentDescription = "Status Aman"
        )
        RiskLevel.YELLOW -> RiskConfig(
            containerColor = riskColors.yellowContainer,
            contentColor = riskColors.yellow,
            icon = Icons.Default.Warning,
            defaultText = "WASPADA",
            contentDescription = "Status Waspada"
        )
        RiskLevel.RED -> RiskConfig(
            containerColor = riskColors.redContainer,
            contentColor = riskColors.red,
            icon = Icons.Default.Error,
            defaultText = "SEGERA KE IGD",
            contentDescription = "Status Bahaya / Darurat"
        )
    }

    val displayText = customText ?: config.defaultText

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(config.containerColor)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = config.icon,
            contentDescription = config.contentDescription,
            tint = config.contentColor,
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = displayText,
            color = config.contentColor,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
