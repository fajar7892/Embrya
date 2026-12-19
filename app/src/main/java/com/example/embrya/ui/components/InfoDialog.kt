package com.example.embrya.ui.components

import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.embrya.ui.theme.EmbryaTheme
import com.example.embrya.ui.theme.TealPrimary

@Composable
fun InfoDialog(
    title: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    bodyText: String? = null,
    icon: ImageVector = Icons.Default.Info,
    dismissText: String = "Tutup",
    content: (@Composable () -> Unit)? = null
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = modifier,
        icon = {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = TealPrimary,
                modifier = Modifier.size(36.dp)
            )
        },
        title = {
            Text(
                text = title,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                textAlign = TextAlign.Center
            )
        },
        text = {
            if (content != null) {
                content()
            } else if (bodyText != null) {
                Text(
                    text = bodyText,
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier
                    .defaultMinSize(minHeight = 44.dp)
                    .padding(horizontal = 8.dp)
            ) {
                Text(
                    text = dismissText,
                    fontWeight = FontWeight.Bold,
                    color = TealPrimary,
                    fontSize = 14.sp
                )
            }
        }
    )
}

@Preview(showBackground = true)
@Composable
fun InfoDialogPreview() {
    EmbryaTheme {
        InfoDialog(
            title = "Akun Demo Embrya",
            bodyText = "Aplikasi ini berjalan dalam mode simulasi/prototipe tanpa backend external.",
            onDismiss = {}
        )
    }
}
