import SwiftUI

// App tab (Android StudentScreen APPS): store_apps jahan isSoftware false.
// List/detail ka asli kaam StudentAppsListView / StudentAppDetailView me hai.

struct AppsView: View {
    var body: some View {
        NavigationStack {
            StudentAppsListView(isSoftware: false)
                // Shell header ("Apps" title + search) hi is tab ka
                // header hai; category bar uske neeche dikhe iske
                // liye list view khud .studentShellHeaderInset()
                // lagata hai. System nav bar bhi dikhta tha to do-do
                // nav bar/back ban jate the — root par system bar hide.
                // (Home "All" se push hone par list ka system back
                // waisa hi rahega, kyunki ye modifier sirf tab-root
                // instance par hai; detail apna ek custom back dikhata
                // hai aur edge swipe-back enabler se chalu rehta hai.)
                .toolbar(.hidden, for: .navigationBar)
                .background(StudentSwipeBackEnabler())
        }
        .studentTheme()
    }
}
