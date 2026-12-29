package com.barbar.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.barbar.app.ui.theme.*
import com.barbar.app.viewmodel.BarbarUiState
import com.barbar.app.viewmodel.BarbarViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerC2bScreen(
    state: BarbarUiState,
    viewModel: BarbarViewModel,
    onBack: () -> Unit,
    onBooked: () -> Unit
) {
    var showNewDialog by remember { mutableStateOf(false) }
    var title by remember { mutableStateOf("") }
    var details by remember { mutableStateOf("") }
    var budget by remember { mutableStateOf("1000") }
    var mode by remember { mutableStateOf("AT_HOME") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Custom Requests (C2B)", fontWeight = FontWeight.Bold) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) } },
                actions = {
                    Button(
                        onClick = { showNewDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = BarbarSkyBlue),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.padding(end = 10.dp)
                    ) { Text("+ Post Request", fontSize = 12.sp) }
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
            item {
                Card(colors = CardDefaults.cardColors(containerColor = BarbarSkyBlueSoft), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("How C2B Works", fontWeight = FontWeight.Bold, color = BarbarSkyBlue, fontSize = 14.sp)
                        Text("Post your grooming need & budget → Nearby salons send competitive quotes → Pick the best offer!", fontSize = 12.sp, color = BarbarTextMuted)
                    }
                }
            }

            items(state.c2bRequests) { req ->
                Card(border = BorderStroke(1.dp, BarbarBorder), colors = CardDefaults.cardColors(containerColor = BarbarSurface)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("${req.requestCode} • ${req.serviceMode.replace('_', ' ')}", fontWeight = FontWeight.Bold, color = BarbarSkyBlue, fontSize = 12.sp)
                            Text(req.status, fontWeight = FontWeight.Bold, color = if (req.status == "OPEN") BarbarSuccess else BarbarTextMuted, fontSize = 12.sp)
                        }
                        Text(req.title, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text(req.details, fontSize = 12.sp, color = BarbarTextMuted)
                        Text("Budget: ₹${req.budgetAmount.toInt()} • ${req.preferredDate} at ${req.preferredSlot}", fontWeight = FontWeight.SemiBold, fontSize = 12.sp)

                        if (req.quotes.isNotEmpty()) {
                            HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp), color = BarbarBorder)
                            Text("Salon Quotes (${req.quotes.size})", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            req.quotes.forEach { q ->
                                Card(colors = CardDefaults.cardColors(containerColor = BarbarSurfaceAlt), modifier = Modifier.fillMaxWidth()) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(q.salonName, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                            Text(q.message, fontSize = 11.sp, color = BarbarTextMuted)
                                            Text("Quote: ₹${q.quotedPrice.toInt()}", fontWeight = FontWeight.ExtraBold, color = BarbarSkyBlue, fontSize = 14.sp)
                                        }
                                        if (req.status == "OPEN") {
                                            Button(
                                                onClick = { viewModel.acceptSalonQuote(req.id, q, onBooked) },
                                                colors = ButtonDefaults.buttonColors(containerColor = BarbarSkyBlue),
                                                shape = RoundedCornerShape(8.dp)
                                            ) { Text("Accept", fontSize = 12.sp) }
                                        } else {
                                            Text(q.status, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = if (q.status == "ACCEPTED") BarbarSuccess else BarbarTextMuted)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showNewDialog) {
        AlertDialog(
            onDismissRequest = { showNewDialog = false },
            title = { Text("Post Custom Request (C2B)", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("What do you need?") }, singleLine = true)
                    OutlinedTextField(value = details, onValueChange = { details = it }, label = { Text("Details (people, style, time)") })
                    OutlinedTextField(value = budget, onValueChange = { budget = it }, label = { Text("Your Budget (₹)") }, singleLine = true)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = mode == "AT_HOME", onClick = { mode = "AT_HOME" }, label = { Text("At Home") })
                        FilterChip(selected = mode == "AT_SALON", onClick = { mode = "AT_SALON" }, label = { Text("At Salon") })
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val b = budget.toDoubleOrNull() ?: 500.0
                        if (title.isNotBlank()) {
                            viewModel.postC2bRequest(title, details, mode, "05:30 PM", b)
                            title = ""; details = ""; showNewDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BarbarSkyBlue)
                ) { Text("Post to Salons") }
            },
            dismissButton = { TextButton(onClick = { showNewDialog = false }) { Text("Cancel") } }
        )
    }
}

@Composable
fun SalonC2bLeadsScreen(state: BarbarUiState, viewModel: BarbarViewModel) {
    var quoteTargetId by remember { mutableStateOf<Long?>(null) }
    var quotePrice by remember { mutableStateOf("") }
    var quoteMsg by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize().background(BarbarSurface).padding(16.dp)) {
        Text("Customer Leads (C2B)", fontWeight = FontWeight.Bold, fontSize = 20.sp)
        Text("Send competitive quotes to nearby customer requests.", fontSize = 12.sp, color = BarbarTextMuted)
        Spacer(Modifier.height(12.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(state.c2bRequests) { req ->
                Card(border = BorderStroke(1.dp, BarbarBorder), colors = CardDefaults.cardColors(containerColor = BarbarSurface)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("${req.requestCode} • ${req.customerName}", fontWeight = FontWeight.Bold, color = BarbarSkyBlue, fontSize = 12.sp)
                            Text("Budget: ₹${req.budgetAmount.toInt()}", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                        Text(req.title, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text(req.details, fontSize = 12.sp, color = BarbarTextMuted)
                        Text("${req.serviceMode.replace('_', ' ')} • ${req.city} • ${req.preferredDate} ${req.preferredSlot}", fontSize = 12.sp, color = BarbarTextMuted)

                        if (req.status == "OPEN") {
                            Button(
                                onClick = { quoteTargetId = req.id; quotePrice = "${(req.budgetAmount * 0.95).toInt()}"; quoteMsg = "" },
                                colors = ButtonDefaults.buttonColors(containerColor = BarbarSkyBlue),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) { Text("Send Custom Quote") }
                        } else {
                            Text("Request Accepted", color = BarbarSuccess, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }

    quoteTargetId?.let { targetId ->
        AlertDialog(
            onDismissRequest = { quoteTargetId = null },
            title = { Text("Submit Salon Quote", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = quotePrice, onValueChange = { quotePrice = it }, label = { Text("Your Quoted Price (₹)") }, singleLine = true)
                    OutlinedTextField(value = quoteMsg, onValueChange = { quoteMsg = it }, label = { Text("Offer Note / Inclusions") })
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val p = quotePrice.toDoubleOrNull() ?: 0.0
                        if (p > 0) {
                            viewModel.submitSalonQuote(targetId, p, quoteMsg)
                            quoteTargetId = null
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BarbarSkyBlue)
                ) { Text("Send Quote") }
            },
            dismissButton = { TextButton(onClick = { quoteTargetId = null }) { Text("Cancel") } }
        )
    }
}
