package com.barbar.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.barbar.app.data.model.UserAddressDto
import com.barbar.app.ui.theme.*
import com.barbar.app.viewmodel.BarbarUiState
import com.barbar.app.viewmodel.BarbarViewModel
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(
    state: BarbarUiState,
    onOpenLocation: () -> Unit,
    onOpenCart: () -> Unit,
    onOpenAtHome: () -> Unit,
    onOpenAtSalon: () -> Unit,
    onOpenMembership: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BarbarSurface)
    ) {
        // Top Header: Location Selector + Cart Icon (IMG_5580)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .clickable { onOpenLocation() },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.LocationOn, contentDescription = null, tint = BarbarBlack, modifier = Modifier.size(22.dp))
                Spacer(Modifier.width(6.dp))
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            state.selectedLocationTitle,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = BarbarBlack
                        )
                        Icon(Icons.Default.KeyboardArrowDown, contentDescription = null, tint = BarbarBlack)
                    }
                    Text(
                        state.selectedAddressLine,
                        fontSize = 12.sp,
                        color = BarbarTextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(Modifier.width(12.dp))

            BadgedBox(
                badge = {
                    val count = state.cart.sumOf { it.quantity }
                    if (count > 0) {
                        Badge(containerColor = BarbarPink) { Text("$count", color = Color.White) }
                    }
                }
            ) {
                OutlinedIconButton(
                    onClick = onOpenCart,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, BarbarBorder)
                ) {
                    Icon(Icons.Default.ShoppingCart, contentDescription = "Cart", tint = BarbarBlack)
                }
            }
        }

        if (!state.isServiceable) {
            // Arriving Soon View (Exact match to IMG_5580)
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text("Barbar", color = BarbarPink, fontSize = 36.sp, fontWeight = FontWeight.ExtraBold)
                Spacer(Modifier.height(6.dp))
                Text("ARRIVING SOON", color = BarbarPink, fontSize = 18.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                Spacer(Modifier.height(24.dp))

                Box(
                    modifier = Modifier
                        .size(150.dp)
                        .clip(CircleShape)
                        .background(BarbarPinkSoft),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.ContentCut, contentDescription = null, tint = BarbarPink, modifier = Modifier.size(72.dp))
                }

                Spacer(Modifier.height(28.dp))
                Text(
                    buildAnnotatedString {
                        append("We are currently ")
                        withStyle(SpanStyle(color = BarbarPink, fontWeight = FontWeight.Bold)) {
                            append("live in")
                        }
                    },
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    state.liveCities.joinToString("  |  "),
                    fontSize = 14.sp,
                    color = BarbarTextMuted,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    "Serving 1,00,000+ families across India.",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = BarbarBlack
                )
                Spacer(Modifier.height(24.dp))
                Button(
                    onClick = onOpenLocation,
                    colors = ButtonDefaults.buttonColors(containerColor = BarbarBlack),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Switch to a Live City (e.g. Delhi / Noida)")
                }
            }
        } else {
            // Serviceable Home Dashboard — dynamic by customer's selected mobile city
            val citySalons = state.salons.filter { it.city.equals(state.selectedCity, ignoreCase = true) }.ifEmpty { state.salons }
            val totalSaved = state.bookings.sumOf { it.discountAmount }.toInt() + if (state.activeMembership != null) 120 else 0
            val benefitsUsed = state.bookings.count { it.discountAmount > 0 || it.pointsRedeemed > 0 } + if (state.activeMembership != null) 1 else 0

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .barberSkyPattern()
                                .padding(20.dp)
                        ) {
                            Text("Barbar is LIVE in ${state.selectedCity}! ✨", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                            Spacer(Modifier.height(6.dp))
                            Text("Fresh cuts, sharp fades & relaxing grooming — at your doorstep or top studios near you.", color = Color.White.copy(alpha = 0.92f), fontSize = 13.sp)
                            Spacer(Modifier.height(14.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Button(
                                    onClick = onOpenAtHome,
                                    colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = BarbarSkyBlue),
                                    shape = RoundedCornerShape(10.dp)
                                ) { Text("Book At Home", fontWeight = FontWeight.Bold) }

                                OutlinedButton(
                                    onClick = onOpenAtSalon,
                                    border = BorderStroke(1.dp, Color.White),
                                    shape = RoundedCornerShape(10.dp)
                                ) { Text("Explore Salons", color = Color.White, fontWeight = FontWeight.Bold) }
                            }
                        }
                    }
                }

                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = BarbarSkyBlueSoft),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("🎉 Your Savings & Benefits", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = BarbarSkyBlue)
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                BenefitStatChip("₹$totalSaved", "Total Saved", BarbarSuccess, Modifier.weight(1f))
                                BenefitStatChip("$benefitsUsed", "Benefits Used", BarbarSkyBlue, Modifier.weight(1f))
                                BenefitStatChip("${state.user.walletPoints}", "BCP Wallet", BarbarBlack, Modifier.weight(1f))
                            }
                        }
                    }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        QuickModeCard(
                            title = "Salon at Home",
                            subtitle = "${state.atHomeServices.size} services in ${state.selectedCity}",
                            icon = Icons.Default.Home,
                            modifier = Modifier.weight(1f),
                            onClick = onOpenAtHome
                        )
                        QuickModeCard(
                            title = "Nearby Salons",
                            subtitle = "${citySalons.size} salons • ${state.atSalonServices.size} services",
                            icon = Icons.Default.Storefront,
                            modifier = Modifier.weight(1f),
                            onClick = onOpenAtSalon
                        )
                    }
                }

                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = BarbarSurfaceAlt),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenMembership() }
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("👑 Barbar Membership", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = BarbarSkyBlue)
                                Text("Save up to 25% on every visit in ${state.selectedCity}", fontSize = 13.sp, color = BarbarTextMuted)
                            }
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = BarbarSkyBlue)
                        }
                    }
                }

                item {
                    Text("Top Salons in ${state.selectedCity} (${citySalons.size})", fontWeight = FontWeight.Bold, fontSize = 17.sp)
                }

                items(citySalons) { salon ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = BarbarSurface),
                        border = BorderStroke(1.dp, BarbarBorder),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenAtSalon() }
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(BarbarPinkSoft),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Storefront, contentDescription = null, tint = BarbarPink)
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(salon.name, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                Text(salon.address, fontSize = 12.sp, color = BarbarTextMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Spacer(Modifier.height(4.dp))
                                Text("★ ${salon.ratingAvg} (${salon.reviewCount}) • ${salon.distanceKm} km • ${salon.genderType}", fontSize = 12.sp, color = BarbarPink, fontWeight = FontWeight.Medium)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickModeCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = BarbarSurfaceAlt),
        shape = RoundedCornerShape(14.dp),
        modifier = modifier.clickable { onClick() }
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Icon(icon, contentDescription = null, tint = BarbarSkyBlue, modifier = Modifier.size(28.dp))
            Spacer(Modifier.height(10.dp))
            Text(title, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Text(subtitle, fontSize = 12.sp, color = BarbarTextMuted)
        }
    }
}

@Composable
private fun BenefitStatChip(value: String, label: String, color: Color, modifier: Modifier) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(10.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp, color = color)
            Text(label, fontSize = 10.sp, color = BarbarTextMuted)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SelectLocationScreen(
    state: BarbarUiState,
    viewModel: BarbarViewModel,
    onBack: () -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val scope = rememberCoroutineScope()

    val curatedPlaces = remember {
        listOf(
            com.barbar.app.data.model.LocationSearchItemDto("Connaught Place", "Block B, Inner Circle, Connaught Place, New Delhi 110001", "Delhi", 28.6315, 77.2167),
            com.barbar.app.data.model.LocationSearchItemDto("Hauz Khas", "Main Market, Hauz Khas, New Delhi 110016", "Delhi", 28.5494, 77.2001),
            com.barbar.app.data.model.LocationSearchItemDto("Sector 18", "G-14, Sector 18 Market, Noida, UP 201301", "Noida", 28.5708, 77.3260),
            com.barbar.app.data.model.LocationSearchItemDto("DLF CyberHub", "Tower 8B, DLF Cyber City, Gurugram, Haryana", "Gurugram", 28.4949, 77.0895),
            com.barbar.app.data.model.LocationSearchItemDto("Sector 15 Market", "HUDA Market, Sector 15, Faridabad, Haryana", "Faridabad", 28.3974, 77.3210),
            com.barbar.app.data.model.LocationSearchItemDto("Indirapuram", "Ahinsa Khand 2, Indirapuram, Ghaziabad, UP", "Ghaziabad", 28.6415, 77.3714),
            com.barbar.app.data.model.LocationSearchItemDto("Khadakpada", "Raunak City-2, Block-D4, Khadakpada, Kalyan West 421301", "Kalyan", 19.2403, 73.1305),
            com.barbar.app.data.model.LocationSearchItemDto("Bandra West", "Linking Road, Bandra West, Mumbai, Maharashtra", "Mumbai", 19.0596, 72.8295)
        )
    }

    var query by remember { mutableStateOf("") }
    var searchResults by remember { mutableStateOf<List<com.barbar.app.data.model.LocationSearchItemDto>>(emptyList()) }
    var pinnedLocation by remember {
        mutableStateOf(
            com.barbar.app.data.model.LocationSearchItemDto(
                state.selectedLocationTitle,
                state.selectedAddressLine,
                state.selectedCity,
                28.6315,
                77.2167
            )
        )
    }
    var mapViewRef by remember { mutableStateOf<org.osmdroid.views.MapView?>(null) }
    var pendingPinCoords by remember { mutableStateOf<Pair<Double, Double>?>(null) }
    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current

    // Properly bind OSMDroid MapView lifecycle to avoid memory/thread leaks
    DisposableEffect(lifecycleOwner, mapViewRef) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            when (event) {
                androidx.lifecycle.Lifecycle.Event.ON_RESUME -> mapViewRef?.onResume()
                androidx.lifecycle.Lifecycle.Event.ON_PAUSE -> mapViewRef?.onPause()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            mapViewRef?.onDetach()
        }
    }

    // Debounce reverse-geocoding (400ms) so panning map never spams Nominatim
    LaunchedEffect(pendingPinCoords) {
        val coords = pendingPinCoords ?: return@LaunchedEffect
        kotlinx.coroutines.delay(400L)
        val (lat, lng) = coords
        val rev = runCatching {
            com.barbar.app.data.remote.ApiClient.service.reverseGeocode(lat, lng).location
        }.getOrNull()
        pinnedLocation = rev ?: curatedPlaces.minByOrNull {
            kotlin.math.hypot(it.lat - lat, it.lng - lng)
        }?.copy(lat = lat, lng = lng) ?: pinnedLocation.copy(lat = lat, lng = lng)
    }

    // Trigger OpenStreetMap search as user types
    LaunchedEffect(query) {
        if (query.trim().length >= 2) {
            val remote = runCatching {
                com.barbar.app.data.remote.ApiClient.service.searchLocations(query.trim()).results
            }.getOrNull()
            searchResults = if (!remote.isNullOrEmpty()) {
                remote
            } else {
                curatedPlaces.filter {
                    it.title.contains(query, true) || it.city.contains(query, true) || it.fullAddress.contains(query, true)
                }
            }
        } else {
            searchResults = emptyList()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Select a location", fontWeight = FontWeight.Bold, fontSize = 18.sp) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BarbarSurface)
            )
        },
        containerColor = BarbarSurface
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Search Bar (white background)
            Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Search area, city or landmark (OpenStreetMap)") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = BarbarSkyBlue) },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(onClick = { query = "" }) {
                                Icon(Icons.Default.Close, contentDescription = "Clear")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        focusedBorderColor = BarbarSkyBlue,
                        unfocusedBorderColor = BarbarBorder
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Live Search Results List (selecting moves pin & sets listing area)
            if (searchResults.isNotEmpty()) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, BarbarBorder),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    LazyColumn(modifier = Modifier.heightIn(max = 220.dp)) {
                        items(searchResults) { item ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        pinnedLocation = item
                                        query = ""
                                        searchResults = emptyList()
                                        mapViewRef?.controller?.animateTo(org.osmdroid.util.GeoPoint(item.lat, item.lng))
                                        viewModel.selectLocation(
                                            UserAddressDto(
                                                id = System.currentTimeMillis(),
                                                label = "OTHER",
                                                title = item.title,
                                                fullAddress = item.fullAddress,
                                                city = item.city,
                                                lat = item.lat,
                                                lng = item.lng
                                            )
                                        )
                                        onBack()
                                    }
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.LocationOn, contentDescription = null, tint = BarbarSkyBlue, modifier = Modifier.size(20.dp))
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${item.title} (${item.city})", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Text(item.fullAddress, fontSize = 11.sp, color = BarbarTextMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                            HorizontalDivider(color = BarbarBorder)
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
            }

            // Open-Source OpenStreetMap (OSMDroid) with Center Moving Pin
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                androidx.compose.ui.viewinterop.AndroidView(
                    modifier = Modifier.fillMaxSize(),
                    factory = { ctx ->
                        org.osmdroid.config.Configuration.getInstance().userAgentValue = ctx.packageName
                        org.osmdroid.views.MapView(ctx).apply {
                            setTileSource(org.osmdroid.tileprovider.tilesource.TileSourceFactory.MAPNIK)
                            setMultiTouchControls(true)
                            controller.setZoom(14.5)
                            controller.setCenter(org.osmdroid.util.GeoPoint(pinnedLocation.lat, pinnedLocation.lng))
                            addMapListener(object : org.osmdroid.events.MapListener {
                                override fun onScroll(event: org.osmdroid.events.ScrollEvent?): Boolean {
                                    val center = mapCenter
                                    pendingPinCoords = center.latitude to center.longitude
                                    return true
                                }
                                override fun onZoom(event: org.osmdroid.events.ZoomEvent?) = false
                            })
                            mapViewRef = this
                        }
                    }
                )

                // Fixed Center Pin (move map underneath to pick exact spot)
                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(
                        color = BarbarBlack,
                        shape = RoundedCornerShape(8.dp),
                        shadowElevation = 4.dp
                    ) {
                        Text(
                            "Move map to set pin",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Icon(
                        Icons.Default.LocationOn,
                        contentDescription = "Selected Pin",
                        tint = BarbarSkyBlue,
                        modifier = Modifier.size(44.dp)
                    )
                }
            }

            // Bottom Selected Pin Card + Confirm CTA
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.MyLocation, contentDescription = null, tint = BarbarSkyBlue)
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${pinnedLocation.title} • ${pinnedLocation.city}", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Text(pinnedLocation.fullAddress, fontSize = 12.sp, color = BarbarTextMuted, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            Text(
                                "Pin: %.4f, %.4f (OpenStreetMap)".format(pinnedLocation.lat, pinnedLocation.lng),
                                fontSize = 11.sp,
                                color = BarbarSkyBlue
                            )
                        }
                    }

                    Button(
                        onClick = {
                            viewModel.selectLocation(
                                UserAddressDto(
                                    id = System.currentTimeMillis(),
                                    label = "HOME",
                                    title = pinnedLocation.title,
                                    fullAddress = pinnedLocation.fullAddress,
                                    city = pinnedLocation.city,
                                    lat = pinnedLocation.lat,
                                    lng = pinnedLocation.lng,
                                    isDefault = true
                                )
                            )
                            onBack()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = BarbarSkyBlue),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().height(50.dp)
                    ) {
                        Text("Confirm Location for Listing Area", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }
                }
            }
        }
    }
}
