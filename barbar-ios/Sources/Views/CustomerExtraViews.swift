import SwiftUI

struct CustomerAtHomeView: View {
    @EnvironmentObject var vm: BarbarViewModel

    var atHomeServices: [ServiceDto] {
        vm.services.filter { $0.serviceMode != "AT_SALON" }
    }

    var body: some View {
        NavigationStack {
            ScrollView {
                VStack(spacing: 12) {
                    ForEach(atHomeServices) { svc in
                        HStack(spacing: 12) {
                            VStack(alignment: .leading, spacing: 4) {
                                Text(svc.categoryName.uppercased()).font(.caption2.bold()).foregroundColor(BarbarTheme.gold)
                                Text(svc.name).font(.subheadline.bold()).foregroundColor(BarbarTheme.textPrimary)
                                Text(svc.description).font(.caption).foregroundColor(BarbarTheme.textMuted)
                                HStack(spacing: 6) {
                                    Text("₹\(Int(svc.basePrice))").font(.subheadline.bold()).foregroundColor(BarbarTheme.navy)
                                    Text("• \(svc.durationMins)m").font(.caption).foregroundColor(BarbarTheme.textMuted)
                                    if let fee = svc.homeVisitCharge, fee > 0 {
                                        Text("🏠 +₹\(Int(fee)) visit").font(.caption2.bold()).foregroundColor(BarbarTheme.gold)
                                    }
                                }
                            }
                            Spacer()
                            Button("ADD") {
                                vm.addToCart(service: svc, mode: "AT_HOME")
                            }
                            .font(.caption.bold())
                            .padding(.horizontal, 14)
                            .padding(.vertical, 8)
                            .background(BarbarTheme.navy)
                            .foregroundColor(.white)
                            .clipShape(RoundedRectangle(cornerRadius: 8))
                        }
                        .padding(14)
                        .background(Color.white)
                        .overlay(RoundedRectangle(cornerRadius: 14).stroke(BarbarTheme.border))
                    }
                }
                .padding(16)
            }
            .navigationTitle("At Home Services")
            .toolbar {
                NavigationLink { CustomerCartView() } label: {
                    Label("Cart (\(vm.cartCount))", systemImage: "cart.fill")
                        .font(.caption.bold())
                }
            }
        }
    }
}

struct CustomerCartView: View {
    @EnvironmentObject var vm: BarbarViewModel
    @State private var selectedSlot = "10:30 AM"
    @State private var paymentMode = "WALLET" // WALLET | ONLINE | CASH
    @Environment(\.dismiss) private var dismiss

    var servicesSubtotal: Double {
        vm.cart.reduce(0) { $0 + $1.service.basePrice * Double($1.qty) }
    }
    var homeVisitFee: Double {
        vm.cart.first?.mode == "AT_HOME" ? (vm.cart.map { $0.service.homeVisitCharge ?? 0 }.max() ?? 0) : 0
    }
    var total: Double { servicesSubtotal + homeVisitFee }

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 16) {
                if vm.cart.isEmpty {
                    Text("Your cart is empty. Add At Home or At Salon services!")
                        .font(.subheadline)
                        .foregroundColor(BarbarTheme.textMuted)
                        .frame(maxWidth: .infinity, alignment: .center)
                        .padding(.top, 60)
                } else {
                    ForEach(vm.cart, id: \.service.id) { entry in
                        HStack {
                            VStack(alignment: .leading, spacing: 2) {
                                Text(entry.service.name).font(.subheadline.bold())
                                Text("₹\(Int(entry.service.basePrice)) × \(entry.qty)").font(.caption).foregroundColor(BarbarTheme.textMuted)
                            }
                            Spacer()
                            HStack(spacing: 12) {
                                Button("−") { vm.updateCartQty(serviceId: entry.service.id, delta: -1) }
                                Text("\(entry.qty)").font(.subheadline.bold())
                                Button("+") { vm.updateCartQty(serviceId: entry.service.id, delta: 1) }
                            }
                            .padding(.horizontal, 10)
                            .padding(.vertical, 6)
                            .background(BarbarTheme.goldSoft)
                            .foregroundColor(BarbarTheme.navy)
                            .clipShape(RoundedRectangle(cornerRadius: 8))
                        }
                        .padding(12)
                        .background(Color.white)
                        .overlay(RoundedRectangle(cornerRadius: 12).stroke(BarbarTheme.border))
                    }

                    Text("Select Slot").font(.subheadline.bold())
                    ScrollView(.horizontal, showsIndicators: false) {
                        HStack(spacing: 8) {
                            ForEach(vm.slots.filter(\.enabled), id: \.time) { s in
                                Button(s.time) { selectedSlot = s.time }
                                    .font(.caption.bold())
                                    .padding(.horizontal, 12).padding(.vertical, 8)
                                    .background(selectedSlot == s.time ? BarbarTheme.navy : Color.white)
                                    .foregroundColor(selectedSlot == s.time ? .white : BarbarTheme.navy)
                                    .overlay(RoundedRectangle(cornerRadius: 8).stroke(BarbarTheme.border))
                                    .clipShape(RoundedRectangle(cornerRadius: 8))
                            }
                        }
                    }

                    Text("Payment Method").font(.subheadline.bold())
                    Picker("Payment", selection: $paymentMode) {
                        Text("INR Wallet (₹\(vm.user.walletPoints))").tag("WALLET")
                        Text("Razorpay UPI").tag("ONLINE")
                        Text("Cash").tag("CASH")
                    }
                    .pickerStyle(.segmented)

                    VStack(spacing: 6) {
                        HStack { Text("Services Subtotal"); Spacer(); Text("₹\(Int(servicesSubtotal))") }.font(.caption)
                        if homeVisitFee > 0 {
                            HStack { Text("Home Visit Charge"); Spacer(); Text("+₹\(Int(homeVisitFee))").foregroundColor(BarbarTheme.gold) }.font(.caption.bold())
                        }
                        Divider()
                        HStack { Text("Total Payable").font(.subheadline.bold()); Spacer(); Text("₹\(Int(total))").font(.headline.bold()).foregroundColor(BarbarTheme.navy) }
                    }
                    .padding(14)
                    .background(BarbarTheme.surfaceAlt)
                    .clipShape(RoundedRectangle(cornerRadius: 14))

                    Button {
                        vm.placeBooking(slot: selectedSlot, paymentMode: paymentMode)
                        dismiss()
                    } label: {
                        Text(paymentMode == "WALLET" ? "Pay ₹\(Int(total)) from INR Wallet" : "Confirm Booking • ₹\(Int(total))")
                            .font(.subheadline.bold())
                            .foregroundColor(.white)
                            .frame(maxWidth: .infinity)
                            .padding(.vertical, 14)
                            .background(BarbarTheme.navy)
                            .clipShape(RoundedRectangle(cornerRadius: 14))
                    }
                }
            }
            .padding(16)
        }
        .navigationTitle("My Cart")
    }
}
