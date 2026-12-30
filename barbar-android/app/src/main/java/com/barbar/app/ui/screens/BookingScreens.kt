package com.barbar.app.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.barbar.app.data.model.SalonDto
import com.barbar.app.data.model.ServiceDto
import com.barbar.app.ui.theme.*
import com.barbar.app.viewmodel.BarbarUiState
import com.barbar.app.viewmodel.BarbarViewModel

@Composable
fun AtHomeScreen(
    state: BarbarUiState,
    viewModel: BarbarViewModel,
    onOpenCart: () -> Unit,
    onSwitchLocation: () -> Unit
) {
    if (!state.isServiceable) {
        UnserviceablePlaceholder("Salon at Home", state.selectedCity, state.liveCities, onSwitchLocation)
        return
    }

    Column(modifier = Modifier.fillMaxSize().background(BarbarSurface)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("At Home Services", fontWeight = FontWeight.Bold, fontSize = 20.sp)
                Text("Verified stylists at your doorstep in ${state.selectedCity}", fontSize = 12.sp, color = BarbarTextMuted)
            }
            if (state.cart.isNotEmpty()) {
                Button(
                    onClick = onOpenCart,
                    colors = ButtonDefaults.buttonColors(containerColor = BarbarPink),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Cart (${state.cart.sumOf { it.quantity }})")
                }
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(state.atHomeServices) { service ->
                ServiceCard(
                    service = service,
                    isMember = state.activeMembership != null,
                    onAdd = { viewModel.addToCart(service, "AT_HOME") }
                )
            }
        }
    }
}

@Composable
fun AtSalonScreen(
    state: BarbarUiState,
    viewModel: BarbarViewModel,
    onOpenCart: () -> Unit,
    onSwitchLocation: () -> Unit
) {
    if (!state.isServiceable) {
        UnserviceablePlaceholder("At the Salon", state.selectedCity, state.liveCities, onSwitchLocation)
        return
    }

    val localSalons = remember(state.salons, state.selectedCity) {
        state.salons.filter { it.city.equals(state.selectedCity, ignoreCase = true) }
    }
    var selectedSalon by remember(localSalons) { mutableStateOf<SalonDto?>(localSalons.firstOrNull()) }

    Column(modifier = Modifier.fillMaxSize().background(BarbarSurface)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("At the Salon", fontWeight = FontWeight.Bold, fontSize = 20.sp)
                Text("Zero-wait salon appointments in ${state.selectedCity}", fontSize = 12.sp, color = BarbarTextMuted)
            }
            if (state.cart.isNotEmpty()) {
                Button(
                    onClick = onOpenCart,
                    colors = ButtonDefaults.buttonColors(containerColor = BarbarPink),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Cart (${state.cart.sumOf { it.quantity }})")
                }
            }
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(localSalons) { salon ->
                val isSelected = selectedSalon?.id == salon.id
                FilterChip(
                    selected = isSelected,
                    onClick = { selectedSalon = salon },
                    label = { Text("${salon.name.substringBefore("—").trim()} ★${salon.ratingAvg}") }
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(state.atSalonServices) { service ->
                ServiceCard(
                    service = service,
                    isMember = state.activeMembership != null,
                    onAdd = { viewModel.addToCart(service, "AT_SALON", selectedSalon) }
                )
            }
        }
    }
}

@Composable
private fun ServiceCard(service: ServiceDto, isMember: Boolean, onAdd: () -> Unit) {
    val activePrice = if (isMember) service.memberPrice else service.basePrice
    Card(
        colors = CardDefaults.cardColors(containerColor = BarbarSurface),
        border = BorderStroke(1.dp, BarbarBorder),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(service.categoryName.uppercase(), fontSize = 10.sp, color = BarbarPink, fontWeight = FontWeight.Bold)
                Text(service.name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(service.description, fontSize = 12.sp, color = BarbarTextMuted)
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("₹${activePrice.toInt()}", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = BarbarBlack)
                    Spacer(Modifier.width(8.dp))
                    Text("• ${service.durationMins} mins", fontSize = 12.sp, color = BarbarTextMuted)
                }
            }
            Spacer(Modifier.width(12.dp))
            Button(
                onClick = onAdd,
                colors = ButtonDefaults.buttonColors(containerColor = BarbarBlack),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("ADD", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun UnserviceablePlaceholder(title: String, city: String, liveCities: List<String>, onSwitchLocation: () -> Unit) {
    val cityText = if (liveCities.isNotEmpty()) liveCities.joinToString(", ") else "a registered salon city"
    Column(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(Icons.Default.LocationOff, contentDescription = null, tint = BarbarPink, modifier = Modifier.size(56.dp))
        Spacer(Modifier.height(14.dp))
        Text("$title Not Live in $city", fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Spacer(Modifier.height(8.dp))
        Text("Switch your location to $cityText to explore services.", color = BarbarTextMuted, fontSize = 13.sp)
        Spacer(Modifier.height(20.dp))
        Button(
            onClick = onSwitchLocation,
            colors = ButtonDefaults.buttonColors(containerColor = BarbarPink),
            shape = RoundedCornerShape(10.dp)
        ) {
            Text("Change Location")
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartScreen(
    state: BarbarUiState,
    viewModel: BarbarViewModel,
    onBack: () -> Unit,
    onBookingConfirmed: () -> Unit
) {
    val enabledSlots = remember(state.salonSlotSchedules) {
        state.salonSlotSchedules.filter { it.isEnabled }.map { it.slotTime }.ifEmpty { state.slots }
    }
    var selectedSlot by remember(enabledSlots) { mutableStateOf(enabledSlots.firstOrNull() ?: "10:30 AM") }
    var paymentMode by remember { mutableStateOf("CASH") }
    var usePoints by remember { mutableStateOf(false) }

    val subtotal = state.cart.sumOf {
        val price = if (state.activeMembership != null) it.service.memberPrice else it.service.basePrice
        price * it.quantity
    }
    val canUseBcp = state.user.walletPoints >= 100
    val bcpDiscount = if (usePoints && canUseBcp) kotlin.math.round(subtotal * 0.10).toInt() else 0
    val total = (subtotal - bcpDiscount).coerceAtLeast(0.0)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Your Cart", fontWeight = FontWeight.Bold) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BarbarSurface)
            )
        },
        containerColor = BarbarSurface
    ) { padding ->
        if (state.cart.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.ShoppingCart, contentDescription = null, tint = BarbarTextMuted, modifier = Modifier.size(56.dp))
                    Spacer(Modifier.height(12.dp))
                    Text("Your cart is empty", fontWeight = FontWeight.Bold, fontSize = 17.sp)
                    Text("Add At Home or At the Salon services to book.", color = BarbarTextMuted, fontSize = 13.sp)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(state.cart) { entry ->
                    Card(border = BorderStroke(1.dp, BarbarBorder), colors = CardDefaults.cardColors(containerColor = BarbarSurface)) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                val activeUnitPrice = if (state.activeMembership != null) entry.service.memberPrice else entry.service.basePrice
                                Text(entry.service.name, fontWeight = FontWeight.Bold)
                                Text("${entry.mode.replace('_', ' ')} • ₹${activeUnitPrice.toInt()}", fontSize = 12.sp, color = BarbarTextMuted)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(onClick = { viewModel.updateCartQty(entry.service.id, -1) }) {
                                    Icon(Icons.Default.RemoveCircleOutline, contentDescription = null, tint = BarbarPink)
                                }
                                Text("${entry.quantity}", fontWeight = FontWeight.Bold)
                                IconButton(onClick = { viewModel.updateCartQty(entry.service.id, 1) }) {
                                    Icon(Icons.Default.AddCircleOutline, contentDescription = null, tint = BarbarPink)
                                }
                            }
                        }
                    }
                }

                item {
                    Text("Select Appointment Slot (Tomorrow)", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Spacer(Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(enabledSlots) { slot ->
                            FilterChip(
                                selected = selectedSlot == slot,
                                onClick = { selectedSlot = slot },
                                label = { Text(slot) }
                            )
                        }
                    }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Use 100 BCP for 10% Salon Discount", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                            Text("Available: ${state.user.walletPoints} BCP • Unlocked after haircut selfie", fontSize = 11.sp, color = BarbarTextMuted)
                        }
                        Switch(checked = usePoints && canUseBcp, enabled = canUseBcp, onCheckedChange = { usePoints = it })
                    }
                }

                item {
                    Text("Payment Mode", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        FilterChip(selected = paymentMode == "CASH", onClick = { paymentMode = "CASH" }, label = { Text("Pay After Service (Cash/UPI)") })
                        FilterChip(selected = paymentMode == "ONLINE", onClick = { paymentMode = "ONLINE" }, label = { Text("Pay Online") })
                    }
                }

                item {
                    Card(colors = CardDefaults.cardColors(containerColor = BarbarSurfaceAlt), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Subtotal")
                                Text("₹${subtotal.toInt()}")
                            }
                            if (bcpDiscount > 0) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("100 BCP Discount (10% OFF)", color = BarbarSuccess)
                                    Text("-₹$bcpDiscount", color = BarbarSuccess)
                                }
                            }
                            HorizontalDivider()
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Total Payable", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                Text("₹${total.toInt()}", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = BarbarPink)
                            }
                        }
                    }
                }

                item {
                    Button(
                        onClick = {
                            viewModel.placeBooking("2026-12-30", selectedSlot, paymentMode, if (usePoints && canUseBcp) 100 else 0) {
                                onBookingConfirmed()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = BarbarBlack),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth().height(54.dp)
                    ) {
                        Text("Confirm Booking • ₹${total.toInt()}", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingsScreen(
    state: BarbarUiState,
    onBack: () -> Unit,
    onCancelBooking: (Long) -> Unit = {},
    onUploadSelfiePhotos: (Long, List<String>) -> Unit = { _, _ -> }
) {
    var pendingPhotoBookingId by remember { mutableStateOf<Long?>(null) }
    val multiPhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetMultipleContents()
    ) { uris ->
        val bookingId = pendingPhotoBookingId
        if (bookingId != null && uris.isNotEmpty()) {
            onUploadSelfiePhotos(bookingId, uris.map { it.toString() })
        }
        pendingPhotoBookingId = null
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Bookings", fontWeight = FontWeight.Bold) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BarbarSurface)
            )
        },
        containerColor = BarbarSurface
    ) { padding ->
        if (state.bookings.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text("No bookings yet. Book At Home or At the Salon!", color = BarbarTextMuted)
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(state.bookings) { b ->
                    Card(
                        border = BorderStroke(1.dp, BarbarBorder),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = BarbarSurface)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(b.bookingCode, fontWeight = FontWeight.Bold, color = BarbarSkyBlue)
                                Text(
                                    b.bookingStatus,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (b.bookingStatus == "CANCELLED") BarbarDanger else BarbarSuccess,
                                    fontSize = 12.sp
                                )
                            }
                            Text("${b.serviceMode.replace('_', ' ')} • ${b.appointmentDate} at ${b.slotTime}", fontWeight = FontWeight.Medium)
                            Text(b.salonName ?: b.addressSnapshot, fontSize = 12.sp, color = BarbarTextMuted)
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("Total: ₹${b.totalAmount.toInt()} (${b.paymentMode})", fontWeight = FontWeight.Bold)
                                Surface(color = BarbarSkyBlueSoft, shape = RoundedCornerShape(6.dp)) {
                                    Text(
                                        text = if (b.otpVerified) "OTP: ${b.serviceOtp} ✓" else "Service OTP: ${b.serviceOtp}",
                                        color = BarbarSkyBlue,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                            if (b.otpVerified) {
                                Text(
                                    text = "✓ OTP Verified (${if (b.otpVerifiedStage == "AFTER_SERVICE") "After Service" else "Before Service"})",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = BarbarSuccess
                                )
                            }
                            if (b.selfiePhotos.isNotEmpty()) {
                                Surface(color = Color(0xFFECFDF5), shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth()) {
                                    Text(
                                        text = "✓ ${b.selfiePhotos.size} Haircut Photo(s) Uploaded • Live on Salon Reviews & Photos",
                                        color = Color(0xFF047857),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }
                            if (b.bookingStatus != "ASSIGNED" && b.bookingStatus != "CANCELLED") {
                                Button(
                                    onClick = {
                                        pendingPhotoBookingId = b.id
                                        multiPhotoPicker.launch("image/*")
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = BarbarSkyBlue),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Default.PhotoCamera, contentDescription = null, tint = Color(0xFFFCD34D), modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = if (b.selfiePhotos.isEmpty()) "Upload Haircut Selfie / Photos (Multiple)" else "+ Upload More Haircut Photos",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            if (b.bookingStatus != "CANCELLED" && b.bookingStatus != "COMPLETED") {
                                OutlinedButton(
                                    onClick = { onCancelBooking(b.id) },
                                    border = BorderStroke(1.dp, BarbarDanger.copy(alpha = 0.5f)),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Cancel Booking", color = BarbarDanger, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
