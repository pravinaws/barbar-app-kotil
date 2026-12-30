import SwiftUI

enum BarbarTheme {
    static let navy = Color(hex: 0x0F172A)
    static let gold = Color(hex: 0xD97706)
    static let goldBright = Color(hex: 0xF59E0B)
    static let goldSoft = Color(hex: 0xFEF3C7)
    static let goldTint = Color(hex: 0xFFFBEB)
    static let goldBorder = Color(hex: 0xFCD34D)
    static let surface = Color.white
    static let surfaceAlt = Color(hex: 0xF8FAFC)
    static let border = Color(hex: 0xE5E7EB)
    static let textPrimary = Color(hex: 0x111111)
    static let textMuted = Color(hex: 0x6B7280)
    static let success = Color(hex: 0x15803D)
    static let danger = Color(hex: 0xDC2626)
}

extension Color {
    init(hex: UInt, alpha: Double = 1.0) {
        self.init(
            .sRGB,
            red: Double((hex >> 16) & 0xFF) / 255.0,
            green: Double((hex >> 8) & 0xFF) / 255.0,
            blue: Double(hex & 0xFF) / 255.0,
            opacity: alpha
        )
    }
}

func maskPhoneNumber(_ raw: String) -> String {
    let digits = raw.filter(\.isNumber)
    let last10 = String(digits.suffix(10))
    guard last10.count >= 6 else { return "••••••" }
    return "\(last10.prefix(2))••••\(last10.suffix(4))"
}
