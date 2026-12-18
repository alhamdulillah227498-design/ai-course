import SwiftUI

// App tab (Android StudentScreen APPS): store_apps jahan isSoftware false.
// List/detail ka asli kaam StudentAppsListView / StudentAppDetailView me hai.

struct AppsView: View {
    var body: some View {
        NavigationStack {
            StudentAppsListView(isSoftware: false)
        }
        .studentTheme()
    }
}
