import SwiftUI

// Software tab (Android StudentScreen SOFTWARE): store_apps isSoftware true.
// Android me bhi Apps wali hi screen hai, sirf filter alag hai.
//
// Download: Android parity — software download external browser me
// khulta hai, in-app nahi. iOS par ye pehle se sahi hai:
// StudentAppDetailView.startDownload() openURL(url) use karta hai
// (Safari/external browser), koi in-app WebView/Safari sheet nahi hai.
// Agar Apps ke liye in-app download aaye to software (isSoftware)
// ke liye external browser wala rasta hi rehna chahiye.

struct SoftwareView: View {
    var body: some View {
        NavigationStack {
            StudentAppsListView(isSoftware: true)
                // Shell header ("Software" title + search) hi is tab
                // ka header hai; category bar uske neeche dikhe iske
                // liye list view khud .studentShellHeaderInset()
                // lagata hai. System nav bar root par hide,
                // warna do-do nav bar/back dikhte hain. Detail apna ek
                // custom back dikhata hai, edge swipe-back enabler se
                // chalu rehta hai.
                .toolbar(.hidden, for: .navigationBar)
                .background(StudentSwipeBackEnabler())
        }
        .studentTheme()
    }
}
