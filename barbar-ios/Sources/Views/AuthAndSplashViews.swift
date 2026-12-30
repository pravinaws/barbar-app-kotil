import SwiftUI

struct SplashView: View {
    let onFinished: () -> Void
    @State private var scale: CGFloat = 0.72
    @State private var snip = false
    @State private var headBob = false

    var body: some View {
        VStack(spacing: 16) {
            ZStack {
                Circle()
                    .fill(BarbarTheme.goldSoft)
                    .frame(width: 136, height: 136)
                    .overlay(Circle().stroke(BarbarTheme.goldBorder, lineWidth: 3.5))

                // Smiling Man Haircut + Animated Snipping Scissors Canvas
                Canvas { ctx, size in
                    let w = size.width
                    let h = size.height
                    let bob: CGFloat = headBob ? -2.5 : 1.5

                    // Neck & Collar
                    ctx.fill(Path(roundedRect: CGRect(x: w*0.41, y: h*0.70 + bob, width: w*0.18, height: h*0.12), cornerRadius: 5), with: .color(Color(hex: 0xFBBF8A)))
                    ctx.fill(Path(roundedRect: CGRect(x: w*0.30, y: h*0.79 + bob, width: w*0.40, height: h*0.13), cornerRadius: 10), with: .color(BarbarTheme.navy))

                    // Face
                    ctx.fill(Path(roundedRect: CGRect(x: w*0.30, y: h*0.33 + bob, width: w*0.40, height: h*0.40), cornerRadius: w*0.18), with: .color(Color(hex: 0xFCD5B4)))

                    // Styled Hair
                    var hair = Path()
                    hair.move(to: CGPoint(x: w*0.29, y: h*0.46 + bob))
                    hair.addCurve(to: CGPoint(x: w*0.71, y: h*0.46 + bob), control1: CGPoint(x: w*0.32, y: h*0.20 + bob), control2: CGPoint(x: w*0.68, y: h*0.20 + bob))
                    hair.addQuadCurve(to: CGPoint(x: w*0.29, y: h*0.46 + bob), control: CGPoint(x: w*0.50, y: h*0.37 + bob))
                    ctx.fill(hair, with: .color(BarbarTheme.navy))

                    // Happy Smiling Eyes
                    let stroke = StrokeStyle(lineWidth: 2.6, lineCap: .round)
                    var leftEye = Path()
                    leftEye.move(to: CGPoint(x: w*0.38, y: h*0.51 + bob))
                    leftEye.addQuadCurve(to: CGPoint(x: w*0.45, y: h*0.51 + bob), control: CGPoint(x: w*0.415, y: h*0.46 + bob))
                    ctx.stroke(leftEye, with: .color(BarbarTheme.navy), style: stroke)

                    var rightEye = Path()
                    rightEye.move(to: CGPoint(x: w*0.55, y: h*0.51 + bob))
                    rightEye.addQuadCurve(to: CGPoint(x: w*0.62, y: h*0.51 + bob), control: CGPoint(x: w*0.585, y: h*0.46 + bob))
                    ctx.stroke(rightEye, with: .color(BarbarTheme.navy), style: stroke)

                    // Happy Smile
                    var smile = Path()
                    smile.move(to: CGPoint(x: w*0.41, y: h*0.60 + bob))
                    smile.addQuadCurve(to: CGPoint(x: w*0.59, y: h*0.60 + bob), control: CGPoint(x: w*0.50, y: h*0.70 + bob))
                    ctx.stroke(smile, with: .color(BarbarTheme.navy), style: stroke)
                }
                .frame(width: 112, height: 112)

                Image(systemName: "scissors")
                    .font(.system(size: 24, weight: .bold))
                    .foregroundColor(BarbarTheme.gold)
                    .rotationEffect(.degrees(snip ? -16 : 16))
                    .offset(x: 26, y: -32)
            }
            .scaleEffect(scale)

            HStack(spacing: 8) {
                ZStack {
                    RoundedRectangle(cornerRadius: 10)
                        .fill(BarbarTheme.navy)
                        .frame(width: 34, height: 34)
                        .overlay(RoundedRectangle(cornerRadius: 10).stroke(BarbarTheme.goldBright, lineWidth: 1.5))
                    Image(systemName: "scissors")
                        .font(.system(size: 16, weight: .bold))
                        .foregroundColor(BarbarTheme.goldBright)
                        .rotationEffect(.degrees(snip ? -12 : 12))
                }
                VStack(alignment: .leading, spacing: 2) {
                    Text("BARBAR")
                        .font(.system(size: 24, weight: .black))
                        .tracking(3.2)
                        .foregroundColor(BarbarTheme.navy)
                    RoundedRectangle(cornerRadius: 4)
                        .fill(BarbarTheme.goldBright)
                        .frame(width: scale >= 1.0 ? 118 : 0, height: 2.5)
                        .animation(.easeOut(duration: 0.75), value: scale)
                }
            }
            Text("Fresh Cuts • Happy Looks ✨")
                .font(.caption.bold())
                .foregroundColor(BarbarTheme.gold)
        }
        .frame(maxWidth: .infinity, maxHeight: .infinity)
        .background(Color.white)
        .onAppear {
            withAnimation(.spring(response: 0.6, dampingFraction: 0.7)) { scale = 1.0 }
            withAnimation(.easeInOut(duration: 0.35).repeatForever(autoreverses: true)) { snip = true }
            withAnimation(.easeInOut(duration: 0.55).repeatForever(autoreverses: true)) { headBob = true }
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
            VStack(spacing: 18) {
                VStack(spacing: 8) {
                    ZStack {
                        RoundedRectangle(cornerRadius: 18)
                            .fill(BarbarTheme.navy)
                            .frame(width: 60, height: 60)
                            .overlay(RoundedRectangle(cornerRadius: 18).stroke(BarbarTheme.goldBright, lineWidth: 2))
                            .shadow(color: BarbarTheme.goldSoft, radius: 8)
                        Image(systemName: "scissors")
                            .font(.system(size: 26, weight: .bold))
                            .foregroundColor(BarbarTheme.goldBright)
                    }
                    Text("BARBAR")
                        .font(.system(size: 24, weight: .black))
                        .tracking(3.4)
                        .foregroundColor(BarbarTheme.navy)
                    Text("GROOMING • SALON • AT HOME")
                        .font(.system(size: 10, weight: .bold))
                        .tracking(2.0)
                        .foregroundColor(BarbarTheme.gold)
                }
                .padding(.top, 36)

                Picker("Role", selection: $selectedRole) {
                    Text("Customer").tag("CUSTOMER")
                    Text("Salon Partner").tag("SALON_OWNER")
                }
                .pickerStyle(.segmented)

                Text(selectedRole == "SALON_OWNER" ? "Salon Partner Login" : "Login or Sign Up")
                    .font(.headline.bold())
                    .multilineTextAlignment(.center)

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
