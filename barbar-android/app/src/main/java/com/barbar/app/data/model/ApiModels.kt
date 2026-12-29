package com.barbar.app.data.model

data class UserDto(
    val id: Long = 0,
    val mobile: String = "",
    val name: String = "",
    val email: String = "",
    val dob: String = "",
    val referralCode: String = "BARB100",
    val walletPoints: Int = 100,
    val reminderEnabled: Boolean = true,
    val notificationsEnabled: Boolean = true,
    val role: String = "CUSTOMER"
)

data class SalonProductDto(
    val id: Long,
    val name: String,
    val description: String = "",
    val category: String,
    val price: Double,
    val discountPct: Int = 0,
    val stockQty: Int = 10,
    val isActive: Boolean = true
)

data class SlotScheduleDto(
    val slotTime: String,
    val isEnabled: Boolean = true
)

data class SalonQuoteDto(
    val id: Long,
    val requestId: Long,
    val salonName: String,
    val quotedPrice: Double,
    val message: String,
    val etaOrSlot: String,
    val status: String = "PENDING"
)

data class CustomerRequestDto(
    val id: Long,
    val requestCode: String,
    val customerName: String,
    val serviceMode: String,
    val title: String,
    val details: String,
    val city: String,
    val preferredDate: String,
    val preferredSlot: String,
    val budgetAmount: Double,
    val status: String = "OPEN",
    val quotes: List<SalonQuoteDto> = emptyList()
)

data class DailyTallyEntryDto(
    val id: Long,
    val entryDate: String, // YYYY-MM-DD
    val entryTime: String,
    val gender: String, // MALE, FEMALE, OTHER
    val serviceName: String,
    val amount: Double,
    val paymentMode: String = "CASH"
)

data class SendOtpRequest(val mobile: String, val channel: String)
data class SendOtpResponse(val success: Boolean, val message: String, val devOtp: String? = null)

data class VerifyOtpRequest(val mobile: String, val otp: String, val role: String = "CUSTOMER")
data class AuthResponse(val success: Boolean, val token: String? = null, val user: UserDto? = null, val message: String? = null)

data class GuestResponse(val success: Boolean, val token: String, val isGuest: Boolean)

data class ZoneCheckRequest(val city: String? = null, val lat: Double? = null, val lng: Double? = null)
data class ZoneCheckResponse(
    val success: Boolean = true,
    val isServiceable: Boolean = false,
    val liveCities: List<String> = listOf("Delhi", "Noida", "Gurugram", "Faridabad", "Ghaziabad"),
    val familiesServed: String = "1,00,000+"
)

data class UserAddressDto(
    val id: Long = 0,
    val label: String = "HOME",
    val title: String,
    val fullAddress: String,
    val city: String,
    val pincode: String = "",
    val lat: Double = 28.6139,
    val lng: Double = 77.2090,
    val isDefault: Boolean = false
)

data class AddressesResponse(val success: Boolean, val addresses: List<UserAddressDto> = emptyList())
data class AddAddressResponse(val success: Boolean, val address: UserAddressDto? = null)

data class LocationSearchItemDto(
    val title: String,
    val fullAddress: String,
    val city: String,
    val lat: Double,
    val lng: Double
)
data class LocationSearchResponse(val success: Boolean, val results: List<LocationSearchItemDto> = emptyList())
data class ReverseGeocodeResponse(val success: Boolean, val location: LocationSearchItemDto? = null)

data class ServiceDto(
    val id: Long,
    val categoryId: Long,
    val categoryName: String,
    val name: String,
    val description: String,
    val durationMins: Int,
    val basePrice: Double,
    val memberPrice: Double,
    val serviceMode: String,
    val availableAtHome: Boolean = serviceMode != "AT_SALON",
    val homeVisitCharge: Double = if (serviceMode != "AT_SALON") 99.0 else 0.0
)
data class ServicesResponse(val success: Boolean, val services: List<ServiceDto> = emptyList())

data class SalonPhotoDto(
    val id: Long,
    val url: String,
    val customerName: String,
    val bookingCode: String,
    val rating: Int = 5
)

data class SalonDto(
    val id: Long,
    val zoneId: Long,
    val name: String,
    val genderType: String,
    val address: String,
    val city: String,
    val ratingAvg: Double,
    val reviewCount: Int,
    val openingTime: String,
    val closingTime: String,
    val distanceKm: Double = 2.1,
    val ownerName: String = "Rajesh Sharma",
    val ownerMobile: String = "9811022334",
    val logoText: String = "BS",
    val offersHomeVisit: Boolean = true,
    val customerPhotos: List<SalonPhotoDto> = emptyList()
)
data class SalonsResponse(val success: Boolean, val salons: List<SalonDto> = emptyList())
data class SlotsResponse(val success: Boolean, val slots: List<String> = emptyList())

data class CartEntry(
    val service: ServiceDto,
    val quantity: Int = 1,
    val mode: String = "AT_HOME",
    val salonId: Long? = null,
    val salonName: String? = null
)

data class BookingItemDto(
    val serviceId: Long,
    val serviceName: String,
    val unitPrice: Double,
    val quantity: Int
)

data class CreateBookingRequest(
    val serviceMode: String,
    val salonId: Long? = null,
    val salonName: String? = null,
    val addressSnapshot: String,
    val appointmentDate: String,
    val slotTime: String,
    val items: List<BookingItemDto>,
    val paymentMode: String,
    val redeemPoints: Int = 0
)

data class BookingDto(
    val id: Long = 0,
    val bookingCode: String,
    val serviceMode: String,
    val salonName: String? = null,
    val addressSnapshot: String,
    val appointmentDate: String,
    val slotTime: String,
    val serviceOtp: String,
    val otpVerified: Boolean = false,
    val otpVerifiedStage: String? = null, // BEFORE_SERVICE | AFTER_SERVICE
    val totalAmount: Double,
    val discountAmount: Double = 0.0,
    val pointsRedeemed: Int = 0,
    val selfieUploaded: Boolean = false,
    val selfiePhotos: List<String> = emptyList(),
    val salonPayoutStatus: String = "PENDING",
    val paymentMode: String,
    val bookingStatus: String,
    val items: List<BookingItemDto> = emptyList()
)

data class BookingsResponse(val success: Boolean, val bookings: List<BookingDto> = emptyList())
data class CreateBookingResponse(val success: Boolean, val booking: BookingDto? = null)

data class MembershipPlanDto(
    val id: Long,
    val name: String,
    val tagline: String,
    val price: Double,
    val durationDays: Int,
    val atHomeDiscountPct: Int,
    val atSalonDiscountPct: Int
)
data class MembershipPlansResponse(val success: Boolean, val plans: List<MembershipPlanDto> = emptyList())

data class UserMembershipDto(
    val id: Long = 0,
    val planId: Long,
    val planName: String,
    val startDate: String,
    val endDate: String,
    val status: String
)
data class UserMembershipResponse(val success: Boolean, val membership: UserMembershipDto? = null)
data class SubscribeMembershipRequest(val planId: Long)

data class NotificationDto(
    val id: Long,
    val serviceMode: String,
    val category: String,
    val title: String,
    val body: String,
    val createdAt: String
)
data class NotificationsResponse(val success: Boolean, val notifications: List<NotificationDto> = emptyList())

data class SupportTicketDto(
    val id: Long = 0,
    val ticketNo: String,
    val subject: String,
    val description: String,
    val status: String,
    val createdAt: String = ""
)
data class TicketsResponse(val success: Boolean, val tickets: List<SupportTicketDto> = emptyList())
data class CreateTicketRequest(val subject: String, val description: String)
data class CreateTicketResponse(val success: Boolean, val ticket: SupportTicketDto? = null)

data class SafetyReportRequest(
    val category: String,
    val name: String,
    val email: String,
    val mobile: String,
    val message: String
)
data class SimpleResponse(val success: Boolean, val message: String = "")

data class UpdateProfileRequest(val name: String, val email: String, val dob: String)
data class UpdateSettingsRequest(val reminderEnabled: Boolean, val notificationsEnabled: Boolean)
data class UserResponse(val success: Boolean, val user: UserDto? = null)

data class CmsPageDto(val slug: String, val title: String, val content: String)
data class CmsResponse(val success: Boolean, val page: CmsPageDto? = null)
