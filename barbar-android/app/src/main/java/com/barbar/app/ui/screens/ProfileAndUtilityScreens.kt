package com.barbar.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.barbar.app.ui.theme.*
import com.barbar.app.viewmodel.BarbarUiState
import com.barbar.app.viewmodel.BarbarViewModel

@Composable
fun ProfileScreen(
    state: BarbarUiState,
    onNavigate: (String) -> Unit,
    onLogout: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(BarbarSurface)
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("My Profile", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Row {
                    IconButton(onClick = { onNavigate("notifications") }) {
                        Icon(Icons.Default.NotificationsNone, contentDescription = "Notifications")
                    }
                    IconButton(onClick = { onNavigate("settings") }) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings")
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(BarbarPinkSoft)
                        .clickable { onNavigate("edit_profile") },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Person, contentDescription = null, tint = BarbarPink, modifier = Modifier.size(36.dp))
                }
                Spacer(Modifier.width(14.dp))
                Column {
                    Text(
                        state.user.name.ifBlank { if (state.isGuest) "Guest User" else "Barbar Member" },
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp
                    )
                    Text(
                        state.user.mobile.ifBlank { "Tap Edit Profile to sign in" },
                        color = BarbarTextMuted,
                        fontSize = 14.sp
                    )
                }
            }
        }

        // 3 Quick Cards (IMG_5582)
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ProfileQuickCard("My\nBookings", Icons.Default.EventNote, Modifier.weight(1f)) { onNavigate("bookings") }
                ProfileQuickCard("Refer &\nEarn", Icons.Default.GroupAdd, Modifier.weight(1f)) { onNavigate("refer_earn") }
                ProfileQuickCard("Help &\nSupport", Icons.Default.HeadsetMic, Modifier.weight(1f)) { onNavigate("support_tickets") }
            }
        }

        item { HorizontalDivider(thickness = 6.dp, color = BarbarSurfaceAlt) }

        val menuItems = listOf(
            Triple("Edit Profile", Icons.Default.AccountCircle, "edit_profile"),
            Triple("Membership Plan", Icons.Default.WorkspacePremium, "membership"),
            Triple("Saved Addresses", Icons.Default.LocationOn, "location"),
            Triple("About Barbar", Icons.Default.Info, "legal/about-us"),
            Triple("Privacy Policy", Icons.Default.PrivacyTip, "legal/privacy-policy"),
            Triple("Terms & Conditions", Icons.Default.Description, "legal/terms-and-conditions"),
            Triple("Safety Emergency", Icons.Default.ReportProblem, "safety_emergency"),
            Triple("Delete Account", Icons.Default.PersonRemove, "delete_account"),
            Triple("Logout", Icons.Default.ExitToApp, "logout")
        )

        items(menuItems) { (title, icon, route) ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        if (route == "logout") onLogout() else onNavigate(route)
                    }
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val tint = if (route == "logout") BarbarDanger else BarbarBlack
                Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
                Spacer(Modifier.width(16.dp))
                Text(title, fontSize = 15.sp, fontWeight = FontWeight.Medium, color = tint)
            }
            HorizontalDivider(color = BarbarBorder, modifier = Modifier.padding(horizontal = 20.dp))
        }
    }
}

@Composable
private fun ProfileQuickCard(title: String, icon: ImageVector, modifier: Modifier, onClick: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = BarbarSurfaceAlt),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
            .height(100.dp)
            .clickable { onClick() }
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Icon(icon, contentDescription = null, tint = BarbarBlack, modifier = Modifier.size(24.dp))
            Text(title, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, lineHeight = 17.sp)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileScreen(
    state: BarbarUiState,
    viewModel: BarbarViewModel,
    onBack: () -> Unit,
    onDeleteClick: () -> Unit
) {
    var name by remember { mutableStateOf(state.user.name) }
    var email by remember { mutableStateOf(state.user.email) }
    var dob by remember { mutableStateOf(state.user.dob) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Edit Profile", fontWeight = FontWeight.Bold) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) } },
                actions = {
                    IconButton(onClick = onDeleteClick) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete Account", tint = BarbarDanger)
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
                .padding(20.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size(92.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFFFB703)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.PhotoCamera, contentDescription = null, tint = BarbarBlack, modifier = Modifier.size(40.dp))
                }
                Spacer(Modifier.height(24.dp))
                Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text("Your Name", fontWeight = FontWeight.SemiBold)
                    OutlinedTextField(value = name, onValueChange = { name = it }, placeholder = { Text("Your Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())

                    Text("Email Address", fontWeight = FontWeight.SemiBold)
                    OutlinedTextField(value = email, onValueChange = { email = it }, placeholder = { Text("Email Address") }, singleLine = true, modifier = Modifier.fillMaxWidth())

                    Text("Birthday is on", fontWeight = FontWeight.SemiBold)
                    OutlinedTextField(value = dob, onValueChange = { dob = it }, placeholder = { Text("YYYY-MM-DD") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                }
            }

            Button(
                onClick = { viewModel.saveProfile(name, email, dob, onBack) },
                colors = ButtonDefaults.buttonColors(containerColor = BarbarBlack),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth().height(54.dp)
            ) {
                Text("Save Details", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsScreen(state: BarbarUiState, onBack: () -> Unit) {
    var mode by remember { mutableStateOf("AT_SALON") }
    var tab by remember { mutableStateOf("ORDERS") }

    val filtered = state.notifications.filter { it.serviceMode == mode && it.category == tab }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Notifications", fontWeight = FontWeight.Bold) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BarbarSurface)
            )
        },
        containerColor = BarbarSurface
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            // Segmented Toggle: AT THE SALON | AT HOME (IMG_5583)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(BarbarSurfaceAlt)
            ) {
                listOf("AT_SALON" to "AT THE SALON", "AT_HOME" to "AT HOME").forEach { (key, label) ->
                    val selected = mode == key
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .background(if (selected) BarbarPink else Color.Transparent)
                            .clickable { mode = key }
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(label, color = if (selected) Color.White else BarbarBlack, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }

            val tabs = listOf("ORDERS" to "Orders", "PROMOTIONS" to "Promotions", "OTHERS" to "Others")
            TabRow(
                selectedTabIndex = tabs.indexOfFirst { it.first == tab },
                containerColor = BarbarSurface,
                contentColor = BarbarPink
            ) {
                tabs.forEach { (key, label) ->
                    Tab(
                        selected = tab == key,
                        onClick = { tab = key },
                        text = { Text(label, color = if (tab == key) BarbarPink else BarbarBlack) }
                    )
                }
            }

            if (filtered.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("No Notifications !!", fontWeight = FontWeight.Bold, fontSize = 20.sp)
                        Spacer(Modifier.height(6.dp))
                        Text("We'll let you know when we've got something\nnew for you", color = BarbarTextMuted, textAlign = TextAlign.Center, fontSize = 13.sp)
                    }
                }
            } else {
                LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(filtered) { n ->
                        Card(border = BorderStroke(1.dp, BarbarBorder), colors = CardDefaults.cardColors(containerColor = BarbarSurface)) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(n.title, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(4.dp))
                                Text(n.body, fontSize = 13.sp, color = BarbarTextMuted)
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(state: BarbarUiState, viewModel: BarbarViewModel, onBack: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings", fontWeight = FontWeight.Bold) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BarbarSurface)
            )
        },
        containerColor = BarbarSurface
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(18.dp)) {
            Text("Save and change according to your preferences.", fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
            Spacer(Modifier.height(20.dp))
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Reminder", fontSize = 16.sp, fontWeight = FontWeight.Medium)
                Switch(
                    checked = state.user.reminderEnabled,
                    onCheckedChange = { viewModel.updateSettings(it, state.user.notificationsEnabled) },
                    colors = SwitchDefaults.colors(checkedTrackColor = BarbarPink)
                )
            }
            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = BarbarBorder)
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Notifications", fontSize = 16.sp, fontWeight = FontWeight.Medium)
                Switch(
                    checked = state.user.notificationsEnabled,
                    onCheckedChange = { viewModel.updateSettings(state.user.reminderEnabled, it) },
                    colors = SwitchDefaults.colors(checkedTrackColor = BarbarPink)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MembershipScreen(state: BarbarUiState, viewModel: BarbarViewModel, onBack: () -> Unit) {
    var showPlans by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Membership Plan", fontWeight = FontWeight.Bold) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BarbarSurface)
            )
        },
        containerColor = BarbarSurface
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            if (state.activeMembership != null) {
                Card(colors = CardDefaults.cardColors(containerColor = BarbarPinkSoft), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text("ACTIVE MEMBERSHIP", color = BarbarPink, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Spacer(Modifier.height(6.dp))
                        Text(state.activeMembership.planName, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
                        Text("Valid till ${state.activeMembership.endDate}", color = BarbarTextMuted, fontSize = 13.sp)
                    }
                }
            } else if (!showPlans) {
                // Hero matching IMG_5586
                Box(
                    modifier = Modifier.size(160.dp).clip(CircleShape).background(BarbarPinkSoft),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.WorkspacePremium, contentDescription = null, tint = BarbarPink, modifier = Modifier.size(80.dp))
                }
                Spacer(Modifier.height(28.dp))
                Text(
                    buildAnnotatedString {
                        append("Get a membership\nfor ")
                        withStyle(SpanStyle(color = BarbarPink)) { append("At Home") }
                        append(" & ")
                        withStyle(SpanStyle(color = BarbarPink)) { append("At\nthe Salon.") }
                    },
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center,
                    lineHeight = 32.sp
                )
                Spacer(Modifier.height(28.dp))
                Button(
                    onClick = { showPlans = true },
                    colors = ButtonDefaults.buttonColors(containerColor = BarbarBlack),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().height(54.dp)
                ) {
                    Text("Explore Membership Plans", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp), modifier = Modifier.fillMaxWidth()) {
                    state.membershipPlans.forEach { plan ->
                        Card(border = BorderStroke(1.dp, BarbarPink), colors = CardDefaults.cardColors(containerColor = BarbarSurface)) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(plan.name, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                                Text(plan.tagline, fontSize = 13.sp, color = BarbarTextMuted)
                                Spacer(Modifier.height(10.dp))
                                Button(
                                    onClick = { viewModel.subscribeMembership(plan) },
                                    colors = ButtonDefaults.buttonColors(containerColor = BarbarPink),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Subscribe for ₹${plan.price.toInt()}")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReferEarnScreen(state: BarbarUiState, onBack: () -> Unit, onSimulateReferral: () -> Unit = {}) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val referralLink = "https://barbar.app/ref/${state.user.referralCode}"

    fun shareLink() {
        val intent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(android.content.Intent.EXTRA_TEXT, "Join Barbar using my link & get 10% OFF salon haircuts! $referralLink")
        }
        context.startActivity(android.content.Intent.createChooser(intent, "Share Referral Link"))
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Refer & Earn", fontWeight = FontWeight.Bold) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BarbarSurface)
            )
        },
        containerColor = BarbarSurface
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .barberSkyPattern()
                        .padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(Icons.Default.CardGiftcard, contentDescription = null, tint = Color.White, modifier = Modifier.size(44.dp))
                    Spacer(Modifier.height(8.dp))
                    Text("YOUR BCP BALANCE", color = Color.White.copy(alpha = 0.85f), fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    Text("${state.user.walletPoints} BCP", fontSize = 30.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                    Spacer(Modifier.height(6.dp))
                    Text("100 BCP = 10% OFF on Salon Haircut Bookings", color = Color.White.copy(alpha = 0.92f), fontSize = 12.sp)
                }
            }

            Card(
                colors = CardDefaults.cardColors(containerColor = BarbarSurfaceAlt),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("How it works", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text("1. Share your referral link with friends.", fontSize = 12.sp, color = BarbarTextMuted)
                    Text("2. Earn +100 BCP when your friend joins.", fontSize = 12.sp, color = BarbarTextMuted)
                    Text("3. Redeem 100 BCP for 10% OFF & verify via haircut selfie.", fontSize = 12.sp, color = BarbarTextMuted)
                }
            }

            Card(
                border = BorderStroke(1.dp, BarbarBorder),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(referralLink, fontSize = 12.sp, color = BarbarSkyBlue, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                    TextButton(onClick = { shareLink() }) { Text("Copy", color = BarbarSkyBlue, fontWeight = FontWeight.Bold) }
                }
            }

            Button(
                onClick = { shareLink() },
                colors = ButtonDefaults.buttonColors(containerColor = BarbarSkyBlue),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Share Referral Link", fontWeight = FontWeight.Bold, fontSize = 15.sp)
            }

            OutlinedButton(
                onClick = { shareLink() },
                border = BorderStroke(1.dp, Color(0xFF16A34A)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                Icon(Icons.Default.Chat, contentDescription = null, tint = Color(0xFF15803D), modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Invite via WhatsApp", color = Color(0xFF15803D), fontWeight = FontWeight.Bold, fontSize = 15.sp)
            }

            Surface(
                onClick = onSimulateReferral,
                shape = RoundedCornerShape(12.dp),
                color = BarbarSkyBlueSoft,
                border = BorderStroke(1.dp, BarbarSkyBlue.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth().height(46.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text("+ Simulate Friend Joined (+100 BCP)", color = BarbarSkyBlue, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SupportTicketsScreen(state: BarbarUiState, viewModel: BarbarViewModel, onBack: () -> Unit) {
    var selectedTab by remember { mutableStateOf("OPEN") }
    var showAddDialog by remember { mutableStateOf(false) }
    var subject by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }

    val openCount = state.tickets.count { it.status == "OPEN" }
    val closeCount = state.tickets.count { it.status == "CLOSED" }
    val list = state.tickets.filter { it.status == selectedTab }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Support Ticket", fontWeight = FontWeight.Bold) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) } },
                actions = {
                    OutlinedButton(
                        onClick = { showAddDialog = true },
                        border = BorderStroke(1.dp, BarbarBlack),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.padding(end = 12.dp)
                    ) {
                        Text("+ Add Ticket", color = BarbarBlack, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BarbarSurface)
            )
        },
        containerColor = BarbarSurface
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            TabRow(selectedTabIndex = if (selectedTab == "OPEN") 0 else 1, containerColor = BarbarSurface, contentColor = BarbarPink) {
                Tab(selected = selectedTab == "OPEN", onClick = { selectedTab = "OPEN" }, text = { Text("Open Queries ($openCount)") })
                Tab(selected = selectedTab == "CLOSED", onClick = { selectedTab = "CLOSED" }, text = { Text("Close Queries ($closeCount)") })
            }

            if (list.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No data found", fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                }
            } else {
                LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(list) { t ->
                        Card(border = BorderStroke(1.dp, BarbarBorder), colors = CardDefaults.cardColors(containerColor = BarbarSurface)) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text("${t.ticketNo} • ${t.subject}", fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(4.dp))
                                Text(t.description, fontSize = 13.sp, color = BarbarTextMuted)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Create Support Ticket", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = subject, onValueChange = { subject = it }, label = { Text("Subject") }, singleLine = true)
                    OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Describe your issue") }, minLines = 3)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (subject.isNotBlank() && desc.isNotBlank()) {
                            viewModel.createSupportTicket(subject, desc)
                            subject = ""
                            desc = ""
                            showAddDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BarbarPink)
                ) { Text("Submit") }
            },
            dismissButton = { TextButton(onClick = { showAddDialog = false }) { Text("Cancel") } }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SafetyEmergencyScreen(state: BarbarUiState, viewModel: BarbarViewModel, onBack: () -> Unit) {
    var category by remember { mutableStateOf("Accident / Injury") }
    var name by remember { mutableStateOf(state.user.name) }
    var email by remember { mutableStateOf(state.user.email) }
    var mobile by remember { mutableStateOf(state.user.mobile) }
    var message by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Report as Safety Emergency", fontWeight = FontWeight.Bold, fontSize = 17.sp) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BarbarSurface)
            )
        },
        containerColor = BarbarSurfaceAlt
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {
            Box(
                modifier = Modifier.fillMaxWidth().background(BarbarDanger).padding(vertical = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("Report an Accident on Emergency", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            }

            Card(colors = CardDefaults.cardColors(containerColor = BarbarSurface), modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Disclaimer", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(Modifier.height(4.dp))
                    Text("Please use this page to report a serious incident or accident only.", color = BarbarTextMuted, fontSize = 14.sp)
                }
            }

            Card(colors = CardDefaults.cardColors(containerColor = BarbarSurface), modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("How Can We Help You?") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = mobile, onValueChange = { mobile = it }, label = { Text("Mobile Number") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = message, onValueChange = { message = it }, label = { Text("Message") }, minLines = 3, modifier = Modifier.fillMaxWidth())

                    Button(
                        onClick = {
                            if (name.isNotBlank() && mobile.isNotBlank() && message.isNotBlank()) {
                                viewModel.submitSafetyReport(category, name, email, mobile, message, onBack)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = BarbarDanger),
                        modifier = Modifier.fillMaxWidth().height(50.dp)
                    ) {
                        Text("Submit Emergency Report", fontWeight = FontWeight.Bold)
                    }
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeleteAccountScreen(viewModel: BarbarViewModel, onBack: () -> Unit, onDeleted: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Security Settings", fontWeight = FontWeight.Bold) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BarbarSurface)
            )
        },
        containerColor = BarbarSurface
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier.size(120.dp).clip(CircleShape).background(BarbarPinkSoft),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.WarningAmber, contentDescription = null, tint = BarbarPink, modifier = Modifier.size(60.dp))
            }
            Spacer(Modifier.height(24.dp))
            Text("Are you sure, you want to delete\nyour account?", fontWeight = FontWeight.Bold, fontSize = 20.sp, textAlign = TextAlign.Center)
            Spacer(Modifier.height(20.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                Text("•  This will delete all your transaction and booking history.", fontSize = 14.sp)
                Text("•  This will delete all your referrals and Cash Points.", fontSize = 14.sp)
                Text("•  Your account will be no longer accessible after deletion.", fontSize = 14.sp)
            }
            Spacer(Modifier.height(28.dp))
            OutlinedButton(
                onClick = { viewModel.deleteAccount(onDeleted) },
                border = BorderStroke(1.5.dp, BarbarPink),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.width(220.dp).height(48.dp)
            ) {
                Text("Delete Account", color = BarbarPink, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LegalScreen(slug: String, onBack: () -> Unit) {
    val (title, content) = when (slug) {
        "about-us" -> "About Us" to
            "Barbar is a mobile-first digital platform offering quick online booking for Beauty & Grooming services both At Home and At the Salon.\n\nBook verified Hairdressers, Stylists, Spas, and Grooming Studios near you. Earn Cash Points (BCP) equivalent to your spend, redeemable across future bookings.\n\nReach out to us:\nBarbar Personal Care Pvt. Ltd.\nEmail: care@barbar.app"
        "privacy-policy" -> "Privacy Policy" to
            "1. SCOPE OF THIS POLICY\nThis Privacy Policy describes how Barbar Personal Care collects, uses, and protects your Personal Data when you use our mobile application.\n\n2. DATA WE COLLECT\nWe collect your mobile number, name, email, date of birth, saved addresses, and booking history solely to fulfill At-Home and At-Salon appointments.\n\n3. ACCOUNT DELETION\nYou may permanently delete your account at any time from Profile > Delete Account."
        else -> "Terms & Conditions" to
            "1. DEFINITIONS\nAppointment Slot: A specific date and time allocated to the User.\nBooking: A confirmed reservation specifying services, pricing, and a 4-digit Service OTP for verification.\n\n2. CANCELLATIONS\nBookings cancelled at least 2 hours prior to the slot receive a full refund."
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(title, fontWeight = FontWeight.Bold) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BarbarSurface)
            )
        },
        containerColor = BarbarSurface
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {
            Text(content, fontSize = 15.sp, lineHeight = 23.sp, color = BarbarBlack)
        }
    }
}
