import SwiftUI

// Navigation shell — Android MainActivity jaisa:
//  - Admin login ho to seedha AdminDashboard
//  - Warna student tabs (guest bhi browse kar sakta hai, no-login variant)
// Har tab abhi placeholder view hai; UI phase me wahi files bhari jayengi.

struct ContentView: View {
    @EnvironmentObject private var auth: AuthManager
    @EnvironmentObject private var repository: StoreRepository
    @State private var selectedTab: StudentTab = .home

    var body: some View {
        Group {
            if auth.isAdmin {
                AdminDashboardView()
            } else {
                studentTabs
            }
        }
        .task {
            // Pehle dynamic admin list, phir saara data fresh
            await auth.fetchDynamicAdminEmails()
            await repository.refresh()
            if let user = auth.currentUser {
                await repository.refreshUserData(userId: user.uid)
            }
        }
        .onChange(of: repository.adminEmails) { records in
            auth.setDynamicAdminEmails(records.map(\.email))
        }
    }

    private var studentTabs: some View {
        TabView(selection: $selectedTab) {
            HomeView()
                .tabItem { Label("Home", systemImage: "house.fill") }
                .tag(StudentTab.home)

            CoursesView()
                .tabItem { Label("Course", systemImage: "play.rectangle.fill") }
                .tag(StudentTab.courses)

            AppsView()
                .tabItem { Label("App", systemImage: "square.grid.2x2.fill") }
                .tag(StudentTab.apps)

            SoftwareView()
                .tabItem { Label("Software", systemImage: "laptopcomputer") }
                .tag(StudentTab.software)

            ProfileView()
                .tabItem { Label("Me", systemImage: "person.crop.circle.fill") }
                .tag(StudentTab.profile)
        }
    }
}
