import SwiftUI

@main
struct BarbarApp: App {
    @StateObject private var vm = BarbarViewModel()

    var body: some Scene {
        WindowGroup {
            RootRouterView()
                .environmentObject(vm)
                .preferredColorScheme(.light)
        }
    }
}

struct RootRouterView: View {
    @EnvironmentObject var vm: BarbarViewModel

    var body: some View {
        ZStack {
            if vm.showSplash {
                SplashView {
                    withAnimation(.easeInOut(duration: 0.25)) {
                        vm.showSplash = false
                    }
                }
            } else if !vm.isLoggedIn {
                LoginView()
            } else if vm.userRole == "SALON_OWNER" {
                if vm.salonDaysRemaining <= 0 {
                    SalonRenewalView()
                } else {
                    SalonPartnerTabView()
                }
            } else {
                CustomerTabView()
            }
        }
        .overlay(alignment: .bottom) {
            if let msg = vm.toastMessage {
                Text(msg)
                    .font(.caption.bold())
                    .foregroundColor(.white)
                    .padding(.horizontal, 16)
                    .padding(.vertical, 10)
                    .background(BarbarTheme.navy)
                    .clipShape(RoundedRectangle(cornerRadius: 12))
                    .padding(.bottom, 76)
                    .transition(.move(edge: .bottom).combined(with: .opacity))
            }
        }
    }
}
