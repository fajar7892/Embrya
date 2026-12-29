package com.example.embrya.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

private val decimalInput = Regex("[0-9]*([.,][0-9]*)?")

@Composable
internal fun DecimalMeasurement(label: String, unit: String, example: String,
                                value: String, change: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = { if (decimalInput.matches(it)) change(it) },
        modifier = Modifier.fillMaxWidth(),
        label = { Text(label) },
        placeholder = { Text("Contoh $example") },
        suffix = { Text(unit) },
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next)
    )
}

@Composable
internal fun PressureFields(top: String, bottom: String, changeTop: (String) -> Unit,
                            changeBottom: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text("Tekanan darah (mmHg)", style = MaterialTheme.typography.titleSmall)
        Text("Jika hasilnya 118/76, isi 118 di angka atas dan 76 di angka bawah.",
            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        androidx.compose.foundation.layout.BoxWithConstraints(Modifier.fillMaxWidth()) {
            if (maxWidth < 300.dp * androidx.compose.ui.platform.LocalDensity.current.fontScale) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    PressureNumber("Angka atas", "Sistolik", top, changeTop, ImeAction.Next, Modifier.fillMaxWidth())
                    PressureNumber("Angka bawah", "Diastolik", bottom, changeBottom, ImeAction.Done, Modifier.fillMaxWidth())
                }
            } else Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            PressureNumber("Angka atas", "Sistolik", top, changeTop, ImeAction.Next, Modifier.weight(1f))
            PressureNumber("Angka bawah", "Diastolik", bottom, changeBottom, ImeAction.Done, Modifier.weight(1f))
            }
        }
        if (bottom.isNotEmpty() && (top.toIntOrNull() ?: 1000) <= bottom.toInt()) {
            Text("Periksa kembali urutannya. Angka atas harus lebih besar dari angka bawah.",
                color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun PressureNumber(label: String, hint: String, value: String,
                           change: (String) -> Unit, action: ImeAction, modifier: Modifier) {
    OutlinedTextField(
        value = value,
        onValueChange = { input -> if (input.length <= 3 && input.all { it in '0'..'9' }) change(input) },
        modifier = modifier,
        label = { Text(label) },
        placeholder = { Text(hint) },
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = action)
    )
}
