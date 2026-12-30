import SwiftUI

struct SalonPartnerTabView: View {
    @EnvironmentObject var vm: BarbarViewModel

    var body: some View {
        TabView {
            SalonDashboardView()
                .tabItem { Label("Dashboard", systemImage: "square.grid.2x2.fill") }
            SalonBookingsView()
                .tabItem { Label("Bookings", systemImage: "calendar") }
            SalonDailyTallyView()
                .tabItem { Label("Tally", systemImage: "list.bullet.rectangle") }
            SalonCatalogView()
                .tabItem { Label("Catalog", systemImage: "bag.fill") }
            SalonWalletView()
                .tabItem { Label("Wallet", systemImage: "indianrupeesign.circle.fill") }
        }
        .tint(BarbarTheme.navy)
    }
}

struct SalonDashboardView: View {
    @EnvironmentObject var vm: BarbarViewModel

    var body: some View {
        NavigationStack {
            ScrollView {
                VStack(alignment: .leading, spacing: 14) {
                    // Compact Top Subscription Expiry Text Strip (Dashboard Only)
                    HStack {
                        Text(vm.salonDaysRemaining <= 5
                             ? "⚠️ Plan expires in \(vm.salonDaysRemaining)d (\(vm.salonPlanExpiresFormatted))"
                             : "Plan: \(vm.salonPlanLabel) • Expires \(vm.salonPlanExpiresFormatted) (\(vm.salonDaysRemaining)d)")
                            .font(.caption2.bold())
                            .foregroundColor(vm.salonDaysRemaining <= 5 ? BarbarTheme.danger : BarbarTheme.gold)
                        Spacer()
                    }
                    .padding(.horizontal, 12)
                    .padding(.vertical, 8)
                    .background(vm.salonDaysRemaining <= 5 ? Color(hex: 0xFEF2F2) : BarbarTheme.goldTint)
                    .overlay(RoundedRectangle(cornerRadius: 10).stroke(vm.salonDaysRemaining <= 5 ? Color(hex: 0xFECACA) : BarbarTheme.goldBorder))
                    .clipShape(RoundedRectangle(cornerRadius: 10))

                    Toggle(isOn: $vm.salonIsOpen) {
                        VStack(alignment: .leading) {
                            Text(vm.salonIsOpen ? "Salon is OPEN" : "Salon is CLOSED").font(.subheadline.bold())
                            Text("09:00 AM – 09:00 PM").font(.caption).foregroundColor(BarbarTheme.textMuted)
                        }
                    }
                    .padding(14)
                    .background(BarbarTheme.goldSoft)
                    .clipShape(RoundedRectangle(cornerRadius: 14))

                    HStack(spacing: 10) {
                        kpiBox("Bookings", "\(vm.bookings.count)")
                        kpiBox("INR Wallet", "₹\(vm.salonWalletBalance)")
                        kpiBox("Tally", "₹\(Int(vm.dailyTally.reduce(0) { $0 + $1.amount }))")
                    }

                    NavigationLink { SalonStoreProfileView() } label: {
                        HStack {
                            Image(systemName: "storefront.fill").foregroundColor(BarbarTheme.navy)
                            Text("Edit Store Profile & Schedule Slots").font(.subheadline.bold()).foregroundColor(BarbarTheme.navy)
                            Spacer()
                            Image(systemName: "chevron.right").foregroundColor(BarbarTheme.textMuted)
                        }
                        .padding(14)
                        .background(Color.white)
                        .overlay(RoundedRectangle(cornerRadius: 14).stroke(BarbarTheme.border))
                    }

                    NavigationLink { SalonRenewalView() } label: {
                        HStack {
                            Image(systemName: "creditcard.fill").foregroundColor(BarbarTheme.gold)
                            Text("Partner Billing & Subscription Renewal").font(.subheadline.bold()).foregroundColor(BarbarTheme.navy)
                            Spacer()
                            Image(systemName: "chevron.right").foregroundColor(BarbarTheme.textMuted)
                        }
                        .padding(14)
                        .background(BarbarTheme.goldTint)
                        .overlay(RoundedRectangle(cornerRadius: 14).stroke(BarbarTheme.goldBorder))
                    }

                    Button("Logout Salon Partner", role: .destructive) { vm.logout() }
                        .font(.subheadline.bold())
                        .frame(maxWidth: .infinity)
                        .padding(.vertical, 12)
                        .overlay(RoundedRectangle(cornerRadius: 12).stroke(BarbarTheme.danger.opacity(0.4)))
                }
                .padding(16)
            }
            .navigationTitle("Salon Dashboard")
        }
    }

    private func kpiBox(_ title: String, _ value: String) -> some View {
        VStack(spacing: 4) {
            Text(title).font(.caption2).foregroundColor(BarbarTheme.textMuted)
            Text(value).font(.headline.bold()).foregroundColor(BarbarTheme.navy)
        }
        .frame(maxWidth: .infinity)
        .padding(.vertical, 14)
        .background(BarbarTheme.surfaceAlt)
        .clipShape(RoundedRectangle(cornerRadius: 12))
    }
}

struct SalonBookingsView: View {
    @EnvironmentObject var vm: BarbarViewModel
    @State private var otpInputs: [Int: String] = [:]

    var body: some View {
        NavigationStack {
            ScrollView {
                VStack(spacing: 12) {
                    ForEach(vm.bookings) { b in
                        VStack(alignment: .leading, spacing: 10) {
                            HStack {
                                Text("\(b.bookingCode) • \(b.serviceMode.replacingOccurrences(of: "_", with: " "))")
                                    .font(.caption.bold().monospaced()).foregroundColor(BarbarTheme.navy)
                                Spacer()
                                Text(b.bookingStatus).font(.caption2.bold()).foregroundColor(BarbarTheme.success)
                            }
                            Text("\(b.appointmentDate) at \(b.slotTime) • ₹\(Int(b.totalAmount)) • OTP: \(b.serviceOtp)")
                                .font(.caption).foregroundColor(BarbarTheme.textMuted)

                            if b.otpVerified != true {
                                HStack(spacing: 8) {
                                    TextField("Enter OTP", text: Binding(
                                        get: { otpInputs[b.id] ?? "" },
                                        set: { otpInputs[b.id] = $0 }
                                    ))
                                    .keyboardType(.numberPad)
                                    .padding(10)
                                    .background(Color.white)
                                    .overlay(RoundedRectangle(cornerRadius: 10).stroke(BarbarTheme.border))

                                    Button("Verify OTP") {
                                        vm.verifyBookingOtp(bookingId: b.id, enteredOtp: otpInputs[b.id] ?? "")
                                    }
                                    .font(.caption.bold())
                                    .padding(.horizontal, 14)
                                    .padding(.vertical, 11)
                                    .background(BarbarTheme.navy)
                                    .foregroundColor(.white)
                                    .clipShape(RoundedRectangle(cornerRadius: 10))
                                }
                            } else {
                                Text("✓ OTP Verified (\(b.serviceOtp))")
                                    .font(.caption.bold()).foregroundColor(BarbarTheme.success)
                            }

                            VStack(alignment: .leading, spacing: 4) {
                                Text("BOOKED SERVICES").font(.caption2.bold()).foregroundColor(BarbarTheme.textMuted)
                                ForEach(b.items) { item in
                                    Text("• \(item.serviceName) ×\(item.quantity) — ₹\(Int(item.unitPrice * Double(item.quantity)))")
                                        .font(.caption.bold()).foregroundColor(BarbarTheme.navy)
                                }
                            }
                        }
                        .padding(14)
                        .background(Color.white)
                        .overlay(RoundedRectangle(cornerRadius: 16).stroke(BarbarTheme.border))
                    }
                }
                .padding(16)
            }
            .navigationTitle("Bookings")
        }
    }
}

struct SalonWalletView: View {
    @EnvironmentObject var vm: BarbarViewModel
    @State private var withdrawDest = "rajeshsalon@okaxis"
    @State private var withdrawAmt = ""

    var body: some View {
        NavigationStack {
            ScrollView {
                VStack(alignment: .leading, spacing: 16) {
                    VStack(alignment: .leading, spacing: 6) {
                        Text("WITHDRAWABLE SALON INR BALANCE").font(.caption2.bold()).foregroundColor(BarbarTheme.goldBright)
                        Text("₹\(vm.salonWalletBalance)").font(.system(size: 34, weight: .heavy)).foregroundColor(.white)
                        Text("Total Withdrawn: ₹\(vm.salonTotalWithdrawn)").font(.caption).foregroundColor(.white.opacity(0.85))
                    }
                    .frame(maxWidth: .infinity, alignment: .leading)
                    .padding(18)
                    .background(BarbarTheme.navy)
                    .clipShape(RoundedRectangle(cornerRadius: 18))

                    VStack(alignment: .leading, spacing: 10) {
                        Text("Withdraw to UPI / Bank").font(.subheadline.bold())
                        TextField("UPI ID / Bank A/C", text: $withdrawDest)
                            .padding(10).background(Color.white).overlay(RoundedRectangle(cornerRadius: 10).stroke(BarbarTheme.border))
                        HStack {
                            TextField("Amount (₹)", text: $withdrawAmt)
                                .keyboardType(.numberPad)
                                .padding(10).background(Color.white).overlay(RoundedRectangle(cornerRadius: 10).stroke(BarbarTheme.border))
                            Button("Withdraw") {
                                if let a = Int(withdrawAmt), a > 0 {
                                    vm.withdrawSalonWallet(amount: a, destination: withdrawDest)
                                    withdrawAmt = ""
                                }
                            }
                            .font(.caption.bold())
                            .padding(.horizontal, 16).padding(.vertical, 11)
                            .background(BarbarTheme.navy).foregroundColor(.white)
                            .clipShape(RoundedRectangle(cornerRadius: 10))
                        }
                    }
                    .padding(14)
                    .background(Color.white)
                    .overlay(RoundedRectangle(cornerRadius: 16).stroke(BarbarTheme.border))

                    Text("Payout & Withdrawal Ledger").font(.headline)
                    ForEach(vm.salonWalletTxns) { txn in
                        HStack {
                            VStack(alignment: .leading, spacing: 2) {
                                Text(txn.description).font(.caption.bold())
                                Text("\(txn.referenceId) • \(txn.createdAt)").font(.caption2).foregroundColor(BarbarTheme.textMuted)
                            }
                            Spacer()
                            Text("\(txn.txnType == "CREDIT" ? "+" : "−")₹\(txn.amountInr)")
                                .font(.subheadline.bold())
                                .foregroundColor(txn.txnType == "CREDIT" ? BarbarTheme.success : BarbarTheme.gold)
                        }
                        .padding(12)
                        .background(Color.white)
                        .overlay(RoundedRectangle(cornerRadius: 12).stroke(BarbarTheme.border))
                    }
                }
                .padding(16)
            }
            .navigationTitle("Salon INR Wallet")
        }
    }
}

struct SalonRenewalView: View {
    @EnvironmentObject var vm: BarbarViewModel

    var body: some View {
        NavigationStack {
            VStack(alignment: .leading, spacing: 16) {
                if vm.salonDaysRemaining <= 0 {
                    Text("🔒 Subscription Expired — Renew Monthly or Yearly (30% OFF) to unlock all Salon tabs.")
                        .font(.caption.bold())
                        .foregroundColor(BarbarTheme.danger)
                        .padding(12)
                        .background(Color(hex: 0xFEF2F2))
                        .clipShape(RoundedRectangle(cornerRadius: 12))
                }
                Text("Current Plan: \(vm.salonPlanLabel) • Expires \(vm.salonPlanExpiresFormatted)")
                    .font(.subheadline.bold())
                HStack(spacing: 10) {
                    Button("Renew Monthly\n₹499 / 30d") { vm.renewSalonSubscription(cycle: "MONTHLY") }
                        .font(.caption.bold())
                        .frame(maxWidth: .infinity)
                        .padding(.vertical, 16)
                        .background(BarbarTheme.goldTint)
                        .foregroundColor(BarbarTheme.navy)
                        .overlay(RoundedRectangle(cornerRadius: 14).stroke(BarbarTheme.goldBorder, lineWidth: 2))
                        .clipShape(RoundedRectangle(cornerRadius: 14))

                    Button("Renew Yearly (30% OFF)\n₹4,192 / 365d") { vm.renewSalonSubscription(cycle: "YEARLY") }
                        .font(.caption.bold())
                        .frame(maxWidth: .infinity)
                        .padding(.vertical, 16)
                        .background(BarbarTheme.navy)
                        .foregroundColor(.white)
                        .clipShape(RoundedRectangle(cornerRadius: 14))
                }
                Spacer()
            }
            .padding(16)
            .navigationTitle("Partner Renewal")
        }
    }
}
