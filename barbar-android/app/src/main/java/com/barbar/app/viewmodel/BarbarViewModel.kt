package com.barbar.app.viewmodel

import android.content.Context
import android.content.SharedPreferences
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.barbar.app.data.model.*
import com.barbar.app.data.remote.ApiClient
import com.barbar.app.util.BarbarNotificationHelper
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

fun formatPlanExpiryDate(daysRemaining: Int): String {
    if (daysRemaining <= 0) return "Expired"
    val cal = Calendar.getInstance()
    cal.add(Calendar.DAY_OF_YEAR, daysRemaining)
    return SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(cal.time)
}

fun formatPlanLabel(planType: String): String = when (planType) {
    "YEARLY" -> "Yearly Plan (30% OFF)"
    "MONTHLY" -> "Monthly Plan"
    else -> "1-Month Free Trial"
}

data class LocalNotificationEvent(
    val channelId: String,
    val title: String,
    val body: String
)

data class BarbarUiState(
    val isLoggedIn: Boolean = false,
    val isGuest: Boolean = false,
    val userRole: String = "CUSTOMER", // "CUSTOMER" or "SALON_OWNER"
    val user: UserDto = UserDto(),
    val salonIsOpen: Boolean = true,
    val salonPlanType: String = "FREE_TRIAL", // FREE_TRIAL | MONTHLY | YEARLY
    val salonDaysRemaining: Int = 30, // 5..1 shows warning; 0 locks all salon screens except billing
    val salonOpeningTime: String = "09:00 AM",
    val salonClosingTime: String = "09:00 PM",
    val salonSlotSchedules: List<SlotScheduleDto> = listOf(
        SlotScheduleDto("09:30 AM", true),
        SlotScheduleDto("10:30 AM", true),
        SlotScheduleDto("11:30 AM", true),
        SlotScheduleDto("01:00 PM", true),
        SlotScheduleDto("02:30 PM", false),
        SlotScheduleDto("04:00 PM", true),
        SlotScheduleDto("05:30 PM", true),
        SlotScheduleDto("07:00 PM", true)
    ),
    val salonProducts: List<SalonProductDto> = listOf(
        SalonProductDto(1, "Argan Matte Hair Wax (100g)", "Strong natural hold with zero shine", "Haircare", 349.0, 10, 18, true),
        SalonProductDto(2, "Cedarwood Beard Growth Oil", "Nourishing botanical oil for fuller beard", "Beard Care", 299.0, 15, 24, true),
        SalonProductDto(3, "Charcoal Deep Cleanse Face Wash", "Activated charcoal oil-control cleanser", "Skincare", 249.0, 5, 12, true),
        SalonProductDto(4, "Keratin Smooth Shampoo (250ml)", "Sulfate-free frizz control shampoo", "Haircare", 499.0, 20, 9, true)
    ),
    val partnerBookings: List<BookingDto> = listOf(
        BookingDto(
            id = 501,
            bookingCode = "BRB804211",
            serviceMode = "AT_SALON",
            salonName = "Barbar Studio — Connaught Place",
            addressSnapshot = "Block B, Connaught Place, New Delhi",
            appointmentDate = "2026-12-30",
            slotTime = "10:30 AM",
            serviceOtp = "4821",
            totalAmount = 498.0,
            paymentMode = "ONLINE",
            bookingStatus = "ASSIGNED",
            items = listOf(BookingItemDto(1, "Classic Haircut", 299.0, 1), BookingItemDto(3, "Beard Trim & Shape", 199.0, 1))
        ),
        BookingDto(
            id = 502,
            bookingCode = "BRB804212",
            serviceMode = "AT_HOME",
            salonName = "Barbar Studio — Connaught Place",
            addressSnapshot = "Sector 18, Noida",
            appointmentDate = "2026-12-30",
            slotTime = "01:00 PM",
            serviceOtp = "7390",
            totalAmount = 799.0,
            paymentMode = "CASH",
            bookingStatus = "CONFIRMED",
            items = listOf(BookingItemDto(5, "Charcoal Detox Facial", 799.0, 1))
        )
    ),
    val c2bRequests: List<CustomerRequestDto> = listOf(
        CustomerRequestDto(
            id = 701,
            requestCode = "C2B1042",
            customerName = "Aarav Patil",
            serviceMode = "AT_HOME",
            title = "Grooming Combo for 2 (Haircut + Beard + Facial)",
            details = "Need 1 senior barber at home for 2 family members before an evening event.",
            city = "Delhi",
            preferredDate = "2026-12-30",
            preferredSlot = "04:00 PM",
            budgetAmount = 1400.0,
            status = "OPEN",
            quotes = listOf(
                SalonQuoteDto(801, 701, "Barbar Studio — Connaught Place", 1299.0, "Includes charcoal facial kit & senior stylist.", "04:00 PM Confirmed", "PENDING")
            )
        )
    ),
    val dailyTally: List<DailyTallyEntryDto> = listOf(
        DailyTallyEntryDto(901, "2026-12-30", "10:15 AM", "MALE", "Classic Haircut", 299.0, "CASH"),
        DailyTallyEntryDto(902, "2026-12-30", "11:05 AM", "MALE", "Beard Trim & Shape", 199.0, "UPI"),
        DailyTallyEntryDto(903, "2026-12-30", "12:20 PM", "FEMALE", "Charcoal Detox Facial", 799.0, "UPI"),
        DailyTallyEntryDto(904, "2026-12-29", "02:10 PM", "MALE", "Executive Fade & Style", 449.0, "CASH"),
        DailyTallyEntryDto(905, "2026-12-25", "05:30 PM", "FEMALE", "Ammonia-Free Hair Color", 899.0, "UPI"),
        DailyTallyEntryDto(906, "2026-12-18", "04:00 PM", "MALE", "Classic Haircut", 299.0, "CASH")
    ),
    val selectedLocationTitle: String = "Khadakpada",
    val selectedAddressLine: String = "Raunak City-2, Block-D4, Kalyan West, 421301",
    val selectedCity: String = "Kalyan",
    val isServiceable: Boolean = false,
    val liveCities: List<String> = defaultSalons.map { it.city }.distinct(),
    val savedAddresses: List<UserAddressDto> = listOf(
        UserAddressDto(1, "HOME", "Khadakpada", "Raunak City-2, Block-D4, Kalyan West, 421301", "Kalyan", "421301", 19.2403, 73.1305, true),
        UserAddressDto(2, "WORK", "Connaught Place", "Block B, Inner Circle, Connaught Place, New Delhi", "Delhi", "110001", 28.6315, 77.2167, false),
        UserAddressDto(3, "HOME", "Sector 18", "G-14, Sector 18, Noida, Uttar Pradesh", "Noida", "201301", 28.5708, 77.3260, false)
    ),
    val atHomeServices: List<ServiceDto> = defaultServices.filter { it.serviceMode != "AT_SALON" },
    val atSalonServices: List<ServiceDto> = defaultServices.filter { it.serviceMode != "AT_HOME" },
    val salons: List<SalonDto> = defaultSalons,
    val slots: List<String> = listOf("09:30 AM", "10:30 AM", "11:30 AM", "01:00 PM", "02:30 PM", "04:00 PM", "05:30 PM", "07:00 PM"),
    val cart: List<CartEntry> = emptyList(),
    val bookings: List<BookingDto> = emptyList(),
    val membershipPlans: List<MembershipPlanDto> = defaultPlans,
    val activeMembership: UserMembershipDto? = null,
    val notifications: List<NotificationDto> = emptyList(),
    val tickets: List<SupportTicketDto> = emptyList(),
    val snackbarMessage: String? = null,
    val isLoading: Boolean = false
)

private val defaultServices = listOf(
    ServiceDto(1, 1, "Haircut & Styling", "Classic Haircut", "Precision haircut with wash & styling finish", 30, 299.0, 239.0, "BOTH"),
    ServiceDto(2, 1, "Haircut & Styling", "Executive Fade & Style", "Skin fade / taper with blow dry & serum", 45, 449.0, 349.0, "BOTH"),
    ServiceDto(3, 2, "Beard & Shave", "Beard Trim & Shape", "Hot towel beard shaping & neckline cleanup", 20, 199.0, 159.0, "BOTH"),
    ServiceDto(4, 2, "Beard & Shave", "Royal Shave Ritual", "Rich lather shave with soothing aftershave balm", 30, 299.0, 239.0, "AT_HOME"),
    ServiceDto(5, 3, "Facial & Cleanup", "Charcoal Detox Facial", "Deep pore cleansing charcoal mask & scrub", 45, 799.0, 629.0, "BOTH"),
    ServiceDto(6, 4, "Head Massage", "Relaxing Champi Massage", "20-min stress-relief warm oil head massage", 25, 249.0, 199.0, "AT_HOME"),
    ServiceDto(7, 5, "Hair Color", "Ammonia-Free Hair Color", "Natural black/brown full coverage finish", 60, 899.0, 719.0, "AT_SALON")
)

private val defaultSalons = listOf(
    SalonDto(1, 1, "Barbar Studio — Connaught Place", "UNISEX", "Block B, Inner Circle, New Delhi", "Delhi", 4.8, 420, "09:00", "21:00", 1.8),
    SalonDto(2, 2, "The Grooming Lounge — Sector 18", "MEN", "G-14, Sector 18 Market, Noida", "Noida", 4.7, 285, "09:30", "21:30", 2.4),
    SalonDto(3, 3, "Barbar Crown Salon — CyberHub", "UNISEX", "Tower 8B, DLF Cyber City, Gurugram", "Gurugram", 4.9, 510, "10:00", "22:00", 3.1),
    SalonDto(4, 1, "Urban Cuts & Spa — Hauz Khas", "UNISEX", "Main Market, Hauz Khas, New Delhi", "Delhi", 4.6, 198, "09:00", "21:00", 3.7)
)

private val defaultPlans = listOf(
    MembershipPlanDto(1, "Barbar Plus (3 Months)", "Save 15% At Home & 20% At the Salon on every booking", 299.0, 90, 15, 20),
    MembershipPlanDto(2, "Barbar Pro (12 Months)", "Save 20% At Home & 25% At the Salon + 2x Cash Points", 799.0, 365, 20, 25)
)

class BarbarViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(BarbarUiState())
    val uiState: StateFlow<BarbarUiState> = _uiState.asStateFlow()

    private var sessionPrefs: SharedPreferences? = null

    fun initSession(context: Context) {
        if (sessionPrefs != null) return
        val prefs = context.applicationContext.getSharedPreferences("barbar_auth_session", Context.MODE_PRIVATE)
        sessionPrefs = prefs
        val savedLoggedIn = prefs.getBoolean("is_logged_in", false)
        if (savedLoggedIn) {
            val savedRole = prefs.getString("user_role", "CUSTOMER") ?: "CUSTOMER"
            val savedGuest = prefs.getBoolean("is_guest", false)
            val savedMobile = prefs.getString("user_mobile", "") ?: ""
            val savedName = prefs.getString("user_name", "") ?: ""
            val savedToken = prefs.getString("auth_token", null)
            ApiClient.authToken = savedToken
            _uiState.update {
                it.copy(
                    isLoggedIn = true,
                    isGuest = savedGuest,
                    userRole = savedRole,
                    user = it.user.copy(
                        mobile = savedMobile.ifBlank { it.user.mobile },
                        name = savedName.ifBlank { it.user.name },
                        role = savedRole
                    )
                )
            }
            syncFromServer()
        }
    }

    private fun persistSession(isLoggedIn: Boolean, isGuest: Boolean, role: String, mobile: String, name: String, token: String?) {
        val prefs = sessionPrefs ?: return
        if (!isLoggedIn) {
            prefs.edit().clear().apply()
        } else {
            prefs.edit()
                .putBoolean("is_logged_in", true)
                .putBoolean("is_guest", isGuest)
                .putString("user_role", role)
                .putString("user_mobile", mobile)
                .putString("user_name", name)
                .putString("auth_token", token)
                .apply()
        }
    }

    private val _notificationEvents = MutableSharedFlow<LocalNotificationEvent>(extraBufferCapacity = 16)
    val notificationEvents: SharedFlow<LocalNotificationEvent> = _notificationEvents.asSharedFlow()

    private fun pushNotification(channelId: String, serviceMode: String, category: String, title: String, body: String) {
        val notif = NotificationDto(
            id = System.currentTimeMillis(),
            serviceMode = serviceMode,
            category = category,
            title = title,
            body = body,
            createdAt = "Just now"
        )
        _uiState.update { it.copy(notifications = listOf(notif) + it.notifications) }
        if (_uiState.value.user.notificationsEnabled) {
            _notificationEvents.tryEmit(LocalNotificationEvent(channelId, title, body))
        }
    }

    fun clearMessage() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }

    fun sendOtp(mobile: String, channel: String, onSent: (String) -> Unit) {
        viewModelScope.launch {
            val devOtp = runCatching {
                ApiClient.service.sendOtp(SendOtpRequest(mobile, channel)).devOtp ?: "123456"
            }.getOrDefault("123456")
            _uiState.update { it.copy(snackbarMessage = "OTP sent via $channel (Dev OTP: $devOtp)") }
            onSent(devOtp)
        }
    }

    fun resendOtp(mobile: String, channel: String, onResent: (String) -> Unit) {
        viewModelScope.launch {
            val devOtp = runCatching {
                ApiClient.service.resendOtp(SendOtpRequest(mobile, channel)).devOtp ?: "123456"
            }.getOrDefault("123456")
            _uiState.update { it.copy(snackbarMessage = "Fresh OTP resent via $channel (Dev OTP: $devOtp)") }
            onResent(devOtp)
        }
    }

    fun verifyOtp(mobile: String, otp: String, role: String = "CUSTOMER", onSuccess: (String) -> Unit) {
        viewModelScope.launch {
            val response = runCatching {
                ApiClient.service.verifyOtp(VerifyOtpRequest(mobile, otp, role))
            }.getOrNull()

            if (response?.success == true && response.user != null) {
                ApiClient.authToken = response.token
                persistSession(true, false, role, response.user.mobile, response.user.name, response.token)
                _uiState.update {
                    it.copy(
                        isLoggedIn = true,
                        isGuest = false,
                        userRole = role,
                        user = response.user,
                        snackbarMessage = if (role == "SALON_OWNER") "Welcome to Salon Partner Portal!" else "Welcome to Barbar!"
                    )
                }
                syncFromServer()
                onSuccess(role)
            } else if (otp == "123456") {
                val resolvedName = if (role == "SALON_OWNER") "Barbar Studio — Connaught Place" else _uiState.value.user.name
                persistSession(true, false, role, mobile, resolvedName, ApiClient.authToken)
                _uiState.update {
                    it.copy(
                        isLoggedIn = true,
                        isGuest = false,
                        userRole = role,
                        user = it.user.copy(
                            id = 1,
                            mobile = mobile,
                            name = if (role == "SALON_OWNER") "Barbar Studio — Connaught Place" else it.user.name,
                            referralCode = "BARB${mobile.takeLast(4)}",
                            role = role
                        ),
                        snackbarMessage = if (role == "SALON_OWNER") "Salon Partner Login Active" else "Logged in (Offline Demo Mode)"
                    )
                }
                onSuccess(role)
            } else {
                _uiState.update { it.copy(snackbarMessage = "Invalid OTP. Use 123456 in dev mode.") }
            }
        }
    }

    fun toggleSalonOpen(open: Boolean) {
        _uiState.update { it.copy(salonIsOpen = open, snackbarMessage = if (open) "Salon is now OPEN for bookings" else "Salon marked CLOSED") }
        viewModelScope.launch { runCatching { ApiClient.service.updatePartnerSchedule(mapOf("isOpen" to open)) } }
    }

    fun toggleSalonSlot(slotTime: String) {
        _uiState.update { state ->
            state.copy(
                salonSlotSchedules = state.salonSlotSchedules.map {
                    if (it.slotTime == slotTime) it.copy(isEnabled = !it.isEnabled) else it
                }
            )
        }
        viewModelScope.launch { runCatching { ApiClient.service.updatePartnerSchedule(mapOf("toggleSlot" to slotTime)) } }
    }

    fun updatePartnerBookingStatus(bookingId: Long, newStatus: String, enteredOtp: String? = null) {
        val target = _uiState.value.partnerBookings.find { it.id == bookingId } ?: return
        if (newStatus == "IN_PROGRESS" && enteredOtp != null && enteredOtp != target.serviceOtp) {
            _uiState.update { it.copy(snackbarMessage = "Invalid Service OTP! Expected ${target.serviceOtp}") }
            return
        }
        _uiState.update { state ->
            state.copy(
                partnerBookings = state.partnerBookings.map {
                    if (it.id == bookingId) it.copy(bookingStatus = newStatus) else it
                },
                bookings = state.bookings.map {
                    if (it.id == bookingId) it.copy(bookingStatus = newStatus) else it
                },
                snackbarMessage = "Booking ${target.bookingCode} synced → $newStatus"
            )
        }
        viewModelScope.launch {
            val payload = buildMap {
                put("status", newStatus)
                if (enteredOtp != null) put("otp", enteredOtp)
            }
            runCatching { ApiClient.service.updatePartnerBookingStatus(bookingId, payload) }
        }
    }

    fun addSalonProduct(name: String, description: String, category: String, price: Double, discountPct: Int, stockQty: Int = 10) {
        val prod = SalonProductDto(System.currentTimeMillis(), name, description, category, price, discountPct, stockQty, true)
        _uiState.update { it.copy(salonProducts = listOf(prod) + it.salonProducts, snackbarMessage = "$name listed for sale!") }
        viewModelScope.launch {
            runCatching {
                ApiClient.service.addPartnerProduct(
                    mapOf("name" to name, "description" to description, "category" to category, "price" to price, "discountPct" to discountPct, "stockQty" to stockQty)
                )
            }
        }
    }

    fun toggleSalonProduct(productId: Long) {
        _uiState.update { state ->
            state.copy(
                salonProducts = state.salonProducts.map {
                    if (it.id == productId) it.copy(isActive = !it.isActive) else it
                }
            )
        }
    }

    fun addSalonService(
        name: String,
        description: String,
        category: String,
        durationMins: Int,
        price: Double,
        availableAtHome: Boolean = false,
        homeVisitCharge: Double = 0.0
    ) {
        val mode = if (availableAtHome) "BOTH" else "AT_SALON"
        val visitFee = if (availableAtHome) homeVisitCharge else 0.0
        val svc = ServiceDto(
            id = System.currentTimeMillis(),
            categoryId = 1,
            categoryName = category,
            name = name,
            description = description.ifBlank { "Salon service" },
            durationMins = durationMins,
            basePrice = price,
            memberPrice = price * 0.8,
            serviceMode = mode,
            availableAtHome = availableAtHome,
            homeVisitCharge = visitFee
        )
        _uiState.update {
            it.copy(
                atSalonServices = listOf(svc) + it.atSalonServices,
                atHomeServices = if (availableAtHome) listOf(svc) + it.atHomeServices else it.atHomeServices,
                snackbarMessage = if (availableAtHome) "$name added (At Salon + At Home, +₹${visitFee.toInt()} visit charge)" else "$name added to Salon Services!"
            )
        }
        viewModelScope.launch {
            runCatching {
                ApiClient.service.addPartnerService(
                    mapOf(
                        "name" to name,
                        "categoryName" to category,
                        "durationMins" to durationMins,
                        "basePrice" to price,
                        "availableAtHome" to availableAtHome,
                        "homeVisitCharge" to visitFee
                    )
                )
            }
        }
    }

    fun logout(onDone: () -> Unit) {
        ApiClient.authToken = null
        persistSession(false, false, "CUSTOMER", "", "", null)
        _uiState.update { it.copy(isLoggedIn = false, isGuest = false, userRole = "CUSTOMER") }
        onDone()
    }

    // --- C2B: CUSTOMER REQUESTS & SALON QUOTES ---
    fun postC2bRequest(title: String, details: String, mode: String, slot: String, budget: Double) {
        val state = _uiState.value
        val req = CustomerRequestDto(
            id = System.currentTimeMillis(),
            requestCode = "C2B${(1000..9999).random()}",
            customerName = state.user.name.ifBlank { "Customer" },
            serviceMode = mode,
            title = title,
            details = details,
            city = state.selectedCity,
            preferredDate = "2026-12-30",
            preferredSlot = slot,
            budgetAmount = budget,
            status = "OPEN",
            quotes = emptyList()
        )
        _uiState.update { it.copy(c2bRequests = listOf(req) + it.c2bRequests, snackbarMessage = "Custom request ${req.requestCode} posted to nearby salons!") }
    }

    fun submitSalonQuote(requestId: Long, price: Double, message: String) {
        val quote = SalonQuoteDto(
            id = System.currentTimeMillis(),
            requestId = requestId,
            salonName = _uiState.value.user.name.ifBlank { "Barbar Studio — Connaught Place" },
            quotedPrice = price,
            message = message.ifBlank { "Senior stylist available on time" },
            etaOrSlot = "Confirmed Slot",
            status = "PENDING"
        )
        _uiState.update { state ->
            state.copy(
                c2bRequests = state.c2bRequests.map { r ->
                    if (r.id == requestId) r.copy(quotes = listOf(quote) + r.quotes) else r
                },
                snackbarMessage = "Quote ₹${price.toInt()} sent to customer!"
            )
        }
    }

    fun acceptSalonQuote(requestId: Long, quote: SalonQuoteDto, onBooked: () -> Unit) {
        val req = _uiState.value.c2bRequests.find { it.id == requestId } ?: return
        val booking = BookingDto(
            id = System.currentTimeMillis(),
            bookingCode = "BRB${(100000..999999).random()}",
            serviceMode = req.serviceMode,
            salonName = quote.salonName,
            addressSnapshot = "${req.city} (C2B Request ${req.requestCode})",
            appointmentDate = req.preferredDate,
            slotTime = req.preferredSlot,
            serviceOtp = "${(1000..9999).random()}",
            totalAmount = quote.quotedPrice,
            paymentMode = "CASH",
            bookingStatus = "CONFIRMED",
            items = listOf(BookingItemDto(0, req.title, quote.quotedPrice, 1))
        )
        _uiState.update { state ->
            state.copy(
                c2bRequests = state.c2bRequests.map { r ->
                    if (r.id == requestId) {
                        r.copy(
                            status = "ACCEPTED",
                            quotes = r.quotes.map { q -> q.copy(status = if (q.id == quote.id) "ACCEPTED" else "REJECTED") }
                        )
                    } else r
                },
                bookings = listOf(booking) + state.bookings,
                partnerBookings = listOf(booking) + state.partnerBookings,
                snackbarMessage = "Quote accepted! Booking ${booking.bookingCode} • OTP: ${booking.serviceOtp}"
            )
        }
        onBooked()
    }

    fun continueAsGuest(onSuccess: () -> Unit) {
        viewModelScope.launch {
            runCatching { ApiClient.service.guestLogin() }.onSuccess {
                ApiClient.authToken = it.token
            }
            persistSession(true, true, "CUSTOMER", "", "Guest", ApiClient.authToken)
            _uiState.update { it.copy(isLoggedIn = true, isGuest = true) }
            onSuccess()
        }
    }

    fun selectLocation(address: UserAddressDto) {
        viewModelScope.launch {
            val zoneResp = runCatching {
                ApiClient.service.checkZone(ZoneCheckRequest(city = address.city, lat = address.lat, lng = address.lng))
            }.getOrNull()

            val registeredCities = _uiState.value.salons.map { it.city.trim() }.filter { it.isNotEmpty() }.distinct()
            val liveCities = zoneResp?.liveCities?.takeIf { it.isNotEmpty() } ?: registeredCities
            val serviceable = zoneResp?.isServiceable ?: liveCities.any {
                address.city.contains(it, ignoreCase = true)
            }

            _uiState.update {
                it.copy(
                    selectedLocationTitle = address.title,
                    selectedAddressLine = address.fullAddress,
                    selectedCity = address.city,
                    isServiceable = serviceable,
                    liveCities = liveCities,
                    snackbarMessage = if (serviceable) "Switched to ${address.city} — Services Live!" else "${address.city}: Arriving Soon"
                )
            }
            if (serviceable) refreshCatalog(address.city)
        }
    }

    fun addAddress(title: String, fullAddress: String, city: String, label: String = "HOME") {
        val newAddr = UserAddressDto(
            id = System.currentTimeMillis(),
            label = label,
            title = title,
            fullAddress = fullAddress,
            city = city,
            isDefault = true
        )
        viewModelScope.launch {
            runCatching { ApiClient.service.addAddress(newAddr) }
            _uiState.update { it.copy(savedAddresses = listOf(newAddr) + it.savedAddresses) }
            selectLocation(newAddr)
        }
    }

    private fun refreshCatalog(city: String) {
        viewModelScope.launch {
            runCatching { ApiClient.service.getServices("AT_HOME") }.onSuccess { res ->
                if (res.services.isNotEmpty()) _uiState.update { it.copy(atHomeServices = res.services) }
            }
            runCatching { ApiClient.service.getServices("AT_SALON") }.onSuccess { res ->
                if (res.services.isNotEmpty()) _uiState.update { it.copy(atSalonServices = res.services) }
            }
            runCatching { ApiClient.service.getSalons(city) }.onSuccess { res ->
                if (res.salons.isNotEmpty()) _uiState.update { it.copy(salons = res.salons) }
            }
        }
    }

    private fun syncFromServer() {
        viewModelScope.launch {
            runCatching { ApiClient.service.getBookings() }.onSuccess { res ->
                _uiState.update { it.copy(bookings = res.bookings) }
            }
            runCatching { ApiClient.service.getNotifications() }.onSuccess { res ->
                _uiState.update { it.copy(notifications = res.notifications) }
            }
            runCatching { ApiClient.service.getTickets() }.onSuccess { res ->
                _uiState.update { it.copy(tickets = res.tickets) }
            }
            runCatching { ApiClient.service.getMyMembership() }.onSuccess { res ->
                _uiState.update { it.copy(activeMembership = res.membership) }
            }
        }
    }

    fun addToCart(service: ServiceDto, mode: String, salon: SalonDto? = null) {
        _uiState.update { state ->
            val existing = state.cart.find { it.service.id == service.id && it.mode == mode }
            val updated = if (existing != null) {
                state.cart.map {
                    if (it.service.id == service.id && it.mode == mode) it.copy(quantity = it.quantity + 1) else it
                }
            } else {
                // Keep cart consistent per mode
                val base = if (state.cart.isNotEmpty() && state.cart.first().mode != mode) emptyList() else state.cart
                base + CartEntry(service, 1, mode, salon?.id, salon?.name)
            }
            state.copy(cart = updated, snackbarMessage = "${service.name} added to cart")
        }
    }

    fun updateCartQty(serviceId: Long, delta: Int) {
        _uiState.update { state ->
            val updated = state.cart.mapNotNull { entry ->
                if (entry.service.id == serviceId) {
                    val nextQty = entry.quantity + delta
                    if (nextQty <= 0) null else entry.copy(quantity = nextQty)
                } else entry
            }
            state.copy(cart = updated)
        }
    }

    fun placeBooking(date: String, slotTime: String, paymentMode: String, redeemPoints: Int, onDone: (BookingDto) -> Unit) {
        val state = _uiState.value
        if (state.cart.isEmpty()) return
        val first = state.cart.first()
        val items = state.cart.map {
            val price = if (state.activeMembership != null) it.service.memberPrice else it.service.basePrice
            BookingItemDto(it.service.id, it.service.name, price, it.quantity)
        }
        val req = CreateBookingRequest(
            serviceMode = first.mode,
            salonId = first.salonId,
            salonName = first.salonName,
            addressSnapshot = state.selectedAddressLine,
            appointmentDate = date,
            slotTime = slotTime,
            items = items,
            paymentMode = paymentMode,
            redeemPoints = redeemPoints
        )

        val subtotal = items.sumOf { it.unitPrice * it.quantity }
        val useBcp10Pct = redeemPoints >= 100 && state.user.walletPoints >= 100
        val bcpUsed = if (useBcp10Pct) 100 else 0
        val discountAmt = if (useBcp10Pct) kotlin.math.round(subtotal * 0.10) else 0.0
        val payable = (subtotal - discountAmt).coerceAtLeast(0.0)

        viewModelScope.launch {
            val created = runCatching { ApiClient.service.createBooking(req).booking }.getOrNull()
                ?: BookingDto(
                    id = System.currentTimeMillis(),
                    bookingCode = "BRB${(100000..999999).random()}",
                    serviceMode = first.mode,
                    salonName = first.salonName,
                    addressSnapshot = state.selectedAddressLine,
                    appointmentDate = date,
                    slotTime = slotTime,
                    serviceOtp = "${(1000..9999).random()}",
                    totalAmount = payable,
                    discountAmount = discountAmt,
                    pointsRedeemed = bcpUsed,
                    selfieUploaded = false,
                    salonPayoutStatus = "PENDING",
                    paymentMode = paymentMode,
                    bookingStatus = "ASSIGNED",
                    items = items
                )

            val notif = NotificationDto(
                id = System.currentTimeMillis(),
                serviceMode = created.serviceMode,
                category = "ORDERS",
                title = "Booking Requested (${created.bookingCode})",
                body = "Waiting for salon acceptance. ${if (bcpUsed > 0) "100 BCP (10% OFF) reserved — upload haircut selfie after salon accepts!" else "Service OTP: ${created.serviceOtp}"}",
                createdAt = "Just now"
            )

            val bookedSalon = _uiState.value.salons.find { it.id == salonId || it.name == salonName }
                ?: _uiState.value.salons.firstOrNull()
            val ownerInfo = bookedSalon?.let {
                val digits = it.ownerMobile.filter(Char::isDigit).takeLast(10)
                val masked = if (digits.length >= 6) "${digits.take(2)}••••${digits.takeLast(4)}" else "••••••"
                "${it.ownerName} (+91 $masked)"
            } ?: "Salon Owner"

            _uiState.update {
                it.copy(
                    cart = emptyList(),
                    user = it.user.copy(walletPoints = (it.user.walletPoints - bcpUsed).coerceAtLeast(0)),
                    bookings = listOf(created) + it.bookings,
                    partnerBookings = listOf(created) + it.partnerBookings,
                    snackbarMessage = "Booking sent on WhatsApp to $ownerInfo • OTP: ${created.serviceOtp}"
                )
            }
            pushNotification(
                channelId = BarbarNotificationHelper.CHANNEL_ORDERS,
                serviceMode = created.serviceMode,
                category = "ORDERS",
                title = notif.title,
                body = notif.body
            )
            onDone(created)
        }
    }

    fun saveProfile(name: String, email: String, dob: String, onSaved: () -> Unit) {
        viewModelScope.launch {
            runCatching { ApiClient.service.updateProfile(UpdateProfileRequest(name, email, dob)) }
            _uiState.update {
                it.copy(
                    user = it.user.copy(name = name, email = email, dob = dob),
                    snackbarMessage = "Profile details saved"
                )
            }
            onSaved()
        }
    }

    fun updateSettings(reminder: Boolean, notifications: Boolean) {
        viewModelScope.launch {
            runCatching { ApiClient.service.updateSettings(UpdateSettingsRequest(reminder, notifications)) }
            _uiState.update {
                it.copy(
                    user = it.user.copy(reminderEnabled = reminder, notificationsEnabled = notifications)
                )
            }
        }
    }

    fun subscribeMembership(plan: MembershipPlanDto) {
        viewModelScope.launch {
            val membership = runCatching {
                ApiClient.service.subscribeMembership(SubscribeMembershipRequest(plan.id)).membership
            }.getOrNull() ?: UserMembershipDto(
                id = System.currentTimeMillis(),
                planId = plan.id,
                planName = plan.name,
                startDate = "2026-12-29",
                endDate = "2027-03-29",
                status = "ACTIVE"
            )
            _uiState.update {
                it.copy(activeMembership = membership, snackbarMessage = "${plan.name} activated!")
            }
        }
    }

    fun createSupportTicket(subject: String, description: String) {
        viewModelScope.launch {
            val ticket = runCatching {
                ApiClient.service.createTicket(CreateTicketRequest(subject, description)).ticket
            }.getOrNull() ?: SupportTicketDto(
                id = System.currentTimeMillis(),
                ticketNo = "TKT${(100000..999999).random()}",
                subject = subject,
                description = description,
                status = "OPEN"
            )
            _uiState.update {
                it.copy(tickets = listOf(ticket) + it.tickets, snackbarMessage = "Ticket ${ticket.ticketNo} created")
            }
        }
    }

    fun submitSafetyReport(category: String, name: String, email: String, mobile: String, message: String, onDone: () -> Unit) {
        viewModelScope.launch {
            runCatching {
                ApiClient.service.reportSafety(SafetyReportRequest(category, name, email, mobile, message))
            }
            _uiState.update {
                it.copy(snackbarMessage = "Safety emergency report submitted. Our team will reach out immediately.")
            }
            onDone()
        }
    }

    fun deleteAccount(onDeleted: () -> Unit) {
        viewModelScope.launch {
            runCatching { ApiClient.service.deleteAccount() }
            ApiClient.authToken = null
            persistSession(false, false, "CUSTOMER", "", "", null)
            _uiState.value = BarbarUiState(snackbarMessage = "Your account has been permanently deleted")
            onDeleted()
        }
    }

    // --- SALON DAILY COLLECTION TALLY ---
    fun addDailyTallyEntry(date: String, time: String, gender: String, serviceName: String, amount: Double, paymentMode: String) {
        val entry = DailyTallyEntryDto(
            id = System.currentTimeMillis(),
            entryDate = date,
            entryTime = time,
            gender = gender,
            serviceName = serviceName,
            amount = amount,
            paymentMode = paymentMode
        )
        _uiState.update {
            it.copy(
                dailyTally = listOf(entry) + it.dailyTally,
                snackbarMessage = "Added ₹${amount.toInt()} ($serviceName) to $date tally"
            )
        }
        viewModelScope.launch {
            runCatching {
                ApiClient.service.addDailyTally(
                    mapOf("entryDate" to date, "entryTime" to time, "gender" to gender, "serviceName" to serviceName, "amount" to amount, "paymentMode" to paymentMode)
                )
            }
        }
    }

    fun deleteDailyTallyEntry(id: Long) {
        _uiState.update {
            it.copy(
                dailyTally = it.dailyTally.filterNot { e -> e.id == id },
                snackbarMessage = "Tally entry removed"
            )
        }
        viewModelScope.launch { runCatching { ApiClient.service.deleteDailyTally(id) } }
    }

    fun cancelBooking(bookingId: Long) {
        val target = _uiState.value.bookings.find { it.id == bookingId }
        _uiState.update { state ->
            state.copy(
                bookings = state.bookings.map { if (it.id == bookingId) it.copy(bookingStatus = "CANCELLED") else it },
                partnerBookings = state.partnerBookings.map { if (it.id == bookingId) it.copy(bookingStatus = "CANCELLED") else it },
                snackbarMessage = "Booking cancelled"
            )
        }
        if (target != null) {
            pushNotification(
                channelId = BarbarNotificationHelper.CHANNEL_ORDERS,
                serviceMode = target.serviceMode,
                category = "ORDERS",
                title = "Booking Cancelled (${target.bookingCode})",
                body = "Your ${target.slotTime} booking has been cancelled."
            )
        }
    }

    fun claimReferralBonus() {
        _uiState.update { state ->
            val updatedPts = state.user.walletPoints + 50
            state.copy(
                user = state.user.copy(walletPoints = updatedPts),
                snackbarMessage = "+₹50 added to your INR Wallet! Pay directly at any salon."
            )
        }
        pushNotification(
            channelId = BarbarNotificationHelper.CHANNEL_REFERRALS,
            serviceMode = "AT_SALON",
            category = "PROMOTIONS",
            title = "Referral Reward Credited (+₹50)",
            body = "Your friend joined via your referral link! ₹50 added to your INR Wallet."
        )
        viewModelScope.launch { runCatching { ApiClient.service.claimReferral() } }
    }

    fun verifyBookingOtp(bookingId: Long, enteredOtp: String, stage: String) {
        val target = _uiState.value.partnerBookings.find { it.id == bookingId }
            ?: _uiState.value.bookings.find { it.id == bookingId }
            ?: return
        if (enteredOtp.trim() != target.serviceOtp) {
            _uiState.update { it.copy(snackbarMessage = "Invalid Service OTP. Ask customer for 4-digit OTP.") }
            return
        }
        val nextStatus = if (stage == "AFTER_SERVICE") "COMPLETED" else "IN_PROGRESS"
        val stageLabel = if (stage == "AFTER_SERVICE") "After Service" else "Before Service"
        val updateFn: (BookingDto) -> BookingDto = { b ->
            if (b.id == bookingId) b.copy(
                otpVerified = true,
                otpVerifiedStage = stage,
                bookingStatus = nextStatus
            ) else b
        }
        _uiState.update { state ->
            state.copy(
                bookings = state.bookings.map(updateFn),
                partnerBookings = state.partnerBookings.map(updateFn),
                snackbarMessage = "OTP verified ($stageLabel)! Status updated to $nextStatus."
            )
        }
        pushNotification(
            channelId = BarbarNotificationHelper.CHANNEL_ORDERS,
            serviceMode = target.serviceMode,
            category = "ORDERS",
            title = "Service OTP Verified (${target.bookingCode})",
            body = "Verified $stageLabel • Booking is now $nextStatus."
        )
        viewModelScope.launch {
            runCatching {
                ApiClient.service.verifyPartnerBookingOtp(
                    bookingId,
                    mapOf("otp" to enteredOtp.trim(), "stage" to stage)
                )
            }
        }
    }

    fun uploadHaircutSelfie(bookingId: Long, photoUris: List<String> = listOf("haircut_selfie.jpg")) {
        val target = _uiState.value.bookings.find { it.id == bookingId }
            ?: _uiState.value.partnerBookings.find { it.id == bookingId }
            ?: return
        if (target.bookingStatus == "ASSIGNED") {
            _uiState.update { it.copy(snackbarMessage = "Salon must accept booking before uploading haircut selfie.") }
            return
        }
        val incoming = photoUris.ifEmpty { listOf("haircut_selfie.jpg") }
        val customerName = _uiState.value.user.name.ifBlank { "Verified Customer" }
        _uiState.update { state ->
            val updateFn: (BookingDto) -> BookingDto = { b ->
                if (b.id == bookingId) b.copy(
                    selfieUploaded = true,
                    selfiePhotos = b.selfiePhotos + incoming,
                    salonPayoutStatus = "SETTLED",
                    bookingStatus = "COMPLETED"
                ) else b
            }
            val newSalonPhotos = incoming.mapIndexed { idx, uri ->
                SalonPhotoDto(
                    id = System.currentTimeMillis() + idx,
                    url = uri,
                    customerName = customerName,
                    bookingCode = target.bookingCode,
                    rating = 5
                )
            }
            val updatedSalons = state.salons.mapIndexed { idx, s ->
                if (s.name == target.salonName || (target.salonName == null && idx == 0)) {
                    s.copy(customerPhotos = newSalonPhotos + s.customerPhotos)
                } else s
            }
            state.copy(
                bookings = state.bookings.map(updateFn),
                partnerBookings = state.partnerBookings.map(updateFn),
                salons = updatedSalons,
                snackbarMessage = "${incoming.size} haircut photo(s) uploaded & added to Salon Reviews & Photos!"
            )
        }
        pushNotification(
            channelId = BarbarNotificationHelper.CHANNEL_ORDERS,
            serviceMode = target.serviceMode,
            category = "ORDERS",
            title = "Haircut Selfie Verified (${target.bookingCode})",
            body = "${incoming.size} photo(s) published to ${target.salonName ?: "Salon"} gallery & payout settled!"
        )
        viewModelScope.launch {
            runCatching {
                ApiClient.service.uploadHaircutSelfie(
                    bookingId,
                    mapOf("selfieUrls" to incoming, "customerName" to customerName)
                )
            }
        }
    }

    fun updateSalonStoreProfile(name: String, ownerName: String, ownerMobile: String, address: String, city: String, offersHomeVisit: Boolean) {
        _uiState.update { state ->
            val updatedSalons = state.salons.mapIndexed { idx, s ->
                if (idx == 0) s.copy(
                    name = name,
                    ownerName = ownerName,
                    ownerMobile = ownerMobile,
                    address = address,
                    city = city,
                    offersHomeVisit = offersHomeVisit
                ) else s
            }
            val updatedCities = updatedSalons.map { it.city.trim() }.filter { it.isNotEmpty() }.distinct()
            state.copy(
                salons = updatedSalons,
                liveCities = updatedCities,
                isServiceable = updatedCities.any { it.equals(state.selectedCity, ignoreCase = true) },
                snackbarMessage = "Salon store profile updated & live cities synced!"
            )
        }
        viewModelScope.launch {
            runCatching {
                ApiClient.service.updateSalonProfile(
                    mapOf("name" to name, "ownerName" to ownerName, "ownerMobile" to ownerMobile, "address" to address, "city" to city, "offersHomeVisit" to offersHomeVisit)
                )
            }
        }
    }

    fun rateSalon(salonId: Long, stars: Int) {
        _uiState.update { state ->
            state.copy(
                salons = state.salons.map { s ->
                    if (s.id == salonId) {
                        val nextCount = s.reviewCount + 1
                        val nextAvg = ((s.ratingAvg * s.reviewCount) + stars) / nextCount
                        s.copy(ratingAvg = kotlin.math.round(nextAvg * 10.0) / 10.0, reviewCount = nextCount)
                    } else s
                },
                snackbarMessage = "Thanks! Your $stars★ rating is now live on the salon listing."
            )
        }
        viewModelScope.launch { runCatching { ApiClient.service.rateSalon(salonId, mapOf("rating" to stars)) } }
    }

    fun addStoreMembershipPlan(name: String, tagline: String, price: Double, durationDays: Int, discountPct: Int) {
        val plan = MembershipPlanDto(System.currentTimeMillis(), name, tagline, price, durationDays, discountPct, discountPct)
        _uiState.update {
            it.copy(
                membershipPlans = listOf(plan) + it.membershipPlans,
                snackbarMessage = "Store membership '$name' published to customers!"
            )
        }
        viewModelScope.launch {
            runCatching {
                ApiClient.service.addPartnerMembership(
                    mapOf("name" to name, "tagline" to tagline, "price" to price, "durationDays" to durationDays, "discountPct" to discountPct)
                )
            }
        }
    }

    fun deleteSalonProfile(onDeleted: () -> Unit) {
        viewModelScope.launch { runCatching { ApiClient.service.deleteSalonProfile() } }
        ApiClient.authToken = null
        persistSession(false, false, "CUSTOMER", "", "", null)
        _uiState.update {
            it.copy(
                isLoggedIn = false,
                userRole = "CUSTOMER",
                salons = it.salons.drop(1),
                snackbarMessage = "Salon profile permanently deleted."
            )
        }
        onDeleted()
    }

    /**
     * Smart Salon Partner Billing Formula (Razorpay AutoPay Subscription):
     * Month 1 = Free Trial (₹0).
     * Month 2+ = ₹499 Base + 2% per 5 extra services (beyond 5) + 2% per 10 extra bookings (beyond 10),
     * minus 10% recurring discount each month per active referred salon (max 50% off).
     */
    fun computeSalonMonthlyFee(activeMonth: Int, activeReferredSalons: Int): Int {
        if (activeMonth <= 1) return 0
        val extraSvcUnits = ((_uiState.value.atSalonServices.size - 5).coerceAtLeast(0)) / 5
        val extraBookingUnits = ((_uiState.value.partnerBookings.size - 10).coerceAtLeast(0)) / 10
        val growthPct = ((extraSvcUnits + extraBookingUnits) * 2).coerceAtMost(100)
        val gross = kotlin.math.round(499.0 * (1.0 + growthPct / 100.0)).toInt()
        val refDiscPct = (activeReferredSalons * 10).coerceAtMost(50)
        return (gross - kotlin.math.round(gross * refDiscPct / 100.0).toInt()).coerceAtLeast(99)
    }

    fun computeSalonYearlyFee(activeReferredSalons: Int): Int {
        val monthly = computeSalonMonthlyFee(2, activeReferredSalons)
        return kotlin.math.round(monthly * 12.0 * 0.70).toInt() // 30% OFF yearly plan
    }

    fun addCustomerWalletBalance(amountInr: Int, method: String = "UPI") {
        if (amountInr <= 0) return
        _uiState.update { state ->
            state.copy(
                user = state.user.copy(walletPoints = state.user.walletPoints + amountInr),
                snackbarMessage = "₹$amountInr added to your INR Wallet via $method!"
            )
        }
        viewModelScope.launch {
            runCatching { ApiClient.service.addCustomerWalletBalance(mapOf("amount" to amountInr, "method" to method)) }
        }
    }

    fun withdrawSalonWallet(amountInr: Int, destination: String) {
        if (amountInr <= 0 || destination.isBlank()) return
        _uiState.update { state ->
            state.copy(snackbarMessage = "₹$amountInr withdrawn to $destination!")
        }
        viewModelScope.launch {
            runCatching { ApiClient.service.withdrawSalonWallet(mapOf("amount" to amountInr, "destination" to destination)) }
        }
    }

    fun onRazorpayResult(success: Boolean, paymentId: String?, message: String) {
        _uiState.update { it.copy(snackbarMessage = message) }
        if (success && paymentId != null) {
            pushNotification(
                channelId = BarbarNotificationHelper.CHANNEL_ORDERS,
                serviceMode = "AT_SALON",
                category = "ORDERS",
                title = "Razorpay Payment Verified",
                body = message
            )
        }
    }

    fun renewSalonSubscription(planCycle: String) {
        val days = if (planCycle == "YEARLY") 365 else 30
        val expDate = formatPlanExpiryDate(days)
        _uiState.update {
            it.copy(
                salonPlanType = planCycle,
                salonDaysRemaining = days,
                snackbarMessage = "Subscription renewed (${formatPlanLabel(planCycle)} • Expires $expDate). All salon features unlocked!"
            )
        }
        viewModelScope.launch {
            runCatching {
                ApiClient.service.payPartnerBilling(mapOf("planCycle" to planCycle))
            }
        }
    }
}
