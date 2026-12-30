import SwiftUI

struct SplashView: View {
    let onFinished: () -> Void
    @State private var scale: CGFloat = 0.72
    @State private var snip = false

    var body: some View {
        VStack(spacing: 16) {
            ZStack {
                Circle()
                    .fill(BarbarTheme.goldSoft)
                    .frame(width: 124, height: 124)
                    .overlay(Circle().stroke(BarbarTheme.goldBorder, lineWidth: 3))
                Image(systemName: "scissors")
                    .font(.system(size: 48, weight: .bold))
                    .foregroundColor(BarbarTheme.navy)
                    .rotationEffect(.degrees(snip ? -14 : 14))
            }
            .scaleEffect(scale)

            Text("Barbar")
                .font(.system(size: 38, weight: .heavy))
                .foregroundColor(BarbarTheme.navy)
            Text("Fresh Cuts • Happy Looks ✨")
                .font(.caption.bold())
                .foregroundColor(BarbarTheme.gold)
        }
        .frame(maxWidth: .infinity, maxHeight: .infinity)
        .background(Color.white)
        .onAppear {
            withAnimation(.spring(response: 0.6, dampingFraction: 0.7)) { scale = 1.0 }
            withAnimation(.easeInOut(duration: 0.35).repeatForever(autoreverses: true)) { snip = true }
            DispatchQueue.main.asyncAfter(deadline: .now() + 2.0) { onFinished() }
        }
    }
}

struct LoginView: View {
    @EnvironmentObject var vm: BarbarViewModel
    @State private var selectedRole = "CUSTOMER"
    @State private var mobile = "9876543210"
    @State private var otpSent = false
    @State private var otpInput = ""
    @State private var channel = "WHATSAPP"

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 20) {
                Text("Barbar")
                    .font(.system(size: 36, weight: .heavy))
                    .foregroundColor(BarbarTheme.navy)
                    .padding(.top, 24)

                Picker("Role", selection: $selectedRole) {
                    Text("Customer").tag("CUSTOMER")
                    Text("Salon Partner").tag("SALON_OWNER")
                }
                .pickerStyle(.segmented)

                Text(selectedRole == "SALON_OWNER" ? "Salon Partner Login" : "Login or Sign Up")
                    .font(.title3.bold())

                TextField("10 Digit Mobile Number", text: $mobile)
                    .keyboardType(.numberPad)
                    .padding(14)
                    .background(Color.white)
                    .overlay(RoundedRectangle(cornerRadius: 12).stroke(BarbarTheme.border, lineWidth: 1))

                HStack(spacing: 10) {
                    Button {
                        channel = "SMS"; otpSent = true; vm.showToast("SMS OTP sent (Dev: 123456)")
                    } label: {
                        Label("SMS OTP", systemImage: "message.fill")
                            .font(.caption.bold())
                            .frame(maxWidth: .infinity)
                            .padding(.vertical, 12)
                            .background(BarbarTheme.goldTint)
                            .foregroundColor(BarbarTheme.navy)
                            .overlay(RoundedRectangle(cornerRadius: 12).stroke(BarbarTheme.goldBorder, lineWidth: 1))
                            .clipShape(RoundedRectangle(cornerRadius: 12))
                    }

                    Button {
                        channel = "WHATSAPP"; otpSent = true; vm.showToast("WhatsApp OTP sent (Dev: 123456)")
                    } label: {
                        Label("WhatsApp OTP", systemImage: "phone.bubble.left.fill")
                            .font(.caption.bold())
                            .frame(maxWidth: .infinity)
                            .padding(.vertical, 12)
                            .background(Color(hex: 0xF0FDF4))
                            .foregroundColor(BarbarTheme.success)
                            .overlay(RoundedRectangle(cornerRadius: 12).stroke(Color(hex: 0x86EFAC), lineWidth: 1))
                            .clipShape(RoundedRectangle(cornerRadius: 12))
                    }
                }

                if otpSent {
                    VStack(alignment: .leading, spacing: 10) {
                        Text("Enter 6-Digit \(channel) OTP (Dev: 123456)")
                            .font(.caption.bold())
                            .foregroundColor(BarbarTheme.navy)
                        TextField("123456", text: $otpInput)
                            .keyboardType(.numberPad)
                            .padding(12)
                            .background(Color.white)
                            .overlay(RoundedRectangle(cornerRadius: 10).stroke(BarbarTheme.border))
                        Button {
                            Task { await vm.verifyOtpAndLogin(mobile: mobile, otp: otpInput, role: selectedRole) }
                        } label: {
                            Text("Verify & Login")
                                .font(.subheadline.bold())
                                .foregroundColor(.white)
                                .frame(maxWidth: .infinity)
                                .padding(.vertical, 13)
                                .background(BarbarTheme.navy)
                                .clipShape(RoundedRectangle(cornerRadius: 12))
                        }
                    }
                    .padding(14)
                    .background(BarbarTheme.goldTint)
                    .overlay(RoundedRectangle(cornerRadius: 16).stroke(BarbarTheme.goldBorder))
                    .clipShape(RoundedRectangle(cornerRadius: 16))
                }
            }
            .padding(22)
        }
        .background(Color.white)
    }
}
