import SwiftUI

@main
struct MrAarifStoreApp: App {
    @StateObject private var auth = AuthManager()
    @StateObject private var repository = StoreRepository()

    var body: some Scene {
        WindowGroup {
            ContentView()
                .environmentObject(auth)
                .environmentObject(repository)
                .tint(AppTheme.selectedViolet)
        }
    }
}
