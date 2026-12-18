import SwiftUI

// Software tab (Android StudentScreen SOFTWARE): store_apps isSoftware true.
// Android me bhi Apps wali hi screen hai, sirf filter alag hai.

struct SoftwareView: View {
    var body: some View {
        NavigationStack {
            StudentAppsListView(isSoftware: true)
        }
        .studentTheme()
    }
}
