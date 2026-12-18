import SwiftUI

@main
struct ReelPlannerApp: App {
    @StateObject private var store = ReelStore()

    var body: some Scene {
        WindowGroup {
            ContentView()
                .environmentObject(store)
        }
    }
}
