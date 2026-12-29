package com.barbar.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.barbar.app.ui.theme.*
import com.barbar.app.viewmodel.BarbarUiState
import com.barbar.app.viewmodel.BarbarViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SalonTallyScreen(
    state: BarbarUiState,
    viewModel: BarbarViewModel,
    onBack: () -> Unit
) {
    val todayDate = "2026-12-30"
    val yesterdayDate = "2026-12-29"

    var selectedDate by remember { mutableStateOf(todayDate) }
    var showQuickRow by remember { mutableStateOf(true) }

    var entryTime by remember { mutableStateOf("12:30 PM") }
    var gender by remember { mutableStateOf("MALE") }
    var selectedServiceName by remember { mutableStateOf(state.atSalonServices.firstOrNull()?.name ?: "Classic Haircut") }
    var amountText by remember { mutableStateOf((state.atSalonServices.firstOrNull()?.basePrice?.toInt() ?: 299).toString()) }
    var paymentMode by remember { mutableStateOf("CASH") }

    val todayTotal = state.dailyTally.filter { it.entryDate == todayDate }.sumOf { it.amount }
    val weeklyTotal = state.dailyTally.filter { it.entryDate >= "2026-12-24" && it.entryDate <= todayDate }.sumOf { it.amount }
    val monthlyTotal = state.dailyTally.filter { it.entryDate.startsWith("2026-12") }.sumOf { it.amount }

    val dateEntries = state.dailyTally.filter { it.entryDate == selectedDate }
    val dateTotal = dateEntries.sumOf { it.amount }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Daily Collection Tally", fontWeight = FontWeight.Bold, fontSize = 18.sp) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) } },
                actions = {
                    Button(
                        onClick = { showQuickRow = !showQuickRow },
                        colors = ButtonDefaults.buttonColors(containerColor = BarbarSkyBlue),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.padding(end = 10.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Amount", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BarbarSurface)
            )
        },
        containerColor = BarbarSurface
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. Today / Weekly / Monthly Totals
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TallySummaryCard("Today", "₹${todayTotal.toInt()}", BarbarSkyBlue, Modifier.weight(1f))
                    TallySummaryCard("Weekly", "₹${weeklyTotal.toInt()}", BarbarSuccess, Modifier.weight(1f))
                    TallySummaryCard("Monthly", "₹${monthlyTotal.toInt()}", BarbarBlack, Modifier.weight(1f))
                }
            }

            // 2. Date-Wise Filter
            item {
                Card(colors = CardDefaults.cardColors(containerColor = BarbarSurfaceAlt), shape = RoundedCornerShape(12.dp)) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Check Date-Wise Tally", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text("Date Total: ₹${dateTotal.toInt()}", fontWeight = FontWeight.ExtraBold, color = BarbarSkyBlue, fontSize = 14.sp)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            FilterChip(selected = selectedDate == todayDate, onClick = { selectedDate = todayDate }, label = { Text("Today", fontSize = 12.sp) })
                            FilterChip(selected = selectedDate == yesterdayDate, onClick = { selectedDate = yesterdayDate }, label = { Text("Yesterday", fontSize = 12.sp) })
                            OutlinedTextField(
                                value = selectedDate,
                                onValueChange = { selectedDate = it },
                                singleLine = true,
                                placeholder = { Text("YYYY-MM-DD", fontSize = 11.sp) },
                                colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = Color.White, unfocusedContainerColor = Color.White),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // 3. Quick Row-Wise Add Entry Card
            if (showQuickRow) {
                item {
                    Card(
                        border = BorderStroke(1.2.dp, BarbarSkyBlue.copy(alpha = 0.5f)),
                        colors = CardDefaults.cardColors(containerColor = BarbarSurface),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Quick Add Row ($selectedDate)", fontWeight = FontWeight.Bold, color = BarbarSkyBlue, fontSize = 14.sp)

                            // Timing + Amount side-by-side
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedTextField(
                                    value = entryTime,
                                    onValueChange = { entryTime = it },
                                    label = { Text("Timing", fontSize = 12.sp) },
                                    singleLine = true,
                                    colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = Color.White, unfocusedContainerColor = Color.White),
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = amountText,
                                    onValueChange = { if (it.all { c -> c.isDigit() }) amountText = it },
                                    label = { Text("Amount (₹)", fontSize = 12.sp) },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = Color.White, unfocusedContainerColor = Color.White),
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            // Gender Radio Buttons
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Gender:", fontWeight = FontWeight.SemiBold, fontSize = 12.sp, color = BarbarTextMuted)
                                listOf("MALE" to "Male", "FEMALE" to "Female", "OTHER" to "Other").forEach { (key, label) ->
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.clickable { gender = key }
                                    ) {
                                        RadioButton(
                                            selected = gender == key,
                                            onClick = { gender = key },
                                            colors = RadioButtonDefaults.colors(selectedColor = BarbarSkyBlue)
                                        )
                                        Text(label, fontSize = 12.sp)
                                    }
                                }
                            }

                            // Select Service from Salon's List (auto-fills amount!)
                            Text("Select Service (auto-fills price):", fontWeight = FontWeight.SemiBold, fontSize = 12.sp, color = BarbarTextMuted)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(state.atSalonServices) { svc ->
                                    FilterChip(
                                        selected = selectedServiceName == svc.name,
                                        onClick = {
                                            selectedServiceName = svc.name
                                            amountText = svc.basePrice.toInt().toString()
                                        },
                                        label = { Text("${svc.name} (₹${svc.basePrice.toInt()})", fontSize = 12.sp) }
                                    )
                                }
                            }

                            // Payment Mode + Add Row CTA
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    FilterChip(selected = paymentMode == "CASH", onClick = { paymentMode = "CASH" }, label = { Text("Cash", fontSize = 12.sp) })
                                    FilterChip(selected = paymentMode == "UPI", onClick = { paymentMode = "UPI" }, label = { Text("UPI", fontSize = 12.sp) })
                                }
                                Button(
                                    onClick = {
                                        val amt = amountText.toDoubleOrNull() ?: 0.0
                                        if (amt > 0 && selectedServiceName.isNotBlank()) {
                                            viewModel.addDailyTallyEntry(selectedDate, entryTime, gender, selectedServiceName, amt, paymentMode)
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = BarbarSkyBlue),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text("+ Save Row", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            // 4. Row-Wise Tally Register Table
            item {
                Text("Entries for $selectedDate (${dateEntries.size})", fontWeight = FontWeight.Bold, fontSize = 15.sp)
            }

            if (dateEntries.isEmpty()) {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(vertical = 28.dp), contentAlignment = Alignment.Center) {
                        Text("No tally entries for $selectedDate yet.", color = BarbarTextMuted, fontSize = 13.sp)
                    }
                }
            } else {
                items(dateEntries) { row ->
                    Card(border = BorderStroke(1.dp, BarbarBorder), colors = CardDefaults.cardColors(containerColor = BarbarSurface)) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(row.entryTime, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = BarbarSkyBlue)
                                    Text("• ${row.gender.lowercase().replaceFirstChar { it.uppercase() }}", fontSize = 11.sp, color = BarbarTextMuted)
                                    Text("• ${row.paymentMode}", fontSize = 11.sp, color = BarbarTextMuted)
                                }
                                Text(row.serviceName, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("₹${row.amount.toInt()}", fontWeight = FontWeight.ExtraBold, fontSize = 15.sp, color = BarbarBlack)
                                IconButton(onClick = { viewModel.deleteDailyTallyEntry(row.id) }) {
                                    Icon(Icons.Default.DeleteOutline, contentDescription = "Delete", tint = BarbarTextMuted, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TallySummaryCard(label: String, value: String, color: Color, modifier: Modifier) {
    Card(colors = CardDefaults.cardColors(containerColor = BarbarSurfaceAlt), shape = RoundedCornerShape(12.dp), modifier = modifier) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(label, fontSize = 11.sp, color = BarbarTextMuted)
            Spacer(Modifier.height(2.dp))
            Text(value, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, color = color)
        }
    }
}
