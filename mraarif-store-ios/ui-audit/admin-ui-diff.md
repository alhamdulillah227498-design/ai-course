# MrAarif Store — ADMIN SIDE UI Audit: Android (original) vs iOS (SwiftUI)

> Read-only audit. Koi source edit nahi kiya gaya.
> Android: `AdminDashboard.kt` (6299 lines), `AnalyticsSection.kt` (1991), `AdminMessengerSection.kt` (523) + `ui/theme/Color.kt`, `Theme.kt`.
> iOS: `AdminDashboardView.swift` (256) + `Views/Admin/*.swift` (AdminCommon, AdminOverviewAnalytics, AdminSettingsSections, AdminCoursesApps, AdminCatalog, AdminOperations) + `Theme.swift`.
> Line numbers Android file ke hain jab tak iOS na likha ho. Har diff = **Android exact | iOS current | Fix**.
> Severity: 🔴 bada/visible mismatch, 🟡 medium, ⚪ chhota/polish.

---

## 0. Summary — sabse bade diffs (pehle ye fix karo)

1. 🔴 **Navigation hi alag hai**: Android = dark **ModalNavigationDrawer** (300dp, `#1A1A2E`) jo har screen par hamburger se khulta hai, selected item BrandPrimary pill. iOS = ek alag "Admin Menu" list screen; section khulne ke baad menu gayab, wapas jaana padta hai. User ko "original jaisa nahi" lagne ki sabse badi wajah yahi hai.
2. 🔴 **Dashboard Overview pura redesign hai**: Android me Welcome text, 4 rang-birange quick buttons, Prompt & Posts card, gradient **TOTAL REVENUE hero card** (28D/90D/365D/Lifetime chips + "Detailed Analytics & Graphs" banner), phir centered circle-icon stat cards. iOS me inme se kuch nahi — sirf 4 left-aligned stat cards + "Quick Actions" grid + "Recent Payments" (Android Dashboard par hai hi nahi).
3. 🔴 **Analytics ka dark KPI header missing**: Android `#1E1B4B` rounded-bottom header, "Admin Business Analytics" + "LIVE DATA" badge + 4 translucent KPI badges. iOS plain white cards. Sub-tabs ke naam bhi alag (`Trends/Courses/Apps & Software/Prompt Posts` vs `General/Courses/Apps/Prompts`), charts ka order ulta, labels/peak/avg missing.
4. 🔴 **iOS me extra "Users" section** (16 sections) — Android drawer me 15 hain, Users hai hi nahi. Order bhi isse shift hota hai.
5. 🔴 **App Controls ka card order ulta + split**: Android: Headline&Hero(+Video) → Footline → App Update → Branding&Support. iOS: App Update pehle, phir "Downloads Portal / Coming soon", Branding, Headline&Footline, Featured Video, Support, Privacy. Per-card Save buttons bhi missing.
6. 🔴 **Homepage Customizer**: dark header card (`Homepage Live Customizer` + `Save All`), per-card Save buttons, Enabled/Disabled pill+switch, featured-course check-circle rows (max 6), support preset chips — sab missing/changed iOS me.
7. 🔴 **Dialogs → full sheets**: Android ke saare Add/Edit **AlertDialog** (center modal, Cancel text-button + confirm button) iOS me full-screen NavigationStack sheets ban gaye hain, titles bhi badle hue (`Publish Course` → `Add Course`, `Save Changes` → `Save Course`, `Update App` → `Save`).
8. 🔴 **Pay Settings ka aadha hissa missing**: poora "⚡ Supabase Backend Connection" card (ONLINE badge, URL/Key fields, Test Connection, Save & Reconnect, Push All Catalog, SQL schema dialog) iOS me "Coming soon" card hai.
9. 🟡 **Hinglish developer notes user ko dikh rahe hain** iOS me (Android me sab English): e.g. `"posts published (views Android local counter hai)"`, `"Note: iOS par abhi in-app notification jayega…"`, `"Save Featured Courses (n) — neeche 'Save All Settings' dabao."`, `"Is email se login karne wale ko Admin panel milega (admin_emails table)."`, `"Ye global UPI/QR un courses/apps par use hota hai…"`, success banners `"…admin ban gaya."`, `"…ko access mil gaya."` — ye sab hatao/Android text se badlo.
10. 🟡 **Global components generic iOS hain**: label-upar + `.roundedBorder` field (Android: floating-label OutlinedTextField, 12dp radius), `.borderedProminent` button (Android: 48–50dp height, 12dp radius, kuch green `#16A34A`/teal), card radius hamesha 16 + flat border (Android 14/16/18/20dp + elevation 2dp, glass surface alpha).

**Jo match karta hai (fix mat karo):** drawer labels + top-bar titles ka text (15/15 exact, Users extra hai), brand hex colors (`#6C63FF`, `#8A2BE2`, `#FF6B6B`, `#00B894`, `#FFD166`), background `#F6F8FD/#090A14`, zyadaatar form field labels ka exact text, Payments ke `Approve Access`/`Reject`, Messenger ke placeholders.

---

## 1. Global / Shell / Navigation — 14 diffs

| # | Android exact | iOS current | Fix |
|---|---|---|---|
| G1 🔴 | `ModalNavigationDrawer`, drawer 300dp, container `#1A1A2E`, content white (L188-195). Har section par hamburger (`Icons.Default.Menu`) se khulta hai | Alag menu screen: headerCard + `AdminCard(title:"Admin Menu")` list, chevron rows, `NavigationStack` push | iOS me side-drawer (overlay panel, width ~300, bg `#1A1A2E`) banao jo har admin screen ke top-left hamburger se khule; menu ko alag screen mat rakho |
| G2 🔴 | Drawer header: 170dp height, gradient `BrandPurple(#8A2BE2)→BrandPrimary(#6C63FF)`, bottom-start, `AdminPanelSettings` icon 36dp white, appName (fallback `"Admin Master"`) 20sp ExtraBold white, `"Control Center • Master Admin"` 12sp `#E0E0FF` (L199-217) | White card, 56×56 gradient rounded-16 box me `graduationcap.fill`, `"Admin Master"` title3 bold dark, subtitle caption, neeche user email (Android me email hai hi nahi) | Header ko drawer ke andar gradient band banao: icon `shield.lefthalf.filled` 36 white, appName dynamic (`appSettings.appName`, empty→"Admin Master"), subtitle exact, email hatao |
| G3 🔴 | 15 sections, order: Dashboard, Analytics & Revenue, Homepage Customizer, Messenger, App Controls, Courses, Apps & Software, Prompt & Posts, Categories, Banners, Live Stream, Payments (n), Push Notify, Admin Roles, Pay Settings (L221-237) | 16 sections — extra `Users` Payments aur Push Notify ke beech (AdminDashboardView.swift L20, L40) | `users` case menu se hatao (feature rakhna hai to Dashboard stat card tap se kholo, drawer me nahi) |
| G4 🟡 | Selected item: container `BrandPrimary`, text/icon white, bold, shape 12dp, vertical padding 2dp; unselected text/icon `#CCCCCC` (L252-272) | Koi selected state nahi; icon hamesha brandPrimary, text bold dark, Divider rows | Selected row ko BrandPrimary rounded-12 pill + white bold text/icon karo, baaki `#CCCCCC` |
| G5 🟡 | Drawer icons (Material): AdminPanelSettings, TrendingUp, DashboardCustomize, Email, PhoneAndroid, Book, Apps, Description, Category, Image, Videocam, CreditCard, Notifications, SupervisorAccount, Settings | SF: shield.lefthalf.filled, chart.line.uptrend.xyaxis, rectangle.3.group.fill, envelope.fill, iphone, book.fill, square.grid.2x2.fill, doc.text.fill, tag.fill, photo.fill, video.fill, creditcard.fill, bell.fill, person.badge.shield.checkmark.fill, gearshape.fill | Acceptable equivalents hain; sirf Dashboard icon shield→`person.badge.shield.checkmark` jaisa admin-panel feel do aur App Controls `iphone`→`smartphone` style rakho. Icon color selected/unselected rule G4 se |
| G6 🟡 | Payments label hamesha `"Payments (${pendingCount})"` — 0 ho tab bhi `Payments (0)`, koi alag badge nahi | Label `"Payments (n)"` (match) **plus** extra coral capsule badge sirf n>0 par; Live par extra `"LIVE NOW"` chip (Android drawer me nahi) | Extra badge + LIVE chip hatao, sirf label wala count rakho |
| G7 🟡 | Logout drawer ke bottom me: divider `#2A2A44`, `ExitToApp` icon + `"Logout"` AccentCoral bold (L274-286) | Menu ke neeche full-width `.bordered` destructive button `"Logout"` + `rectangle.portrait.and.arrow.right` | Drawer bottom row banao: coral icon+bold text, upar divider `#2A2A44` |
| G8 🔴 | TopAppBar har screen par: left hamburger, phir app logo 32dp rounded-8 (agar `appLogo` set hai) + section title 18sp bold; right: theme toggle (sun `#FFD166`/moon) + quick logout coral icon (L288-352) | Sirf navigationTitle (inline), koi logo, koi theme toggle, koi quick logout; root title `"Admin Master"` large | Custom top bar: hamburger + logo (32, radius 8) + title 18 bold + right theme toggle + logout icon. Root par bhi yahi bar, title `"Dashboard Overview"` |
| G9 🟡 | Back press (non-Dashboard tab par) → seedha Dashboard tab (L155-159), stack nahi banta | NavigationStack back = pichli screen (menu) | Section switch = replace, back = Dashboard. Drawer se section badalne par stack reset karo |
| G10 🟡 | Pull-to-refresh poori admin surface par (`PullToRefreshBox`, L375-382) | `.refreshable` hai (match) lekin kuch screens par sirf partial fetch | Theek hai; bas har section me rakho |
| G11 🟡 | Cards: `AppColors.surface` = light `0xF7FFFFFF` / dark `0xD014162B` (glass alpha), radius section ke hisaab se 14/16/18/20dp, elevation 1–2dp, padding 16–20dp | `AdminCard`: hamesha radius 16, padding 16, `cardBackground` solid white/`#1E1E2F`, 1pt border `EFF0F6/2D2D44`, no shadow, title `.headline` | AdminCard ko parametrize karo: radius + padding per section, halki shadow (elevation), border Android jaisa alpha-indigo `0x256366F1` light / `0x35818CF8` dark, title 17–18 bold |
| G12 🟡 | Fields: Material `OutlinedTextField`, floating label border par, placeholder andar, radius 12dp (kuch 10/8), full width | `AdminTextField`: label upar caption-bold secondary + `.roundedBorder` system field (label dobara placeholder ban jata hai jab placeholder empty ho) | Custom field banao: ek hi rounded-12 outline box, label chhota upar-border par ya andar top, placeholder sirf Android wala; duplicate label-placeholder hatao |
| G13 🟡 | Primary buttons: height 48–50dp, radius 10–12dp, bold text, colors: zyadaatar BrandPrimary, kuch `#16A34A` green, `#00897B` teal, black, coral | `AdminSaveButton`: `.borderedProminent` tint brandPrimary, headline font, vertical padding 6 (height ~36), radius system default | Height 48, radius 12, font 15–16 bold, color parameter add karo (green/teal/black/coral jahan Android me hai) |
| G14 ⚪ | Text colors dual system: `TextMain #1E293B/#F1F5F9`, `TextSecondary #64748B/#94A3B8` (Color.kt) + `AppColors.textPrimary #1E272E/#F8F9FA`, `textSecondary #57606F/#A4B0BE` (Theme.kt) | Sirf AppColors wale (`1E272E/F8F9FA`, `57606F/A4B0BE`) har jagah | Halka farq hai; jahan Android `TextMain/TextSecondary` use karta hai wahan `1E293B/64748B` (light) use karo — khaas taur par headings/body |

---

## 2. Dashboard Overview (`DashboardSection` L536-1029) — 12 diffs

Android order: Welcome → 4 quick buttons → Prompt & Posts card → Revenue hero → 2×2 stat grid. iOS order: stat grid → Quick Actions → Recent Payments. **Poora layout dobara banana padega.**

| # | Android exact | iOS current | Fix |
|---|---|---|---|
| D1 🔴 | `"Welcome back, Admin!"` 20sp bold + `"Real-time status of your courses, apps, and learners"` 13sp secondary, bottom padding 14 (L575-586) | Dono missing | Screen top par exact dono lines add karo |
| D2 🔴 | Ek row me 4 equal buttons (spacing 6, radius 12, padding v10, `+` icon 14 + text 11sp bold): `Course` BrandPrimary, `App` `#6C5CE7`, `Software` `#0284C7`, `Story` `#E1306C` (L590-652). Tap = seedha Add dialog khulta hai | `AdminCard(title:"Quick Actions")` me 3-column grid, 6 items (`+ Course/+ App/+ Software/+ Story/+ New Post/Analytics`), sab brandPrimary 10% bg, tap = section navigate (dialog nahi) | 4-button row banao exact colors/labels ke saath; tap par respective Add sheet kholo (Course/App/Software/Highlight), section par mat bhejo |
| D3 🔴 | Prompt & Posts card (radius 18, border `#E2E8F0`): black 40dp rounded-12 box me `">_"` `#34D399` 16 ExtraBold, `"Prompt & Posts"` 16 bold, `"{n} posts published • Live synced"` 11 secondary, right badge `"Admin Mode"` bg `#DCFCE7` text `#15803D` 10 bold; neeche 2 buttons: black `"＋ New Post"` (text `"+ New Post"`, green + icon) + outlined `"Manage All"` (L654-740) | Card hi missing (sirf Quick Action tile hai) | Card exact banao; `+ New Post` → new post form, `Manage All` → Prompt & Posts section |
| D4 🔴 | Revenue hero: gradient `BrandPrimary→BrandPurple` radius 20, padding 20. `"TOTAL REVENUE"` 12 bold `#E0E0FF` letter-spacing 1 + chip `"Analytics →"` white 20% bg + TrendingUp icon white; amount `₹{%.0f}` 34sp ExtraBold white; `"From verified enrollments ({filter}) • Tap for details"` 12 `#DCD6FF`; poora header/amount tap → Analytics (L742-815) | Hero card missing hi hai — Dashboard par revenue dikhta hi nahi | Hero card exact banao, tap → Analytics section |
| D5 🔴 | Filter chips row: `28D / 90D / 365D / Lifetime` equal width, radius 10, selected white bg + BrandPurple ExtraBold text, unselected white-20% bg + white text, padding v7 (L817-845). Default `Lifetime` | Missing | Chips add karo, revenue filter logic Android jaisa (approved + active course/app match) |
| D6 🔴 | Hero ke andar bottom banner: white-18% bg, white-30% border, radius 12, circle icon, `"Detailed Analytics & Graphs"` 12 bold white + `"Course & App sales breakdown, daily charts"` 10 `#E0E0FF` + ArrowForward (L847-900) | Missing | Banner add karo, tap → Analytics |
| D7 🟡 | Stat cards 2×2, radius 18, padding 18, **center-aligned**: 44dp circle icon bg + 24sp bold value + 12sp label. Order: `Active Courses` (School icon, AccentSuccess, bg `#E0F2F1`, tap→Courses), `Store Apps` (Apps, BrandPrimary, bg `#EDE9FE`, tap→Apps) / `Total Users` (People, BrandPrimary, bg `#EDE7F6`, no tap), `Verifications` (CreditCard, pending>0 to AccentCoral + bg `#FFEBEE` + value coral, warna secondary/`#F0F4F8`, tap→Payments) (L902-1028) | Left-aligned cards: icon top-left bina circle bg, value title2, title caption-bold, extra subtitle (`"{n} episodes"`, `"{a} apps • {s} software"`, `"users table"`, `"pending payments"`), colors: default brandPrimary / brandPurple / accentSuccess / accentGold — Android se alag, koi tap nahi | Centered layout, circle icon bg exact hex, subtitle hatao, colors exact, Verifications ka conditional coral, tap navigation add karo (Users card par tap nahi) |
| D8 🟡 | Stat values: `stats.activeCourses`, `apps.size`, `stats.totalUsers`, `stats.pendingPaymentsCount` | `courses.count` (active filter nahi), `storeApps.count`, users table count `…` placeholder ke saath, pending count | Active courses count use karo; Total Users load hone tak `…` ki jagah Android jaisa seedha number (0/stats) dikhao |
| D9 🟡 | Dashboard par Recent Payments nahi hai | `AdminCard(title:"Recent Payments")` 5 rows + `"Manage All"` button extra hai | Hatao (Payments section me already hai) |
| D10 ⚪ | Spacing: padding 16, quick row bottom 16, cards beech 14–16 | VStack spacing 16, padding 16 | D2–D7 ke baad spacing Android jaisa rakho (14/16) |
| D11 ⚪ | Revenue amount format `₹%.0f` (no decimals, no commas) | `AdminFormat.rupees` decimals dikha sakta hai `₹%.2f` | Dashboard/Analytics amounts me `₹` + integer format rakho |
| D12 ⚪ | Quick buttons ke labels sirf `Course/App/Software/Story` (+ icon alag) | `+ Course` etc. text me hi + | Label exact rakho, + ko icon rakho |


---

## 3. Analytics & Revenue (`AnalyticsSection.kt`) — 16 diffs

| # | Android exact | iOS current | Fix |
|---|---|---|---|
| A1 🔴 | Dark header card: bg `#1E1B4B`, sirf bottom corners radius 24, padding 16, full-bleed top (L123-131) | Koi header nahi, seedha white stat cards padding 16 me | Dark header band banao screen top par (nav bar ke neeche chipka hua) |
| A2 🔴 | Header row: back circle 36dp white-20% + ArrowBack white 18 (tap→Dashboard), `"Admin Business Analytics"` 17 bold white, `"Live synced revenue, downloads & prompt views"` 11 `#C7D2FE`; right `"LIVE DATA"` badge: green dot 6dp + text 9 ExtraBold `#34D399`, bg `#10B981` 20%, border `#10B981`, radius 12 (L132-188) | Sab missing | Exact header row add karo |
| A3 🔴 | KPI badges dark header ke andar: translucent white-10% bg, 1dp border KPI color 40% alpha, radius 14, padding 10; title 9 bold `#DCD6FF` ls 0.5, value 17 Black KPI-color me, subtitle 10 `#A5B4FC` 1 line (KpiStatBadge L1946-1983). Koi icon nahi | White `AdminStatCard`, icon top-left, value dark, title neeche | Dark KPI badge component banao, icon hatao |
| A4 🟡 | KPI order/colors: `TOTAL REVENUE` `#10B981` / `APP DOWNLOADS` `#38BDF8` ; `COURSE REVENUE` `#F59E0B` / `PROMPT VIEWS` `#A78BFA` (L190-229) | Colors: accentSuccess `#00B894` / brandPrimary / brandPurple / accentGold; 4th title `PROMPT POSTS` | Colors exact hex; 4th title `PROMPT VIEWS` karo |
| A5 🟡 | KPI values: revenue `₹%.0f`, downloads/views `formatStatNumber` (`1.5K`, `2.0M`); subtitles: `"{n} active orders"`, `"{n} apps & software"`, `"{n} course enrollments"`, `"{n} posts published"` | Downloads raw number (`12345`), 4th value posts count, subtitle `"posts published (views Android local counter hai)"` | K/M format lagao; 4th value prompt views total; subtitle exact `"{n} posts published"` |
| A6 🔴 | Sub-tabs: horizontal scroll pill row white surface par, radius 12, selected BrandPrimary + white bold, unselected `#F1F5F9` + border `#E2E8F0`; icon 15 + label 12: `Trends`(TrendingUp), `Courses`(School), `Apps & Software`(Apps), `Prompt Posts`(Article) (L48-53, L232-285) | Segmented Picker, labels `General/Courses/Apps/Prompts`, koi icon nahi | Pill tab row banao exact labels + icons ke saath |
| A7 🟡 | Trends header: `"Daily Real-time Trends"` + `"Showing performance for {7D}"`, range pills `7D/14D/30D` (L392-430) | Segmented `7 Days/14 Days/30 Days`, koi heading nahi | Heading + `7D/14D/30D` pills exact |
| A8 🔴 | Chart order: **1. Daily Sells Graph** pehle, **2. Daily Revenue Graph** baad me (L455, L617) | Ulta: `Daily Revenue` pehle, `Daily Sells` baad me; titles bhi bina number ke | Order ulta karo, titles exact `"1. Daily Sells Graph"` / `"2. Daily Revenue Graph"` |
| A9 🟡 | Chart card header: icon box (sells `#EDE9FE`, revenue `#DCFCE7` + AttachMoney `#10B981`), title + subtitle (`"Verified purchases per day"` / `"Verified active revenue generated day-by-day"`), right total chip (`"{n} Total Sells"` / `"₹{n} Earned"`) | Sirf card title, koi icon/subtitle/total | Header exact banao |
| A10 🟡 | Bars: horizontal-scroll, har din fixed width column (58/62dp), bar 26/28dp wide, track 110dp (`#F1F5F9`/dark `#222442`), gradient sells `#818CF8→BrandPrimary`, revenue `#34D399→#059669`, zero = `#E2E8F0`; upar value label (`"{n} sells"` / `₹1.2k`), neeche date label `Today/Y'day/dd MMM`, Today highlighted pill (`#EDE9FE`+BrandPrimary / `#DCFCE7`+`#15803D`) (L440-600, L600-760) | Bars full-width flexible (30 din = patli lines), revenue gradient brand, sells solid accentSuccess, koi value label, date sirf 7-day me 8pt, Today highlight nahi, `Y'day` nahi | Fixed-width scrollable columns, track, gradients, value+date labels, Today pill exact karo |
| A11 🟡 | Chart footer: divider + `"Peak: {label} ({n} sells)"` / `"Peak: {label} (₹{n})"` aur `"Avg: {x.x} sells/day"` / `"Daily Avg: ₹{n}/day"` (L575-585, L735-745) | Missing | Footer add karo |
| A12 🟡 | `"Daily Breakdown Summary"` + `"Verified active purchases & revenue day-wise"`; rows: dot (green `#10B981` agar sells>0 warna `#CBD5E1`), full date, `"{n} sells"`, `₹{n}` (green `#15803D` agar >0) (L761-825) | Title `"Day-wise Breakdown"`, subtitle/dot missing, date short label, amount hamesha dark; upar se extra `"Recent Payments"` card (10 rows) jo Android Trends me nahi hai | Title/subtitle/row exact; Recent Payments card hatao |
| A13 🟡 | Courses tab: search (leading Search icon BrandPrimary, clear ×), header `"Active Courses ({n})"` + sort pills `Revenue/Buyers/Views/Name`, empty `"No active courses found"` (L826-953) | Search hai (no icons), header/sort missing (list unsorted), empty match | Header + sort pills add karo, search icons lagao |
| A14 🟡 | Course card: thumb 54dp radius 12 (fallback `#EDE9FE` box + School icon), title, `"{category|General} • Price: ₹{n}"`, metrics row icon+label(9sp)+value: Buyers(Person, BrandPrimary)/Revenue(AttachMoney, `#10B981`)/Views(Visibility, `#D97706`); toggle `"View Buyers List ({n})"`/`"Hide Buyers List"` + chevron; buyers list BuyerRecordRow (avatar circle initial, email/`User: {uid8}`, date `dd MMM yyyy, hh:mm a`, `₹{n}`, status chip, `UTR: {n}` + Copy) ; empty buyers `"No verified buyers yet."` (L954-1157, L1831-1945) | Thumb 64×48, subtitle sirf category (price missing), metrics bina icon label neeche, toggle `"Show Buyers ({n})"`/`"Hide Buyers"`, buyer row sirf email+UTR+Copy (date/amount/status/avatar missing), empty-buyers state missing (toggle hi gayab) | Card exact banao; toggle text exact; buyer row poora; 0 buyers par bhi toggle + `"No verified buyers yet."` |
| A15 🟡 | Apps tab: search `"Search app or software by title..."`, filter pills `All/Mobile Apps/PC Software/Free/Paid`, header `"Catalog ({n})"` + sort `Downloads/Revenue/Buyers/Name`, empty `"No matching apps or software found"`; card: logo 54 radius 14, title + badge `PC`/`APP`, `"{category} • Price: FREE/₹{n}"`, metrics Downloads(`#0284C7`, value `"{1.5K} ({raw})"`)/Revenue/Buyers, buyers toggle same, empty text free=`"This is a free app/software (No paid orders required)."` paid=`"No buyers have purchased this app yet."` (L1158-1548) | Filter/sort/header missing, subtitle `"Software"/"App"` text, price missing, downloads sirf raw text, toggle text alag, empty-buyers missing | Sab exact add karo |
| A16 🟡 | Prompts tab: header card `"Prompt & Posts Engagement"`, `"Total {K} views across {n} published prompts"`, chip `"Avg: {n} / post"`; search; `"Published Posts ({n})"` + sort `Views/Date/Title`; card: black 42 radius-12 `">_"` `#34D399`, title/`"Untitled Prompt"`, `"{dd MMM yyyy} • {n} content blocks"`, views eye icon + `"{K} views"`, delete icon → AlertDialog `"Delete Prompt Post"` / `"Are you sure you want to delete '{title}'? This action cannot be undone."` / Delete (white on red) + Cancel (L1549-1830) | Header/avg/sort missing; card me `">_"` bina black box, subtitle `"{n} blocks • Updated {date}"`, views missing, delete confirmationDialog (text match karta hai) | Header, sort, card, views exact karo |

---

## 4. Homepage Customizer (`HomepageCustomizerSection` L1723-2617) — 11 diffs

Android card order: Dark header → Headline & Subtitle → Featured Courses → Daily Quiz → Featured Video → Support Channels → Footline → Highlights → Publish footer. Har card ka apna Save button hai.

| # | Android exact | iOS current | Fix |
|---|---|---|---|
| H1 🔴 | Dark header card `#1E1B4B` radius 16: `"Homepage Live Customizer"` 17 bold white + `"Customize student homepage banners, courses, quiz & video"` 12 `#C7D2FE`, right button `"Save All"` bg `#6366F1` radius 10 (L1796-1832) | Missing | Header card exact add karo |
| H2 🟡 | Card titles 17 bold + subtitle 12 secondary: `"Homepage Headline & Subtitle"`/`"Controls the main welcome banner text on student homepage"`, `"Featured Courses (Homepage)"`/`"Choose which courses appear prominently on the homepage"` + chip `"{n} Selected"`, `"Daily Quiz Banner Text"`/`"Updates quiz area title, subtitle, and description on all users' homepages"`, `"Homepage Featured Video"`/`"Plays directly inside homepage for users"`, `"Profile Support & Help Channels (Me Section)"`, `"Homepage Footline & Subtitle"`/`"Text displayed at the very bottom of the student homepage (like headline/subtitle at top)"`, `"Highlights & Stories ({n})"`/`"Single-line story circles on homepage. Admin can add unlimited photo & video highlights."` | Titles chhote: `"Homepage Headline"`, `"Featured Courses"`, `"Daily Quiz Banner"`, `"Featured Video"`, `"Support Channels"`, `"Homepage Footline"`, `"Highlights / Stories"`; subtitles/chips missing | Titles+subtitles+count chips exact karo |
| H3 🟡 | Enable control = pill badge (`Enabled` green `#DCFCE7`/`#16A34A` dot ke saath, ya `Disabled` `#F1F5F9`/`#64748B`, tap toggle) **+ Switch** dono, card header right me (Headline/Footline par) | Sirf Toggle with label `"Show Homepage Headline"` / `"Show Homepage Footline"` (ye text Android me hai hi nahi) | Pill+switch combo banao, label text hatao |
| H4 🟡 | Per-card save buttons: `"Save Headline & Subtitle"`, `"Save Featured Courses ({n})"`, `"Save Quiz Banner Text"`, `"Save Featured Video"`, `"Save Footline & Subtitle"` (sab BrandPrimary) | Ek bhi nahi; Featured Courses ke neeche Hinglish note `"Save Featured Courses ({n}) — neeche 'Save All Settings' dabao."` | Har card me exact save button; note hatao |
| H5 🟡 | Featured course rows: tap row, left CheckCircle (selected, BrandPrimary) / RadioButtonUnchecked 22dp, title + `"{category|Course} • ₹{price}"`; max 6, zyada par toast `"Up to 6 courses can be featured on Homepage."`; empty `"No courses available to select."` | Toggle switch rows, subtitle sirf category, koi max-6 limit nahi | Check-circle rows, price subtitle, 6-limit + message |
| H6 ⚪ | Quiz fields order/labels: `Quiz Title (e.g. Become a Creator)`, `Quiz Subtitle (e.g. YouTube & Facebook Mastery)`, `Badge Label (e.g. Daily Quiz)`, `Quiz Description` | Same labels/order ✓ (sirf card title H2 me diff) | — |
| H7 🟡 | Featured Video card: header + Switch (koi `"Show…"` label nahi), fields `Video Title`, `Video URL (Direct MP4 or YouTube)`, `Thumbnail URL`, `Video Description`; thumbnail preview nahi hai is section me | Toggle label `"Show Featured Video on Home"` + subtitle `"Display a highlighted video with custom thumbnail"` (ye App Controls ka text hai, yahan galat), 320×160 thumbnail preview extra | Label/subtitle/preview hatao, sirf switch + fields + Save |
| H8 🟡 | Support card: existing links rows (Link icon circle, title bold 13, url 11, delete trash `#EF4444`), empty text `"No support links added yet. Add channels below to appear in the student Profile (Me) tab."`, `"Add New Support Channel"` heading, preset chips `+ WhatsApp/+ Telegram/+ Instagram/+ YouTube` (tap → title `"{X} Support"` + url prefix), fields `Channel Title (e.g. WhatsApp Support / Telegram)`, `URL / Link (e.g. https://wa.me/... or https://t.me/...)`, button `"Add Channel to Profile (Me)"` with + icon; empty par toast `"Title and URL cannot be empty"` | Shared editor: rows title+url+trash ✓, lekin empty text, heading, preset chips missing; button label match lekin `plus.circle.fill` icon; empty par button disabled (toast nahi) | Empty text/heading/presets add karo; button style Android jaisa (filled BrandPrimary, + icon) |
| H9 🟡 | Highlights rows: 36dp circle thumb/icon, title 13 bold, `"🎬 Video"/"📸 Photo" • {views} views • {likes} likes"`, sirf delete icon (edit nahi); header right `"Add Story"` button (+ icon, 12 bold); empty `"No highlight stories added yet. Tap '+ Add Story' to add one."` | 52×52 square thumb, `"Video/Photo • …"` (emoji missing), edit pencil extra, Add Story button card ke andar full prominent, empty text match ✓ | Row exact: circle 36, emoji text, edit hatao, Add Story header-right chhota button |
| H10 🟡 | Add Highlight = AlertDialog `"Add Highlight / Story"`, desc `"Add photos or videos to show in the single-line highlight section like Facebook / Instagram stories."`, `"Media Type:"` + 2 pill options `"📸 Photo Story"` / `"🎬 Video Reel"` (selected filled), `Highlight Title *` placeholder `"e.g. Viral Hook Strategy 🚀"`, `Photo Image URL *`/`Video URL (Direct MP4 / YouTube) *`, `Thumbnail Cover URL (Optional)` placeholder `"Leave empty to use media URL"`, buttons `Cancel` + `"Add Highlight"` (L4253-4362) | Full sheet `"Add Story"/"Edit Story"`, order Title→Toggle `"Video Highlight"`→URL→Thumbnail→preview, save `"Add Story"/"Save Story"`, desc/media-pills/placeholders missing | Dialog-style sheet: title/desc/media pills exact, placeholders, confirm `"Add Highlight"` |
| H11 🟡 | Footer card: `"Ready to publish changes?"` + `"Updates headline, courses, quiz & video live instantly"` + button `"Save All Settings"` white bold (L2588-2615) | Sirf `"Save All Settings"` button, footer text missing; success banner `"Homepage & App settings updated!"` extra | Footer card exact; success text Android toast jaisa rakho ya hatao |

---

## 5. Messenger (`AdminMessengerSection.kt`) — 9 diffs

| # | Android exact | iOS current | Fix |
|---|---|---|---|
| M1 🟡 | Header card radius 16: Email icon 24 BrandPrimary + `"Messenger Support"` 18 bold, right badge `"{n} Active Chats"` bg `#EDE9FE` text BrandPrimary 12 bold radius 12; search usi card ke andar, placeholder `"Search by user name or email..."`, leading Search icon, radius 12 (L130-183) | Header card/badge missing, search alag roundedBorder field upar | Header card exact banao |
| M2 🟡 | Thread row card radius 14 padding 14, spacing 8: avatar 46 circle bg premium=`#FEF3C7` warna `#F1F5F9`, Person icon 24 tint premium=`#D97706` warna `#64748B` (initial letter nahi) | Avatar gradient circle + naam ka pehla letter white | Avatar exact karo |
| M3 🟡 | Name 14 bold + Premium badge (Star icon 11 `#D97706` + `"Premium"` 10 bold `#B45309`, bg `#FEF3C7`, radius 8); email 11 secondary; last message 12 `#334155` 1 line; right: time `hh:mm a` 10 secondary + unread badge BrandPrimary circle white bold count (L228-305) | Name subheadline bold + chip `"Premium"` gold (star nahi), email caption2 muted, message caption secondary, right date+time full + chevron, unread badge missing | Badge/time format/unread exact, chevron hatao |
| M4 ⚪ | Empty: center text `"No user conversations yet."` secondary | `AdminEmptyState` icon+text same message | Icon hatao ya chhota rakho (minor) |
| M5 🟡 | Chat view same screen me replace hota hai; header white surface: back arrow, name 16 bold + Premium badge, email 11 secondary neeche (L330-375) | Push screen, nav title `"Messenger Support"`, header name+`⭐ Premium` chip+email scroll content ke andar (scroll ho jata hai) | Header ko fixed top bar banao: back, name, Premium badge (star icon wala, ⭐ text nahi), email |
| M6 🟡 | Bubbles: admin BrandPrimary solid, user white; radius asymmetric (chat style), padding; user bubble ke upar agar premium to `"⭐ Premium"` 9 bold `#D97706`; neeche time `hh:mm a`, admin par Check icon 13 (read tick) (L385-455) | Admin gradient bubble, user surfaceVariant grey, radius 16 uniform, time full date-time, tick missing, ⭐ chip sirf header me | Bubble colors/radius/time/tick exact |
| M7 🟡 | Reply bar: OutlinedTextField radius **24** (pill), placeholder `"Reply as Admin..."` 13; send button 48 circle, canSend=BrandPrimary warna `#CBD5E1`, Send icon white 20 (L460-510) | roundedBorder field (axis vertical) + plain paperplane icon button, disabled state me grey circle nahi | Pill field + 48 circle send button exact |
| M8 ⚪ | Naam fallback `"Student ({uid})"` / `"Student"` | `"Student"` | Fallback exact karo |
| M9 ⚪ | Premium pehchan: approved payment wale users bhi Premium (payments se) | Sirf message `isUserPremium` flag | Premium logic Android jaisa (approved payments se bhi) — UI badge isse badlega |

---

## 6. App Controls (`AppControlsSection` L1030-1722) — 10 diffs

Android card order: **1** Homepage Headline & Hero (headline+featured video ek hi card) → **2** Homepage Footline & Subtitle → **3** App Update & Download Link → **4** App Branding & Support (branding + support channels + privacy + final save).

| # | Android exact | iOS current | Fix |
|---|---|---|---|
| C1 🔴 | Upar wala order | Order: App Update Control → Downloads Portal (Coming soon) → Branding → Homepage Headline & Footline → Featured Video → Support Channels → Privacy Policy → Save | Cards ko Android order + grouping me rakho (Headline+Video ek card, Footline alag, Update, Branding+Support+Privacy ek card) |
| C2 🟡 | Card1 header: Videocam icon 20 BrandPrimary + `"Homepage Headline & Hero"` 18 bold + `"Controls welcome banner text on student homepage"` 12; right Enabled/Disabled pill + Switch | `"Homepage Headline & Footline"` card, Toggle label `"Show Homepage Headline"`, icon/subtitle/pill missing | Header exact |
| C3 🟡 | Headline fields ke baad `"Save Headline & Subtitle"` button, phir divider, phir `"Show Featured Video on Home"` 14 bold + `"Display a highlighted video with custom thumbnail"` 11 + Switch; fields `Featured Video Title *` (ph `"e.g. Creator Masterclass: Viral Content & Editing"`), `Featured Video URL (YouTube / Stream / MP4) *` (ph `"https://www.youtube.com/watch?v=..."`), `Featured Video Thumbnail Image URL` (ph `"https://example.com/thumbnail.jpg"`) + preview 140dp radius 12 (sirf jab URL ho), `Featured Video Short Description` (ph `"Official featured masterclass selected by admin."`) | Featured Video alag card, labels match ✓ lekin placeholders: description placeholder missing, preview missing yahan (Homepage me extra hai), Save Headline button missing | Grouping/placeholders/preview exact |
| C4 🟡 | Footline card: `"Homepage Footline & Subtitle"` + `"Text displayed at the very bottom of student homepage"` + pill+Switch, fields + `"Save Footline & Subtitle"` | Footline Headline card me merged, subtitle/save missing, subtitle field placeholder missing (`"e.g. Start your digital journey…"`) | Alag card exact |
| C5 🟡 | Update card: PhoneAndroid icon 20 `#16A34A` + `"App Update & Download Link"` 18 + `"Admin update link for 'Check for Update' button in profile"` 12; fields `Latest App Version (e.g. 2.1, 2.2) *` (ph `2.1`), `App Update Download URL (Direct APK / Drive / Web Link) *` (ph `"https://example.com/app-update.apk"`), `Release Notes / What's New` (ph `"Bug fixes, fast APK download, new creator courses."`); `Force Update` SemiBold 14 + `"Require students to update before continuing"` 11 + Switch; button **green `#16A34A`** height 48 radius 12 PhoneAndroid icon + `"Save App Version & Broadcast to Users"`; neeche outlined green-text button `"Preview In-App Downloads Portal (WebView)"` text `#0A8F3D` (L1368-1485) | Title `"App Update Control"`, icon/subtitle missing, extra field `"Latest Version Code"` (Android me nahi), release-notes placeholder missing, save button BrandPrimary (green nahi, icon nahi), Hinglish note `"Note: iOS par update link App Store/TestFlight ka hona chahiye…"`, Downloads Portal = `"Coming soon"` card alag se | Title/icon/subtitle exact, Version Code field hatao (ya chhupao), placeholders, green button+icon, Preview button outlined exact (function phase-2 ho to bhi UI Android jaisa), Hinglish note hatao |
| C6 🟡 | Branding card title `"App Branding & Support"` 18; fields `App Name`, `Logo Image URL` (ph `"https://example.com/logo.png"`), `Primary Support Link (Telegram / WhatsApp)` — logo preview nahi | Title `"Branding"`, 80×80 logo preview extra | Title exact, preview hatao/chhota karo |
| C7 🟡 | Support sub-card (bg `#F8FAFC`, border `#E2E8F0`, radius 14): Link icon circle `#EDE9FE`, `"Profile Support Channels"` 14 bold + `"Visible in Student Profile (Me) -> Support & Help"` 11, badge `"{n} Links"`; rows white radius 10 border, title 13 SemiBold, url 11 BrandPrimary, delete 16 `#EF4444`; presets `+ WhatsApp/+ Telegram/+ Instagram/+ Email` (Email→`mailto:`); do chhote fields side-by-side placeholders `"Title (e.g. WhatsApp)"` / `"URL / Link"` (label nahi); button `"Add Channel to Profile (Me)"` 12 bold + icon; toast `"Please enter both Title and URL"` (L1523-1670) | Alag `"Support Channels"` card, shared editor (labels wale bade fields Homepage wale), header/badge/presets/empty-toast missing | Sub-card exact banao (App Controls wala compact variant; Homepage wala bada variant alag hai — dono Android me alag hain, iOS me ek hi editor dono jagah hai) |
| C8 ⚪ | `Privacy Policy Text` field (minLines 3) usi Branding card me, phir final button height 50 `"Save All Settings & Update App Link"` | Alag `"Privacy Policy"` card + button match ✓ | Merge karo Branding card me |
| C9 ⚪ | Save toast: `"App Version v{ver} saved & broadcasted to users!"` | Success banner same text ✓ (banner vs toast minor) | — |
| C10 ⚪ | Cards radius 20, padding 20 | Radius 16, padding 16 | Is section me radius 20/padding 20 |


---

## 7. Courses (`CoursesSection` + Add/Edit/Episodes dialogs) — 14 diffs

| # | Android exact | iOS current | Fix |
|---|---|---|---|
| CR1 🟡 | Header row: `"All Courses ({n})"` 18 bold left, right Button BrandPrimary radius 12 `+` icon 16 + `"Add Course"` 13 | Header missing; search field + Add Course button ek row me | Header row exact, search uske neeche |
| CR2 🟡 | Search sirf jab `courses.size > 2`, placeholder `"Search course by title or category..."`, leading Search icon grey, trailing Clear × jab text ho, radius 12 | Search hamesha, koi icon/clear nahi, roundedBorder | Condition + icons exact |
| CR3 🟡 | Empty: center text `"No courses created yet. Tap '+ Add Course' to publish one."` ya `"No courses matching '{query}'"` | Icon+`"No courses yet. Tap 'Add Course' to add one."` (search-empty alag nahi) | Text exact dono cases |
| CR4 🟡 | Row card radius 16 padding 12, ek hi row: thumb **60×60** radius 12 (fallback Unsplash image), title 15 bold 1-line, category 12 `#6B7280` Medium (fallback `"General"`), price row, episode chip; right side Edit icon (BrandPrimary) + Delete icon (AccentCoral) — icon-only, koi label/button border nahi (L2690-2805) | Card padding 16, thumb 72×54, subtitle `"{category} • {n} episodes • {views} views"`, neeche alag row me bordered `Edit`/`Delete` label buttons | Row exact: 60×60, subtitle sirf category, icon-only actions right me |
| CR5 🟡 | Badges radius 6, padding 6×2, 11 bold: `"COMING SOON"` bg `#FEF3C7` text `#D97706`; `"FREE COURSE"` bg `#DCFCE7` text `#16A34A`; price `₹{%.0f}` 13 bold BrandPrimary + `"{n}% OFF"` bg `#DCFCE7` text `#16A34A` 10 bold radius 4 | Capsule chips: `COMING SOON` gold, `FREE` (text alag) success, `% OFF` chip | Badge shape/colors/text exact (`FREE COURSE`) |
| CR6 🟡 | Episode chip: AssistChip bg `#ECEBFF`, label `"Episode ({n}) +"` 11 bold BrandPrimary, leading VideoLibrary icon 14; tap → Episodes dialog | Chip missing (episodes sirf form ke andar) | Chip add karo, tap → episodes sheet/dialog |
| CR7 🟡 | Delete: icon tap = turant delete, koi confirmation nahi | confirmationDialog `"Delete Course"` + `"Are you sure you want to delete '{title}'? This action cannot be undone."` | Android parity chahiye to confirmation hatao (safety ke liye rakhna hai to ye jaan-bujh kar diff note karo) |
| CR8 🔴 | Add = AlertDialog title `"Add New Course"`, scrollable form, bottom `Cancel` text-button + confirm button text type ke hisaab se: `"Publish Course"` / `"Publish Free Course"` / `"Publish (Coming Soon)"` (L3726, L4143-4147) | Full sheet, nav title `"Add Course"`, card title `"Add New Course"`, save `"Add Course"`, Cancel toolbar me | Title/confirm text exact; dialog-style presentation (center modal card) |
| CR9 🟡 | Form order: `Course Title` → `"Course Type & Pricing *"` 12 bold + 3 bade selectable boxes icon ke saath: `Free` selected `#10B981`, `Paid` `#6C63FF`, `Coming Soon` `#F59E0B` (selected filled white text/icon, unselected `#F1F5F9`) → `Category` dropdown (ExposedDropdown, COURSE categories) → price row → description… | Segmented picker (koi color/icon nahi), Category text field + chip row | Type selector colored boxes exact; Category dropdown/picker |
| CR10 🟡 | Price block (Paid/Coming Soon): `Selling Price (₹) *` ph `"e.g. 499"` + `% Off (Discount)` ph `"e.g. 50"` side-by-side, `Original Price / MRP (₹)` ph `"e.g. 999"`, phir green preview box: `"Student will see:"` 11 `#166534`, `₹{selling}` 14 bold `#14532D`, original strikethrough, `"{n}% OFF"` white on green badge. Defaults: price `499`, MRP `999`, discount `50` | Fields hain ✓ placeholders ✓, preview box missing, defaults empty | Preview box + defaults exact |
| CR11 🟡 | Baaki fields order: `Description`, `Cover Image URL`, `Course Video / Ep. 1 Link (YouTube or MP4)` ph `"Plays directly inside app without external redirect"`, hint `"💡 You can add unlimited episodes (Episode 1 to 10+) to this course anytime from the Episodes button."`, `Notes Link (PDF / Drive)`, `Course-Specific QR Code URL (Optional)` ph `"Leave empty to use global QR"`, `Course-Specific UPI ID (Optional)` ph `"Leave empty to use global UPI"`, coupons section `"🎟️ Discount Coupon Codes (Optional)"` BrandPrimary 13 bold + `"Create 3 specific coupons: 20% off, 50% off, and 100% free unlock"` 11 grey, 6 coupon fields (labels match, placeholders `"e.g. SAVE20"/"e.g. HALF50"/"e.g. FREE100"`), Notify row `"Notify All Users"` 13 bold + `"Send push notification to all users about this course"` 11 + Switch (default ON jaisa Android state) | Labels/order zyadaatar match ✓ lekin: video placeholder, 💡 hint, QR/UPI placeholders, coupon heading/subtitle/placeholders missing, coupon alag card `"Coupon Codes"`, Notify sirf Edit me toggle `"Notify users about this update"` (Add me hai hi nahi) | Missing text/placeholders add karo, coupon heading exact, Notify row Add+Edit dono me exact text ke saath |
| CR12 🟡 | Edit dialog title `"Edit Course Details"`, confirm `"Save Changes"`, video label `"Course Video / Intro URL"` (Add se alag!), QR label `"Course QR Code URL (Optional)"`, UPI `"Course UPI ID (Optional)"`, Notify subtitle `"Send push notification to all users about this update"` (L4855, L5121-5145, L5221-5266) | Edit title `"Edit Course"`, save `"Save Course"`, labels Add wale hi (`Course Video / Ep. 1 Link…`, `Course-Specific QR…`) | Edit-mode titles/labels exact alag rakho |
| CR13 🔴 | Episodes = alag dialog `"Manage Episodes"` 18 bold: header `"Episodes ({n})"` + button `"Add Episode"`/`"Close Form"` toggle; add form card `"New Episode Details"`: `Episode Title` ph `"e.g. Episode {n+1}: Foundations"`, `Video Link (YouTube or Video URL)` ph `"e.g. https://www.youtube.com/watch?v=..."`, `Duration` ph `"15:30"` + `Notes URL` ph `"PDF / Drive Link"` side-by-side, Free/Paid toggle row `"Free Preview Episode"`/`"Paid Episode (Course Purchase Required)"` + subtitle, button `"Publish Episode to Course"`; search `"Search episode (e.g. 10 or Title)..."` + clear; empty `"No episodes added yet. Tap '+ Add Episode' above."` / `"No episodes found matching '{q}'"`; rows `"Ep. {n}: {title}"`, badge `FREE`/`PAID`, `"Duration: {d}"`/`"Video attached"`, Edit/Delete icons; bottom `"Done"` button (L4503-4803) | Episodes course form ke andar card `"Episodes ({n})"`, har episode ke saare fields khule hue, extra `Description` field + `Episode Number` field, toggle `"Free Preview"`, duration ph `"e.g. 12:30"`, koi search/list-row/Done nahi | Alag Episodes dialog/sheet exact banao (list + add form + search), form ke andar se hatao |
| CR14 🟡 | Edit Episode dialog `"Edit Episode"`: `Episode Number`, `Episode Title`, `Video Link (YouTube or MP4 URL)`, `Duration` ph `"15:30"`, `Notes URL`, toggle `"Free Preview Episode"`/`"Paid Episode (Locked)"` + subtitles (`"Any student can watch without buying course"`/`"Students must purchase course to unlock"`), `Cancel` + `"Save Episode"` (L5273-5403) | Inline edit hi hai, alag dialog nahi | Edit episode sheet exact |

---

## 8. Apps & Software (`AppsSection` + `AddEditAppDialog`) — 12 diffs

| # | Android exact | iOS current | Fix |
|---|---|---|---|
| AP1 🟡 | Header **card** radius 16 padding 16: `"Apps & Software ({n})"` 18 bold + `"Manage APKs, software tools & links"` 12, neeche 2 buttons equal: `+` icon + `"+ App"` BrandPrimary, `+` icon + `"+ Software"` **`#0284C7`** (text me bhi + hai, matlab "+ + App" jaisa dikhta hai), radius 12, padding v10 (L5428-5500) | Header card/subtitle missing; filter segmented upar, phir search, phir buttons `+ App` (plus icon+text) brandPrimary / `+ Software` **brandPurple** | Header card exact, Software button `#0284C7`, order header→search→chips→list |
| AP2 🟡 | Search placeholder `"Search apps by name, tech or description..."`, radius 14, surface bg; search title+description dono me | Placeholder `"Search app or software by title..."` (Analytics wala), sirf title search | Placeholder + search scope exact |
| AP3 🟡 | Category chips horizontal scroll: `ALL` + APP-type categories + apps ki categories, pill radius 20, selected BrandPrimary white bold, unselected white + border `#E2E8F0` (L5510-5560) | Segmented `ALL/APP/SOFTWARE` (category filter hai hi nahi) | Category chips exact; APP/SOFTWARE segmented hatao |
| AP4 🟡 | Empty card: Apps icon 54 `#AAAAAA`, `"No apps in catalog yet"`/`"No matching apps found"` 16 bold, `"Tap 'Add App' above to add your first app or APK package."` 12 | Icon+`"No apps or software yet."` | Text exact dono cases |
| AP5 🟡 | Row card radius 16 padding 16: logo 60×60 radius 14 (fallback BrandPrimary box + Apps icon white 30), title 16 bold + price badge (`FREE` bg `#E8F5E9` text `#2E7D32` / `₹{n}` bg `#EDE9FE` text BrandPrimary, radius 8) + software badge `"💻 Software"` bg `#E0F2FE` text `#0369A1`; meta row: category SemiBold + ` • ` + `"★ {rating}"` bold `#F59E0B` + ` • ` + `"{n} Screenshots"` BrandPrimary; description 13 secondary max 2 lines; divider `#F0F0F0`; footer: `"Download URL ready"` green `#2E7D32` / `"No download URL"` red `#D32F2F` 11sp, right OutlinedButton Edit icon+`"Edit"` radius 10 + **filled AccentCoral button sirf Delete icon** (L5580-5750) | Logo 56, subtitle `"{category} • v{version} • {size} • {downloads} downloads"`, chips `SOFTWARE/APP` + `FREE`/`₹` + `% OFF`, description/rating/screenshots/download-status missing, neeche bordered Edit/Delete label buttons, delete confirmation dialog | Row exact banao; extra version/size/downloads subtitle hatao |
| AP6 🔴 | Add/Edit dialog titles: `"Add New App"` / `"Add New Software"` / `"Edit App"` / `"Edit Software"`, confirm `"Add App"` / `"Update App"` (software par bhi yahi text), `Cancel` (L5811, L6292) | Sheet titles `"Add App"/"Add Software"/"Edit App / Software"`, nav `"Add App"/"Add Software"/"Edit"`, save `"Add"/"Save"` | Titles/confirm exact chaaro cases |
| AP7 🟡 | Form order: `App Title *` ph `"e.g. MrAarif Dev Studio"`, `App Version (e.g. 1.0.0, 2.1.0)` ph `"1.0.0"`, `"Tap to Pick App Category (or type below):"` + category chips (APP cats + `Editing Tools, Photo & Video, Social Media, Productivity, Utilities, Tools`), `Category *` ph `"e.g. Dev Tools, Android Apps, Utilities"`, `App Logo URL` + logo preview, `"Type / Classification *"` 13 bold + 2 FilterChips `"📱 Mobile App (In-App DL)"` / `"💻 Software (External Browser)"`, `"Pricing Type *"` + chips `"Free Download"` / `"Buy / Paid"` | Labels zyadaatar match, lekin placeholders missing (title/category), category hint text missing, chip list sirf existing categories, Type/Pricing segmented picker bina heading ke, logo preview missing | Headings/placeholders/chips exact |
| AP8 🟡 | Paid block: `Selling Price (₹) *` ph `"e.g. 199"`, `% Off (Discount) *` ph `"e.g. 50"`, `Original Price / MRP (₹)` ph `"e.g. 399"`, preview `"Preview: ₹{selling} "` + strikethrough `₹{orig}` + `"{n}% OFF"` badge; `Payment QR Code URL *`, `App UPI ID for Payment *` ph `"e.g. aarifadmin@okaxis or your-upi@upi"`; defaults price `99`, discount `50`, MRP `199`, size `31 MB`, version `1.0.0`, category `Tools`/`Software` | Placeholders/preview/defaults missing; QR/UPI sirf paid me ✓ | Exact add karo |
| AP9 🟡 | Coupons heading `"🎟️ Discount Coupon Codes (Optional)"` + subtitle, placeholders `"e.g. APP20"/"e.g. APP50"/"e.g. FREE100"`, QR preview image; phir download URL field, `App Size (e.g. 24 MB, 35 MB) *` ph `"e.g. 31 MB"`, `Description` ph `"Explain features, changelog, tools included..."`, `"Screenshots (URLs) *"` + `"Provide screenshot URLs showing the app interface:"`, fields `"Screenshot {n} URL"` + remove icon, button `"Add + Screenshot"`, Notify row `"Notify All Users"` + `"Send push notification to all users about this update"` + Switch | Coupon card `"Coupon Codes"` heading alag, placeholders missing, QR preview missing, extra fields `Rating` + `Downloads Count` (Android form me nahi), screenshots card `"Screenshots (max 5)"` + `"Add Screenshot"`, description placeholder missing, Notify sirf Edit me `"Notify users about this update"` | Order/headings/placeholders exact; Rating/Downloads fields hatao; screenshots heading/button exact; Notify Add+Edit dono |
| AP10 ⚪ | Screenshot count limit Android me UI par nahi dikhta (unlimited add) | Max 5 | Limit hatao ya Android jaisa rakho |
| AP11 ⚪ | Delete turant, no confirmation | confirmationDialog `"Delete App"` | CR7 jaisa note |
| AP12 ⚪ | Search field colors: focused border BrandPrimary, container surface | roundedBorder system | Custom field (G12) se theek hoga |

---

## 9. Prompt & Posts — 6 diffs

Android me ye section **WebView HTML** hai (`PromptPostsHtmlScreen`, `file:///android_asset/prompt_posts.html`, `initialMode="admin"`, `showNativeHeader=false`) — native Compose UI hai hi nahi. iOS me native editor banaya gaya hai, isliye pixel-parity possible nahi; neeche ke diffs visible structure ke hain. Coordinator decide kare: HTML asset port karna hai ya native rakhna hai.

| # | Android exact | iOS current | Fix |
|---|---|---|---|
| PP1 🔴 | Poori screen WebView HTML (admin mode), top bar title `"Prompt & Posts (Admin)"` | Native list + form sheets | Parity chahiye to wahi HTML WKWebView me load karo; warna PP2–PP6 se native ko Android ke baaki admin style jaisa rakho |
| PP2 🟡 | Dashboard card se `+ New Post` seedha editor kholta hai (`openPromptPostsForAdmin`) | Quick action sirf section par le jata hai | D3 ke saath fix karo |
| PP3 🟡 | (Analytics card reference) post row: black 42 `">_"` box, `"{date} • {n} content blocks"`, views count | List row: `">_"` bina box, `"{n} blocks • Updated {date}"`, views nahi, Edit/Delete bordered buttons neeche | Row ko Analytics card jaisa karo |
| PP4 🟡 | Search placeholder (Analytics) `"Search prompt posts..."` | Same ✓ lekin search+`+ New Post` ek row me, header/count missing | Header `"{n} posts…"` jaisa kuch Android HTML se confirm karke rakho |
| PP5 ⚪ | Delete confirmation text `"Are you sure you want to delete '{title}'? This action cannot be undone."` | Same text ✓ confirmationDialog me | — |
| PP6 ⚪ | Editor ke field labels HTML me hain (is audit ke scope ke 3 files me nahi) | `Post Title`, `Blocks ({n})`, block types `Header/Text/Copy Text (Prompt)/Image`, `Publish Post`/`Save Post`, nav `New Post`/`Edit Post` | HTML asset se labels verify karke match karo (alag audit chahiye to bolo) |

---

## 10. Categories (`CategoriesSection` L2812-2996) — 8 diffs

| # | Android exact | iOS current | Fix |
|---|---|---|---|
| CT1 🟡 | Create card radius 18 padding 18: `"Create New Category"` 16 bold, `"Choose Category Target:"` 13 SemiBold secondary, 2 pill options radius 12 padding 14×8: `"🎓 Course Category"` selected bg `#EDE9FE` border/text `#7C3AED`, `"📱 App Category"` selected bg `#DCFCE7` border/text `#16A34A`, unselected bg `#F3F4F6` | Segmented picker upar alag, phir card `"Add Category"` | Create card exact ek hi card me |
| CT2 🟡 | Input row: OutlinedTextField placeholder type ke hisaab se `"e.g. Editing, YouTube, Monetization"` / `"e.g. Video Tools, Photo, Utilities"` (label nahi) + Button `"Add"` BrandPrimary radius 12 height 52 | `Category Name` label wala field + `"Add"` borderedProminent | Placeholder-only field exact |
| CT3 🟡 | List header: `"Categories ({filteredCount})"` 16 bold + filter pills `All/Courses/Apps` radius 20 (selected BrandPrimary white, unselected white border `#E2E8F0`) — default `ALL` (dono type ek saath) | Koi header/filter nahi; segmented type hi filter hai, default COURSE only | Header + All/Courses/Apps pills, default All |
| CT4 🟡 | Row card radius 14 padding 16×12: left badge `"🎓 COURSE"` bg `#EDE9FE` text `#6D28D9` / `"📱 APP"` bg `#DCFCE7` text `#16A34A` (10 bold, radius 8, padding 8×4), phir name 15 SemiBold; right sirf Delete icon AccentCoral. Item count nahi dikhta | Name bold + subtitle `"{n} items • {TYPE}"`, right Edit pencil + Delete trash bordered buttons | Row exact: badge+name, edit hatao, count hatao |
| CT5 🟡 | Edit category ka koi UI nahi hai Android me (sirf add+delete) | Edit sheet `"Edit Category"` + `"Save Category"` extra | Hatao (parity) |
| CT6 ⚪ | Empty state koi text nahi (khali list) | `"No categories yet."` icon ke saath | Hatao/minor |
| CT7 ⚪ | Add Category dialog bhi hai code me (`AddCategoryDialog`: title `"Add Category"`, `"Select Category Target:"`, `Category Name` ph `"e.g. Editing, YouTube"`/`"e.g. Photo, Tools"`, `Cancel`+`"Create"`) lekin section se trigger nahi hota (inline form hi use hota hai) | — | iOS me dialog mat banao, inline hi rakho |
| CT8 ⚪ | Delete turant | confirmationDialog `"Delete Category"` | CR7 note |

---

## 11. Banners (`BannersSection` L2997-3067) — 6 diffs

| # | Android exact | iOS current | Fix |
|---|---|---|---|
| B1 🟡 | Header row: `"Home Banner Slides ({n})"` 18 bold + right Button `+` icon + `"Add Banner"` BrandPrimary radius 12 | Full-width `"Add Banner"` button upar, header/count missing | Header row exact |
| B2 🟡 | Row card radius 16 padding 12, ek row: thumb **90×60** radius 10 crop, beech me sirf link text 12 secondary max 2 line (fallback `"No action link"`), right Delete icon coral. Image URL text nahi dikhta, Edit nahi hai | Card me bada 320×140 image, neeche image URL caption2, `"Link: {url}"`, Edit+Delete bordered buttons | Row exact: 90×60, sirf link/fallback, sirf delete |
| B3 🟡 | Empty state nahi (khali list) | `"No banners yet. Tap 'Add Banner' to add one."` | Hatao/minor |
| B4 🟡 | Add dialog `"Add Promotional Banner"`: `Image URL`, `Action Tap Link (Optional)`, `Cancel` + `"Add Banner"` (L4219-4252) | Sheet `"Add Banner"/"Edit Banner"`, preview image extra, save `"Add Banner"/"Save Banner"` | Title exact, preview hatao, edit mode hatao |
| B5 ⚪ | Delete turant | confirmationDialog `"Delete Banner"` | CR7 note |
| B6 ⚪ | List spacing 12, padding 16 | Spacing 12, padding 16 ✓ | — |

---

## 12. Live Stream (`LiveStreamSection` L3068-3156) — 5 diffs

| # | Android exact | iOS current | Fix |
|---|---|---|---|
| L1 🟡 | Ek hi card radius 20 padding 20: header row `"Live Broadcast Controls"` 18 bold left, right `"LIVE NOW"`/`"OFFLINE"` 12 bold (coral/secondary) + Switch (checked thumb AccentCoral, track `#FFCDD2`) | Do cards: pehle status card (dot 14 + `LIVE NOW/OFFLINE` headline + Toggle) + Hinglish explanation text, phir `"Live Session"` card fields | Ek card exact, Hinglish text hatao, switch coral |
| L2 ⚪ | Fields: `Session Title / Topic`, `Meeting Link (Google Meet / Zoom / YouTube)`, `Price (₹0 for Free)` — teeno labels exact match iOS se ✓; price default `"0"` bhara hua | Labels match ✓, price empty + placeholder `"0"` | Price default `0` rakho |
| L3 ⚪ | Button BrandPrimary height 48 radius 12 `"Update Live Broadcast"` bold, card ke andar | Same text, card ke bahar full button | Card ke andar rakho |
| L4 ⚪ | Save par koi success text nahi (toast/viewmodel) | Success banner Hinglish `"Live session ON ho gaya — users ko notification bhej diya."` | Hatao/English toast jaisa |
| L5 ⚪ | Drawer/top title: `Live Stream` / `Live Session Control` ✓ match | Menu me extra `LIVE NOW` chip | G6 se hatao |

---

## 13. Payments (`PaymentsSection` L3157-3324) — 9 diffs

| # | Android exact | iOS current | Fix |
|---|---|---|---|
| P1 🟡 | Header `"Payment Verifications ({totalCount})"` 18 bold; **koi filter/search nahi**, saare payments ek list me (pending pehle jaisa order data se) | Header missing; segmented filter `All/PENDING (n)/APPROVED/REJECTED` default **PENDING** + search `"Search email, item or UTR..."` — default view me approved/rejected dikhte hi nahi | Header exact; filter/search hatao (ya default All rakho) |
| P2 🟡 | Card radius 18 padding 16 elevation 2: title 16 bold + email 12 secondary left, right status badge radius 8 padding 10×4 11 bold: APPROVED bg `#E8F5E9` text AccentSuccess, REJECTED bg `#FFEBEE` text AccentCoral, PENDING bg `#FFF8E1` text `#F57F17`; status text jaisa data me hai waisa | Amount headline + capsule chip right, date-time extra, chip colors success/coral/**gold** alpha bg | Layout/badge exact, date hatao |
| P3 🟡 | Amount alag line: `"Amount: ₹{%.0f}"` 15 bold BrandPrimary | Amount sirf `₹{n}` headline dark right side | Amount line exact |
| P4 🟡 | UTR sub-card bg `#F3F0FF` radius 12 padding 14×10: label `"UTR / UPI TRANSACTION ID"` 10 bold BrandDeepIndigo ls 0.5, value 15 bold BrandPrimary (fallback `"Not Provided"`), right copy icon-button BrandPrimary (sirf jab UTR ho), toast `"UTR Copied to clipboard"` | Ek line `"UTR: {n}"` caption bold (fallback `—`) + `"Copy"` text button hamesha | UTR card exact |
| P5 🟡 | Screenshot: agar URL hai to full-width image height 120 radius 10 crop, tap → dialog `"Payment Proof Screenshot"` image height 350 Fit + `"Close"` button | `"Screenshot"` text button → sheet 340×480 image + UTR text + Close toolbar | Inline 120dp image + tap dialog exact |
| P6 🟡 | Pending actions: 2 equal buttons radius 10: `"Approve Access"` filled **BrandPrimary** 12 bold, `"Reject"` outlined text AccentCoral 12 bold; koi confirmation nahi | Approve filled **accentSuccess green**, Reject bordered destructive, buttons content-width + Spacer (equal nahi), success banner Hinglish | Colors/equal width exact, banner hatao |
| P7 ⚪ | User UPI nahi dikhta | `"User UPI: {id}"` extra line | Hatao |
| P8 ⚪ | Empty: center `"No payment submissions yet."` | Icon+same text | Minor |
| P9 ⚪ | List spacing 14 | Spacing 12 | 14 karo |

---

## 14. Users (iOS-only section) — 2 diffs

| # | Android exact | iOS current | Fix |
|---|---|---|---|
| U1 🔴 | Drawer me Users section hai hi nahi; sirf Dashboard par `Total Users` stat card (tap bhi nahi hota) | Poora section: list search `"Search by user name or email..."`, rows avatar-initial, `"{role} • Quiz points: {n}"`, `ADMIN` chip, detail `"User Detail"`, `"Owned Courses & Apps ({n})"`, `"Grant Access"`, `"Grant Course / App"`, `Revoke`, Hinglish texts | Menu se hatao (G3). Feature rakhna hai to chhupa kar rakho — parity ke liye visible nahi hona chahiye |
| U2 ⚪ | — | Empty `"No users found."`, detail labels English/Hinglish mix | Agar rakho to English karo |

---

## 15. Push Notify (`PushNotifySection` L3325-3435) — 7 diffs

| # | Android exact | iOS current | Fix |
|---|---|---|---|
| N1 🟡 | Ek card radius 20 padding 20: title `"Send Alert & Notifications"` 18 bold | Card title `"Send Notification"` | Title exact |
| N2 🟡 | Audience selector: 2 equal boxes radius 10 padding v10, selected BrandPrimary white bold, unselected `#F0F4F8` secondary bold: `"All Users"` / `"Single User"` | Segmented picker same labels | Box selector exact style |
| N3 ⚪ | Fields: `Target User Email` (sirf Single par), `Notification Message` (minLines 3), `Action Link (Optional)` — labels/order match ✓ | Match ✓ (message editor) | — |
| N4 🟡 | Icon selector nahi hai | Extra `"Icon"` picker `fa-bell/fa-book/fa-mobile/fa-video/fa-unlock/fa-comment/fa-credit-card` | Hatao (default fa-bell backend par rakho) |
| N5 🟡 | Button BrandPrimary height 48 radius 12 `"Send Notification"` bold, hamesha enabled; send ke baad message/link clear | Same text, disabled jab message empty; Hinglish note `"Note: iOS par abhi in-app notification jayega (notifications table). FCM/APNs push alag phase me aayega."` + success `"Notification bhej diya gaya."` | Note/success Hinglish hatao |
| N6 🟡 | Recent notifications list nahi hai | Extra `"Recent Notifications"` card, rows + delete + confirmation `"Delete Notification"`, empty `"No notifications yet."` | Hatao |
| N7 ⚪ | Card radius 20 padding 20 | Radius 16 padding 16 | Section-wise radius (G11) |

---

## 16. Admin Roles (`ManageAdminsSection` L4363-4502) — 7 diffs

| # | Android exact | iOS current | Fix |
|---|---|---|---|
| R1 🟡 | Add card radius 20 padding 20 elevation 2: SupervisorAccount icon BrandPrimary + `"Grant Admin Access"` 18 bold, desc `"Add email IDs that should have administrator rights to manage courses, live streams, and verify payments."` 13 secondary | Card title `"Add Admin"`, icon/desc missing, Hinglish note `"Is email se login karne wale ko Admin panel milega (admin_emails table)."` | Header/desc exact, note hatao |
| R2 🟡 | Field `Admin Email Address` placeholder `"e.g. partner@gmail.com"`, leading People icon BrandPrimary; button height 48 radius 12 BrandPrimary, `+` icon + `"Make Admin"` bold | Placeholder/icon missing, button `"Add Admin Email"` | Exact karo |
| R3 🟡 | List heading (card ke bahar) `"Active Administrators ({n})"` 16 bold; har admin alag card radius 14 padding 16 elevation 1, spacing v5 | Ek card `"Admin Emails ({n})"` ke andar rows + dividers | Heading + alag cards exact |
| R4 🟡 | Row: email 15 bold + primary badge `"Super Admin"` bg `#E8F5E9` text AccentSuccess 10 bold radius 6; subtitle `"Primary Owner"` / `"Full Admin Access"` 12 secondary; non-primary par Delete icon coral (turant revoke) | Email + chip `"PRIMARY"` brandPurple, subtitle `"Added {date}"`, trash bordered button + confirmationDialog `"Remove Admin"` Hinglish message | Badge/subtitle exact, date hatao |
| R5 ⚪ | Empty state nahi | `"No admin emails yet."` | Minor |
| R6 ⚪ | Success toast (viewmodel) | Hinglish banners `"…admin ban gaya."` / `"…admin list se hata diya."` | Hatao/English |
| R7 ⚪ | Primary admin par delete icon nahi ✓ | Same ✓ | — |

---

## 17. Pay Settings (`PaymentSettingsSection` L3436-3692) — 8 diffs

| # | Android exact | iOS current | Fix |
|---|---|---|---|
| S1 🟡 | Card1 radius 20 padding 20: title `"Payment Methods & QR"` 18 bold; `UPI ID (e.g. name@bank)`, `QR Code Image URL`; QR ho to `"QR Preview:"` 12 secondary + image 140×140 radius 12 Fit left-aligned; button height 48 `"Save Payment Info"` | Card title `"Global Payment Info"`, QR preview 200×200 center hamesha (placeholder icon ke saath), Hinglish note `"Ye global UPI/QR un courses/apps par use hota hai…"` | Title/preview/note exact |
| S2 🔴 | Card2 `"⚡ Supabase Backend Connection"` 18 bold + `"Firebase Disconnected • Live Supabase Powered"` 12, right badge `ONLINE` (bg green 20%, text `#4CAF50`) / `SYNCING` (orange), `"Status: {syncStatus}"` 12 BrandPrimary | Poora card missing — `"Coming soon"` card title `"Supabase Connection"` Hinglish message ke saath | Card exact banao (kam se kam UI; backend wiring alag) |
| S3 🔴 | Fields `Supabase Project URL (e.g. https://xyz.supabase.co)`, `Supabase Public Anon Key`; test result text green `#4CAF50`/red `#FF5252` SemiBold | Missing | Add karo |
| S4 🟡 | Buttons row equal height 46 radius 12: outlined `"Test Connection"`/`"Testing..."`, filled BrandPrimary `"Save & Reconnect"` 13 bold; messages `"Testing live connection..."`, `"✅ {msg}"`/`"❌ {msg}"`, `"Configuration saved! Reconnecting..."` | Missing | Add karo |
| S5 🟡 | Full button teal `#00897B` height 46 `"⚡ Push All Catalog to Supabase Now"` bold | Missing | Add karo |
| S6 🟡 | Outlined button height 44 `"📋 View / Copy Supabase SQL Schema Script"` 12 → dialog `"Supabase SQL Schema Script"`, desc `"Copy and run this script in your Supabase SQL Editor to automatically create all tables and policies:"`, black-40% box me green `#81C784` monospace 10sp SQL, buttons `"Copy SQL Script"` + `"Close"`, toast `"SQL Script copied to clipboard!"` | Missing | Add karo |
| S7 ⚪ | Dono cards beech spacing 20 | Spacing 16 | 20 karo |
| S8 ⚪ | Save par toast | Success banner `"Payment settings saved"` | Minor |

---

## 18. Diff count summary

| Section | Diffs |
|---|---:|
| 1. Global / Shell / Navigation | 14 |
| 2. Dashboard Overview | 12 |
| 3. Analytics & Revenue | 16 |
| 4. Homepage Customizer | 11 |
| 5. Messenger | 9 |
| 6. App Controls | 10 |
| 7. Courses (+dialogs/episodes) | 14 |
| 8. Apps & Software (+dialog) | 12 |
| 9. Prompt & Posts | 6 |
| 10. Categories | 8 |
| 11. Banners | 6 |
| 12. Live Stream | 5 |
| 13. Payments | 9 |
| 14. Users (iOS-only) | 2 |
| 15. Push Notify | 7 |
| 16. Admin Roles | 7 |
| 17. Pay Settings | 8 |
| **Total** | **156** |

### Fix priority (coordinator ke liye sujhav)
1. **Pehle shell + Dashboard** (G1–G9, D1–D9): drawer navigation, top bar, welcome, quick buttons, Prompt card, revenue hero, stat cards. User ko sabse zyada yahi dikhta hai.
2. **Phir Analytics header/tabs/charts** (A1–A12) aur **App Controls/Homepage order** (C1, H1–H5).
3. **Phir list rows** (Courses/Apps/Categories/Banners/Payments/Messenger) — icon-only actions, badges, headers/counts.
4. **Phir dialogs ke titles/confirm text + missing placeholders/preview boxes** (CR8–CR14, AP6–AP9).
5. **Aakhir me** Pay Settings Supabase card (S2–S6), Prompt & Posts HTML decision (PP1), Hinglish notes saaf karna, Users section hatana.

### Notes / scope
- Prompt & Posts ka Android UI HTML asset (`prompt_posts.html`) me hai, is audit ke diye gaye 3 Kotlin files me nahi — uske andar ke labels verify nahi kiye gaye.
- Delete-confirmation dialogs iOS me har jagah extra hain (Android: turant delete, sirf Analytics Prompt delete par confirmation hai). Ye safety ke liye achha ho sakta hai, lekin parity diff hai — coordinator decide kare.
- Colors: brand/accent/background hex match karte hain; diff zyadaatar layout, order, text aur component style ka hai, palette ka nahi.
