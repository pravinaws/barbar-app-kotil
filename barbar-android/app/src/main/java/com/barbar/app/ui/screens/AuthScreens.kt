package com.barbar.app.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.barbar.app.ui.theme.*
import com.barbar.app.viewmodel.BarbarViewModel
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(onFinished: () -> Unit) {
    val logoScale = remember { Animatable(0.7f) }
    val contentAlpha = remember { Animatable(0f) }
    val progress = remember { Animatable(0f) }

    val infiniteTransition = rememberInfiniteTransition(label = "barber_splash")
    val scissorAngle by infiniteTransition.animateFloat(
        initialValue = -16f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(
            animation = tween(260, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scissor_snip"
    )
    val happyBob by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = -6f,
        animationSpec = infiniteRepeatable(
            animation = tween(550, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "happy_bob"
    )

    LaunchedEffect(Unit) {
        logoScale.animateTo(
            targetValue = 1f,
            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow)
        )
    }

    LaunchedEffect(Unit) {
        contentAlpha.animateTo(1f, animationSpec = tween(durationMillis = 550))
    }

    LaunchedEffect(Unit) {
        progress.animateTo(1f, animationSpec = tween(durationMillis = 1900, easing = FastOutSlowInEasing))
        delay(100L)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BarbarSurface),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .scale(logoScale.value)
                .alpha(contentAlpha.value)
                .padding(horizontal = 32.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(136.dp)
                    .clip(CircleShape)
                    .background(BarbarGoldSoft),
                contentAlignment = Alignment.Center
            ) {
                androidx.compose.foundation.Canvas(modifier = Modifier.size(104.dp)) {
                    val w = size.width
                    val h = size.height
                    val bob = happyBob

                    // Face
                    drawCircle(
                        color = Color(0xFFFCD5B4),
                        radius = w * 0.24f,
                        center = androidx.compose.ui.geometry.Offset(w * 0.5f, h * 0.60f + bob)
                    )
                    // Stylish Navy Hair
                    drawArc(
                        color = BarbarNavy,
                        startAngle = 190f,
                        sweepAngle = 160f,
                        useCenter = true,
                        topLeft = androidx.compose.ui.geometry.Offset(w * 0.25f, h * 0.30f + bob),
                        size = androidx.compose.ui.geometry.Size(w * 0.50f, h * 0.32f)
                    )
                    // Happy Smiling Eyes
                    val eyeStroke = androidx.compose.ui.graphics.drawscope.Stroke(width = 3.dp.toPx(), cap = androidx.compose.ui.graphics.StrokeCap.Round)
                    drawArc(
                        color = BarbarNavy,
                        startAngle = 200f,
                        sweepAngle = 140f,
                        useCenter = false,
                        topLeft = androidx.compose.ui.geometry.Offset(w * 0.37f, h * 0.54f + bob),
                        size = androidx.compose.ui.geometry.Size(w * 0.09f, h * 0.08f),
                        style = eyeStroke
                    )
                    drawArc(
                        color = BarbarNavy,
                        startAngle = 200f,
                        sweepAngle = 140f,
                        useCenter = false,
                        topLeft = androidx.compose.ui.geometry.Offset(w * 0.54f, h * 0.54f + bob),
                        size = androidx.compose.ui.geometry.Size(w * 0.09f, h * 0.08f),
                        style = eyeStroke
                    )
                    // Big Happy Smile
                    drawArc(
                        color = BarbarNavy,
                        startAngle = 20f,
                        sweepAngle = 140f,
                        useCenter = false,
                        topLeft = androidx.compose.ui.geometry.Offset(w * 0.39f, h * 0.59f + bob),
                        size = androidx.compose.ui.geometry.Size(w * 0.22f, h * 0.14f),
                        style = eyeStroke
                    )

                    // Animated Snipping Barber Scissors above hair
                    val pivot = androidx.compose.ui.geometry.Offset(w * 0.67f, h * 0.28f)
                    rotate(degrees = scissorAngle, pivot = pivot) {
                        drawLine(BarbarNavy, pivot, androidx.compose.ui.geometry.Offset(w * 0.45f, h * 0.16f), strokeWidth = 3.2.dp.toPx())
                        drawCircle(BarbarGold, radius = 6.dp.toPx(), center = androidx.compose.ui.geometry.Offset(w * 0.78f, h * 0.20f), style = eyeStroke)
                    }
                    rotate(degrees = -scissorAngle, pivot = pivot) {
                        drawLine(Color(0xFF334155), pivot, androidx.compose.ui.geometry.Offset(w * 0.44f, h * 0.28f), strokeWidth = 3.2.dp.toPx())
                        drawCircle(BarbarGold, radius = 6.dp.toPx(), center = androidx.compose.ui.geometry.Offset(w * 0.80f, h * 0.34f), style = eyeStroke)
                    }
                    drawCircle(BarbarGold, radius = 2.5.dp.toPx(), center = pivot)
                }
            }

            Spacer(Modifier.height(20.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    color = BarbarNavy,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(2.dp, BarbarGoldBright),
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Default.ContentCut,
                            contentDescription = "Barbar",
                            tint = BarbarGoldBright,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
                Column {
                    Text(
                        text = "Barbar",
                        color = BarbarNavy,
                        fontSize = 38.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = (-1).sp
                    )
                    Box(
                        modifier = Modifier
                            .width((124f * progress.value).dp)
                            .height(3.5.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(BarbarGoldBright)
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Fresh Cuts • Happy Looks ✨",
                color = BarbarGold,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(28.dp))

            LinearProgressIndicator(
                progress = { progress.value },
                color = BarbarNavy,
                trackColor = BarbarGoldSoft,
                modifier = Modifier
                    .width(160.dp)
                    .height(5.dp)
                    .clip(RoundedCornerShape(999.dp))
            )
        }
    }
}

@Composable
fun LoginScreen(
    viewModel: BarbarViewModel,
    onAuthenticated: (String) -> Unit,
    onOpenLegal: (String) -> Unit
) {
    var selectedRole by remember { mutableStateOf("CUSTOMER") } // CUSTOMER or SALON_OWNER
    var mobile by remember { mutableStateOf("") }
    var otpSentChannel by remember { mutableStateOf<String?>(null) }
    var otpCode by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BarbarSurface)
            .padding(horizontal = 24.dp, vertical = 32.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.padding(top = 32.dp)) {
            Text(
                text = "Barbar",
                color = BarbarSkyBlue,
                fontSize = 42.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = (-1).sp
            )
            Spacer(modifier = Modifier.height(16.dp))

            // Role Switcher: Customer | Salon Partner
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(BarbarSurfaceAlt)
                    .padding(4.dp)
            ) {
                listOf("CUSTOMER" to "Customer", "SALON_OWNER" to "Salon Partner").forEach { (roleKey, label) ->
                    val active = selectedRole == roleKey
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (active) BarbarSkyBlue else Color.Transparent)
                            .clickable { selectedRole = roleKey }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            label,
                            color = if (active) Color.White else BarbarTextMuted,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(22.dp))
            Text(
                text = if (selectedRole == "SALON_OWNER") "Salon Partner Login" else "Login or Sign Up to Continue",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = BarbarBlack
            )
            if (selectedRole == "SALON_OWNER") {
                Spacer(Modifier.height(4.dp))
                Text(
                    "Manage your store, confirm bookings, schedules & services.",
                    fontSize = 13.sp,
                    color = BarbarTextMuted
                )
            }
            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = mobile,
                onValueChange = { if (it.length <= 10 && it.all { c -> c.isDigit() }) mobile = it },
                placeholder = { Text("10 Digit Mobile Number", color = BarbarTextMuted) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    disabledContainerColor = Color.White,
                    focusedBorderColor = BarbarSkyBlue,
                    unfocusedBorderColor = BarbarBorder,
                    focusedTextColor = BarbarBlack,
                    unfocusedTextColor = BarbarBlack
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(20.dp))
            Text(
                text = "Verify via",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = BarbarTextMuted,
                letterSpacing = 0.4.sp
            )
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val enabled = mobile.length == 10
                Surface(
                    onClick = {
                        if (enabled) viewModel.sendOtp(mobile, "SMS") { otpSentChannel = "SMS" }
                    },
                    enabled = enabled,
                    shape = RoundedCornerShape(12.dp),
                    color = BarbarSurface,
                    shadowElevation = if (enabled) 1.dp else 0.dp,
                    border = BorderStroke(1.dp, if (enabled) BarbarSkyBlue.copy(alpha = 0.45f) else BarbarBorder),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(BarbarSkyBlueSoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.Sms,
                                contentDescription = null,
                                tint = BarbarSkyBlue,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Column(verticalArrangement = Arrangement.Center) {
                            Text("SMS", fontWeight = FontWeight.Bold, fontSize = 13.sp, lineHeight = 14.sp, color = BarbarBlack)
                            Text("Standard OTP", fontSize = 10.sp, lineHeight = 12.sp, color = BarbarTextMuted)
                        }
                    }
                }

                Surface(
                    onClick = {
                        if (enabled) viewModel.sendOtp(mobile, "WHATSAPP") { otpSentChannel = "WHATSAPP" }
                    },
                    enabled = enabled,
                    shape = RoundedCornerShape(12.dp),
                    color = BarbarSurface,
                    shadowElevation = if (enabled) 1.dp else 0.dp,
                    border = BorderStroke(1.dp, if (enabled) Color(0xFF16A34A).copy(alpha = 0.45f) else BarbarBorder),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFFDCFCE7)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.Chat,
                                contentDescription = null,
                                tint = Color(0xFF15803D),
                                modifier = Modifier.size(15.dp)
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Column(verticalArrangement = Arrangement.Center) {
                            Text("WhatsApp", fontWeight = FontWeight.Bold, fontSize = 13.sp, lineHeight = 14.sp, color = BarbarBlack)
                            Text("Instant OTP", fontSize = 10.sp, lineHeight = 12.sp, color = BarbarTextMuted)
                        }
                    }
                }
            }

            if (selectedRole == "CUSTOMER") {
                Spacer(modifier = Modifier.height(24.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    HorizontalDivider(modifier = Modifier.weight(1f), color = BarbarBorder)
                    Text("  OR  ", color = BarbarTextMuted, fontSize = 13.sp)
                    HorizontalDivider(modifier = Modifier.weight(1f), color = BarbarBorder)
                }
                Spacer(modifier = Modifier.height(20.dp))

                Surface(
                    onClick = { viewModel.continueAsGuest { onAuthenticated("CUSTOMER") } },
                    shape = RoundedCornerShape(14.dp),
                    color = BarbarSkyBlueSoft,
                    border = BorderStroke(1.dp, BarbarSkyBlue.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(62.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(BarbarSkyBlue),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Person, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(horizontalAlignment = Alignment.Start) {
                            Text("Continue as Guest", color = BarbarBlack, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            Text("Explore services without signing up", color = BarbarTextMuted, fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("By continuing, you agree to our", color = BarbarTextMuted, fontSize = 12.sp)
            Spacer(Modifier.height(4.dp))
            Row(horizontalArrangement = Arrangement.Center) {
                Text(
                    "Terms of Services",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    textDecoration = TextDecoration.Underline,
                    modifier = Modifier.clickable { onOpenLegal("terms-and-conditions") }
                )
                Text(", ", fontSize = 12.sp, color = BarbarTextMuted)
                Text(
                    "Privacy Policy",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    textDecoration = TextDecoration.Underline,
                    modifier = Modifier.clickable { onOpenLegal("privacy-policy") }
                )
                Text(" & ", fontSize = 12.sp, color = BarbarTextMuted)
                Text(
                    "About Us",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    textDecoration = TextDecoration.Underline,
                    modifier = Modifier.clickable { onOpenLegal("about-us") }
                )
            }
        }
    }

    if (otpSentChannel != null) {
        var resendSeconds by remember(otpSentChannel) { mutableIntStateOf(30) }
        LaunchedEffect(otpSentChannel, resendSeconds) {
            if (resendSeconds > 0) {
                delay(1000L)
                resendSeconds -= 1
            }
        }

        AlertDialog(
            onDismissRequest = { otpSentChannel = null },
            title = { Text("Verify $otpSentChannel OTP", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "Enter the 6-digit OTP sent via ${if (otpSentChannel == "WHATSAPP") "Meta WhatsApp" else "SMS"} to +91 $mobile",
                        fontSize = 13.sp,
                        color = BarbarTextMuted
                    )
                    OutlinedTextField(
                        value = otpCode,
                        onValueChange = { if (it.length <= 6 && it.all { c -> c.isDigit() }) otpCode = it },
                        placeholder = { Text("6-digit OTP") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (resendSeconds > 0) "Didn't receive? Resend in ${resendSeconds}s" else "Didn't receive OTP?",
                            fontSize = 12.sp,
                            color = BarbarTextMuted
                        )
                        TextButton(
                            enabled = resendSeconds == 0,
                            onClick = {
                                viewModel.resendOtp(mobile, otpSentChannel ?: "WHATSAPP") {
                                    resendSeconds = 30
                                }
                            }
                        ) {
                            Text(
                                "Resend OTP",
                                color = if (resendSeconds == 0) BarbarNavy else BarbarTextMuted,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.verifyOtp(mobile, otpCode, selectedRole) { role ->
                            otpSentChannel = null
                            onAuthenticated(role)
                        }
                    },
                    enabled = otpCode.length == 6,
                    colors = ButtonDefaults.buttonColors(containerColor = BarbarNavy)
                ) {
                    Text("Verify & Login")
                }
            },
            dismissButton = {
                TextButton(onClick = { otpSentChannel = null }) {
                    Text("Cancel", color = BarbarTextMuted)
                }
            }
        )
    }
}
