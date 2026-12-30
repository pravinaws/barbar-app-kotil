import Foundation
import SwiftUI

@MainActor
final class BarbarViewModel: ObservableObject {
    @Published var showSplash = true
    @Published var isLoggedIn = false
    @Published var userRole = "CUSTOMER" // CUSTOMER | SALON_OWNER
    @Published var user = UserDto()
    @Published var selectedCity = "Delhi"
    @Published var selectedLocationTitle = "Connaught Place"

    @Published var salons: [SalonDto] = [
        SalonDto(id: 1, name: "Barbar Studio — Connaught Place", ownerName: "Rajesh Sharma", ownerMobile: "9811022334", offersHomeVisit: true, address: "Block B, Inner Circle, Connaught Place, New Delhi", city: "Delhi", ratingAvg: 4.8, reviewCount: 420, openingTime: "09:00", closingTime: "21:00", customerPhotos: []),
        SalonDto(id: 2, name: "The Grooming Lounge — Sector 18", ownerName: "Vikram Singh", ownerMobile: "9811055667", offersHomeVisit: true, address: "G-14, Sector 18 Market, Noida", city: "Noida", ratingAvg: 4.7, reviewCount: 285, openingTime: "09:30", closingTime: "21:30", customerPhotos: []),
        SalonDto(id: 3, name: "Barbar Crown Salon — CyberHub", ownerName: "Neha Kapoor", ownerMobile: "9811088990", offersHomeVisit: false, address: "Tower 8B, DLF Cyber City, Gurugram", city: "Gurugram", ratingAvg: 4.9, reviewCount: 510, openingTime: "10:00", closingTime: "22:00", customerPhotos: [])
    ]

    @Published var services: [ServiceDto] = [
        ServiceDto(id: 1, categoryName: "Haircut & Styling", name: "Classic Haircut", description: "Precision haircut with wash & finish", durationMins: 30, basePrice: 299, memberPrice: 239, homeVisitCharge: 99, serviceMode: "BOTH"),
        ServiceDto(id: 2, categoryName: "Haircut & Styling", name: "Executive Fade & Style", description: "Skin fade / taper with blow dry", durationMins: 45, basePrice: 449, memberPrice: 349, homeVisitCharge: 99, serviceMode: "BOTH"),
        ServiceDto(id: 3, categoryName: "Beard & Shave", name: "Beard Trim & Shape", description: "Hot towel beard shaping", durationMins: 20, basePrice: 199, memberPrice: 159, homeVisitCharge: 49, serviceMode: "BOTH"),
        ServiceDto(id: 5, categoryName: "Facial & Cleanup", name: "Charcoal Detox Facial", description: "Deep pore cleansing charcoal mask", durationMins: 45, basePrice: 799, memberPrice: 629, homeVisitCharge: 149, serviceMode: "BOTH")
    ]

    @Published var bookings: [BookingDto] = [
        BookingDto(id: 501, bookingCode: "BRB804211", serviceMode: "AT_SALON", salonId: 1, salonName: "Barbar Studio — Connaught Place", addressSnapshot: "Connaught Place, New Delhi", appointmentDate: "2026-12-30", slotTime: "10:30 AM", serviceOtp: "4821", otpVerified: false, totalAmount: 498, paymentMode: "ONLINE", bookingStatus: "CONFIRMED", selfieUploaded: false, selfiePhotos: [], items: [
            BookingItemDto(serviceId: 1, serviceName: "Classic Haircut", unitPrice: 299, quantity: 1),
            BookingItemDto(serviceId: 3, serviceName: "Beard Trim & Shape", unitPrice: 199, quantity: 1)
        ])
    ]

    @Published var customerWalletTxns: [WalletTransactionDto] = [
        WalletTransactionDto(id: 2001, ownerType: "CUSTOMER", txnType: "CREDIT", amountInr: 150, referenceId: "TXN_WELCOME150", description: "Welcome INR Wallet Bonus", createdAt: "Today")
    ]

    @Published var salonWalletBalance: Int = 1250
    @Published var salonTotalWithdrawn: Int = 0
    @Published var salonWalletTxns: [WalletTransactionDto] = [
        WalletTransactionDto(id: 2002, ownerType: "SALON", txnType: "CREDIT", amountInr: 498, referenceId: "BRB804211", description: "Booking Payout (BRB804211)", createdAt: "Today")
    ]

    @Published var dailyTally: [DailyTallyEntryDto] = [
        DailyTallyEntryDto(id: 901, entryDate: "2026-12-30", entryTime: "10:15 AM", gender: "MALE", serviceName: "Classic Haircut", amount: 299, paymentMode: "CASH"),
        DailyTallyEntryDto(id: 902, entryDate: "2026-12-30", entryTime: "11:05 AM", gender: "MALE", serviceName: "Beard Trim & Shape", amount: 199, paymentMode: "UPI")
    ]

    @Published var cart: [(service: ServiceDto, qty: Int, mode: String)] = []
    @Published var products: [(id: Int, name: String, desc: String, price: Int, discountPct: Int, active: Bool)] = [
        (1, "Argan Matte Hair Wax (100g)", "Strong natural hold with zero shine", 349, 10, true),
        (2, "Cedarwood Beard Growth Oil", "Nourishing botanical oil", 299, 15, true)
    ]
    @Published var slots: [(time: String, enabled: Bool)] = [
        ("09:30 AM", true), ("10:30 AM", true), ("11:30 AM", true),
        ("01:00 PM", true), ("02:30 PM", false), ("04:00 PM", true), ("05:30 PM", true)
    ]

    @Published var salonIsOpen = true
    @Published var salonPlanType = "FREE_TRIAL" // FREE_TRIAL | MONTHLY | YEARLY
    @Published var salonDaysRemaining = 30
    @Published var toastMessage: String?

    private let sessionKey = "barbar_ios_auth_session_v1"

    init() {
        restoreSession()
    }

    // Dynamic registered live cities (never static)
    var registeredLiveCities: [String] {
        var seen = Set<String>()
        return salons.map(\.city).filter { !$0.isEmpty && seen.insert($0.lowercased()).inserted }
    }

    // Strictly local salons in selected city
    var localSalons: [SalonDto] {
        salons.filter { $0.city.caseInsensitiveCompare(selectedCity) == .orderedSame }
    }

    var salonPlanLabel: String {
        switch salonPlanType {
        case "YEARLY": return "Yearly Plan (30% OFF)"
        case "MONTHLY": return "Monthly Plan"
        default: return "1-Month Free Trial"
        }
    }

    var salonPlanExpiresFormatted: String {
        guard salonDaysRemaining > 0 else { return "Expired" }
        let exp = Calendar.current.date(byAdding: .day, value: salonDaysRemaining, to: Date()) ?? Date()
        let fmt = DateFormatter()
        fmt.dateFormat = "dd MMM yyyy"
        return fmt.string(from: exp)
    }

    func showToast(_ msg: String) {
        withAnimation { toastMessage = msg }
        Task {
            try? await Task.sleep(nanoseconds: 2_600_000_000)
            if toastMessage == msg {
                withAnimation { toastMessage = nil }
            }
        }
    }

    // MARK: - Persistent Login Session (kept until Logout)
    private func restoreSession() {
        let d = UserDefaults.standard
        if d.bool(forKey: "\(sessionKey)_logged_in") {
            isLoggedIn = true
            userRole = d.string(forKey: "\(sessionKey)_role") ?? "CUSTOMER"
            user.mobile = d.string(forKey: "\(sessionKey)_mobile") ?? user.mobile
            user.name = d.string(forKey: "\(sessionKey)_name") ?? user.name
            BarbarApiClient.shared.authToken = d.string(forKey: "\(sessionKey)_token")
        }
    }

    private func saveSession(token: String?) {
        let d = UserDefaults.standard
        d.set(isLoggedIn, forKey: "\(sessionKey)_logged_in")
        d.set(userRole, forKey: "\(sessionKey)_role")
        d.set(user.mobile, forKey: "\(sessionKey)_mobile")
        d.set(user.name, forKey: "\(sessionKey)_name")
        d.set(token, forKey: "\(sessionKey)_token")
    }

    func verifyOtpAndLogin(mobile: String, otp: String, role: String) async {
        if let res = try? await BarbarApiClient.shared.verifyOtp(mobile: mobile, otp: otp, role: role),
           res.success, let u = res.user {
            BarbarApiClient.shared.authToken = res.token
            user = u
            userRole = role
            isLoggedIn = true
            saveSession(token: res.token)
            showToast(role == "SALON_OWNER" ? "Salon Partner Login Active" : "Welcome to Barbar!")
            return
        }
        if otp == "123456" {
            user.mobile = mobile
            user.role = role
            userRole = role
            isLoggedIn = true
            saveSession(token: nil)
            showToast(role == "SALON_OWNER" ? "Salon Partner Login (Demo)" : "Welcome to Barbar!")
        } else {
            showToast("Invalid OTP. Use 123456 in dev mode.")
        }
    }

    func logout() {
        isLoggedIn = false
        userRole = "CUSTOMER"
        BarbarApiClient.shared.authToken = nil
        let d = UserDefaults.standard
        ["logged_in", "role", "mobile", "name", "token"].forEach { d.removeObject(forKey: "\(sessionKey)_\($0)") }
        showToast("Logged out successfully.")
    }

    // MARK: - Customer INR Wallet + ₹50 Referral to Main Balance
    func addWalletBalance(_ amount: Int) {
        guard amount > 0 else { return }
        user.walletPoints += amount
        let ref = "pay_Rzp\(Int.random(in: 100000...999999))"
        customerWalletTxns.insert(
            WalletTransactionDto(id: Int(Date().timeIntervalSince1970), ownerType: "CUSTOMER", txnType: "CREDIT", amountInr: amount, referenceId: ref, description: "Added INR Balance via Razorpay", createdAt: "Just now"),
            at: 0
        )
        showToast("+₹\(amount) added to Main INR Wallet!")
        Task { _ = try? await BarbarApiClient.shared.addCustomerWallet(amount: amount) }
    }

    func claimCustomerReferralBonus() {
        user.walletPoints += 50
        customerWalletTxns.insert(
            WalletTransactionDto(id: Int(Date().timeIntervalSince1970), ownerType: "CUSTOMER", txnType: "CREDIT", amountInr: 50, referenceId: "REF_BONUS50", description: "Friend Joined Referral (+₹50)", createdAt: "Just now"),
            at: 0
        )
        showToast("+₹50 credited to Main INR Wallet!")
    }

    // MARK: - Salon OTP Verification, Tally, Wallet Withdraw & Subscription Renewal
    func verifyBookingOtp(bookingId: Int, enteredOtp: String) {
        guard let idx = bookings.firstIndex(where: { $0.id == bookingId }) else { return }
        guard enteredOtp.trimmingCharacters(in: .whitespaces) == bookings[idx].serviceOtp else {
            showToast("Invalid OTP! Ask customer for 4-digit OTP.")
            return
        }
        bookings[idx].otpVerified = true
        bookings[idx].bookingStatus = "IN_PROGRESS"
        showToast("OTP Verified (\(bookings[idx].serviceOtp))!")
        Task { try? await BarbarApiClient.shared.verifyPartnerBookingOtp(bookingId: bookingId, otp: enteredOtp) }
    }

    func addSelfiePhotos(bookingId: Int, count: Int) {
        guard let idx = bookings.firstIndex(where: { $0.id == bookingId }) else { return }
        let newUrls = (1...max(1, count)).map { "haircut_photo_\(Int(Date().timeIntervalSince1970))_\($0).jpg" }
        bookings[idx].selfieUploaded = true
        bookings[idx].selfiePhotos = (bookings[idx].selfiePhotos ?? []) + newUrls
        bookings[idx].bookingStatus = "COMPLETED"
        showToast("\(newUrls.count) haircut photo(s) uploaded to Salon Gallery!")
        Task { try? await BarbarApiClient.shared.uploadHaircutSelfie(bookingId: bookingId, urls: newUrls, customerName: user.name) }
    }

    func withdrawSalonWallet(amount: Int, destination: String) {
        guard amount > 0, amount <= salonWalletBalance else {
            showToast("Enter valid amount up to ₹\(salonWalletBalance)")
            return
        }
        salonWalletBalance -= amount
        salonTotalWithdrawn += amount
        let payoutId = "pout_Rzp\(Int.random(in: 100000...999999))"
        salonWalletTxns.insert(
            WalletTransactionDto(id: Int(Date().timeIntervalSince1970), ownerType: "SALON", txnType: "WITHDRAW", amountInr: amount, referenceId: payoutId, description: "Withdrawn to \(destination)", createdAt: "Just now"),
            at: 0
        )
        showToast("₹\(amount) withdrawn to \(destination)!")
        Task { try? await BarbarApiClient.shared.withdrawSalonWallet(amount: amount, destination: destination) }
    }

    func renewSalonSubscription(cycle: String) {
        salonPlanType = cycle
        salonDaysRemaining = cycle == "YEARLY" ? 365 : 30
        showToast("Renewed \(salonPlanLabel) • Expires \(salonPlanExpiresFormatted)")
    }

    // MARK: - Cart, Checkout, Tally, Catalog & Store Profile
    var cartCount: Int { cart.reduce(0) { $0 + $1.qty } }

    func addToCart(service: ServiceDto, mode: String) {
        if let first = cart.first, first.mode != mode { cart.removeAll() }
        if let idx = cart.firstIndex(where: { $0.service.id == service.id }) {
            cart[idx].qty += 1
        } else {
            cart.append((service, 1, mode))
        }
        showToast("\(service.name) added to Cart (\(cartCount))")
    }

    func updateCartQty(serviceId: Int, delta: Int) {
        guard let idx = cart.firstIndex(where: { $0.service.id == serviceId }) else { return }
        cart[idx].qty += delta
        if cart[idx].qty <= 0 { cart.remove(at: idx) }
    }

    func placeBooking(slot: String, paymentMode: String) {
        guard !cart.isEmpty else { return }
        let mode = cart[0].mode
        let svcSub = cart.reduce(0.0) { $0 + $1.service.basePrice * Double($1.qty) }
        let visitFee = mode == "AT_HOME" ? (cart.map { $0.service.homeVisitCharge ?? 0 }.max() ?? 0) : 0
        let total = svcSub + visitFee
        if paymentMode == "WALLET" && Double(user.walletPoints) < total {
            showToast("Insufficient INR Wallet (₹\(user.walletPoints)). Add ₹\(Int(total) - user.walletPoints) first.")
            return
        }
        let code = "BRB\(Int.random(in: 100000...999999))"
        let otp = "\(Int.random(in: 1000...9999))"
        let targetSalon = localSalons.first ?? salons.first
        let items = cart.map { BookingItemDto(serviceId: $0.service.id, serviceName: $0.service.name, unitPrice: $0.service.basePrice, quantity: $0.qty) }
        let newBooking = BookingDto(
            id: Int(Date().timeIntervalSince1970),
            bookingCode: code,
            serviceMode: mode,
            salonId: targetSalon?.id,
            salonName: targetSalon?.name,
            addressSnapshot: "\(selectedLocationTitle), \(selectedCity)",
            appointmentDate: "2026-12-30",
            slotTime: slot,
            serviceOtp: otp,
            otpVerified: false,
            totalAmount: total,
            paymentMode: paymentMode,
            bookingStatus: "CONFIRMED",
            selfieUploaded: false,
            selfiePhotos: [],
            items: items
        )
        bookings.insert(newBooking, at: 0)
        if paymentMode == "WALLET" {
            let paid = Int(total)
            user.walletPoints = max(0, user.walletPoints - paid)
            salonWalletBalance += paid
            customerWalletTxns.insert(WalletTransactionDto(id: Int(Date().timeIntervalSince1970) + 1, ownerType: "CUSTOMER", txnType: "DEBIT", amountInr: paid, referenceId: code, description: "Paid to \(targetSalon?.name ?? "Salon")", createdAt: "Just now"), at: 0)
            salonWalletTxns.insert(WalletTransactionDto(id: Int(Date().timeIntervalSince1970) + 2, ownerType: "SALON", txnType: "CREDIT", amountInr: paid, referenceId: code, description: "Customer INR Wallet Payment (\(code))", createdAt: "Just now"), at: 0)
        }
        cart.removeAll()
        let maskedOwner = maskPhoneNumber(targetSalon?.ownerMobile ?? "")
        showToast("Booking \(code) confirmed • WhatsApp sent to +91 \(maskedOwner)")
    }

    func addTallyEntry(gender: String, serviceName: String, amount: Double, paymentMode: String) {
        guard amount > 0 else { return }
        let fmt = DateFormatter()
        fmt.dateFormat = "hh:mm a"
        dailyTally.insert(DailyTallyEntryDto(id: Int(Date().timeIntervalSince1970), entryDate: "2026-12-30", entryTime: fmt.string(from: Date()), gender: gender, serviceName: serviceName, amount: amount, paymentMode: paymentMode), at: 0)
        showToast("Added ₹\(Int(amount)) (\(serviceName)) to Daily Tally")
    }

    func addSalonProduct(name: String, desc: String, price: Int, discountPct: Int) {
        guard !name.isEmpty, price > 0 else { return }
        products.insert((Int(Date().timeIntervalSince1970), name, desc, price, discountPct, true), at: 0)
        showToast("\(name) listed for sale!")
    }

    func addSalonService(name: String, desc: String, price: Double, mins: Int, atHome: Bool, homeCharge: Double) {
        guard !name.isEmpty, price > 0 else { return }
        services.insert(ServiceDto(id: Int(Date().timeIntervalSince1970), categoryName: "Salon Service", name: name, description: desc.isEmpty ? "Salon grooming service" : desc, durationMins: mins, basePrice: price, memberPrice: (price * 0.8).rounded(), homeVisitCharge: atHome ? homeCharge : 0, serviceMode: atHome ? "BOTH" : "AT_SALON"), at: 0)
        showToast("\(name) added to catalog!")
    }

    func saveSalonStoreProfile(name: String, ownerName: String, ownerMobile: String, address: String, city: String, offersHomeVisit: Bool) {
        guard !salons.isEmpty else { return }
        salons[0].name = name
        salons[0].ownerName = ownerName
        salons[0].ownerMobile = ownerMobile
        salons[0].address = address
        salons[0].city = city
        salons[0].offersHomeVisit = offersHomeVisit
        showToast("Salon profile synced & live cities updated!")
    }
}
