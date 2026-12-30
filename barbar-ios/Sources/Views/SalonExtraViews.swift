import SwiftUI

struct SalonDailyTallyView: View {
    @EnvironmentObject var vm: BarbarViewModel
    @State private var gender = "MALE"
    @State private var selectedService = "Classic Haircut"
    @State private var amountText = "299"
    @State private var payMode = "CASH"

    var todayTotal: Int {
        Int(vm.dailyTally.filter { $0.entryDate == "2026-12-30" }.reduce(0) { $0 + $1.amount })
    }
    var monthlyTotal: Int {
        Int(vm.dailyTally.reduce(0) { $0 + $1.amount })
    }

    var body: some View {
        NavigationStack {
            ScrollView {
                VStack(alignment: .leading, spacing: 14) {
                    HStack(spacing: 10) {
                        summaryPill("Today", "₹\(todayTotal)", BarbarTheme.goldSoft, BarbarTheme.navy)
                        summaryPill("Monthly", "₹\(monthlyTotal)", Color(hex: 0xDCFCE7), BarbarTheme.success)
                    }

                    // Quick + Amount Row
                    VStack(alignment: .leading, spacing: 10) {
                        Text("+ Quick Walk-In Collection").font(.subheadline.bold()).foregroundColor(BarbarTheme.navy)
                        Picker("Gender", selection: $gender) {
                            Text("Male").tag("MALE")
                            Text("Female").tag("FEMALE")
                            Text("Other").tag("OTHER")
                        }
                        .pickerStyle(.segmented)

                        Picker("Service", selection: $selectedService) {
                            ForEach(vm.services) { s in
                                Text("\(s.name) (₹\(Int(s.basePrice)))").tag(s.name)
                            }
                        }
                        .pickerStyle(.menu)

                        HStack(spacing: 8) {
                            TextField("Amount ₹", text: $amountText)
                                .keyboardType(.numberPad)
                                .padding(10)
                                .background(Color.white)
                                .overlay(RoundedRectangle(cornerRadius: 10).stroke(BarbarTheme.border))

                            Picker("Pay", selection: $payMode) {
                                Text("Cash").tag("CASH")
                                Text("UPI").tag("UPI")
                            }
                            .pickerStyle(.segmented)
                            .frame(width: 120)

                            Button("+ Save") {
                                if let amt = Double(amountText), amt > 0 {
                                    vm.addTallyEntry(gender: gender, serviceName: selectedService, amount: amt, paymentMode: payMode)
                                }
                            }
                            .font(.caption.bold())
                            .padding(.horizontal, 12).padding(.vertical, 10)
                            .background(BarbarTheme.navy).foregroundColor(.white)
                            .clipShape(RoundedRectangle(cornerRadius: 10))
                        }
                    }
                    .padding(14)
                    .background(BarbarTheme.goldTint)
                    .overlay(RoundedRectangle(cornerRadius: 14).stroke(BarbarTheme.goldBorder))
                    .clipShape(RoundedRectangle(cornerRadius: 14))

                    ForEach(vm.dailyTally) { row in
                        HStack {
                            VStack(alignment: .leading, spacing: 2) {
                                Text("\(row.entryTime) • \(row.gender.capitalized) • \(row.paymentMode)")
                                    .font(.caption2.bold()).foregroundColor(BarbarTheme.gold)
                                Text(row.serviceName).font(.subheadline.bold())
                            }
                            Spacer()
                            Text("₹\(Int(row.amount))").font(.subheadline.bold()).foregroundColor(BarbarTheme.navy)
                        }
                        .padding(12)
                        .background(Color.white)
                        .overlay(RoundedRectangle(cornerRadius: 12).stroke(BarbarTheme.border))
                    }
                }
                .padding(16)
            }
            .navigationTitle("Daily Tally")
        }
    }

    private func summaryPill(_ title: String, _ val: String, _ bg: Color, _ fg: Color) -> some View {
        VStack(spacing: 4) {
            Text(title).font(.caption2.bold()).foregroundColor(fg.opacity(0.75))
            Text(val).font(.headline.bold()).foregroundColor(fg)
        }
        .frame(maxWidth: .infinity)
        .padding(.vertical, 12)
        .background(bg)
        .clipShape(RoundedRectangle(cornerRadius: 12))
    }
}

struct SalonCatalogView: View {
    @EnvironmentObject var vm: BarbarViewModel
    @State private var segment = 0 // 0=Products, 1=Services
    @State private var showAddForm = false
    @State private var title = ""
    @State private var desc = ""
    @State private var price = ""
    @State private var discOrMins = "10"
    @State private var atHome = true
    @State private var homeFee = "99"

    var body: some View {
        NavigationStack {
            ScrollView {
                VStack(spacing: 12) {
                    Picker("Catalog", selection: $segment) {
                        Text("Products (\(vm.products.count))").tag(0)
                        Text("Services (\(vm.services.count))").tag(1)
                    }
                    .pickerStyle(.segmented)

                    if showAddForm {
                        VStack(spacing: 8) {
                            TextField(segment == 0 ? "Product Title" : "Service Title", text: $title).textFieldStyle(.roundedBorder)
                            TextField("Description", text: $desc).textFieldStyle(.roundedBorder)
                            HStack {
                                TextField("Price (₹)", text: $price).keyboardType(.numberPad).textFieldStyle(.roundedBorder)
                                TextField(segment == 0 ? "Discount (%)" : "Mins", text: $discOrMins).keyboardType(.numberPad).textFieldStyle(.roundedBorder)
                            }
                            if segment == 1 {
                                Toggle("Show under Customer At Home", isOn: $atHome).font(.caption)
                                if atHome {
                                    TextField("Home Visit Charge (₹)", text: $homeFee).keyboardType(.numberPad).textFieldStyle(.roundedBorder)
                                }
                            }
                            Button(segment == 0 ? "Submit Product" : "Submit Service") {
                                if segment == 0 {
                                    vm.addSalonProduct(name: title, desc: desc, price: Int(price) ?? 0, discountPct: Int(discOrMins) ?? 0)
                                } else {
                                    vm.addSalonService(name: title, desc: desc, price: Double(price) ?? 0, mins: Int(discOrMins) ?? 30, atHome: atHome, homeCharge: Double(homeFee) ?? 0)
                                }
                                title = ""; desc = ""; price = ""; showAddForm = false
                            }
                            .font(.caption.bold())
                            .frame(maxWidth: .infinity).padding(.vertical, 10)
                            .background(BarbarTheme.navy).foregroundColor(.white)
                            .clipShape(RoundedRectangle(cornerRadius: 10))
                        }
                        .padding(12)
                        .background(BarbarTheme.goldTint)
                        .overlay(RoundedRectangle(cornerRadius: 12).stroke(BarbarTheme.goldBorder))
                    }

                    if segment == 0 {
                        ForEach(vm.products, id: \.id) { p in
                            HStack {
                                VStack(alignment: .leading, spacing: 2) {
                                    Text(p.name).font(.subheadline.bold())
                                    Text(p.desc).font(.caption).foregroundColor(BarbarTheme.textMuted)
                                }
                                Spacer()
                                Text("₹\(p.price) • \(p.discountPct)% OFF").font(.caption.bold()).foregroundColor(BarbarTheme.navy)
                            }
                            .padding(12).background(Color.white).overlay(RoundedRectangle(cornerRadius: 12).stroke(BarbarTheme.border))
                        }
                    } else {
                        ForEach(vm.services) { s in
                            HStack {
                                VStack(alignment: .leading, spacing: 2) {
                                    Text(s.name).font(.subheadline.bold())
                                    Text("\(s.durationMins)m • \(s.serviceMode == "AT_SALON" ? "Salon Only" : "At Home +₹\(Int(s.homeVisitCharge ?? 0))")")
                                        .font(.caption).foregroundColor(BarbarTheme.textMuted)
                                }
                                Spacer()
                                Text("₹\(Int(s.basePrice))").font(.subheadline.bold()).foregroundColor(BarbarTheme.navy)
                            }
                            .padding(12).background(Color.white).overlay(RoundedRectangle(cornerRadius: 12).stroke(BarbarTheme.border))
                        }
                    }
                }
                .padding(16)
            }
            .navigationTitle("Catalog")
            .toolbar {
                Button(showAddForm ? "Close" : "+ Add") { showAddForm.toggle() }
                    .font(.caption.bold())
            }
        }
    }
}

struct SalonStoreProfileView: View {
    @EnvironmentObject var vm: BarbarViewModel
    @State private var name = ""
    @State private var ownerName = ""
    @State private var ownerMobile = ""
    @State private var address = ""
    @State private var city = ""
    @State private var offersHome = true

    var body: some View {
        Form {
            Section("Store & Owner Details") {
                TextField("Salon Name", text: $name)
                TextField("Owner Name", text: $ownerName)
                TextField("Owner Mobile", text: $ownerMobile).keyboardType(.numberPad)
                TextField("Address", text: $address)
                TextField("City (Updates Live Cities)", text: $city)
                Toggle("Show Home Visit Icon (🏠)", isOn: $offersHome)
                Button("Save & Sync Store Profile") {
                    vm.saveSalonStoreProfile(name: name, ownerName: ownerName, ownerMobile: ownerMobile, address: address, city: city, offersHomeVisit: offersHome)
                }
                .font(.subheadline.bold())
                .foregroundColor(BarbarTheme.navy)
            }

            Section("Schedule & Time Slots") {
                ForEach(vm.slots.indices, id: \.self) { idx in
                    Toggle(vm.slots[idx].time, isOn: $vm.slots[idx].enabled)
                }
            }
        }
        .navigationTitle("Store Profile & Slots")
        .onAppear {
            if let s = vm.salons.first {
                name = s.name
                ownerName = s.ownerName ?? ""
                ownerMobile = s.ownerMobile ?? ""
                address = s.address
                city = s.city
                offersHome = s.offersHomeVisit ?? true
            }
        }
    }
}
