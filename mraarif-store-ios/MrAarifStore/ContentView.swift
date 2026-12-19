import SwiftUI

// Navigation shell — Android StudentScreen jaisa:
//  - Admin login ho to seedha AdminDashboard
//  - Warna student shell: upar custom glass header (Profile par nahi,
//    aur pushed detail/list screen par bhi nahi — Android me app/
//    software inside view par header condition se hi band hai aur
//    course detail fullscreen overlay header ko dhak deta hai, isliye
//    header sirf tab root screens par dikhta hai),
//    neeche floating capsule dock (native TabView bar nahi),
//    content header + dock dono ke peeche scroll hota hai (glass blur).
//
// Duplicate back fix: shell header har tab ke NavigationStack ke UPAR
// rehta hai, isliye shell me apna back arrow rakhne se pushed screen par
// do back dikhte the (shell ka tab-history back + detail ka custom/system
// back, dono ke action alag). Isliye shell header me back NAHI hai —
// tab root par dock hi navigation hai, pushed screen par sirf usi ka
// ek back (custom ya system) dikhta hai.
// Header search query + tab-switch action environment se tab views ko
// milte hain (StudentComponents.swift me keys defined hain):
//   @Environment(\.studentShellSearch) / @Environment(\.studentSwitchTab)

/// Header height shell tak pahunchane ke liye (search khulne par badhti hai).
private struct HeaderHeightKey: PreferenceKey {
    static let defaultValue: CGFloat = 64

    static func reduce(value: inout CGFloat, nextValue: () -> CGFloat) {
        value = max(value, nextValue())
    }
}

// MARK: - Shell header top inset (har screen ke andar apply hota hai)
//
// Pehle shell tabContent (saare NavigationStack ke BAHAR) par
// safeAreaInset lagata tha — woh inset NavigationStack ke andar ke
// root/pushed screens tak pahunchta hi nahi tha, isliye floating
// header category chips ko cover kar raha tha. Ab shell header ki
// height environment se deta hai aur har screen apne andar
// .studentShellHeaderInset() lagati hai, taaki tab root ka content
// header ke neeche se shuru ho lekin scroll par glass ke peeche se
// guzre.
//
// Header sirf tab root par dikhta hai (Android parity, upar note
// dekho): jaise hi kisi tab ke NavigationStack me detail/list push
// hota hai, us tab ka root covered ho jata hai — shell us tab ke
// liye header overlay hide kar deta hai aur inset environment 0
// kar deta hai, isliye pushed screen ka apna top bar/back seedha
// status bar ke neeche se shuru hota hai, khaali gap nahi bachta.
// Root covered hone ki khabar har tab root par laga
// StudentSwipeBackEnabler (PromptPostsView.swift) apne view
// controller ke viewWillAppear/viewWillDisappear se deta hai —
// push shuru hote hi covered=true, pop shuru hote hi false
// (interactive swipe-back cancel ho to ulta callback aa jata hai,
// header wapas chhup jata hai). Har tab ki state alag rakhi hai,
// isliye ek tab me detail khula chhod kar dusre tab par jao to
// wahan ka root header normal dikhta hai. Profile tab par header
// pehle se nahi hai, wahan inset hamesha 0 hai.

private struct StudentShellHeaderInsetKey: EnvironmentKey {
    static let defaultValue: CGFloat = 0
}

/// Ye subtree kis tab ka hai (tabPage set karta hai; shell ke bahar
/// presented sheet/cover me nil).
private struct StudentShellTabKey: EnvironmentKey {
    static let defaultValue: StudentTab? = nil
}

/// Tab root covered/uncovered hone ki report shell ko bhejne ke liye.
private struct StudentShellRootCoveredChangedKey: EnvironmentKey {
    static let defaultValue: (StudentTab, Bool) -> Void = { _, _ in }
}

extension EnvironmentValues {
    /// Floating shell header ki height (Profile tab par aur pushed
    /// detail/list screen par 0).
    var studentShellHeaderInset: CGFloat {
        get { self[StudentShellHeaderInsetKey.self] }
        set { self[StudentShellHeaderInsetKey.self] = newValue }
    }

    var studentShellTab: StudentTab? {
        get { self[StudentShellTabKey.self] }
        set { self[StudentShellTabKey.self] = newValue }
    }

    var studentShellRootCoveredChanged: (StudentTab, Bool) -> Void {
        get { self[StudentShellRootCoveredChangedKey.self] }
        set { self[StudentShellRootCoveredChangedKey.self] = newValue }
    }
}

private struct StudentShellHeaderInsetModifier: ViewModifier {
    @Environment(\.studentShellHeaderInset) private var inset

    func body(content: Content) -> some View {
        content
            .safeAreaInset(edge: .top, spacing: 0) {
                Color.clear
                    .frame(height: inset)
                    .allowsHitTesting(false)
            }
            // Search khulne/band hone aur tab badalne par content
            // header ke saath smooth sarakta hai, jump nahi karta.
            .animation(
                .spring(response: 0.4, dampingFraction: 0.85),
                value: inset
            )
    }
}

extension View {
    /// Shell header ke neeche se content shuru karo. Tab root par
    /// header ki height milti hai; pushed detail/list par shell
    /// inset 0 deta hai (header wahan dikhta hi nahi), isliye ye
    /// modifier dono jagah bina condition lag sakta hai.
    func studentShellHeaderInset() -> some View {
        modifier(StudentShellHeaderInsetModifier())
    }
}

/// Notification deep-link se khulne wali detail (NotificationsView
/// me NotificationDeepLinkCenter). Har tab ka apna NavigationStack
/// hai aur tab views alag worker ke paas hain, isliye detail sahi
/// tab ke upar fullScreenCover me khulti hai — back/dismiss par
/// user usi sahi tab par wapas aata hai.
private enum DeepLinkDestination: Identifiable {
    case course(Course)
    case app(StoreApp)
    case prompt(PromptPost)
    case support

    var id: String {
        switch self {
        case .course(let course): return "course-\(course.id)"
        case .app(let app): return "app-\(app.id)"
        case .prompt(let post): return "prompt-\(post.id)"
        case .support: return "support"
        }
    }
}

struct ContentView: View {
    @EnvironmentObject private var auth: AuthManager
    @EnvironmentObject private var repository: StoreRepository
    @Environment(\.colorScheme) private var systemColorScheme
    @AppStorage("student_theme_mode") private var themeMode = "auto"

    @State private var selectedTab: StudentTab = .home
    /// Jin tabs ka root kisi pushed detail/list se covered hai —
    /// un par shell header hide + inset 0 (upar inset note dekho).
    @State private var coveredTabs: Set<StudentTab> = []
    /// Selected dock pill ka morph animation (matchedGeometry).
    @Namespace private var dockNamespace
    /// Header ki measured height — content ko utna top inset milta hai
    /// taaki pehla text/button header ke neeche na dhake, lekin scroll
    /// karne par content glass ke peeche se guzre.
    @State private var headerHeight: CGFloat = 64
    @State private var searchExpanded = false
    @State private var searchQuery = ""
    @State private var showNotifications = false
    @State private var notificationRefreshToken = 0
    /// Notification tap (banner ya in-app sheet) ka pending deep-link.
    @ObservedObject private var notificationDeepLinks =
        NotificationDeepLinkCenter.shared
    @State private var deepLinkDestination: DeepLinkDestination?
    @State private var deepLinkResolving = false

    var body: some View {
        Group {
            if auth.isAdmin {
                AdminDashboardView()
            } else {
                studentShell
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
        // Keyboard: tab change, detail push/pop (back), admin switch
        // aur notification sheet par band ho jaye; scroll karne par
        // bhi (andar ke saare ScrollViews par apply hota hai).
        .scrollDismissesKeyboard(.interactively)
        .onChange(of: selectedTab) { _ in KeyboardDismisser.dismiss() }
        .onChange(of: coveredTabs) { _ in KeyboardDismisser.dismiss() }
        .onChange(of: auth.isAdmin) { _ in KeyboardDismisser.dismiss() }
        // Account switch/logout: purane user ka owned access turant
        // saaf, naye user ka apna data fresh fetch. Iske bina dusra
        // account pehle wale ke buy kiye course access kar sakta tha.
        .onChange(of: auth.currentUser?.uid) { uid in
            if let uid, !uid.isEmpty {
                repository.clearUserOwnedData()
                Task {
                    await repository.fetchPayments()
                    await repository.refreshUserData(userId: uid)
                }
            } else {
                repository.clearUserOwnedData()
            }
        }
        .onChange(of: showNotifications) { _ in KeyboardDismisser.dismiss() }
    }

    // MARK: - Student shell (header + content + floating dock)

    /// Shell header sirf tab root par: Profile par kabhi nahi, aur
    /// selected tab me detail/list push ho to bhi nahi.
    private var isShellHeaderVisible: Bool {
        selectedTab != .profile && !coveredTabs.contains(selectedTab)
    }

    /// Kisi tab ke liye header inset: root uncovered ho tabhi header
    /// ki height, warna 0 (pushed screen seedha status bar ke
    /// neeche se shuru ho, khaali gap na bache).
    private func shellHeaderInset(for tab: StudentTab) -> CGFloat {
        if tab == .profile || coveredTabs.contains(tab) {
            return 0
        }
        return headerHeight
    }

    /// Tab root observer (StudentSwipeBackEnabler) ki report.
    /// No-op report par state mat chhedo, warna bekaar re-render
    /// (launch par saare roots appear hokar covered=false bhejte hain).
    private func setRootCovered(_ tab: StudentTab, _ covered: Bool) {
        guard coveredTabs.contains(tab) != covered else { return }
        withAnimation(.spring(response: 0.4, dampingFraction: 0.85)) {
            if covered {
                coveredTabs.insert(tab)
            } else {
                coveredTabs.remove(tab)
            }
        }
    }

    private var studentShell: some View {
        // Header + dock content ke UPAR float karte hain (VStack me nahi),
        // isliye scroll hota content dono glass ke peeche blur dikhta hai.
        // Content ki shuruaat header ke neeche se ho, iske liye har
        // screen apne andar .studentShellHeaderInset() lagati hai
        // (upar modifier ka note dekho) — yahan bahar se safeAreaInset
        // NavigationStack ke andar tak nahi pahunchta tha.
        tabContent
            .frame(maxWidth: .infinity, maxHeight: .infinity)
            .overlay(alignment: .top) {
                // Sirf tab root par header; detail/list push hote hi
                // upar ki taraf slide hokar gayab (Android jaisa).
                if isShellHeaderVisible {
                    header
                        .transition(
                            .move(edge: .top).combined(with: .opacity)
                        )
                }
            }
            .overlay(alignment: .bottom) {
                dock
                    .padding(.horizontal, 10)
                    .padding(.bottom, 6)
            }
            .onPreferenceChange(HeaderHeightKey.self) { height in
                // Header hidden ho (detail push/Profile) to preference
                // default par gir jati hai — measured height (search
                // khula ho to zyada) bacha kar rakho, warna pop par
                // inset pehle chhota phir bada hokar jump karega.
                if height > 0 && isShellHeaderVisible {
                    headerHeight = height
                }
            }
            // Search khulne/band hone par content inset bhi smooth sarakta hai.
            .animation(
                .spring(response: 0.4, dampingFraction: 0.85),
                value: headerHeight
            )
            .background {
                StudentLiquidBackground()
                    .ignoresSafeArea()
            }
            // Shell-level inset sirf fallback hai (shell se presented
            // sheet waghera ke liye); har tab apna sahi inset
            // tabPage se override karta hai, kyunki covered state
            // har tab ki alag hai.
            .environment(
                \.studentShellHeaderInset,
                isShellHeaderVisible ? headerHeight : 0
            )
            .environment(\.studentShellSearch, searchExpanded ? searchQuery : "")
            .environment(\.studentSwitchTab) { tab in
                switchTab(tab)
            }
            .environment(\.studentShellRootCoveredChanged) { tab, covered in
                setRootCovered(tab, covered)
            }
            .sheet(isPresented: $showNotifications) {
                NavigationStack {
                    NotificationsView()
                }
                .presentationDetents([.large])
                .studentTheme()
            }
            // Notification deep-link: sahi tab switch karke detail
            // app ke andar kholo (external browser nahi).
            .fullScreenCover(item: $deepLinkDestination) { destination in
                NavigationStack {
                    deepLinkDestinationView(destination)
                }
                // Cover shell header ko dhak deta hai, isliye detail
                // ko header inset nahi chahiye (warna upar khaali
                // gap aayega).
                .environment(\.studentShellHeaderInset, 0)
                .studentTheme()
            }
            .onChange(of: notificationDeepLinks.pending) { link in
                if let link {
                    handleNotificationDeepLink(link)
                }
            }
            .onAppear {
                // Cold launch: banner tap delegate ContentView se
                // pehle fire ho gaya ho to pending yahan utha lo.
                if let link = notificationDeepLinks.pending {
                    handleNotificationDeepLink(link)
                }
            }
            .studentTheme()
    }

    /// Saare tabs zinda rehte hain (TabView jaisa state preserve),
    /// sirf selected dikhta hai — dock content ke upar float karta hai.
    private var tabContent: some View {
        ZStack {
            tabPage(.home) { HomeView() }
            tabPage(.courses) { CoursesView() }
            tabPage(.apps) { AppsView() }
            tabPage(.software) { SoftwareView() }
            tabPage(.profile) { ProfileView() }
        }
    }

    private func tabPage<Content: View>(
        _ tab: StudentTab,
        @ViewBuilder content: () -> Content
    ) -> some View {
        content()
            .opacity(selectedTab == tab ? 1 : 0)
            .allowsHitTesting(selectedTab == tab)
            .accessibilityHidden(selectedTab != tab)
            // Tab identity root observer ko, aur is tab ka apna
            // header inset (root covered = detail push = 0) poore
            // subtree ko — pushed screens environment NavigationStack
            // se inherit karti hain.
            .environment(\.studentShellTab, tab)
            .environment(
                \.studentShellHeaderInset,
                shellHeaderInset(for: tab)
            )
    }

    private func switchTab(_ tab: StudentTab) {
        KeyboardDismisser.dismiss()
        // Footer se jo section select karo, woh apni root list se
        // khule — detail me ghusa na rahe. Wahi tab dobara dabao
        // to bhi pop-to-root (animated, back jaisa dikhe); dusre
        // tab par jaao to uska stack bina animation root par aa
        // jaye taaki purani detail jhalak na mare. Pop asal me
        // tab root observer karta hai (PromptPostsView.swift),
        // isliye root ka category/scroll state bacha rehta hai.
        NotificationCenter.default.post(
            name: .studentTabPopToRoot,
            object: nil,
            userInfo: [
                "tab": tab.rawValue,
                "animated": tab == selectedTab
            ]
        )
        guard tab != selectedTab else { return }
        // Liquid spring: dock pill morph + label + content crossfade
        // sab ek hi animation me chalte hain.
        withAnimation(.spring(response: 0.45, dampingFraction: 0.78)) {
            selectedTab = tab
        }
    }

    // MARK: - Notification deep-link handling

    @ViewBuilder
    private func deepLinkDestinationView(
        _ destination: DeepLinkDestination
    ) -> some View {
        switch destination {
        case .course(let course):
            StudentCourseDetailView(course: course)
        case .app(let app):
            StudentAppDetailView(app: app)
        case .prompt(let post):
            StudentPromptPostDetailView(post: post)
        case .support:
            SupportChatView()
        }
    }

    /// Link ka item repository me mile to (detail, sahi tab).
    private func deepLinkTarget(
        for link: NotificationDeepLink
    ) -> (destination: DeepLinkDestination, tab: StudentTab)? {
        switch link {
        case .course(let id):
            guard let course = repository.courses.first(where: { $0.id == id })
            else { return nil }
            return (.course(course), .courses)
        case .app(let id), .software(let id):
            guard let app = repository.storeApps.first(where: { $0.id == id })
            else { return nil }
            // Tab item ki asal type se, link type galat ho tab bhi sahi.
            return (.app(app), app.isSoftware ? .software : .apps)
        case .prompt(let id):
            guard let post = repository.promptPosts.first(where: { $0.id == id })
            else { return nil }
            return (.prompt(post), .home)
        case .support:
            return (.support, .profile)
        case .notifications, .home:
            return nil
        }
    }

    /// Item na mile (delete ho gaya) to relevant tab ki list.
    private func deepLinkFallbackTab(
        for link: NotificationDeepLink
    ) -> StudentTab {
        switch link {
        case .course: return .courses
        case .app: return .apps
        case .software: return .software
        case .support: return .profile
        case .prompt, .notifications, .home: return .home
        }
    }

    private func handleNotificationDeepLink(_ link: NotificationDeepLink) {
        switch link {
        case .home:
            notificationDeepLinks.consume(link)
            showNotifications = false
            deepLinkDestination = nil
            switchTab(.home)
        case .notifications:
            notificationDeepLinks.consume(link)
            switchTab(.home)
            if deepLinkDestination != nil {
                deepLinkDestination = nil
                DispatchQueue.main.asyncAfter(deadline: .now() + 0.4) {
                    showNotifications = true
                }
            } else {
                showNotifications = true
            }
        case .course, .app, .software, .prompt, .support:
            if let target = deepLinkTarget(for: link) {
                presentDeepLink(target.destination, tab: target.tab, link: link)
            } else {
                // Data abhi load nahi hua ho sakta hai (cold launch)
                // ya item delete ho chuka hai — ek refresh karke
                // phir faisla karo, seedha fallback mat maro.
                resolveDeepLinkAfterRefresh(link)
            }
        }
    }

    private func presentDeepLink(_ destination: DeepLinkDestination,
                                 tab: StudentTab,
                                 link: NotificationDeepLink) {
        let sheetWasOpen = showNotifications
        let coverWasOpen = deepLinkDestination != nil
        notificationDeepLinks.consume(link)
        showNotifications = false
        switchTab(tab)
        if coverWasOpen {
            deepLinkDestination = nil
        }
        if sheetWasOpen || coverWasOpen {
            // Dismiss animation khatam hone do, warna presentation
            // takra kar detail khulti hi nahi.
            DispatchQueue.main.asyncAfter(deadline: .now() + 0.4) {
                deepLinkDestination = destination
            }
        } else {
            deepLinkDestination = destination
        }
    }

    private func resolveDeepLinkAfterRefresh(_ link: NotificationDeepLink) {
        guard !deepLinkResolving else { return }
        deepLinkResolving = true
        Task { @MainActor in
            await repository.refresh()
            // Refresh pehle se chal raha tha to uske khatam hone ka
            // intezaar karo (zyada se zyada ~15 second).
            var waited = 0
            while repository.isRefreshing && waited < 50 {
                try? await Task.sleep(nanoseconds: 300_000_000)
                waited += 1
            }
            deepLinkResolving = false
            guard notificationDeepLinks.pending == link else { return }
            if let target = deepLinkTarget(for: link) {
                presentDeepLink(target.destination, tab: target.tab, link: link)
            } else {
                // Item sach me nahi hai (delete/offline): relevant
                // tab ki list par le jao, crash/browser nahi.
                notificationDeepLinks.consume(link)
                showNotifications = false
                switchTab(deepLinkFallbackTab(for: link))
            }
        }
    }

    // MARK: - Header (Liquid Glass bar, content peeche blur dikhta hai)

    private var header: some View {
        VStack(spacing: 0) {
            HStack(spacing: 6) {
                if selectedTab == .home {
                    homeHeaderLeft
                    Spacer()
                    themeToggleButton
                    searchToggleButton
                    notificationButton
                } else {
                    // Shell back nahi (duplicate back fix, upar note dekho) —
                    // search button jitni jagah chhodi hai taaki title
                    // bilkul center rahe, Android layout jaisa.
                    Color.clear
                        .frame(width: 42, height: 42)
                    Spacer()
                    Text(headerTitle)
                        .font(.system(size: 24, weight: .black))
                        .foregroundStyle(AppTheme.textPrimary)
                    Spacer()
                    searchToggleButton
                }
            }
            .padding(.horizontal, 4)
            .padding(.vertical, 4)

            if searchExpanded {
                StudentSearchField(text: $searchQuery,
                                   placeholder: searchPlaceholder)
                    .padding(.horizontal, 8)
                    .padding(.vertical, 6)
                    .transition(.opacity.combined(with: .move(edge: .top)))
            }
        }
        .padding(.horizontal, 8)
        .padding(.vertical, 6)
        .background {
            // Frosted material + specular kinara + soft shadow.
            // Status bar tak glass jaye isliye top safe area ignore.
            // Transparent frosted glass — solid purple fill nahi,
            // sirf material blur + halki si brand jhalak (0.03).
            LiquidGlassBackground(
                shape: Rectangle(),
                tint: AppTheme.brandPrimary,
                tintOpacity: 0.03,
                shadowRadius: 16,
                shadowY: 6,
                shadowOpacity: 0.55
            )
            .ignoresSafeArea(edges: .top)
        }
        .overlay(alignment: .bottom) {
            // Neeche wala specular kinara: beech me bright, side par fade —
            // glass bar content se yahin alag dikhta hai.
            LinearGradient(
                colors: [
                    .clear,
                    Color.white.opacity(0.65),
                    Color.white.opacity(0.18),
                    .clear
                ],
                startPoint: .leading,
                endPoint: .trailing
            )
            .frame(height: 1)
        }
        .background {
            GeometryReader { geo in
                Color.clear
                    .preference(key: HeaderHeightKey.self,
                                value: geo.size.height)
            }
        }
    }

    private var headerTitle: String {
        switch selectedTab {
        case .apps: return "Apps"
        case .software: return "Software"
        case .courses: return "Course"
        case .profile: return "Me"
        case .home: return ""
        }
    }

    private var searchPlaceholder: String {
        switch selectedTab {
        case .apps: return "Search apps, tools..."
        case .software: return "Search software, PC tools..."
        case .courses: return "Search courses & lessons..."
        default: return "Search all courses & apps..."
        }
    }

    private var homeHeaderLeft: some View {
        HStack(spacing: 10) {
            Button {
                switchTab(.profile)
            } label: {
                Image(systemName: "person.fill")
                    .font(.system(size: 22))
                    .foregroundStyle(AppTheme.brandPrimary)
                    .frame(width: 38, height: 38)
                    .liquidGlassCircle(tint: AppTheme.brandPrimary,
                                       tintOpacity: 0.10)
            }
            .buttonStyle(LiquidPressButtonStyle(scale: 0.88))
            .padding(.leading, 4)

            Text("Hi, \(displayName)")
                .font(.system(size: 20, weight: .black))
                .foregroundStyle(AppTheme.textPrimary)
                .lineLimit(1)
        }
    }

    private var displayName: String {
        let name = auth.currentUser?.name
            .trimmingCharacters(in: .whitespacesAndNewlines) ?? ""
        return name.isEmpty ? "User" : name
    }

    private var isDarkEffective: Bool {
        themeMode == "dark"
            || (themeMode == "auto" && systemColorScheme == .dark)
    }

    private var themeToggleButton: some View {
        Button {
            themeMode = isDarkEffective ? "light" : "dark"
        } label: {
            Image(systemName: isDarkEffective ? "sun.max.fill" : "moon.fill")
                .font(.system(size: 21))
                .foregroundStyle(
                    isDarkEffective ? AppTheme.accentGold : AppTheme.textPrimary
                )
                .frame(width: 38, height: 38)
                .liquidGlassCircle()
        }
        .buttonStyle(LiquidPressButtonStyle(scale: 0.88))
        .accessibilityLabel("Toggle Theme")
    }

    private var searchToggleButton: some View {
        Button {
            withAnimation(.easeInOut(duration: 0.25)) {
                searchExpanded.toggle()
                if !searchExpanded {
                    searchQuery = ""
                }
            }
        } label: {
            Image(systemName: searchExpanded ? "xmark" : "magnifyingglass")
                .font(.system(size: 20, weight: .semibold))
                .foregroundStyle(AppTheme.textPrimary)
                .frame(width: 38, height: 38)
                .liquidGlassCircle(
                    tint: AppTheme.brandPrimary,
                    tintOpacity: searchExpanded ? 0.14 : 0.05
                )
                .frame(width: 42, height: 42)
        }
        .buttonStyle(LiquidPressButtonStyle(scale: 0.88))
        .accessibilityLabel("Search")
    }

    private var unreadCount: Int {
        _ = notificationRefreshToken
        return StudentNotificationFilter.unreadCount(
            repository.notifications, user: auth.currentUser
        )
    }

    private var notificationButton: some View {
        Button {
            // Android: sheet khulte hi sab read mark ho jata hai.
            let visibleIds = StudentNotificationFilter.visible(
                repository.notifications, user: auth.currentUser
            ).map(\.id)
            StudentLocalStore.markAllNotificationsRead(visibleIds)
            notificationRefreshToken += 1
            showNotifications = true
        } label: {
            ZStack(alignment: .topTrailing) {
                Image(systemName: "bell.fill")
                    .font(.system(size: 20))
                    .foregroundStyle(AppTheme.textPrimary)
                    .frame(width: 38, height: 38)
                    .liquidGlassCircle()
                    .frame(width: 42, height: 42)
                if unreadCount > 0 {
                    Text("\(unreadCount)")
                        .font(.system(size: 9, weight: .bold))
                        .foregroundStyle(.white)
                        .padding(.horizontal, 4)
                        .frame(minWidth: 16, minHeight: 16)
                        .background(AppTheme.accentCoral)
                        .clipShape(Capsule())
                        .offset(x: -6, y: 6)
                }
            }
        }
        .buttonStyle(LiquidPressButtonStyle(scale: 0.88))
        .accessibilityLabel("Notifications")
    }

    // MARK: - Floating capsule dock (IOS27LiquidFooterDock)

    private struct DockTab: Identifiable {
        let tab: StudentTab
        let label: String
        let systemImage: String
        var id: StudentTab { tab }
    }

    private let dockTabs: [DockTab] = [
        DockTab(tab: .home, label: "Home", systemImage: "house.fill"),
        DockTab(tab: .courses, label: "Course", systemImage: "play.fill"),
        DockTab(tab: .apps, label: "App", systemImage: "square.grid.2x2.fill"),
        DockTab(tab: .software, label: "Software", systemImage: "laptopcomputer"),
        DockTab(tab: .profile, label: "Me", systemImage: "person.fill")
    ]

    private var dock: some View {
        HStack(spacing: 4) {
            ForEach(dockTabs) { item in
                dockItem(item)
            }
        }
        .padding(.horizontal, 6)
        .padding(.vertical, 5)
        // Floating Liquid Glass capsule: transparent frosted glass,
        // koi solid purple fill nahi — peeche scroll hota content
        // material se blur dikhta hai, top kinare par specular
        // highlight, andar bas naam-matra brand jhalak (0.03) +
        // neutral soft shadow (iOS 27 glass dock jaisa).
        .liquidGlassCapsule(
            tint: AppTheme.brandPrimary,
            tintOpacity: 0.03,
            shadowRadius: 22,
            shadowY: 10,
            shadowOpacity: 0.8
        )
        .animation(
            .spring(response: 0.45, dampingFraction: 0.78),
            value: selectedTab
        )
    }

    private func dockItem(_ item: DockTab) -> some View {
        let isSelected = selectedTab == item.tab
        return Button {
            switchTab(item.tab)
        } label: {
            HStack(spacing: 6) {
                // Solid safed gola hata diya — selected icon seedha
                // glass pill ke andar brand rang me dikhta hai.
                Image(systemName: item.systemImage)
                    .font(.system(size: 20, weight: .semibold))
                    .foregroundStyle(
                        isSelected
                            ? AppTheme.materialPrimary
                            : AppTheme.dockUnselected
                    )
                    .scaleEffect(isSelected ? 1.05 : 1)
                    .frame(width: 34, height: 34)

                if isSelected {
                    Text(item.label)
                        .font(.system(size: 12.5, weight: .bold))
                        .tracking(-0.2)
                        // Glass pill halka hai, isliye label safed
                        // nahi — primary text rang (dark me safed).
                        .foregroundStyle(AppTheme.textPrimary)
                        .lineLimit(1)
                        .fixedSize()
                        .transition(
                            .opacity.combined(
                                with: .scale(scale: 0.8, anchor: .leading)
                            )
                        )
                }
            }
            .padding(
                isSelected
                    ? EdgeInsets(top: 4, leading: 5, bottom: 4, trailing: 12)
                    : EdgeInsets(top: 4, leading: 4, bottom: 4, trailing: 4)
            )
            .background {
                if isSelected {
                    // Glassy selected pill: solid purple fill NAHI —
                    // dock glass ke upar ek aur halki frosted layer
                    // (halka brand tint 0.16) + specular kinara +
                    // inner glow, iOS 27 selected tab jaisa.
                    // matchedGeometry se pill ek tab se doosre tab tak
                    // liquid ki tarah morph hokar jaata hai.
                    LiquidGlassBackground(
                        shape: Capsule(style: .continuous),
                        tint: AppTheme.brandPrimary,
                        tintOpacity: 0.16,
                        shadowRadius: 10,
                        shadowY: 4,
                        shadowOpacity: 0.45
                    )
                    .matchedGeometryEffect(
                        id: "dockSelectedPill",
                        in: dockNamespace
                    )
                }
            }
            .contentShape(Capsule(style: .continuous))
        }
        .buttonStyle(LiquidPressButtonStyle(scale: 0.88))
        .accessibilityLabel(item.label)
        .accessibilityAddTraits(isSelected ? [.isSelected] : [])
    }
}
