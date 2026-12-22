import SwiftUI
import UIKit
import WebKit

// MARK: - Swipe-back enabler + tab-root observer
//
// Navigation bar hide karne se iOS interactive pop (edge swipe-back)
// gesture bhi band kar deta hai — custom back button ke saath user
// stuck feel karta hai (Prompts stuck bug ka ek root cause yahi tha).
// Ye representable tab-root par lagta hai aur us NavigationStack ke
// pop gesture ka delegate ban kar swipe-back wapas chalu karta hai,
// sirf tab jab stack me ek se zyada screen ho (root par swipe band).
// Har tab ka apna NavigationStack hai, isliye har tab root par lagana
// padta hai (Home/Courses/Apps/Software/Profile roots par laga hai).
//
// Dusra kaam: shell header sirf tab root par dikhe (Android parity —
// course/app detail ke andar upper header nahi aata). Iska view
// controller tab root ka child hai, isliye root ke appearance
// callbacks ise milte hain: detail/list push shuru hote hi
// viewWillDisappear (root covered), pop shuru hote hi
// viewWillAppear (root uncovered). Ye report environment callback
// se ContentView ko jaati hai, jo us tab ka header + inset band/
// chalu karta hai (ContentView.swift ka inset note dekho).
// Interactive swipe-back beech me cancel ho to UIKit ulta callback
// bhejta hai, isliye header sahi state me wapas chala jata hai.
// fullScreenCover (highlight viewer/deep-link detail) root ko cover
// karta hai to bhi covered report jaati hai — cover ke peeche header
// waise bhi nahi dikhta, dismiss par uncovered aa jata hai. Sheet
// (page sheet) presenter ko disappear nahi karti, isliye sheet ke
// peeche header state nahi badalti.

extension Notification.Name {
    /// Footer dock se tab select hone par shell ye bhejta hai —
    /// us tab ka stack root par pop ho jata hai (detail me ghusa
    /// na rahe). userInfo: "tab" = StudentTab.rawValue,
    /// "animated" = Bool (wahi tab dobara select ho to pop
    /// dikhai de, dusre tab par jaate waqt bina animation root
    /// saaf dikhe).
    static let studentTabPopToRoot =
        Notification.Name("studentTabPopToRoot")
}

/// Tab root ke appearance callbacks sunne wala khaali controller.
final class StudentTabRootObserverViewController: UIViewController {
    /// true = root kisi pushed/presented screen se covered hai.
    var onCoveredChanged: ((Bool) -> Void)?

    override func viewWillAppear(_ animated: Bool) {
        super.viewWillAppear(animated)
        onCoveredChanged?(false)
    }

    override func viewWillDisappear(_ animated: Bool) {
        super.viewWillDisappear(animated)
        onCoveredChanged?(true)
    }
}

struct StudentSwipeBackEnabler: UIViewControllerRepresentable {
    /// Ye root kis tab ka hai (ContentView tabPage set karta hai).
    /// Shell ke bahar (standalone PromptPostsView) nil — tab koi
    /// report nahi jaati.
    @Environment(\.studentShellTab) private var shellTab
    @Environment(\.studentShellRootCoveredChanged)
    private var rootCoveredChanged

    func makeCoordinator() -> Coordinator { Coordinator() }

    func makeUIViewController(
        context: Context
    ) -> StudentTabRootObserverViewController {
        let controller = StudentTabRootObserverViewController()
        controller.view.backgroundColor = .clear
        controller.view.isUserInteractionEnabled = false
        return controller
    }

    func updateUIViewController(
        _ controller: StudentTabRootObserverViewController,
        context: Context
    ) {
        // Latest tab + callback bandho (closure har render par naya
        // banta hai, kaam wahi hai).
        context.coordinator.tab = shellTab
        context.coordinator.rootController = controller
        if let shellTab {
            let report = rootCoveredChanged
            controller.onCoveredChanged = { covered in
                report(shellTab, covered)
            }
        } else {
            controller.onCoveredChanged = nil
        }
        DispatchQueue.main.async {
            guard let navigation = controller.navigationController
            else { return }
            context.coordinator.navigationController = navigation
            navigation.interactivePopGestureRecognizer?.delegate =
                context.coordinator
            navigation.interactivePopGestureRecognizer?.isEnabled = true
        }
    }

    static func dismantleUIViewController(
        _ controller: StudentTabRootObserverViewController,
        coordinator: Coordinator
    ) {
        // Shell hi hat raha hai (admin login) — covered state saaf
        // kar do taaki student shell wapas aane par header galti se
        // chhupa na rahe. Teardown ke beech state mutation se bachne
        // ke liye report agle runloop par bhejo.
        guard let onCoveredChanged = controller.onCoveredChanged
        else { return }
        controller.onCoveredChanged = nil
        DispatchQueue.main.async {
            onCoveredChanged(false)
        }
    }

    final class Coordinator: NSObject, UIGestureRecognizerDelegate {
        weak var navigationController: UINavigationController?
        weak var rootController: UIViewController?
        var tab: StudentTab?
        private var popObserver: NSObjectProtocol?

        override init() {
            super.init()
            // Footer se tab select = us tab ki root list par wapas
            // (pop-to-root). Root view zinda rehta hai, isliye
            // category/scroll state nahi udta; detail ke
            // onDisappear se playing episode PiP me chala jata
            // hai, PiP pehle se chal raha ho to woh bhi nahi marta
            // (session EpisodePiPManager retain karta hai).
            popObserver = NotificationCenter.default.addObserver(
                forName: .studentTabPopToRoot,
                object: nil,
                queue: .main
            ) { [weak self] note in
                guard let self, let tab = self.tab,
                      note.userInfo?["tab"] as? String == tab.rawValue
                else { return }
                let animated =
                    note.userInfo?["animated"] as? Bool ?? false
                let navigation = self.rootController?
                    .navigationController ?? self.navigationController
                navigation?.popToRootViewController(animated: animated)
            }
        }

        deinit {
            if let popObserver {
                NotificationCenter.default.removeObserver(popObserver)
            }
        }

        func gestureRecognizerShouldBegin(
            _ gestureRecognizer: UIGestureRecognizer
        ) -> Bool {
            (navigationController?.viewControllers.count ?? 0) > 1
        }
    }
}

// Prompt & Posts (Android WebView ka native version, audit §14):
// black/white neutral design, brand purple bilkul nahi. Uppercase
// titles, dark code box 3-line collapse, copy toast.

private enum PromptNeutral {
    static let bg = Color(hex: 0xFAFAFA)
    static let card = Color.white
    static let border = Color(hex: 0xE5E5E5)
    static let text900 = Color(hex: 0x171717)
    static let text800 = Color(hex: 0x262626)
    static let text700 = Color(hex: 0x404040)
    static let text500 = Color(hex: 0x737373)
    static let text400 = Color(hex: 0xA3A3A3)
    static let text300 = Color(hex: 0xD4D4D4)
    static let iconBg = Color(hex: 0xF5F5F5)
    static let emerald = Color(hex: 0x34D399)
    static let greenDot = Color(hex: 0x22C55E)
}

struct PromptPostsView: View {
    var body: some View {
        NavigationStack {
            StudentPromptPostsListView()
                .background(StudentSwipeBackEnabler())
        }
        .studentTheme()
    }
}


/// Prompt & Posts (user): MrAarif Prompts website app ke andar
/// full-screen khulti hai — koi heading/header nahi, external
/// browser nahi. Link admin panel se badla ja sakta hai
/// (appSettings.promptPostsUrl, Supabase shared), default
/// https://mraarifxv.github.io/mraarif-prompts/
struct StudentPromptPostsListView: View {
    @EnvironmentObject private var repository: StoreRepository

    private var websiteURL: URL {
        let raw = repository.appSettings.promptPostsUrl
            .trimmingCharacters(in: .whitespacesAndNewlines)
        if let url = URL(string: raw),
           raw.hasPrefix("http://") || raw.hasPrefix("https://") {
            return url
        }
        return URL(string: "https://mraarifxv.github.io/mraarif-prompts/")!
    }

    var body: some View {
        PromptsWebsiteWebView(url: websiteURL)
            .ignoresSafeArea(edges: .bottom)
            .studentShellHeaderInset()
            .toolbar(.hidden, for: .navigationBar)
            .navigationBarBackButtonHidden(true)
    }
}

struct PromptsWebsiteWebView: UIViewRepresentable {
    let url: URL

    func makeCoordinator() -> Coordinator { Coordinator() }

    func makeUIView(context: Context) -> WKWebView {
        let config = WKWebViewConfiguration()
        config.websiteDataStore = .default()
        let webView = WKWebView(frame: .zero, configuration: config)
        webView.navigationDelegate = context.coordinator
        webView.allowsBackForwardNavigationGestures = true
        webView.load(URLRequest(url: url))
        context.coordinator.loadedURL = url
        return webView
    }

    func updateUIView(_ webView: WKWebView, context: Context) {
        if context.coordinator.loadedURL != url {
            context.coordinator.loadedURL = url
            webView.load(URLRequest(url: url))
        }
    }

    final class Coordinator: NSObject, WKNavigationDelegate {
        var loadedURL: URL?

        func webView(_ webView: WKWebView,
                     decidePolicyFor navigationAction: WKNavigationAction,
                     decisionHandler: @escaping (WKNavigationActionPolicy) -> Void) {
            guard let target = navigationAction.request.url,
                  let scheme = target.scheme?.lowercased() else {
                decisionHandler(.allow)
                return
            }
            if scheme == "http" || scheme == "https" || scheme == "about" {
                // Website ke saare page app ke andar hi rahenge.
                decisionHandler(.allow)
            } else if scheme == "tel" || scheme == "mailto" {
                UIApplication.shared.open(target)
                decisionHandler(.cancel)
            } else {
                decisionHandler(.cancel)
            }
        }

        func webView(_ webView: WKWebView,
                     createWebViewWith configuration: WKWebViewConfiguration,
                     for navigationAction: WKNavigationAction,
                     windowFeatures: WKWindowFeatures) -> WKWebView? {
            // target=_blank wale link bhi isi webview me khulen.
            if let target = navigationAction.request.url {
                webView.load(URLRequest(url: target))
            }
            return nil
        }
    }
}

struct StudentPromptPostsLegacyListView: View {
    @EnvironmentObject private var repository: StoreRepository
    @Environment(\.dismiss) private var dismiss
    @State private var searchText = ""
    @State private var searchExpanded = false

    private var filteredPosts: [PromptPost] {
        let query = searchText.trimmingCharacters(in: .whitespaces).lowercased()
        guard !query.isEmpty else { return repository.promptPosts }
        return repository.promptPosts.filter {
            $0.title.lowercased().contains(query)
                || $0.blocks.contains { $0.content.lowercased().contains(query) }
        }
    }

    var body: some View {
        VStack(spacing: 0) {
            nativeTopBar
            htmlHeader
            if searchExpanded {
                searchBar
            }
            ScrollView {
                VStack(alignment: .leading, spacing: 10) {
                    HStack {
                        Text("Published Posts (\(filteredPosts.count))")
                            .font(.system(size: 11, weight: .bold))
                            .foregroundStyle(PromptNeutral.text400)
                            .textCase(.uppercase)
                            .tracking(1)
                        Spacer()
                        Text("Tap to View")
                            .font(.system(size: 11, weight: .bold))
                            .foregroundStyle(PromptNeutral.text400)
                            .textCase(.uppercase)
                            .tracking(1)
                    }
                    .padding(.horizontal, 16)
                    .padding(.top, 14)
                    .padding(.bottom, 4)

                    if repository.isRefreshing && repository.promptPosts.isEmpty {
                        ProgressView()
                            .frame(width: 36, height: 36)
                            .frame(maxWidth: .infinity)
                            .padding(.vertical, 48)
                    } else if filteredPosts.isEmpty {
                        emptyState
                    } else {
                        LazyVStack(spacing: 10) {
                            ForEach(filteredPosts) { post in
                                NavigationLink {
                                    StudentPromptPostDetailView(post: post)
                                } label: {
                                    StudentPromptPostCard(post: post)
                                }
                                .buttonStyle(.plain)
                            }
                        }
                        .padding(.horizontal, 16)
                    }
                }
                .padding(.bottom, 100)
            }
        }
        .background(PromptNeutral.bg)
        // Ye list hamesha pushed aati hai (Home "All") — shell
        // header wahan hide rehta hai aur inset 0 milta hai, isliye
        // apna top bar seedha status bar ke neeche se shuru hota hai.
        .studentShellHeaderInset()
        // Ek hi back: custom arrow (neeche). System nav bar + system
        // back dono hide, warna do-do back/nav bar dikhte hain.
        // Deprecated navigationBarHidden ki jagah toolbar API.
        .toolbar(.hidden, for: .navigationBar)
        .navigationBarBackButtonHidden(true)
        .refreshable {
            await repository.refresh()
        }
    }

    // Audit §14.1 native top bar. Back hamesha visible (ScrollView ke
    // bahar fixed hai) aur bada tap target hai taaki back miss na ho.
    private var nativeTopBar: some View {
        HStack(spacing: 8) {
            Button {
                dismiss()
            } label: {
                Image(systemName: "arrow.left")
                    .font(.system(size: 20, weight: .semibold))
                    .foregroundStyle(PromptNeutral.text900)
                    .frame(width: 44, height: 44)
                    .contentShape(Rectangle())
            }
            .buttonStyle(.plain)
            .accessibilityLabel("Back")
            VStack(alignment: .leading, spacing: 1) {
                Text("Prompt & Posts")
                    .font(.system(size: 17, weight: .bold))
                    .foregroundStyle(PromptNeutral.text900)
                Text("Live Community Prompts")
                    .font(.system(size: 11))
                    .foregroundStyle(Color(hex: 0x71717A))
            }
            Spacer()
            Button {
                Task { await repository.refresh() }
            } label: {
                Image(systemName: "arrow.clockwise")
                    .font(.system(size: 18))
                    .foregroundStyle(Color(hex: 0x71717A))
                    .frame(width: 44, height: 44)
                    .contentShape(Rectangle())
            }
            .buttonStyle(.plain)
            .accessibilityLabel("Refresh")
            // Pehle yahan ek X (dismiss) button bhi tha — back arrow ke
            // saath do-do back jaisa lagta tha, isliye hata diya.
            // Ek hi back hai: upar wala arrow (+ edge swipe-back).
        }
        .padding(.horizontal, 10)
        .padding(.vertical, 4)
        .background(Color.white)
    }

    // Audit §14.1 HTML header.
    private var htmlHeader: some View {
        ZStack {
            VStack(spacing: 4) {
                Text("PROMPT & POSTS")
                    .font(.system(size: 19, weight: .black))
                    .foregroundStyle(PromptNeutral.text900)
                    .tracking(1)
                HStack(spacing: 6) {
                    Circle()
                        .fill(PromptNeutral.greenDot)
                        .frame(width: 7, height: 7)
                    Text("LIVE COMMUNITY FEED")
                        .font(.system(size: 10, weight: .bold))
                        .foregroundStyle(PromptNeutral.text400)
                        .tracking(2)
                }
            }
            HStack {
                Spacer()
                Button {
                    withAnimation {
                        searchExpanded.toggle()
                        if !searchExpanded { searchText = "" }
                    }
                } label: {
                    Image(systemName: searchExpanded
                          ? "xmark" : "magnifyingglass")
                        .font(.system(size: 18, weight: .semibold))
                        .foregroundStyle(PromptNeutral.text900)
                        .frame(width: 38, height: 38)
                }
                .buttonStyle(.plain)
            }
        }
        .padding(.horizontal, 16)
        .padding(.vertical, 12)
        .background(Color.white)
        .overlay(alignment: .bottom) {
            VStack(spacing: 2) {
                Rectangle().fill(PromptNeutral.border).frame(height: 1)
                Rectangle().fill(PromptNeutral.border).frame(height: 1)
            }
        }
    }

    // Audit §14.2 toggle search.
    private var searchBar: some View {
        HStack(spacing: 8) {
            Image(systemName: "magnifyingglass")
                .foregroundStyle(PromptNeutral.text400)
            TextField("Search posts or prompts...", text: $searchText)
                .font(.system(size: 13))
                .foregroundStyle(PromptNeutral.text900)
                .autocorrectionDisabled()
                .textInputAutocapitalization(.never)
            if !searchText.isEmpty {
                Button {
                    searchText = ""
                } label: {
                    Text("✕")
                        .font(.system(size: 14, weight: .bold))
                        .foregroundStyle(PromptNeutral.text500)
                }
                .buttonStyle(.plain)
            }
        }
        .padding(.horizontal, 12)
        .padding(.vertical, 11)
        .background(Color.white)
        .clipShape(RoundedRectangle(cornerRadius: 12, style: .continuous))
        .overlay(
            RoundedRectangle(cornerRadius: 12, style: .continuous)
                .stroke(Color(hex: 0xD4D4D4), lineWidth: 1)
        )
        .padding(.horizontal, 16)
        .padding(.vertical, 10)
        .background(PromptNeutral.bg)
        .overlay(alignment: .bottom) {
            Rectangle().fill(PromptNeutral.border).frame(height: 1)
        }
    }

    // Audit §14.5.
    private var emptyState: some View {
        VStack(spacing: 10) {
            ZStack {
                RoundedRectangle(cornerRadius: 16, style: .continuous)
                    .fill(PromptNeutral.iconBg)
                    .frame(width: 48, height: 48)
                Image(systemName: "exclamationmark.triangle.fill")
                    .font(.system(size: 22))
                    .foregroundStyle(PromptNeutral.text400)
            }
            Text("No posts available yet")
                .font(.system(size: 14, weight: .bold))
                .foregroundStyle(PromptNeutral.text700)
            Text("New prompts and posts will appear here once published by the administrator.")
                .font(.system(size: 12))
                .foregroundStyle(PromptNeutral.text400)
                .multilineTextAlignment(.center)
        }
        .frame(maxWidth: .infinity)
        .padding(.vertical, 96)
        .padding(.horizontal, 24)
    }
}

// Audit §14.4 post card.
struct StudentPromptPostCard: View {
    let post: PromptPost

    private var copyCount: Int {
        post.blocks.filter { $0.type == "cctext" }.count
    }

    var body: some View {
        HStack(spacing: 12) {
            ZStack {
                RoundedRectangle(cornerRadius: 12, style: .continuous)
                    .fill(Color.black)
                    .frame(width: 36, height: 36)
                Text(">_" )
                    .font(.system(size: 14, weight: .heavy))
                    .foregroundStyle(PromptNeutral.emerald)
            }
            VStack(alignment: .leading, spacing: 3) {
                Text(post.title.isEmpty ? "UNTITLED POST" : post.title.uppercased())
                    .font(.system(size: 13, weight: .heavy))
                    .foregroundStyle(PromptNeutral.text900)
                    .lineLimit(1)
                    .multilineTextAlignment(.leading)
                if copyCount > 0 {
                    HStack(spacing: 5) {
                        Circle()
                            .fill(PromptNeutral.greenDot)
                            .frame(width: 6, height: 6)
                        Text("\(copyCount) copy prompt\(copyCount == 1 ? "" : "s") available")
                            .font(.system(size: 10, weight: .semibold))
                            .foregroundStyle(PromptNeutral.text400)
                    }
                }
            }
            Spacer()
            Image(systemName: "chevron.right")
                .font(.system(size: 14, weight: .semibold))
                .foregroundStyle(PromptNeutral.text300)
        }
        .padding(14)
        .background(PromptNeutral.card)
        .clipShape(RoundedRectangle(cornerRadius: 16, style: .continuous))
        .overlay(
            RoundedRectangle(cornerRadius: 16, style: .continuous)
                .stroke(PromptNeutral.border, lineWidth: 1)
        )
        .contentShape(Rectangle())
    }
}

// MARK: - Post detail (audit §14.6-§14.9)

struct StudentPromptPostDetailView: View {
    let post: PromptPost
    @Environment(\.dismiss) private var dismiss
    @State private var expandedBlocks: Set<String> = []
    @State private var showCopiedToast = false

    var body: some View {
        ZStack(alignment: .bottom) {
            VStack(spacing: 0) {
                // Fixed top bar: pehle back button ScrollView ke andar
                // tha, scroll karte hi back gayab ho jata tha aur nav
                // bar hidden hone se swipe-back bhi band tha — user
                // detail me stuck ho jata tha. Ab back hamesha dikhta
                // hai, chahe kitna bhi scroll karo.
                HStack {
                    Button {
                        dismiss()
                    } label: {
                        Image(systemName: "arrow.left")
                            .font(.system(size: 20, weight: .semibold))
                            .foregroundStyle(PromptNeutral.text900)
                            .frame(width: 44, height: 44)
                            .contentShape(Rectangle())
                    }
                    .buttonStyle(.plain)
                    .accessibilityLabel("Back")
                    Spacer()
                }
                .padding(.horizontal, 10)
                .padding(.vertical, 4)
                .background(Color.white)
                ScrollView {
                    VStack(alignment: .leading, spacing: 14) {
                        Text(post.title.isEmpty
                         ? "UNTITLED POST" : post.title.uppercased())
                        .font(.system(size: 19, weight: .black))
                        .foregroundStyle(PromptNeutral.text900)
                        .tracking(1)
                        .multilineTextAlignment(.center)
                        .frame(maxWidth: .infinity)
                        .padding(.top, 4)
                        .padding(.bottom, 12)

                    ForEach(post.blocks) { block in
                        blockView(block)
                    }

                    Text("• End of Post •")
                        .font(.system(size: 12, weight: .semibold))
                        .foregroundStyle(PromptNeutral.text400)
                        .padding(.horizontal, 16)
                        .padding(.vertical, 7)
                        .background(PromptNeutral.iconBg)
                        .clipShape(Capsule())
                        .frame(maxWidth: .infinity)
                        .padding(.top, 32)
                        .padding(.bottom, 16)
                }
                    .padding(.horizontal, 20)
                    .padding(.bottom, 100)
                }
            }
            if showCopiedToast {
                Text("Prompt copied to clipboard!")
                    .font(.system(size: 13, weight: .semibold))
                    .foregroundStyle(.white)
                    .padding(.horizontal, 18)
                    .padding(.vertical, 11)
                    .background(PromptNeutral.text900)
                    .clipShape(Capsule())
                    .padding(.bottom, 28)
                    .transition(.opacity)
            }
        }
        .background(PromptNeutral.bg)
        // Detail par shell header hide rehta hai aur inset 0 milta
        // hai (deep-link cover me bhi) — fixed top bar seedha status
        // bar ke neeche se shuru hota hai.
        .studentShellHeaderInset()
        // Ek hi back: fixed top bar wala custom arrow. System nav
        // bar/back hide; edge swipe-back root ke
        // StudentSwipeBackEnabler se chalu rehta hai.
        .toolbar(.hidden, for: .navigationBar)
        .navigationBarBackButtonHidden(true)
    }

    @ViewBuilder
    private func blockView(_ block: PromptPostBlock) -> some View {
        switch block.type {
        case "header":
            Text(block.content.uppercased())
                .font(.system(size: 15, weight: .bold))
                .foregroundStyle(PromptNeutral.text900)
                .frame(maxWidth: .infinity, alignment: .leading)
        case "image":
            StudentRemoteImage(urlString: block.content,
                               systemFallback: "photo.fill",
                               contentMode: .fill)
                .frame(maxWidth: .infinity)
                .frame(height: 288)
                .clipped()
                .clipShape(RoundedRectangle(cornerRadius: 12,
                                            style: .continuous))
        case "cctext":
            codeBlock(block)
        default:
            Text(block.content)
                .font(.system(size: 14.5))
                .foregroundStyle(PromptNeutral.text800)
                .textSelection(.enabled)
                .frame(maxWidth: .infinity, alignment: .leading)
        }
    }

    // Dark code box, 3-line collapse (audit §14.7).
    private func codeBlock(_ block: PromptPostBlock) -> some View {
        let isExpanded = expandedBlocks.contains(block.id)
        return VStack(alignment: .leading, spacing: 8) {
            ZStack(alignment: .topTrailing) {
                Text(block.content)
                    .font(.system(size: 13, design: .monospaced))
                    .foregroundStyle(Color(hex: 0xE5E5E5))
                    .textSelection(.enabled)
                    .lineLimit(isExpanded ? nil : 3)
                    .frame(maxWidth: .infinity, alignment: .leading)
                    .padding(14)
                    .padding(.trailing, 36)
                Button {
                    StudentClipboard.copy(block.content)
                    withAnimation { showCopiedToast = true }
                    Task {
                        try? await Task.sleep(nanoseconds: 1_800_000_000)
                        withAnimation { showCopiedToast = false }
                    }
                } label: {
                    Image(systemName: "doc.on.doc.fill")
                        .font(.system(size: 15))
                        .foregroundStyle(PromptNeutral.text400)
                        .frame(width: 36, height: 36)
                }
                .buttonStyle(.plain)
            }
            .background(Color(hex: 0x171717))
            .clipShape(RoundedRectangle(cornerRadius: 12, style: .continuous))

            Button {
                if isExpanded {
                    expandedBlocks.remove(block.id)
                } else {
                    expandedBlocks.insert(block.id)
                }
            } label: {
                HStack(spacing: 5) {
                    Text(isExpanded ? "Show less" : "Show more")
                        .font(.system(size: 12, weight: .bold))
                        .foregroundStyle(PromptNeutral.text900)
                    Text(isExpanded
                         ? "• collapse to 3 lines"
                         : "• tap to expand full text")
                        .font(.system(size: 9))
                        .foregroundStyle(PromptNeutral.text400)
                }
            }
            .buttonStyle(.plain)
        }
    }
}
