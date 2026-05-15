package com.senac.restapi.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.senac.restapi.ui.theme.TravelBackground
import com.senac.restapi.ui.theme.TravelBlue
import com.senac.restapi.ui.theme.TravelCardBg
import com.senac.restapi.ui.theme.TravelError
import com.senac.restapi.ui.theme.TravelGray
import com.senac.restapi.ui.theme.TravelGreen
import com.senac.restapi.ui.theme.TravelGreenDark
import com.senac.restapi.ui.theme.TravelGreenLight
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TripsScreen(
    userId: Int,
    onCreateTrip: (userId: Int, destino: String, tipo: String, dataInicio: Long, dataFim: Long, orcamento: Double) -> Unit
) {
    var destino by remember { mutableStateOf("") }
    var tipo by remember { mutableStateOf("Lazer") }
    var orcamento by remember { mutableStateOf("") }
    var dataInicio by remember { mutableStateOf<Long?>(null) }
    var dataFim by remember { mutableStateOf<Long?>(null) }
    var expanded by remember { mutableStateOf(false) }
    var showStartDatePicker by remember { mutableStateOf(false) }
    var showEndDatePicker by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }

    val tripTypes = listOf("Lazer", "Negócios")
    val dateFormatter = remember { SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()) }

    fun normalizedBudget(): Double? {
        return orcamento
            .replace(".", "")
            .replace(",", ".")
            .toDoubleOrNull()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(TravelBackground, TravelBlue.copy(alpha = 0.12f))
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Nova Viagem",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = TravelGreenDark
            )

            OutlinedTextField(
                value = destino,
                onValueChange = {
                    destino = it
                    errorMessage = ""
                },
                label = { Text("Destino") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = TravelGreen,
                    unfocusedBorderColor = TravelGreenLight
                )
            )

            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = !expanded }
            ) {
                OutlinedTextField(
                    value = tipo,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Tipo") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = TravelGreen,
                        unfocusedBorderColor = TravelGreenLight
                    )
                )
                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    tripTypes.forEach { item ->
                        DropdownMenuItem(
                            text = { Text(item) },
                            onClick = {
                                tipo = item
                                expanded = false
                            }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = dataInicio?.let { dateFormatter.format(Date(it)) } ?: "",
                onValueChange = {},
                label = { Text("Data início") },
                readOnly = true,
                trailingIcon = {
                    IconButton(onClick = { showStartDatePicker = true }) {
                        Icon(Icons.Default.CalendarToday, contentDescription = "Selecionar data", tint = TravelGreen)
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = TravelGreen,
                    unfocusedBorderColor = TravelGreenLight
                )
            )

            OutlinedTextField(
                value = dataFim?.let { dateFormatter.format(Date(it)) } ?: "",
                onValueChange = {},
                label = { Text("Data fim") },
                readOnly = true,
                trailingIcon = {
                    IconButton(onClick = { showEndDatePicker = true }) {
                        Icon(Icons.Default.CalendarToday, contentDescription = "Selecionar data", tint = TravelGreen)
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = TravelGreen,
                    unfocusedBorderColor = TravelGreenLight
                )
            )

            OutlinedTextField(
                value = orcamento,
                onValueChange = {
                    orcamento = it
                    errorMessage = ""
                },
                label = { Text("Orçamento") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                prefix = { Text("R$ ") },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = TravelGreen,
                    unfocusedBorderColor = TravelGreenLight
                )
            )

            if (errorMessage.isNotEmpty()) {
                Text(errorMessage, color = TravelError, fontSize = 13.sp)
            }

            Spacer(modifier = Modifier.height(4.dp))

            Button(
                onClick = {
                    val budget = normalizedBudget()
                    when {
                        destino.isBlank() -> errorMessage = "Informe o destino"
                        dataInicio == null -> errorMessage = "Informe a data de início"
                        dataFim == null -> errorMessage = "Informe a data de fim"
                        dataFim!! < dataInicio!! -> errorMessage = "Data fim deve ser posterior à data de início"
                        budget == null || budget <= 0.0 -> errorMessage = "Informe um orçamento válido"
                        else -> {
                            onCreateTrip(userId, destino.trim(), tipo, dataInicio!!, dataFim!!, budget)
                            destino = ""
                            tipo = "Lazer"
                            dataInicio = null
                            dataFim = null
                            orcamento = ""
                            errorMessage = ""
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = TravelGreen)
            ) {
                Text("Salvar Viagem", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }

            Text(
                text = "Orçamento atual: ${normalizedBudget()?.let { NumberFormat.getCurrencyInstance(Locale("pt", "BR")).format(it) } ?: "R$ 0,00"}",
                color = TravelGray,
                fontSize = 13.sp
            )
        }
    }

    if (showStartDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = dataInicio ?: System.currentTimeMillis()
        )
        DatePickerDialog(
            onDismissRequest = { showStartDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    dataInicio = datePickerState.selectedDateMillis
                    showStartDatePicker = false
                    errorMessage = ""
                }) {
                    Text("OK", color = TravelGreen)
                }
            },
            dismissButton = {
                TextButton(onClick = { showStartDatePicker = false }) {
                    Text("Cancelar", color = TravelGray)
                }
            },
            colors = DatePickerDefaults.colors(containerColor = TravelCardBg)
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (showEndDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = dataFim ?: dataInicio ?: System.currentTimeMillis()
        )
        DatePickerDialog(
            onDismissRequest = { showEndDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    dataFim = datePickerState.selectedDateMillis
                    showEndDatePicker = false
                    errorMessage = ""
                }) {
                    Text("OK", color = TravelGreen)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEndDatePicker = false }) {
                    Text("Cancelar", color = TravelGray)
                }
            },
            colors = DatePickerDefaults.colors(containerColor = TravelCardBg)
        ) {
            DatePicker(state = datePickerState)
        }
    }
}
