# MrAarif Store — Android App Analysis (SwiftUI iPhone Version ke liye)

> Source: `~/workspace/mraarif-store-supabase-src/mraarif-store-supabase-for-user-no-login/`
> Native Kotlin + Jetpack Compose (Material3), ~39,300 lines Kotlin. Package `com.example`, applicationId `com.aistudio.applet.mvcgqn`, versionName `7.8.6` (versionCode 22), minSdk 24 / targetSdk 36. App name: **MrAarif Store**.
> Backend: Supabase (PostgREST REST + Auth REST, haath se likha OkHttp client — koi Supabase SDK nahi). Firebase sirf FCM push + kuch legacy Firestore writes ke liye bacha hai.
> Goal: pura app (user side + admin panel) SwiftUI me, same UI, wahi Supabase DB.

---

## 1. App Overview & Navigation

### 1.1 App kya hai
Ek creator-learning + app-store hybrid:
- **Courses** (episodes ke saath video lessons, free/paid, UPI QR payment + manual admin approval)
- **Apps & Software store** (APK/software download, free/paid, coupon codes)
- **Prompt & Posts** (AI prompt posts, copy-prompt blocks)
- **Highlights/Stories** (Instagram-style reel viewer, like/view counts)
- **Daily Creator Quiz** (bilingual EN/HI, points)
- **Live session** banner (admin ON kare to join link)
- **Support chat** user ↔ admin
- **Admin panel** app ke andar hi (alag app nahi) — catalog, payments, notifications, analytics sab manage hota hai.

### 1.2 Entry flow / auth gating (important: "no-login" variant)
- `MainActivity.onCreate` → theme mode (light/dark/system, local store se) → `MainApp`.
- **Koi splash gate nahi hai** entry par. `AppLoadingSplashScreen` composable bana hai (gradient logo box + "MrAarif Store" + spinner) lekin `MainApp` me use nahi hota — app seedha khulta hai.
- `MainApp` sirf ek decision leta hai:
  - `authState == Authenticated && role == ADMIN` → **AdminDashboard**
  - warna (guest ya student) → **StudentScreen**
- **Guest mode default hai**: bina login poora catalog browse/search/watch-free-preview ho sakta hai.
- Login kab maanga jata hai:
  1. **Me (Profile) tab** kholo aur login nahi ho → tab ke andar `AuthScreen` dikhta hai (dismiss = Home par wapas).
  2. **Paid course/app kharidne** ki koshish guest me → fullscreen `AuthScreen` overlay; login ke baad pending purchase auto-resume hota hai (`pendingCourseToBuy/pendingAppToBuy` + discount/coupon QR yaad rakhta hai).
- Session restore: app restart par SharedPreferences se saved uid/email/name/role padh ke seedha Authenticated state (koi token validation call nahi).
- **Device conflict**: login ke baad `users.current_device_id` / `user_sessions` check hota hai; doosri device par login mila to non-dismissible dialog "Your account logged in to another device" (single-device policy).
- Deep link / intent handling hai (`handleIntent` — notification tap, download/install callbacks, prompt post open aadi ke liye). Notification permission Android 13+ par launch par maangi jati hai.
- Video playing ke time screenshot/screen-record block (`FLAG_SECURE`), baaki jagah allowed.

### 1.3 User navigation (StudentScreen, ~10,750 lines)
Single-activity, koi NavController nahi — `studentActiveTab` StateFlow + tab-history stack (back press = pichla tab, phir Home).
Floating **"iOS 27 Liquid Glass" dock** bottom par (glass pill, spring bounce animation), 5 tabs:

| Order | Tab | Label | Material icon | SF Symbol suggestion |
|---|---|---|---|---|
| 1 | HOME | Home | `Home` | `house.fill` |
| 2 | COURSES | Course | `PlayArrow` | `play.fill` |
| 3 | APPS | App | `GridView` | `square.grid.2x2.fill` |
| 4 | SOFTWARE | Software | `Laptop` | `laptopcomputer` |
| 5 | PROFILE | Me | `Person` | `person.fill` |

Overlays/sheets (tab ke upar): course detail, app detail (inside view), payment sheet (course/app alag), notifications sheet, quiz dialog, support chat dialog, prompt posts fullscreen WebView, downloads WebView + downloads history, watch history, highlights reel viewer, update dialog, edit-profile/privacy dialogs, floating mini video player, auth overlay.

### 1.4 Admin access kaise hota hai
- Alag admin login screen **nahi** hai. Wahi `AuthScreen` (Me tab / purchase overlay) se login hota hai.
- `SupabaseAuthManager.isAuthorizedAdminCredentials(email, pass)`:
  1. **Super-admin**: hardcoded email + hardcoded password (plaintext comparison + SHA-256 hash fallback) — ⚠️ secret, section 8 dekho. Match hone par bina Supabase Auth call ke seedha ADMIN session ban jata hai (uid `admin_aarif` type ka).
  2. **Dynamic admins**: `admin_emails` table me jo emails admin ne add kiye hain, unse login karne par bhi ADMIN role milta hai (password check is path me kamzor hai — iOS me isko as-is replicate karne se pehle sochna, section 7/8).
  3. Google login se bhi: email super-admin/dynamic list me ho to ADMIN, warna STUDENT.
- Admin login hote hi poora UI AdminDashboard se badal jata hai; logout par wapas student/guest view. Admin ke liye student view dekhne ka alag switch nahi hai (logout hi rasta hai).

### 1.5 Admin navigation (AdminDashboard, ~6,300 lines + Analytics ~2,000 + Messenger ~520)
Left **drawer/menu** (hamburger) + top bar (section title, theme toggle, logout). 15 sections:

Dashboard · Analytics & Revenue · Homepage Customizer · Messenger · App Controls · Courses · Apps & Software · Prompt & Posts · Categories · Banners · Live Stream · Payments (pending count badge) · Push Notify · Admin Roles · Pay Settings

Back press = Dashboard section par wapas.

---

## 2. User Side Features (complete)

### 2.1 Header (sab tabs par, Profile chhod ke)
- Home par: avatar (tap → Me tab) + greeting/name (20sp bold), search icon (expand hota hai), notification bell with unread badge count.
- Baaki tabs par: back arrow + tab title (Apps/Software/Course/Me, 24sp) + search icon.
- **Global search** expand hone par: placeholder tab ke hisaab se ("Search apps, tools…" / "Search software, PC tools…" / "Search courses & lessons…"). Home search unified hai — Courses, Course Episodes, Apps & Software, Prompts & Posts, Highlights sab me ek saath results, grouped sections with counts, "Watch Now" actions.
- Offline state view jab internet nahi (`isOnline` flow).

### 2.2 Home tab (order exactly yahi hai)
1. **Homepage headline banner** (admin-controlled text, on/off switch): headline + subtitle.
2. **Daily Quiz banner** ("Become a Creator" — title/subtitle/badge/description admin se editable) + Play button → CreatorQuizScreen.
3. **Live Workshop banner** (sirf jab live session ON): "🔴 LIVE WORKSHOP NOW", description, price, Join button (external link).
4. **Highlights/Stories**: horizontal story circles/cards, views + likes badge, "All" → all-highlights dialog; tap → fullscreen reel viewer (swipe, like toggle, view count increment).
5. **Prompt & Posts**: horizontal cards (terminal `>_` icon, copy-prompt count), "All" → fullscreen prompt posts; tap → post open.
6. **Apps**: horizontal app cards, "All" → App tab.
7. **Featured Video** (admin on/off): thumbnail + title/desc, tap par in-app player me play.
8. **Courses**: admin ke chune hue featured courses (comment ke hisaab se exactly 2), "All" → Course tab.
9. **Software**: horizontal software cards, "All" → Software tab.
10. **Footline** (admin-controlled): headline + subtitle.
- Promotions/banner data sync hota hai lekin current Home layout me alag slider section nahi dikhta (admin Banners CRUD maujood hai).

### 2.3 Course tab
- Category chips bar (counts ke saath), search, course cards (banner, title, category, price/original price/discount % OFF, views, episodes count, FREE / COMING SOON badge).
- **Course detail**: banner/cover, title, category, price block (₹ price, strike original, % OFF, "Validity: Lifetime"), views, description (expand/collapse), progress bar (completed/total episodes %), episodes list:
  - Episode search (number ya title), "Load More (+40)" / "Show All" pagination.
  - Har episode: number, title, duration, Free Preview / Locked / Watched state, Mark Done toggle, Play.
  - Prev/Next episode buttons (locked ho to message), notes/materials download link.
  - Buy button ("Buy Full Course: ₹X (Y% OFF)") / "Verification In Review" state / coupon code apply (20/50/100% coupons).
- **Video player** (InAppCourseVideoPlayer, ~4,650 lines, WebView-based): YouTube/Vimeo/Bunny/HLS/MP4/Google Drive/Telegram links support, custom overlay controls, play/pause, seek bar, double-tap ±10s, long-press 2x speed, quality selector, playback speed selector, fullscreen landscape, PiP, floating mini player (app me ghumte hue chhota player), aspect modes, resume position save, watch history record, episode watched mark.

### 2.4 App tab & Software tab (same screen, `isSoftware` filter)
- Category bar, search, grid + compact horizontal cards (logo, title, category, rating ★, downloads count, size, price/Free, discount).
- **App detail (Play Store jaisa)**: logo, title, developer "MrAarif Official", rating + reviews count, downloads, size, age rating (12+/16+), version, price block, screenshots carousel (tap → fullscreen preview, prev/next), About (expand/collapse), Similar Apps, share link (share sheet).
- Actions: **Download** (in-app download progress %, pause/resume/cancel, phir Install/Open/Re-download/Update states), **Pay to Download** (paid), coupon code apply, "Verification Pending" state.

### 2.5 Payment flow (course + app dono)
- Payment sheet: final price (coupon applied ho to discounted), QR code image (course/app-dedicated QR ya coupon QR ya admin global QR), "Save QR" (gallery me save), UPI ID + Copy, **Pay via UPI App** button (UPI deep link `upi://pay?...&am=...&cu=INR`).
- Payment ke baad: UTR / UPI Transaction ID input → "Submit for Verification" → `payments` table me PENDING record. Admin approve kare to course/app unlock.
- Coupon 100% = bina payment direct unlock (record local me version ke saath save hota hai).

### 2.6 Me (Profile) tab
- Guest ho to AuthScreen (section 4.3). Login ho to:
  - Header: "Profile" + top-right Logout.
  - Avatar (photo change — gallery se, local save), name, Edit Name, email, badge: ⭐ PREMIUM STUDENT (koi course owned ho) / 📚 ACTIVE LEARNER.
  - Stats row: My Courses count, Lessons Done (watched count), Downloads count.
  - Creator Quiz Points + Play Quiz.
  - Watch History preview + View All (full history dialog, Play, clear).
  - **My Courses** list (owned courses, episodes count, Watch Now) — empty state text ke saath.
  - **My Apps** list (owned/free apps, Purchased ✓).
  - **Downloads**: saved files count → downloads history (active downloads pause/resume/cancel, saved files install/open/re-download/remove, Web Downloader portal).
  - **Account & Settings**: Theme (☀️ Light / 🌙 Dark / ⚙️ Auto), Support Chat (Direct Admin), Official Support channels (admin ke diye WhatsApp/Telegram type links), Privacy Policy (admin text), Check for Update (version compare, update dialog, APK download+install), footer "Create by MD Aarif".

### 2.7 Notifications
- Bell → sheet: list (icon, message, time-ago, Tap to Open link), Clear All, per-item remove, read/unread tracking (local). Guest ko sirf update-type notifications dikhte hain.
- Push: FCM (section 7) + local scheduled reminders (buyer/non-buyer reminders, learning reminder) Android par.

### 2.8 Creator Quiz
- Bilingual (EN/HI) creator-strategy questions, hardcoded + procedural question bank (`CreatorQuizManager`, ~600 lines).
- Limits: **30/day, 10/hour**; sahi jawab = **10 points**; explanation dikhta hai; countdown auto-next; points profile me judte hain (local store + `users.quiz_points`).

### 2.9 Support Chat
- User ↔ admin direct chat, premium badge, **15-second cooldown** har message ke baad (EN+HI warning text), offline state + retry, messages `support_chats` table me, polling/sync se refresh.

### 2.10 Prompt & Posts (user view)
- Fullscreen WebView (`assets/prompt_posts.html`, ~1,535 lines HTML/JS + CSS) JS bridge ke saath: post list, post detail (header/text/copy-text/image blocks), copy prompt button (clipboard), view count.

### 2.11 Downloads / File Download Manager
- `FileDownloadManagerSection` (~685 lines): koi bhi link paste karo (Google Drive link auto direct-download me convert), queue, progress, open file, clear done. (Component bana hai; main flow me downloads history + WebView downloads portal `assets/downloads.html` use hota hai.)
- App downloads: in-app downloader (progress/pause/resume/cancel), APK install prompt, download history local records.

### 2.12 App update
- `appSettings.latestVersionName/Code` se compare; update dialog (What's New, Download & Install, Later; force update ho to mandatory). iOS par ye App Store/TestFlight link banega.


---

## 3. Admin Panel Features (complete)

Drawer order + har section ka CRUD:

1. **Dashboard** — overview stats cards: Active Courses, Store Apps, Total Users, Verifications (pending payments); quick actions: + Course / + App / + Software / + Story / + New Post; shortcuts Analytics/Courses/Apps/Payments par.
2. **Analytics & Revenue** (`AnalyticsSection.kt`) — 4 sub-tabs: General (daily), Courses, Apps, Prompts.
   - KPI: Total Revenue, App Downloads, Course Revenue, Prompt Views.
   - Daily trends: 7/14/30-day range, Daily Sells graph, Daily Revenue graph, day-wise breakdown table.
   - Per-course / per-app cards: search, revenue, buyers list (copy email/UTR), views/opens/downloads.
   - Prompt posts analytics: views, delete post.
   - Revenue sirf APPROVED payments se ginna jata hai.
3. **Homepage Customizer** — headline/subtitle + show toggle, featured courses select (multi-select, save), quiz banner text (title/subtitle/badge/description), featured video (title/URL/thumbnail/desc + show toggle), support channels add/remove, footline/subtitle + toggle, highlights/stories add/delete, Save All. (Sab `app_settings` JSON me jata hai.)
4. **Messenger** (`AdminMessengerSection.kt`) — user conversations list (search name/email, premium badge, last message), chat thread, "Reply as Admin" — `support_chats` me `is_from_admin=true`.
5. **App Controls** — headline/featured video/footline (Customizer se overlap), **App Update control**: latest version, update download URL, release notes, Force Update toggle, "Save & Broadcast"; downloads portal preview; branding: app name, logo URL, primary support link, privacy policy text.
6. **Courses** — list + search; **Add Course** dialog (title, category, description, price/original/discount, banner/video/notes URL, QR/UPI, coupon 20/50/100 codes + unke QR, coming-soon, notify-users option); **Edit Course**; **Delete**; **Episodes management** dialog (add/edit/delete episode: number, title, description, video URL, duration, notes URL, free preview flag).
7. **Apps & Software** — filter ALL/APP/SOFTWARE, search; **+ App / + Software**; Add/Edit dialog (title, category, logo, up to 5 screenshots, description, free/price/original/discount, QR, download URL, rating, downloads count, UPI, size, version, coupons + QRs, notify option); Delete.
8. **Prompt & Posts** — wahi WebView HTML admin mode me: post create/edit/delete, blocks (header/text/cctext/image) editor. Save `prompt_posts` table me.
9. **Categories** — COURSE/APP type filter, create (name + type), delete, counts.
10. **Banners** — promotions list, Add Banner (image URL + action link), delete.
11. **Live Stream** — status ON/OFF (LIVE NOW/OFFLINE), session title/description, meeting link (Meet/Zoom/YouTube), price, Update.
12. **Payments** — verification list: user email, item, amount, UTR (copy button), screenshot preview, status filter; **Approve Access** (user ko course/app unlock) / **Reject**.
13. **Push Notify** — target: All Users ya Single User (email), message, optional action link, icon; send → `notifications` table + FCM dispatch (Firestore `pending_fcm_notifications` ke through Cloud Function).
14. **Admin Roles** — admin emails list (primary badge), add admin email, remove. `admin_emails` table.
15. **Pay Settings** — global UPI ID + QR image URL (preview), save (`admin_settings`). Isi section me **Supabase connection panel**: status (ONLINE/SYNCING), project URL + anon key edit karke Save & Reconnect, Test Connection, "Push All Catalog to Supabase Now" (local data upsert), SQL schema script view/copy.

Har write pehle local store + StateFlow update karta hai, phir Supabase upsert (offline-first jaisa behaviour); catalog add/update par optional "notify users" broadcast bhi jata hai.

---

## 4. Supabase Backend

### 4.1 Project & keys
- **Project URL** (public): `https://clwelbnwpxkxjngpfuaa.supabase.co`
- **Publishable/anon key** (public, client me hardcoded default; admin Pay Settings se override ho sakta hai, SharedPreferences `supabase_config_prefs` me save):
  `sb_publishable_sSGkdcOEn_ciYV6A54L2kQ_fPQ87Yvn`
- **Storage buckets: koi nahi.** Saari images/videos external URL se aate hain (admin URL paste karta hai). Payment screenshot bhi URL/text field hai, upload nahi hota.
- RLS: schema script har table par RLS enable karke "Allow public all access" policy (USING true / WITH CHECK true) lagata hai — matlab anon key se sab read/write possible hai. iOS app bhi isi model par chalega; security sudharna alag kaam hai (section 8).

### 4.2 REST pattern (`SupabaseClient.kt`, OkHttp, 15s timeouts)
Har request par headers:
```
apikey: <anon key>
Authorization: Bearer <anon key>     ← user access token NAHI bheja jata, hamesha anon key
Accept: application/json
```
Endpoints:
- Read: `GET /rest/v1/<table>?select=*&order=<col>.desc&limit=50` type ke PostgREST queries; filter `?id=eq.global`, `?user_id=eq.<uid>`, `?key=eq.<key>&select=value`.
- Upsert: `POST /rest/v1/<table>` + `Prefer: resolution=merge-duplicates,return=representation`.
- Update: `PATCH /rest/v1/<table>?<filter>` + `Prefer: return=representation`.
- Delete: `DELETE /rest/v1/<table>?<filter>`.
- KV sync: `app_sync_data` table (`key` PK, `value` JSONB) — `saveKv/getKv` helpers maujood hain (fallback document sync ke liye).
- Health check: `GET /auth/v1/settings`.
- Sync model: app start/login par `syncFromSupabase()` saari tables ek-ek karke pull karta hai (courses, store_apps, categories, promotions, notifications limit 50, payments, support_chats, app_settings, admin_settings, live_session, highlights, prompt_posts, user_courses, admin_emails, users count), local cache (SharedPreferences JSON) me save karta hai. **Realtime/websocket nahi hai** — refresh manual/periodic sync se hota hai. iOS me bhi yahi pull-sync rakho (ya Supabase Swift SDK ka PostgREST use karo, behaviour same rahega).

### 4.3 Auth flow (`SupabaseAuthManager.kt` + `AuthScreen.kt`)
AuthScreen: "Login to Continue", Full Name (optional), Email, Password (show/hide), **Continue / Login** ek hi button, Google button, sign-up/login toggle text. Koi OTP screen nahi hai.

- **Unified login**: pehle `POST /auth/v1/token?grant_type=password` {email, password} try hota hai; user na mile to auto-register path (`handleUnifiedLogin`). Admin credentials match ho to Supabase call skip, seedha admin session.
- **Signup**: `POST /auth/v1/signup` {email, password, data:{name}}. Response se `access_token` + `user.id` + `user_metadata.name`. Email confirmation ON ho to verification pending state + **resend**: `POST /auth/v1/resend` {type:"signup", email}. (OTP code entry nahi — email link verification hai.)
- **Google login**: Android device ke Google accounts list se email chuna jata hai (`GoogleAccountHelper`, GET_ACCOUNTS permission) — **koi OAuth token verify nahi hota**, email se hi session ban jata hai, role admin-list se decide hota hai. iOS par Sign in with Google (proper OAuth) ya email-only fallback lagega — behaviour difference note karo.
- **Session storage**: SharedPreferences `admin_master_supabase_auth_prefs`: `user_uid`, `user_email`, `user_name`, `user_role`, `access_token`. Logout = prefs clear. Token refresh nahi hota; REST calls me token use hi nahi hota (anon key chalti hai).
- Login/signup/Google par: `users` table upsert (profile), `user_sessions` upsert + `users.current_device_id` update (single-device), FCM token sync, joined-timestamp local save.
- Name update: local + `users` PATCH.

### 4.4 Tables (kul 17 referenced)
Schema script (`SupabaseConfig.SQL_SCHEMA_SCRIPT`) 15 tables banata hai; `users` aur `user_sessions` code me use hote hain lekin script me **nahi** hain (live DB me pehle se bane honge — iOS se pehle live schema verify karna).

| # | Table | Kaam | Important columns |
|---|---|---|---|
| 1 | `courses` | Course catalog | id TEXT PK, title, category_id, category_name, description, price, original_price, discount_percent, banner_url, video_url, notes_url, qr_url, upi_id, **episodes JSONB** (array of episode objects, camelCase keys: id, episodeNumber, title, description, videoUrl, duration, notesUrl, isFree), views_count, coupon20/50/100, coupon20_qr/50_qr/100_qr, is_coming_soon, created_at, updated_at |
| 2 | `store_apps` | Apps + software | id PK, title, category, logo, **screenshots JSONB** (string array, max 5), description, is_free, price, original_price, discount_percent, qr_code_url, download_url, rating TEXT, downloads_count TEXT, timestamp, upi_id, size TEXT, opens_count, coupon20/50/100, coupon20_qr/50_qr/100_qr, version, is_software, updated_at |
| 3 | `categories` | Course/app categories | id PK, name, type (`COURSE`/`APP`) |
| 4 | `promotions` | Banner slides | id PK, img, link |
| 5 | `notifications` | In-app + push alerts | id PK, target_type (`ALL`/`SINGLE`), target_email, target_user_id, message, link, timestamp, icon (default `fa-bell`), created_at |
| 6 | `payments` | UPI payment proofs | id PK, user_id, user_email, course_id (app ke liye bhi yahi field, title me `[APP]` prefix type ka convention), course_title, amount, screenshot, transaction_id (UTR), status (`PENDING`/`APPROVED`/`REJECTED`), timestamp, user_upi_id, created_at |
| 7 | `support_chats` | User↔admin chat | id PK, sender_uid, sender_name, sender_email, recipient_uid (`admin` ya user uid), message, is_from_admin, is_user_premium, timestamp |
| 8 | `user_courses` | Owned courses | user_id, course_id, unlocked_at, PK(user_id, course_id) |
| 9 | `app_settings` | Global settings (single row) | id PK default `global`, **data JSONB** (poora AppSettings object camelCase keys me), updated_at |
| 10 | `admin_settings` | Global payment info | id PK `global`, upi, qr, updated_at |
| 11 | `highlights` | Stories/reels | id PK, title, media_url, thumbnail_url, is_video, views_count, likes_count, timestamp |
| 12 | `live_session` | Live workshop (single row) | id PK `global`, description, link, price, status (`ON`/`OFF`) |
| 13 | `prompt_posts` | Prompt posts | id PK, title, created_at BIGINT, updated_at BIGINT, **blocks JSONB** [{id, type: header/text/cctext/image, content}] |
| 14 | `admin_emails` | Dynamic admins | email PK, added_at, is_primary |
| 15 | `app_sync_data` | KV fallback sync | key PK, value JSONB, updated_at |
| 16 | `users` | User profiles (script me nahi) | id, email, name, role, quiz_points, current_device_id (+ FCM token fields notification helper se) |
| 17 | `user_sessions` | Single-device tracking (script me nahi) | user_id, email, current_device_id, updated_at (epoch millis) |

Notes:
- IDs client-generated TEXT hain (UUID/timestamp type), DB auto-increment nahi.
- Timestamps zyada tar epoch-millis BIGINT; kuch tables me TIMESTAMPTZ bhi hai — Swift me dono handle karo (flexible decoder).
- JSONB ke andar ke keys camelCase hain (episodes, app_settings.data, blocks), table columns snake_case — CodingKeys alag-alag lagenge.
- Owned **apps** ke liye alag table nahi: approved payments + coupon-100 local records se derive hota hai. Owned courses = `user_courses` + approved payments dono se recalculate hota hai.
- Total users count `users` table se aata hai.

### 4.5 Local storage (iOS me UserDefaults/CoreData equivalent)
`LocalStore` — SharedPreferences `app_local_store`, JSON strings me: courses/categories/promotions/apps/highlights/promptPosts/payments/notifications cache, app/admin settings, live session, admin emails, owned courses per user, coupon100 unlocks, support chats, watch history, watched episodes, playback positions, quiz points/answered/daily-hourly counts, avatar, theme mode, read/cleared notification ids, liked highlights, view/open/download counters, downloaded files records, FCM token, device student-id, joined timestamps, reminder throttling counters.
SwiftUI me: catalog cache ke liye file/JSON ya SwiftData; chhoti state UserDefaults; session Keychain (Android se behtar).


---

## 5. Theme / UI (SwiftUI me same UI ke liye exact values)

### 5.1 Fonts & shape
- Font: system default (Compose `FontFamily.Default` ≈ Roboto; iOS par SF Pro). Koi custom font nahi. Body 16sp/24 line-height/0.5 letter-spacing; headings bold/ExtraBold, sizes zyada tar 13–24sp.
- Corner radius: cards ~22dp (liquid glass card), logo box 22dp, search pill 24dp, chips/pills full-round (50), dock full pill.
- Style: "iOS 27 Liquid Glass" — frosted translucent surfaces, gradient borders, radial color glows background me (indigo/violet/pink halke alpha), spring bounce tab animation. SwiftUI me `.ultraThinMaterial` + gradient stroke se bahut close aayega.

### 5.2 Brand & accent colors
| Naam | Hex |
|---|---|
| BrandPrimary | `#6C63FF` |
| BrandPurple | `#8A2BE2` |
| BrandDeepIndigo | `#4B0082` |
| BrandDarkSidebar | `#1A1A2E` |
| AccentCoral | `#FF6B6B` (dark variant `#EE5D5D`) |
| AccentSuccess | `#00B894` |
| AccentGold | `#FFD166` |
| Selected tab violet (dock) | `#7C3AED` |

Liquid glass tokens: LiquidPrimary `#6366F1`, LiquidViolet `#7C3AED`, LiquidMagenta `#D946EF`, LiquidRose `#F43F5E`, LiquidCyan `#06B6D4`, LiquidGreen `#10B981`, LiquidAmber `#F59E0B`.
Pill gradient (horizontal): `#6366F1 → #8B5CF6 → #D946EF → #EC4899`.
Splash/logo gradient: BrandPurple `#8A2BE2 →` BrandPrimary `#6C63FF`, white School icon 44dp, box 80dp radius 22dp.

### 5.3 Light / Dark (dono full supported; mode: Light/Dark/Auto-system, user toggle Profile + Admin me)
`AppColors` (asli UI yahi use karta hai; alpha wale hex ARGB hain):

| Token | Light | Dark |
|---|---|---|
| background | `#F6F8FD` | `#090A14` |
| surface | `#F7FFFFFF` (97% white) | `#D014162B` |
| surfaceElevated | `#FFFFFF` | `#E01E2038` |
| surfaceVariant | `#EFF2F8` | `#232542` |
| textPrimary | `#1E272E` | `#F8F9FA` |
| textSecondary | `#57606F` | `#A4B0BE` |
| textMuted | `#8F9BB3` | `#718093` |
| border / cardBorder | `#256366F1` (15% indigo) | `#35818CF8` (21%) |
| chipBg | `#90F1F3F9` | `#80222442` |
| divider | `#206366F1` | `#25818CF8` |
| headerBg | `#F0FFFFFF` | `#E0101222` |
| bottomNavBg | `#EBFFFFFF` | `#D40C0E1A` |
| liquidGlassSurface | `#EEFFFFFF` | `#C014162B` |
| liquidGlassBorder | `#306366F1` | `#40818CF8` |
| dock frost | `#99FFFFFF` (60% white) | `#99121528` |
| dock unselected icon | `#64748B` | `#94A3B8` |

Purane tokens (`Color.kt`, kuch jagah use hote hain): BackgroundLight light `#F4F7FC`/dark `#0F0F1A`; CardBackground `#FFFFFF`/`#1E1E2F`; TextMain `#1E293B`/`#F1F5F9`; TextSecondary `#64748B`/`#94A3B8`; BorderLight `#EFF0F6`/`#2D2D44`.
Material scheme — Light: primary `#6C63FF`, secondary `#8A2BE2`, tertiary `#FF6B6B`, background `#F6F8FB`, surfaceVariant `#F1F3F9`, outline `#E5E7EB`. Dark: primary `#8178FF`, secondary `#A755F7`, tertiary `#FFD166`, background `#0F0F1A`, surface `#1A1A2E`, surfaceVariant `#26263F`, outline `#2D2D46`.

### 5.4 Header & dock design
- Header: translucent `headerBg`, avatar 38dp circle, greeting 20sp bold, icon buttons 42dp circle (search/bell 24dp icon, badge 9sp), tab title 24sp bold, search field pill radius 24dp.
- Dock: bottom se 2dp, sides 10dp margin, frosted glass pill, selected item violet `#7C3AED` icon+label with soft white glow pill, unselected slate; press par shrink-bounce spring. Labels: Home / Course / App / Software / Me.
- Admin: drawer menu (dark sidebar tone `#1A1A2E` family), "Admin Master / Control Center • Master Admin" header, menu icons Material (Dashboard=`AdminPanelSettings`, Analytics=`TrendingUp`, Homepage=`DashboardCustomize`, Messenger=`Email`, App Controls=`PhoneAndroid`, Courses=`Book`, Apps=`Apps`, Prompt=`Description`, Categories=`Category`, Banners=`Image`, Live=`Videocam`, Payments=`CreditCard`, Notify=`Notifications`, Admin Roles=`SupervisorAccount`, Settings=`Settings`), top bar section title + theme toggle (sun `#FFD166`/moon `#A5B4FC` custom icons) + logout.

---

## 6. Models (Swift Codable ke liye — `Models.kt`, 331 lines)

Sab fields ke defaults hain; Swift me sab optional/default ke saath decode karo (DB se null/missing aa sakta hai). Type mapping: String→String, Int→Int, Long→Int64, Double→Double, Boolean→Bool.

- **CourseEpisode**: id, episodeNumber:Int, title, description, videoUrl, duration, notesUrl, isFree:Bool. (JSONB camelCase as-is.)
- **Course**: id, title, categoryId, categoryName, description, price:Double, originalPrice:Double, discountPercent:Int, bannerUrl, videoUrl, notesUrl, qrUrl, upiId, episodes:[CourseEpisode], viewsCount:Int64, coupon20, coupon50, coupon100, coupon20Qr, coupon50Qr, coupon100Qr, isComingSoon:Bool. Computed: isFree (price≤0 && !comingSoon), effectiveDiscountPercent, effectiveOriginalPrice, effectiveVideoUrl.
- **StoreApp**: id, title, category (default "Tools"), logo, screenshots:[String], description, isFree:Bool, price, originalPrice, discountPercent, qrCodeUrl, downloadUrl, rating:String ("4.9"), downloadsCount:String ("10K+"), timestamp:Int64, upiId, size:String ("25 MB"), opensCount:Int64, coupon20/50/100, coupon20Qr/50Qr/100Qr, version:String, isSoftware:Bool. Computed discount/original price Course jaisa.
- **Category**: id, name, type ("COURSE"/"APP").
- **Promotion**: id, img, link.
- **LiveSession**: description, link, price:Double, status ("ON"/"OFF"); isLive computed.
- **PaymentRecord**: id, userId, userEmail, courseId, courseTitle, amount:Double, screenshot, transactionId, status (PENDING/APPROVED/REJECTED), timestamp:Int64, userUpiId.
- **AppNotification**: id, targetType (ALL/SINGLE), targetEmail, targetUserId, message, link, timestamp:Int64, icon ("fa-bell").
- **AppSettings** (app_settings.data JSONB, camelCase): appName ("Admin Master" default), appLogo, supportLink, policyText, featuredVideoUrl/Title/Thumbnail/Desc, homepageHeadline/Subtitle, showHomepageHeadline:Bool, showFeaturedVideo:Bool, latestVersionName, latestVersionCode:Int, updateDownloadUrl, updateReleaseNotes, isUpdateForce:Bool, quizTitle/Subtitle/Description/Badge, featuredCourseIds:[String], supportLinks:[SupportLink{id,title,url}], homepageFootline/FootSubtitle, showHomepageFootline:Bool.
- **AdminSettings**: upi, qr.
- **HighlightItem**: id, title, mediaUrl, thumbnailUrl, isVideo:Bool, viewsCount:Int64, likesCount:Int64, timestamp:Int64.
- **PromptPost**: id, title, createdAt:Int64, updatedAt:Int64, blocks:[PromptPostBlock{id, type(header/text/cctext/image), content}].
- **SupportChatMessage**: id, senderUid, senderName, senderEmail, recipientUid, message, isFromAdmin:Bool, isUserPremium:Bool, timestamp:Int64.
- **AppUser**: uid, email, name, role ("student"/"admin"), courses:[String:Bool], quizPoints:Int. isAdmin computed.
- **AdminRoleRecord**: email, addedAt:Int64, isPrimary:Bool.
- **CreatorQuizQuestion**: id, questionEn, questionHi, optionsEn:[String], optionsHi:[String], correctOptionIndex:Int, explanationEn, explanationHi. (Local bank, DB me nahi.)
- **WatchHistoryItem** (local): id, courseId, courseTitle, episodeId, episodeTitle, thumbnailUrl, videoUrl, durationText, watchedTimestamp:Int64.
- **DownloadedFileRecord / AppDownloadProgress / DownloadQueueItem** (local): download state ke liye (id, appId, name/title, url, filePath, sizeBytes, isApk, status, progressPercent aadi).
- **Coupon100UnlockRecord** (local): userId, itemId, itemVersion, appLatestVersion, buildVersion, timestamp.
- Enums: UserRole{ADMIN, STUDENT}, PortalMode{ADMIN, STUDENT}, StudentTab{5}, AdminTab{15}, AuthState{Idle, Loading, Authenticated(user, role), Error(message)}.

---

## 7. iOS Phase-1 me Mushkil / Baad Wale Features

| Feature | Android me kaise hai | iOS dikkat / phase-1 plan |
|---|---|---|
| **FCM push notifications** | Firebase Messaging + Firestore `pending_fcm_notifications` → Cloud Function (`functions/index.js`) broadcast; boot/network receiver, keep-alive service, exact-alarm local reminders | iOS par APNs chahiye: Apple Developer account, push entitlement, FCM iOS setup ya seedha APNs; background keep-alive/exact alarm iOS me allowed nahi. Phase-1: in-app notifications list (DB se) rakho, push phase-2. |
| **APK download + install** | In-app downloader, REQUEST_INSTALL_PACKAGES, install prompt, update APK self-install | iOS par sideload/install impossible (App Store policy). App/Software download = external link open karna padega; "Install/Open/Update" states hatenge. Self-update dialog → App Store/TestFlight link. Ye sabse bada behaviour difference hai. |
| **Video player advanced** | WebView JS-bridge player: YouTube/Vimeo/Bunny/HLS/MP4/Drive/Telegram, quality/speed selector, double-tap seek, 2x long-press, PiP, floating mini player, fullscreen landscape, screenshot block | WKWebView se YouTube/MP4/HLS chalega, lekin quality selector/JS bridge har source par bharosemand nahi; PiP sirf AVPlayer/native ya kuch WebView cases me; floating in-app mini player SwiftUI overlay se possible hai; screenshot block iOS me nahi hota (sirf detect). Phase-1: WKWebView player + basic controls + resume/history; PiP/floating phase-2. |
| **Google login** | Device accounts se email pick, bina OAuth verify | iOS par proper Google Sign-In SDK + OAuth client chahiye, ya Sign in with Apple / sirf email login phase-1. Email-match se admin role milna security risk hai — iOS me replicate mat karo bina soche. |
| **UPI payment** | UPI deep link se payment apps khulte hain, QR save-to-gallery | iOS par UPI apps ke URL schemes limited hain; QR dikhana + UPI ID copy + UTR submit phase-1 me chalega, "Pay via UPI App" best-effort. |
| **File Download Manager** | Koi bhi link → Downloads folder me save, open/install | iOS sandbox: app ke Documents me save + share sheet / Files app export; APK open nahi hoga. Phase-1 me sirf notes/PDF type files. |
| **Prompt Posts HTML** | `assets/prompt_posts.html` (1,535 lines) + JS bridge (copy, save, mode) | WKWebView me wahi HTML reuse ho sakta hai, bridge `WKScriptMessageHandler` se dobara likhna padega. Ya native SwiftUI list/detail — zyada saaf, lekin admin editor bhi native banana padega. Phase-1: WKWebView reuse tez padega. |
| **Downloads WebView portal** | `assets/downloads.html` + AndroidDownloader bridge | Bridge iOS me nahi; phase-1 skip ya native downloads list. |
| **Support chat realtime** | Polling sync (Realtime nahi hai) | iOS me bhi polling chalega; chaaho to Supabase Realtime Swift SDK se behtar. Cooldown/premium logic as-is port hoga. |
| **Quiz** | Local question bank + limits + points | Port aasan hai (data + logic), sirf UI banana hai — phase-1 me ho sakta hai. |
| **Highlights reel viewer** | Fullscreen swipe video/photo, like/view | SwiftUI TabView paging + AVPlayer/WKWebView; phase-1 basic version possible. |
| **Device conflict / single-device** | `users.current_device_id` check | iOS par vendor UUID (identifierForVendor) se same logic chalega. |
| **Admin Supabase config edit** | URL/anon key badal ke reconnect, SQL script copy, push-all-catalog | iOS me bhi possible hai lekin App Store review me ajeeb lag sakta hai; phase-1 me chhupa/skip karna behtar. |
| **Background sync/reminders** | WorkManager, boot receiver, foreground service | iOS background modes limited; BGAppRefreshTask best-effort. Phase-1 skip. |

Phase-1 scope suggestion: guest browse (Home/Course/App/Software), search, course/app detail, email auth + admin role, payment sheet (QR/UPI copy/UTR), owned courses/apps, profile, notifications list, support chat (polling), quiz, highlights basic, prompt posts (WKWebView), poora admin panel CRUD + analytics (charts Swift Charts se). Push, PiP/floating player, downloads manager phase-2.

---

## 8. Secrets / Security Flags (values copy NAHI ki gayi hain)

- ⚠️ **Hardcoded super-admin email + password (plaintext)** — `data/supabase/SupabaseAuthManager.kt` lines ~83–88 (comparison), aur unke SHA-256 hashes lines 39–40. iOS app me ye as-is mat daalo; admin auth ko Supabase Auth + `admin_emails`/`users.role` par le jana chahiye, warna IPA se password nikal aayega. Password badalna bhi zaroori hai kyunki Android APK/source me maujood hai.
- ⚠️ Primary admin email hardcoded — `data/supabase/SupabaseDbManager.kt` line ~110 (default AdminRoleRecord).
- ⚠️ Firebase web config (apiKey aadi) — `app/src/main/assets/index.html` line ~15. Firebase apiKey aam taur par public hota hai, lekin flag kar diya hai.
- ✅ **service_role key / sb_secret / private key: poore source me kahin nahi mili.** Sirf publishable anon key hai (section 4.1, public hai).
- ⚠️ RLS policies "public all access" hain — anon key se koi bhi payments/users/support_chats padh/likh sakta hai. iOS launch se pehle RLS tight karna (kam se kam payments/support/users par) strongly recommended hai, lekin usse Android app ka current behaviour (anon key se sab) toot sakta hai — dono apps saath plan karke badlo.
- ⚠️ Google login bina token verification ke email se session deta hai, aur dynamic-admin email se login par role ADMIN milta hai — iOS me proper OAuth + server-side role check rakho.
