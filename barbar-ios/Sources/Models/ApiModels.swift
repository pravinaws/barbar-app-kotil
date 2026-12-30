import Foundation

struct UserDto: Codable, Identifiable {
    var id: Int = 1
    var mobile: String = "9876543210"
    var name: String = "Barbar Member"
    var email: String = ""
    var role: String = "CUSTOMER" // CUSTOMER | SALON_OWNER
    var walletPoints: Int = 150 // INR Wallet Balance
    var referralCode: String = "BARB5914"
}

struct SalonPhotoDto: Codable, Identifiable {
    var id: Int
    var url: String
    var customerName: String
    var bookingCode: String
    var rating: Int?
    var uploadedAt: String?
}

struct SalonDto: Codable, Identifiable {
    var id: Int
    var name: String
    var ownerName: String?
    var ownerMobile: String?
    var offersHomeVisit: Bool?
    var address: String
    var city: String
    var ratingAvg: Double
    var reviewCount: Int
    var openingTime: String
    var closingTime: String
    var customerPhotos: [SalonPhotoDto]?
}

struct ServiceDto: Codable, Identifiable {
    var id: Int
    var categoryName: String
    var name: String
    var description: String
    var durationMins: Int
    var basePrice: Double
    var memberPrice: Double
    var homeVisitCharge: Double?
    var serviceMode: String // AT_HOME | AT_SALON | BOTH
}

struct BookingItemDto: Codable, Identifiable {
    var id: Int { serviceId }
    var serviceId: Int
    var serviceName: String
    var unitPrice: Double
    var quantity: Int
}

struct BookingDto: Codable, Identifiable {
    var id: Int
    var bookingCode: String
    var serviceMode: String
    var salonId: Int?
    var salonName: String?
    var addressSnapshot: String
    var appointmentDate: String
    var slotTime: String
    var serviceOtp: String
    var otpVerified: Bool?
    var totalAmount: Double
    var paymentMode: String
    var bookingStatus: String
    var selfieUploaded: Bool?
    var selfiePhotos: [String]?
    var items: [BookingItemDto]
}

struct WalletTransactionDto: Codable, Identifiable {
    var id: Int
    var ownerType: String
    var txnType: String // CREDIT | DEBIT | WITHDRAW
    var amountInr: Int
    var referenceId: String
    var description: String
    var createdAt: String
}

struct DailyTallyEntryDto: Codable, Identifiable {
    var id: Int
    var entryDate: String
    var entryTime: String
    var gender: String
    var serviceName: String
    var amount: Double
    var paymentMode: String
}

struct PartnerBillingDto: Codable {
    var planType: String
    var planLabel: String
    var daysRemaining: Int
    var expiresAt: String
    var expiresAtFormatted: String
    var isExpired: Bool
    var showExpiryWarning: Bool
    var monthlyPayable: Int
    var yearlyPayable: Int
    var yearlySavings: Int
}

struct SendOtpResponse: Codable {
    var success: Bool
    var devOtp: String?
    var message: String?
}

struct AuthResponse: Codable {
    var success: Bool
    var token: String?
    var user: UserDto?
    var message: String?
}

struct SalonsResponse: Codable {
    var success: Bool
    var salons: [SalonDto]
}

struct ServicesResponse: Codable {
    var success: Bool
    var services: [ServiceDto]
}

struct BookingsResponse: Codable {
    var success: Bool
    var bookings: [BookingDto]
}

struct LiveCitiesResponse: Codable {
    var success: Bool
    var liveCities: [String]
}

struct WalletResponse: Codable {
    var success: Bool
    var balanceInr: Int
    var transactions: [WalletTransactionDto]
}

struct BillingResponse: Codable {
    var success: Bool
    var billing: PartnerBillingDto
}
