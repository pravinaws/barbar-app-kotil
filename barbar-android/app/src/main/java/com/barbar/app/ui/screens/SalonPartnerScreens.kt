package com.barbar.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.barbar.app.data.model.BookingDto
import com.barbar.app.ui.theme.*
import com.barbar.app.viewmodel.BarbarUiState
import com.barbar.app.viewmodel.BarbarViewModel
import com.barbar.app.viewmodel.formatPlanExpiryDate
import com.barbar.app.viewmodel.formatPlanLabel

@Composable
private fun SalonPlanExpiryBanner(state: BarbarUiState, onOpenBilling: () -> Unit = {}) {
    val planLabel = formatPlanLabel(state.salonPlanType)
    val expiresOn = formatPlanExpiryDate(state.salonDaysRemaining)
    val isWarning = state.salonDaysRemaining in 1..5
    val bgColor = if (isWarning) Color(0xFFFEF2F2) else Color(0xFFFFFBEB)
    val borderColor = if (isWarning) Color(0xFFFECACA) else Color(0xFFFDE68A)
    val textColor = if (isWarning) Color(0xFFB91C1C) else Color(0xFFB45309)

    Surface(
        onClick = onOpenBilling,
        color = bgColor,
        border = BorderStroke(1.dp, borderColor),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 7.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (isWarning) {
                    "⚠️ Plan expires in ${state.salonDaysRemaining}d ($expiresOn)"
                } else {
                    "$planLabel • Expires $expiresOn (${state.salonDaysRemaining}d)"
                },
                fontSize = 11.sp,
                fontWeight = if (isWarning) FontWeight.Bold else FontWeight.Medium,
                color = textColor,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = if (isWarning) "Renew ›" else "Billing ›",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = textColor
            )
        }
    }
}

@Composable
fun SalonRenewalScreen(
    state: BarbarUiState,
    viewModel: BarbarViewModel,
    onRenewed: () -> Unit,
    onLogout: () -> Unit
) {
    var cycle by remember { mutableStateOf("MONTHLY") }
    val monthlyFee = viewModel.computeSalonMonthlyFee(2, 0)
    val yearlyFee = viewModel.computeSalonYearlyFee(0)
    val isExpired = state.salonDaysRemaining <= 0

    Column(
        modifier = Modifier.fillMaxSize().background(BarbarSurface).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(if (isExpired) "Subscription Expired" else "Partner Renewal", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = if (isExpired) BarbarDanger else BarbarSkyBlue)
            TextButton(onClick = { viewModel.logout(onLogout) }) { Text("Logout", color = BarbarDanger) }
        }
        if (isExpired) {
            Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF2F2)), border = BorderStroke(1.dp, Color(0xFFFECACA))) {
                Text(
                    "🔒 All salon tabs & features are disabled until you complete Monthly or Yearly renewal payment.",
                    color = Color(0xFF991B1B),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            Surface(
                onClick = { cycle = "MONTHLY" },
                color = if (cycle == "MONTHLY") Color(0xFFFFFBEB) else Color.White,
                border = BorderStroke(2.dp, if (cycle == "MONTHLY") BarbarSkyBlue else BarbarBorder),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.weight(1f)
            ) {
                Column(Modifier.padding(14.dp)) {
                    Text("MONTHLY (30d)", fontSize = 11.sp, color = BarbarTextMuted, fontWeight = FontWeight.Bold)
                    Text("₹$monthlyFee/mo", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = BarbarSkyBlue)
                }
            }
            Surface(
                onClick = { cycle = "YEARLY" },
                color = if (cycle == "YEARLY") Color(0xFFFFFBEB) else Color.White,
                border = BorderStroke(2.dp, if (cycle == "YEARLY") BarbarSkyBlue else BarbarBorder),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.weight(1f)
            ) {
                Column(Modifier.padding(14.dp)) {
                    Text("YEARLY • 30% OFF", fontSize = 11.sp, color = BarbarSuccess, fontWeight = FontWeight.Bold)
                    Text("₹$yearlyFee/yr", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = BarbarSkyBlue)
                }
            }
        }
        Button(
            onClick = {
                viewModel.renewSalonSubscription(cycle)
                onRenewed()
            },
            colors = ButtonDefaults.buttonColors(containerColor = BarbarSkyBlue),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().height(50.dp)
        ) {
            Text("Pay ₹${if (cycle == "YEARLY") yearlyFee else monthlyFee} & Unlock Salon", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun SalonDashboardScreen(
    state: BarbarUiState,
    viewModel: BarbarViewModel,
    onOpenBookings: () -> Unit,
    onOpenSchedule: () -> Unit,
    onOpenStore: () -> Unit,
    onOpenTally: () -> Unit,
    onOpenBilling: () -> Unit = {},
    onLogout: () -> Unit
) {
    val pending = state.partnerBookings.count { it.bookingStatus == "ASSIGNED" }
    val confirmed = state.partnerBookings.count { it.bookingStatus == "CONFIRMED" || it.bookingStatus == "IN_PROGRESS" }
    val revenue = state.partnerBookings.filter { it.bookingStatus != "CANCELLED" }.sumOf { it.totalAmount }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(BarbarSurface),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Salon Partner Portal", fontSize = 12.sp, color = BarbarSkyBlue, fontWeight = FontWeight.Bold)
                    Text(state.user.name.ifBlank { "Barbar Studio — Connaught Place" }, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                }
                IconButton(onClick = { viewModel.logout(onLogout) }) {
                    Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Logout", tint = BarbarBlack)
                }
            }
        }

        item {
            SalonPlanExpiryBanner(state, onOpenBilling = onOpenBilling)
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = if (state.salonIsOpen) BarbarSkyBlueSoft else BarbarSurfaceAlt),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(if (state.salonIsOpen) "Salon is OPEN" else "Salon is CLOSED", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = if (state.salonIsOpen) BarbarSkyBlue else BarbarTextMuted)
                        Text("Hours: ${state.salonOpeningTime} – ${state.salonClosingTime}", fontSize = 12.sp, color = BarbarTextMuted)
                    }
                    Switch(
                        checked = state.salonIsOpen,
                        onCheckedChange = { viewModel.toggleSalonOpen(it) },
                        colors = SwitchDefaults.colors(checkedTrackColor = BarbarSkyBlue)
                    )
                }
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KpiCard("Pending", "$pending", BarbarSkyBlue, Modifier.weight(1f))
                KpiCard("Active", "$confirmed", BarbarSuccess, Modifier.weight(1f))
                KpiCard("Revenue", "₹${revenue.toInt()}", BarbarBlack, Modifier.weight(1f))
            }
        }

        item {
            Text("Quick Actions", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = BarbarTextMuted)
            Spacer(Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                DashboardActionButton(
                    title = "Confirm Bookings & Verify OTP",
                    subtitle = "$pending pending • Accept & upload haircut selfie",
                    icon = Icons.Default.EventAvailable,
                    containerColor = BarbarSkyBlue,
                    borderColor = BarbarSkyBlue,
                    iconBg = Color(0x26FFFFFF),
                    iconTint = Color(0xFFFCD34D),
                    titleColor = Color.White,
                    subtitleColor = Color(0xFFFDE68A),
                    onClick = onOpenBookings
                )
                DashboardActionButton(
                    title = "Daily Customer Tally (+ Amount)",
                    subtitle = "Quick walk-in entry, daily & monthly totals",
                    icon = Icons.Default.ReceiptLong,
                    containerColor = Color(0xFFFFFBEB),
                    borderColor = Color(0xFFFCD34D),
                    iconBg = BarbarSkyBlue,
                    iconTint = Color(0xFFFCD34D),
                    titleColor = BarbarSkyBlue,
                    subtitleColor = Color(0xFFB45309),
                    onClick = onOpenTally
                )
                DashboardActionButton(
                    title = "Manage Store Products & Salon Services",
                    subtitle = "Edit store profile, catalog & home visit charges",
                    icon = Icons.Default.Storefront,
                    containerColor = Color.White,
                    borderColor = BarbarBorder,
                    iconBg = BarbarSkyBlueSoft,
                    iconTint = BarbarSkyBlue,
                    titleColor = BarbarBlack,
                    subtitleColor = BarbarTextMuted,
                    onClick = onOpenStore
                )
                DashboardActionButton(
                    title = "Manage Schedule & Time Slots",
                    subtitle = "Hours: ${state.salonOpeningTime} – ${state.salonClosingTime}",
                    icon = Icons.Default.Schedule,
                    containerColor = Color.White,
                    borderColor = BarbarBorder,
                    iconBg = BarbarSurfaceAlt,
                    iconTint = BarbarSkyBlue,
                    titleColor = BarbarBlack,
                    subtitleColor = BarbarTextMuted,
                    onClick = onOpenSchedule
                )
            }
        }
    }
}

@Composable
private fun DashboardActionButton(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    containerColor: Color,
    borderColor: Color,
    iconBg: Color,
    iconTint: Color,
    titleColor: Color,
    subtitleColor: Color,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        color = containerColor,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, borderColor),
        shadowElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier.size(40.dp).background(iconBg, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(20.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = titleColor)
                Text(subtitle, fontSize = 11.sp, color = subtitleColor)
            }
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = subtitleColor)
        }
    }
}

@Composable
private fun KpiCard(label: String, value: String, color: Color, modifier: Modifier) {
    Card(
        colors = CardDefaults.cardColors(containerColor = BarbarSurfaceAlt),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(label, fontSize = 12.sp, color = BarbarTextMuted)
            Spacer(Modifier.height(4.dp))
            Text(value, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = color)
        }
    }
}

@Composable
fun SalonBookingsScreen(state: BarbarUiState, viewModel: BarbarViewModel) {
    var selectedTab by remember { mutableStateOf("PENDING") }
    var otpTarget by remember { mutableStateOf<BookingDto?>(null) }
    var otpInput by remember { mutableStateOf("") }

    val list = when (selectedTab) {
        "PENDING" -> state.partnerBookings.filter { it.bookingStatus == "ASSIGNED" }
        "ACTIVE" -> state.partnerBookings.filter { it.bookingStatus == "CONFIRMED" || it.bookingStatus == "IN_PROGRESS" }
        else -> state.partnerBookings.filter { it.bookingStatus == "COMPLETED" || it.bookingStatus == "CANCELLED" }
    }

    Column(modifier = Modifier.fillMaxSize().background(BarbarSurface)) {
        Text("Manage Bookings", fontWeight = FontWeight.Bold, fontSize = 20.sp, modifier = Modifier.padding(16.dp))
        TabRow(
            selectedTabIndex = listOf("PENDING", "ACTIVE", "DONE").indexOf(selectedTab),
            containerColor = BarbarSurface,
            contentColor = BarbarSkyBlue
        ) {
            Tab(selected = selectedTab == "PENDING", onClick = { selectedTab = "PENDING" }, text = { Text("Pending") })
            Tab(selected = selectedTab == "ACTIVE", onClick = { selectedTab = "ACTIVE" }, text = { Text("Confirmed") })
            Tab(selected = selectedTab == "DONE", onClick = { selectedTab = "DONE" }, text = { Text("Completed") })
        }

        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(list) { b ->
                val statusBg = when (b.bookingStatus) {
                    "CONFIRMED", "IN_PROGRESS" -> Color(0xFFECFDF5)
                    "COMPLETED" -> Color(0xFFFEF3C7)
                    "CANCELLED" -> Color(0xFFFEF2F2)
                    else -> Color(0xFFFFFBEB)
                }
                val statusFg = when (b.bookingStatus) {
                    "CONFIRMED", "IN_PROGRESS" -> Color(0xFF047857)
                    "COMPLETED" -> Color(0xFFB45309)
                    "CANCELLED" -> BarbarDanger
                    else -> Color(0xFF92400E)
                }
                Card(
                    border = BorderStroke(1.dp, BarbarBorder),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column {
                        // Top Header Bar
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFFF8FAFC))
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(b.bookingCode, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp, color = BarbarSkyBlue)
                                Surface(color = BarbarSkyBlueSoft, shape = RoundedCornerShape(6.dp)) {
                                    Text(
                                        b.serviceMode.replace('_', ' '),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFB45309),
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Surface(color = statusBg, shape = RoundedCornerShape(50)) {
                                Text(
                                    b.bookingStatus,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 10.sp,
                                    color = statusFg,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                        HorizontalDivider(color = Color(0xFFF1F5F9))

                        // Body
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text(
                                b.items.joinToString(" + ") { "${it.serviceName}${if (it.quantity > 1) " x${it.quantity}" else ""}" },
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = BarbarBlack
                            )

                            // Slot / Amount / OTP Grid
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color(0xFFF8FAFC), RoundedCornerShape(12.dp))
                                    .padding(10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("SLOT", fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = BarbarTextMuted)
                                    Text(b.slotTime, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = BarbarBlack)
                                    Text(b.appointmentDate, fontSize = 10.sp, color = BarbarTextMuted)
                                }
                                Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("AMOUNT", fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = BarbarTextMuted)
                                    Text("₹${b.totalAmount.toInt()}", fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = BarbarSkyBlue)
                                    Text(b.paymentMode, fontSize = 10.sp, color = BarbarTextMuted)
                                }
                                Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("SERVICE OTP", fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = BarbarTextMuted)
                                    Spacer(Modifier.height(2.dp))
                                    Surface(
                                        color = BarbarSkyBlueSoft,
                                        border = BorderStroke(1.dp, Color(0xFFFCD34D)),
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            b.serviceOtp,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = BarbarSkyBlue,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }

                            // Inline OTP Verification (Before or After Service)
                            if ((b.bookingStatus == "CONFIRMED" || b.bookingStatus == "IN_PROGRESS") && !b.otpVerified) {
                                var otpEntry by remember(b.id) { mutableStateOf("") }
                                var otpStage by remember(b.id) { mutableStateOf("BEFORE_SERVICE") }
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(Color(0xFFFFFBEB), RoundedCornerShape(12.dp))
                                        .padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text("Verify Customer Service OTP (Before or After Service)", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = BarbarSkyBlue)
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        FilterChip(
                                            selected = otpStage == "BEFORE_SERVICE",
                                            onClick = { otpStage = "BEFORE_SERVICE" },
                                            label = { Text("Before Service", fontSize = 11.sp) },
                                            modifier = Modifier.weight(1f)
                                        )
                                        FilterChip(
                                            selected = otpStage == "AFTER_SERVICE",
                                            onClick = { otpStage = "AFTER_SERVICE" },
                                            label = { Text("After Service", fontSize = 11.sp) },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        OutlinedTextField(
                                            value = otpEntry,
                                            onValueChange = { if (it.length <= 4 && it.all(Char::isDigit)) otpEntry = it },
                                            placeholder = { Text("4-digit OTP (${b.serviceOtp})", fontSize = 12.sp) },
                                            singleLine = true,
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedContainerColor = Color.White,
                                                unfocusedContainerColor = Color.White
                                            ),
                                            modifier = Modifier.weight(1f)
                                        )
                                        Button(
                                            onClick = { viewModel.verifyBookingOtp(b.id, otpEntry, otpStage) },
                                            colors = ButtonDefaults.buttonColors(containerColor = BarbarSkyBlue),
                                            shape = RoundedCornerShape(10.dp)
                                        ) { Text("Verify", fontSize = 12.sp, fontWeight = FontWeight.Bold) }
                                    }
                                }
                            } else if (b.otpVerified) {
                                Surface(
                                    color = Color(0xFFECFDF5),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "✓ OTP Verified (${if (b.otpVerifiedStage == "AFTER_SERVICE") "After Service" else "Before Service"})",
                                        color = Color(0xFF047857),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                    )
                                }
                            }

                            if (b.selfiePhotos.isNotEmpty()) {
                                Surface(
                                    color = BarbarSkyBlueSoft,
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "📸 ${b.selfiePhotos.size} Customer Haircut Photo(s) uploaded • Live in Salon Reviews & Photos",
                                        color = Color(0xFFB45309),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                    )
                                }
                            }

                            // Action Footer
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (b.bookingStatus == "ASSIGNED") {
                                    Button(
                                        onClick = { viewModel.updatePartnerBookingStatus(b.id, "CONFIRMED") },
                                        colors = ButtonDefaults.buttonColors(containerColor = BarbarSkyBlue),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.weight(1f)
                                    ) { Text("Accept Booking", fontSize = 12.sp, fontWeight = FontWeight.Bold) }
                                    OutlinedButton(
                                        onClick = { viewModel.updatePartnerBookingStatus(b.id, "CANCELLED") },
                                        border = BorderStroke(1.dp, BarbarDanger),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.weight(1f)
                                    ) { Text("Reject", color = BarbarDanger, fontSize = 12.sp, fontWeight = FontWeight.Bold) }
                                } else if (b.bookingStatus == "IN_PROGRESS") {
                                    Button(
                                        onClick = { viewModel.updatePartnerBookingStatus(b.id, "COMPLETED") },
                                        colors = ButtonDefaults.buttonColors(containerColor = BarbarSuccess),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) { Text("Mark Completed", fontSize = 12.sp, fontWeight = FontWeight.Bold) }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    otpTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { otpTarget = null },
            title = { Text("Enter Service OTP", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text("Ask customer for 4-digit OTP for ${target.bookingCode} (Demo: ${target.serviceOtp})", fontSize = 12.sp, color = BarbarTextMuted)
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(value = otpInput, onValueChange = { if (it.length <= 4) otpInput = it }, placeholder = { Text("4-digit OTP") })
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.updatePartnerBookingStatus(target.id, "IN_PROGRESS", otpInput)
                        otpTarget = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BarbarSkyBlue)
                ) { Text("Verify & Start") }
            },
            dismissButton = { TextButton(onClick = { otpTarget = null }) { Text("Cancel") } }
        )
    }
}

@Composable
fun SalonScheduleScreen(state: BarbarUiState, viewModel: BarbarViewModel) {
    Column(modifier = Modifier.fillMaxSize().background(BarbarSurface).padding(16.dp)) {
        Text("Schedule & Slots", fontWeight = FontWeight.Bold, fontSize = 20.sp)
        Text("Toggle appointment slots ON/OFF for customers.", fontSize = 12.sp, color = BarbarTextMuted)
        Spacer(Modifier.height(16.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(state.salonSlotSchedules) { slot ->
                Card(border = BorderStroke(1.dp, BarbarBorder), colors = CardDefaults.cardColors(containerColor = BarbarSurface)) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(slot.slotTime, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            Text(if (slot.isEnabled) "Available for booking" else "Blocked / Unavailable", fontSize = 12.sp, color = if (slot.isEnabled) BarbarSuccess else BarbarTextMuted)
                        }
                        Switch(
                            checked = slot.isEnabled,
                            onCheckedChange = { viewModel.toggleSalonSlot(slot.slotTime) },
                            colors = SwitchDefaults.colors(checkedTrackColor = BarbarSkyBlue)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SalonStoreScreen(state: BarbarUiState, viewModel: BarbarViewModel) {
    var tab by remember { mutableStateOf("PRODUCTS") }
    var showAddProduct by remember { mutableStateOf(false) }
    var showAddService by remember { mutableStateOf(false) }

    var pName by remember { mutableStateOf("") }
    var pDesc by remember { mutableStateOf("") }
    var pPrice by remember { mutableStateOf("") }
    var pDiscount by remember { mutableStateOf("10") }

    var sName by remember { mutableStateOf("") }
    var sDesc by remember { mutableStateOf("") }
    var sPrice by remember { mutableStateOf("") }
    var sMins by remember { mutableStateOf("30") }
    var sAtHome by remember { mutableStateOf(true) }
    var sHomeCharge by remember { mutableStateOf("99") }

    Column(modifier = Modifier.fillMaxSize().background(BarbarSurface)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Store & Services", fontWeight = FontWeight.Bold, fontSize = 20.sp)
            Button(
                onClick = { if (tab == "PRODUCTS") showAddProduct = true else showAddService = true },
                colors = ButtonDefaults.buttonColors(containerColor = BarbarSkyBlue),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(if (tab == "PRODUCTS") "+ Add Product" else "+ Add Service", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }

        TabRow(selectedTabIndex = if (tab == "PRODUCTS") 0 else 1, containerColor = BarbarSurface, contentColor = BarbarSkyBlue) {
            Tab(selected = tab == "PRODUCTS", onClick = { tab = "PRODUCTS" }, text = { Text("Store Products (${state.salonProducts.size})") })
            Tab(selected = tab == "SERVICES", onClick = { tab = "SERVICES" }, text = { Text("Services (${state.atSalonServices.size})") })
        }

        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (tab == "PRODUCTS") {
                items(state.salonProducts) { p ->
                    val salePrice = (p.price * (100 - p.discountPct) / 100.0).toInt()
                    Card(border = BorderStroke(1.dp, BarbarBorder), colors = CardDefaults.cardColors(containerColor = BarbarSurface)) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(p.category.uppercase(), fontSize = 10.sp, color = BarbarSkyBlue, fontWeight = FontWeight.Bold)
                                Text(p.name, fontWeight = FontWeight.Bold)
                                if (p.description.isNotBlank()) {
                                    Text(p.description, fontSize = 12.sp, color = BarbarTextMuted)
                                }
                                Text(
                                    "₹$salePrice (MRP ₹${p.price.toInt()} • ${p.discountPct}% OFF)",
                                    fontSize = 12.sp,
                                    color = BarbarSkyBlue,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Switch(
                                checked = p.isActive,
                                onCheckedChange = { viewModel.toggleSalonProduct(p.id) },
                                colors = SwitchDefaults.colors(checkedTrackColor = BarbarSkyBlue)
                            )
                        }
                    }
                }
            } else {
                items(state.atSalonServices) { s ->
                    Card(border = BorderStroke(1.dp, BarbarBorder), colors = CardDefaults.cardColors(containerColor = BarbarSurface)) {
                        Row(modifier = Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(s.name, fontWeight = FontWeight.Bold)
                                Text(s.description, fontSize = 12.sp, color = BarbarTextMuted)
                                Text("${s.categoryName} • ${s.durationMins} mins", fontSize = 11.sp, color = BarbarTextMuted)
                            }
                            Text("₹${s.basePrice.toInt()}", fontWeight = FontWeight.ExtraBold, color = BarbarSkyBlue)
                        }
                    }
                }
            }
        }
    }

    if (showAddProduct) {
        AlertDialog(
            onDismissRequest = { showAddProduct = false },
            title = { Text("Add Product for Sale", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = pName, onValueChange = { pName = it }, label = { Text("Product Title") }, singleLine = true)
                    OutlinedTextField(value = pDesc, onValueChange = { pDesc = it }, label = { Text("Description") }, minLines = 2)
                    OutlinedTextField(value = pPrice, onValueChange = { pPrice = it }, label = { Text("Price (₹)") }, singleLine = true)
                    OutlinedTextField(value = pDiscount, onValueChange = { pDiscount = it }, label = { Text("Discount (%)") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val price = pPrice.toDoubleOrNull() ?: 0.0
                        if (pName.isNotBlank() && price > 0) {
                            viewModel.addSalonProduct(pName, pDesc, "Salon Store", price, pDiscount.toIntOrNull() ?: 0)
                            pName = ""; pDesc = ""; pPrice = ""; pDiscount = "10"; showAddProduct = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BarbarSkyBlue)
                ) { Text("Submit for Sale") }
            },
            dismissButton = { TextButton(onClick = { showAddProduct = false }) { Text("Cancel") } }
        )
    }

    if (showAddService) {
        AlertDialog(
            onDismissRequest = { showAddService = false },
            title = { Text("Add New Service", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = sName, onValueChange = { sName = it }, label = { Text("Service Title") }, singleLine = true)
                    OutlinedTextField(value = sDesc, onValueChange = { sDesc = it }, label = { Text("Description") }, minLines = 2)
                    OutlinedTextField(value = sPrice, onValueChange = { sPrice = it }, label = { Text("Price (₹)") }, singleLine = true)
                    OutlinedTextField(value = sMins, onValueChange = { sMins = it }, label = { Text("Duration (mins)") }, singleLine = true)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = sAtHome,
                            onCheckedChange = { sAtHome = it },
                            colors = CheckboxDefaults.colors(checkedColor = BarbarSkyBlue)
                        )
                        Text("Show under Customer At Home (Home Visit)", fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    }
                    if (sAtHome) {
                        OutlinedTextField(
                            value = sHomeCharge,
                            onValueChange = { if (it.all { c -> c.isDigit() }) sHomeCharge = it },
                            label = { Text("Home Visit Charge (₹)") },
                            singleLine = true
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val price = sPrice.toDoubleOrNull() ?: 0.0
                        val visitFee = if (sAtHome) (sHomeCharge.toDoubleOrNull() ?: 0.0) else 0.0
                        if (sName.isNotBlank() && price > 0) {
                            viewModel.addSalonService(sName, sDesc, "Salon Service", sMins.toIntOrNull() ?: 30, price, sAtHome, visitFee)
                            sName = ""; sDesc = ""; sPrice = ""; sMins = "30"; sAtHome = true; sHomeCharge = "99"; showAddService = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BarbarSkyBlue)
                ) { Text("Submit Service") }
            },
            dismissButton = { TextButton(onClick = { showAddService = false }) { Text("Cancel") } }
        )
    }
}
