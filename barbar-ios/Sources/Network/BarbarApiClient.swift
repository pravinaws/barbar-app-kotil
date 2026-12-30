import Foundation

final class BarbarApiClient {
    static let shared = BarbarApiClient()

    /// Simulator maps localhost directly to Mac host; swap to https://api.barbar.app/api/v1 for App Store builds.
    var baseURL = "http://localhost:4010/api/v1"
    var authToken: String?

    private let decoder = JSONDecoder()

    private func request<T: Decodable>(
        _ path: String,
        method: String = "GET",
        body: [String: Any]? = nil
    ) async throws -> T {
        guard let url = URL(string: "\(baseURL)\(path)") else {
            throw URLError(.badURL)
        }
        var req = URLRequest(url: url)
        req.httpMethod = method
        req.timeoutInterval = 10
        req.setValue("application/json", forHTTPHeaderField: "Content-Type")
        if let token = authToken {
            req.setValue("Bearer \(token)", forHTTPHeaderField: "Authorization")
        }
        if let body {
            req.httpBody = try JSONSerialization.data(withJSONObject: body)
        }
        let (data, _) = try await URLSession.shared.data(for: req)
        return try decoder.decode(T.self, from: data)
    }

    func sendOtp(mobile: String, channel: String) async throws -> SendOtpResponse {
        try await request("/auth/send-otp", method: "POST", body: ["mobile": mobile, "channel": channel])
    }

    func resendOtp(mobile: String, channel: String) async throws -> SendOtpResponse {
        try await request("/auth/resend-otp", method: "POST", body: ["mobile": mobile, "channel": channel])
    }

    func verifyOtp(mobile: String, otp: String, role: String) async throws -> AuthResponse {
        try await request("/auth/verify-otp", method: "POST", body: ["mobile": mobile, "otp": otp, "role": role])
    }

    func getLiveCities() async throws -> LiveCitiesResponse {
        try await request("/zones/live-cities")
    }

    func getSalons(city: String? = nil) async throws -> SalonsResponse {
        let query = city.map { "?city=\($0.addingPercentEncoding(withAllowedCharacters: .urlQueryAllowed) ?? $0)" } ?? ""
        return try await request("/salons\(query)")
    }

    func getServices(mode: String? = nil) async throws -> ServicesResponse {
        let query = mode.map { "?mode=\($0)" } ?? ""
        return try await request("/services\(query)")
    }

    func getBookings() async throws -> BookingsResponse {
        try await request("/bookings")
    }

    func getCustomerWallet() async throws -> WalletResponse {
        try await request("/wallet/me")
    }

    func addCustomerWallet(amount: Int, method: String = "UPI") async throws -> WalletResponse {
        try await request("/wallet/add", method: "POST", body: ["amount": amount, "method": method])
    }

    func getSalonWallet() async throws -> WalletResponse {
        try await request("/partner/wallet")
    }

    func withdrawSalonWallet(amount: Int, destination: String) async throws {
        let _: [String: Bool] = (try? await request("/partner/wallet/withdraw", method: "POST", body: ["amount": amount, "destination": destination])) ?? [:]
    }

    func getPartnerBilling() async throws -> BillingResponse {
        try await request("/partner/billing")
    }

    func verifyPartnerBookingOtp(bookingId: Int, otp: String) async throws {
        let _: [String: Bool] = (try? await request("/partner/bookings/\(bookingId)/verify-otp", method: "POST", body: ["otp": otp, "stage": "BEFORE_SERVICE"])) ?? [:]
    }

    func uploadHaircutSelfie(bookingId: Int, urls: [String], customerName: String) async throws {
        let _: [String: Bool] = (try? await request("/bookings/\(bookingId)/selfie", method: "POST", body: ["selfieUrls": urls, "customerName": customerName])) ?? [:]
    }
}
