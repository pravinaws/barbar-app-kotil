import SwiftUI
import PhotosUI

struct CustomerTabView: View {
    @EnvironmentObject var vm: BarbarViewModel

    var body: some View {
        TabView {
            CustomerHomeView()
                .tabItem { Label("Home", systemImage: "house.fill") }
            CustomerAtHomeView()
                .tabItem { Label("At Home", systemImage: "scissors") }
            CustomerSalonsView()
                .tabItem { Label("Salons", systemImage: "storefront.fill") }
            CustomerWalletReferralView()
                .tabItem { Label("Wallet", systemImage: "wallet.pass.fill") }
            CustomerProfileView()
                .tabItem { Label("Profile", systemImage: "person.fill") }
        }
        .tint(BarbarTheme.navy)
    }
}

struct CustomerHomeView: View {
    @EnvironmentObject var vm: BarbarViewModel

    var body: some View {
        NavigationStack {
            ScrollView {
                VStack(alignment: .leading, spacing: 16) {
                    // City Selector
                    ScrollView(.horizontal, showsIndicators: false) {
                        HStack(spacing: 8) {
                            ForEach(vm.registeredLiveCities, id: \.self) { city in
                                Button {
                                    vm.selectedCity = city
                                } label: {
                                    Text("📍 \(city)")
                                        .font(.caption.bold())
                                        .padding(.horizontal, 12)
                                        .padding(.vertical, 7)
                                        .background(vm.selectedCity == city ? BarbarTheme.navy : BarbarTheme.surfaceAlt)
                                        .foregroundColor(vm.selectedCity == city ? .white : BarbarTheme.navy)
                                        .clipShape(Capsule())
                                }
                            }
                        }
                    }

                    // Live City Hero
                    VStack(alignment: .leading, spacing: 6) {
                        Text("📍 SERVING YOUR AREA")
                            .font(.caption2.bold())
                            .foregroundColor(BarbarTheme.goldBright)
                        Text("Barbar is LIVE in \(vm.selectedCity)! ✨")
                            .font(.title3.bold())
                            .foregroundColor(.white)
                        Text("\(vm.localSalons.count) local salons • \(vm.services.count) services • INR Wallet: ₹\(vm.user.walletPoints)")
                            .font(.caption)
                            .foregroundColor(.white.opacity(0.85))
                    }
                    .frame(maxWidth: .infinity, alignment: .leading)
                    .padding(18)
                    .background(BarbarTheme.navy)
                    .clipShape(RoundedRectangle(cornerRadius: 18))

                    Text("Local Salons in \(vm.selectedCity)")
                        .font(.headline)

                    ForEach(vm.localSalons) { salon in
                        NavigationLink {
                            SalonDetailView(salon: salon)
                        } label: {
                            SalonRowCard(salon: salon)
                        }
                        .buttonStyle(.plain)
                    }
                }
                .padding(16)
            }
            .navigationTitle("Barbar")
        }
    }
}

struct CustomerSalonsView: View {
    @EnvironmentObject var vm: BarbarViewModel

    var body: some View {
        NavigationStack {
            ScrollView {
                VStack(spacing: 12) {
                    if vm.localSalons.isEmpty {
                        Text("No local salons registered in \(vm.selectedCity) yet.")
                            .font(.subheadline)
                            .foregroundColor(BarbarTheme.textMuted)
                            .padding(.top, 48)
                    } else {
                        ForEach(vm.localSalons) { salon in
                            NavigationLink {
                                SalonDetailView(salon: salon)
                            } label: {
                                SalonRowCard(salon: salon)
                            }
                            .buttonStyle(.plain)
                        }
                    }
                }
                .padding(16)
            }
            .navigationTitle("Salons in \(vm.selectedCity)")
        }
    }
}

struct SalonRowCard: View {
    let salon: SalonDto
    var body: some View {
        HStack(spacing: 12) {
            Text(String(salon.name.prefix(2)).uppercased())
                .font(.headline.bold())
                .foregroundColor(.white)
                .frame(width: 52, height: 52)
                .background(BarbarTheme.navy)
                .clipShape(RoundedRectangle(cornerRadius: 14))
            VStack(alignment: .leading, spacing: 4) {
                Text(salon.name).font(.subheadline.bold()).foregroundColor(BarbarTheme.textPrimary).lineLimit(1)
                Text("★ \(String(format: "%.1f", salon.ratingAvg)) (\(salon.reviewCount) reviews) • \(salon.city)")
                    .font(.caption.bold())
                    .foregroundColor(BarbarTheme.success)
                Text(salon.address).font(.caption).foregroundColor(BarbarTheme.textMuted).lineLimit(1)
            }
            Spacer()
        }
        .padding(12)
        .background(Color.white)
        .overlay(RoundedRectangle(cornerRadius: 16).stroke(BarbarTheme.border))
        .clipShape(RoundedRectangle(cornerRadius: 16))
    }
}

struct SalonDetailView: View {
    @EnvironmentObject var vm: BarbarViewModel
    let salon: SalonDto

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 14) {
                VStack(alignment: .leading, spacing: 6) {
                    Text(salon.name).font(.title3.bold())
                    Text("Owner: \(salon.ownerName ?? "Salon Owner") • 📞 \(maskPhoneNumber(salon.ownerMobile ?? ""))")
                        .font(.caption).foregroundColor(BarbarTheme.textMuted)
                    Text("Location: \(salon.address) (\(salon.city))")
                        .font(.caption).foregroundColor(BarbarTheme.textMuted)
                    Text("★ \(String(format: "%.1f", salon.ratingAvg)) • \(salon.reviewCount) verified ratings")
                        .font(.caption.bold()).foregroundColor(BarbarTheme.success)
                }
                .padding(16)
                .frame(maxWidth: .infinity, alignment: .leading)
                .background(BarbarTheme.goldTint)
                .overlay(RoundedRectangle(cornerRadius: 16).stroke(BarbarTheme.goldBorder))
                .clipShape(RoundedRectangle(cornerRadius: 16))

                Text("Services").font(.headline)
                ForEach(vm.services) { svc in
                    HStack {
                        VStack(alignment: .leading, spacing: 2) {
                            Text(svc.name).font(.subheadline.bold())
                            Text("\(svc.durationMins) mins • ₹\(Int(svc.memberPrice))").font(.caption).foregroundColor(BarbarTheme.textMuted)
                        }
                        Spacer()
                        Button("ADD") { vm.addToCart(service: svc, mode: "AT_SALON") }
                            .font(.caption.bold())
                            .padding(.horizontal, 12).padding(.vertical, 6)
                            .background(BarbarTheme.navy).foregroundColor(.white)
                            .clipShape(RoundedRectangle(cornerRadius: 8))
                    }
                    .padding(12)
                    .background(Color.white)
                    .overlay(RoundedRectangle(cornerRadius: 12).stroke(BarbarTheme.border))
                }

                // Reviews, Ratings & Customer Haircut Photos
                VStack(alignment: .leading, spacing: 8) {
                    HStack {
                        Text("Reviews, Ratings & Photos").font(.headline)
                        Spacer()
                        Text("★ \(String(format: "%.1f", salon.ratingAvg)) • \(salon.reviewCount)")
                            .font(.caption.bold()).foregroundColor(BarbarTheme.gold)
                    }
                    let photos = salon.customerPhotos ?? []
                    if photos.isEmpty {
                        Text("Upload haircut selfies from My Bookings to feature in this salon's photo gallery!")
                            .font(.caption).foregroundColor(BarbarTheme.textMuted)
                            .padding(14)
                            .frame(maxWidth: .infinity)
                            .background(BarbarTheme.surfaceAlt)
                            .clipShape(RoundedRectangle(cornerRadius: 12))
                    } else {
                        LazyVGrid(columns: [GridItem(.flexible()), GridItem(.flexible()), GridItem(.flexible())], spacing: 8) {
                            ForEach(photos) { ph in
                                VStack(spacing: 4) {
                                    Image(systemName: "photo.fill")
                                        .font(.title2).foregroundColor(BarbarTheme.navy)
                                        .frame(height: 64).frame(maxWidth: .infinity)
                                        .background(BarbarTheme.goldSoft)
                                        .clipShape(RoundedRectangle(cornerRadius: 10))
                                    Text(ph.customerName).font(.caption2.bold()).lineLimit(1)
                                }
                            }
                        }
                    }
                }
                .padding(.top, 8)
            }
            .padding(16)
        }
        .navigationTitle("Salon Details")
    }
}

struct CustomerWalletReferralView: View {
    @EnvironmentObject var vm: BarbarViewModel
    @State private var customAmount = ""

    var body: some View {
        NavigationStack {
            ScrollView {
                VStack(alignment: .leading, spacing: 16) {
                    VStack(alignment: .leading, spacing: 6) {
                        Text("MAIN INR WALLET BALANCE").font(.caption2.bold()).foregroundColor(BarbarTheme.goldBright)
                        Text("₹\(vm.user.walletPoints)").font(.system(size: 34, weight: .heavy)).foregroundColor(.white)
                        Text("Add money via Razorpay or earn +₹50 per referral directly into your main balance.")
                            .font(.caption).foregroundColor(.white.opacity(0.85))
                    }
                    .frame(maxWidth: .infinity, alignment: .leading)
                    .padding(18)
                    .background(BarbarTheme.navy)
                    .clipShape(RoundedRectangle(cornerRadius: 18))

                    // Add Money
                    VStack(alignment: .leading, spacing: 10) {
                        Text("Add Money (Razorpay)").font(.subheadline.bold())
                        HStack(spacing: 8) {
                            ForEach([200, 500, 1000], id: \.self) { amt in
                                Button("+₹\(amt)") { vm.addWalletBalance(amt) }
                                    .font(.caption.bold())
                                    .frame(maxWidth: .infinity)
                                    .padding(.vertical, 10)
                                    .background(BarbarTheme.goldTint)
                                    .foregroundColor(BarbarTheme.navy)
                                    .overlay(RoundedRectangle(cornerRadius: 10).stroke(BarbarTheme.goldBorder))
                                    .clipShape(RoundedRectangle(cornerRadius: 10))
                            }
                        }
                        HStack {
                            TextField("Custom ₹", text: $customAmount)
                                .keyboardType(.numberPad)
                                .padding(10)
                                .background(Color.white)
                                .overlay(RoundedRectangle(cornerRadius: 10).stroke(BarbarTheme.border))
                            Button("Add ₹") {
                                if let v = Int(customAmount), v > 0 {
                                    vm.addWalletBalance(v)
                                    customAmount = ""
                                }
                            }
                            .font(.caption.bold())
                            .padding(.horizontal, 16)
                            .padding(.vertical, 11)
                            .background(BarbarTheme.navy)
                            .foregroundColor(.white)
                            .clipShape(RoundedRectangle(cornerRadius: 10))
                        }
                    }
                    .padding(14)
                    .background(Color.white)
                    .overlay(RoundedRectangle(cornerRadius: 16).stroke(BarbarTheme.border))

                    // Refer & Earn under Wallet
                    VStack(alignment: .leading, spacing: 10) {
                        HStack {
                            Text("🎁 Refer & Earn (+₹50 / Referral)").font(.subheadline.bold()).foregroundColor(BarbarTheme.navy)
                            Spacer()
                            Text("→ Main Bal").font(.caption2.bold()).padding(.horizontal, 8).padding(.vertical, 4).background(Color(hex: 0xDCFCE7)).foregroundColor(BarbarTheme.success).clipShape(Capsule())
                        }
                        Text("https://barbar.app/ref/\(vm.user.referralCode)")
                            .font(.caption.monospaced())
                            .padding(10)
                            .frame(maxWidth: .infinity, alignment: .leading)
                            .background(Color.white)
                            .overlay(RoundedRectangle(cornerRadius: 10).stroke(BarbarTheme.border))
                        Button("+ Simulate Friend Joined (+₹50 to Main Balance)") {
                            vm.claimCustomerReferralBonus()
                        }
                        .font(.caption.bold())
                        .frame(maxWidth: .infinity)
                        .padding(.vertical, 11)
                        .background(BarbarTheme.navy)
                        .foregroundColor(.white)
                        .clipShape(RoundedRectangle(cornerRadius: 10))
                    }
                    .padding(14)
                    .background(BarbarTheme.goldTint)
                    .overlay(RoundedRectangle(cornerRadius: 16).stroke(BarbarTheme.goldBorder))
                    .clipShape(RoundedRectangle(cornerRadius: 16))

                    Text("Wallet Transactions (\(vm.customerWalletTxns.count))").font(.headline)
                    ForEach(vm.customerWalletTxns) { txn in
                        HStack {
                            VStack(alignment: .leading, spacing: 2) {
                                Text(txn.description).font(.caption.bold())
                                Text("\(txn.referenceId) • \(txn.createdAt)").font(.caption2).foregroundColor(BarbarTheme.textMuted)
                            }
                            Spacer()
                            Text("\(txn.txnType == "CREDIT" ? "+" : "−")₹\(txn.amountInr)")
                                .font(.subheadline.bold())
                                .foregroundColor(txn.txnType == "CREDIT" ? BarbarTheme.success : BarbarTheme.danger)
                        }
                        .padding(12)
                        .background(Color.white)
                        .overlay(RoundedRectangle(cornerRadius: 12).stroke(BarbarTheme.border))
                    }
                }
                .padding(16)
            }
            .navigationTitle("Wallet & Referral")
        }
    }
}

struct CustomerProfileView: View {
    @EnvironmentObject var vm: BarbarViewModel
    @State private var selectedItems: [PhotosPickerItem] = []

    var body: some View {
        NavigationStack {
            List {
                Section {
                    VStack(alignment: .leading, spacing: 4) {
                        Text(vm.user.name).font(.headline)
                        Text("\(vm.user.mobile) • ₹\(vm.user.walletPoints) INR Wallet").font(.caption).foregroundColor(BarbarTheme.textMuted)
                    }
                }
                Section("My Bookings (\(vm.bookings.count))") {
                    ForEach(vm.bookings) { b in
                        VStack(alignment: .leading, spacing: 6) {
                            HStack {
                                Text(b.bookingCode).font(.caption.bold().monospaced()).foregroundColor(BarbarTheme.navy)
                                Spacer()
                                Text(b.bookingStatus).font(.caption2.bold()).foregroundColor(BarbarTheme.success)
                            }
                            Text(b.salonName ?? b.addressSnapshot).font(.subheadline.bold())
                            Text("\(b.appointmentDate) at \(b.slotTime) • ₹\(Int(b.totalAmount)) • OTP: \(b.serviceOtp)")
                                .font(.caption).foregroundColor(BarbarTheme.textMuted)
                            PhotosPicker(selection: $selectedItems, maxSelectionCount: 5, matching: .images) {
                                Label("Upload Haircut Selfie Photos (Multi)", systemImage: "camera.fill")
                                    .font(.caption.bold())
                                    .foregroundColor(BarbarTheme.navy)
                            }
                            .onChange(of: selectedItems) { newItems in
                                if !newItems.isEmpty {
                                    vm.addSelfiePhotos(bookingId: b.id, count: newItems.count)
                                    selectedItems = []
                                }
                            }
                        }
                        .padding(.vertical, 4)
                    }
                }
                Section {
                    Button("Delete Account Permanently", role: .destructive) { vm.logout() }
                    Button("Logout", role: .destructive) { vm.logout() }
                }
            }
            .navigationTitle("My Profile")
        }
    }
}
