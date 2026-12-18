# MrAarif Store — UI Token Audit (Android original vs iOS SwiftUI)

Date: 2026-12-19 IST. Read-only audit. Values exact copied from source/APK — guess nahi.
Android hex format `0xAARRGGBB` (alpha pehle). iOS `Theme.swift` me sirf `0xRRGGBB` hai, alpha hamesha 1.0 (yehi sabse bada systematic diff hai, §3.1).

Sources:
- APK: `~/workspace/browser_downloads/sess-4287123040/browser-download-20261218T185131.641774197Z-1-MrAarif_Store.apk` (21 MB)
- Android: `~/workspace/mraarif-store-supabase-src/mraarif-store-supabase-for-user-no-login/` — `ui/theme/{Color,LiquidGlass,Theme,Type}.kt`, `res/values/*`; usage counts poore `app/src/main/java` (35 .kt files, 39,177 lines) se grep karke.
- iOS: `~/workspace/mraarif-store-ios/MrAarifStore/Theme.swift` (70 lines); supplementary usage grep poore iOS tree (11,548 lines Swift) se.

---

## 1. APK inspection

Tooling limit (saaf): is machine par `aapt`/`aapt2`/`apkanalyzer`/`apktool`/`jadx` **nahi hai** (sirf `unzip` + `strings`). Isliye `AndroidManifest.xml` (binary AXML, 28,324 bytes) aur `resources.arsc` (583,128 bytes) ka proper parse nahi hua — neeche jo hai wo `unzip -l`, `strings -e l` (UTF-16) / `strings` (UTF-8 pool), aur MD5 hash-matching se verified hai. Binary XML ke attribute values (versionCode/minSdk/targetSdk as integers, icon resource ID) is method se **confirm nahi** hue; wo values source `build.gradle.kts` se di gayi hain aur APK strings se cross-match karti hain jahan mumkin tha.

| Item | APK se verified | Source se |
|---|---|---|
| Files in APK | 359 entries, uncompressed total 67,217,799 bytes | — |
| Package | `com.aistudio.applet.mvcgqn` (manifest string pool) | `applicationId = "com.aistudio.applet.mvcgqn"` |
| App label | `MrAarif Store` (resources.arsc UTF-8 string pool) | `strings.xml`: `app_name = MrAarif Store` |
| versionName | `7.8.6` (manifest string pool) | `versionName = "7.8.6"`, `versionCode = 22` (APK me integer confirm nahi) |
| min/target/compile SDK | integer attrs parse nahi hue | minSdk 24, targetSdk 36, compileSdk 36 (minorApiLevel 1) |
| Main activity / app class | `com.example.MainActivity`, `com.example.MyApplication` (manifest strings) | same |
| AGP | `META-INF/com/android/build/gradle/app-metadata.properties`: `androidGradlePluginVersion=9.4.1`, `appMetadataVersion=1.1` | — |
| Dex | `classes.dex` 31,687,632 + `classes2.dex` 11,015,436 + `classes3.dex` 8,628,364 + `classes4.dex` 7,795,444 + `classes5.dex` 5,638,360 bytes | — |
| Native libs | `lib/{arm64-v8a,armeabi-v7a,x86,x86_64}/libandroidx.graphics.path.so`, `libdatastore_shared_counter.so` (8 files) | — |
| Resource shrinking | `res/` ke 134 entries ke naam obfuscated/short hain (`res/b7.png`, `res/-8.xml`…) — original resource naam APK se nahi milte | — |
| Theme (window) | parse nahi hua | `themes.xml`: `Theme.MyApplication` parent `android:Theme.DeviceDefault.NoActionBar`, `android:windowBackground = @android:color/black` (splash/first frame black) |

### 1.1 Assets (APK `assets/`, 7 entries)
| File | Bytes |
|---|---|
| `assets/index.html` | 30,285 |
| `assets/downloads.html` | 23,719 |
| `assets/prompt_posts.html` | 66,808 |
| `assets/prompt_posts.css` | 20,047 |
| `assets/firebase-messaging-sw.js` | 1,509 |
| `assets/dexopt/baseline.prof` | 11,021 |
| `assets/dexopt/baseline.profm` | 445 |

Note: ye HTML/CSS assets WebView screens ke hain — inke andar ke colors is audit me nahi nikale gaye (scope theme tokens tha); agar Prompt Posts/Downloads screen same-to-same chahiye to `prompt_posts.css` alag se audit karna hoga.

### 1.2 App icon — MD5 exact match (APK res ↔ source res)
| Source | APK entry | Size |
|---|---|---|
| `res/drawable/ic_app_icon.png` (512×512) | `res/b7.png` (433,767 B) | exact hash match |
| `res/drawable/ic_google_logo.png` | `res/hy.png` (13,399 B) | exact |
| `mipmap-mdpi/ic_launcher.png` (48×48) | `res/9w.png` | exact |
| `mipmap-mdpi/ic_launcher_round.png` | `res/zR.png` | exact |
| `mipmap-hdpi/ic_launcher.png` (72×72) | `res/yn.png` | exact |
| `mipmap-hdpi/ic_launcher_round.png` | `res/8c.png` | exact |
| `mipmap-xhdpi/ic_launcher.png` (96×96) | `res/FS.png` | exact |
| `mipmap-xhdpi/ic_launcher_round.png` | `res/wb.png` | exact |
| `mipmap-xxhdpi/ic_launcher.png` (144×144) | `res/RJ.png` | exact |
| `mipmap-xxhdpi/ic_launcher_round.png` | `res/fO.png` | exact |
| `mipmap-xxxhdpi/ic_launcher.png` (192×192) | `res/o-.png` (76,493 B) | exact |
| `mipmap-xxxhdpi/ic_launcher_round.png` | `res/Gc.png` (67,361 B) | exact |

Adaptive icon: `ic_launcher_background.xml` = solid `#000E23` (108dp vector); `ic_launcher_foreground.xml` = `ic_app_icon` 72dp centered layer. iOS icon ke liye source-of-truth `ic_app_icon.png` 512×512 hai, background `#000E23`.

### 1.3 resources.arsc strings
UTF-8 pool se app-specific sirf `MrAarif Store` mila; baaki strings library defaults hain (Material/Google Play services: "Sign in", "Search", "Install", "Update", "Bottom Sheet", date-picker labels aadi). Compose UI ke saare colors/dimens code me hain, `resources.arsc` me nahi — isliye token source code hi hai. `res/values/colors.xml` sirf template defaults hain (`purple_200 #FFBB86FC`, `purple_500 #FF6200EE`, `purple_700 #FF3700B3`, `teal_200 #FF03DAC5`, `teal_700 #FF018786`, black, white) — UI me use nahi hote lagte (Compose colors hardcoded hain).

**Conclusion:** APK aur diya gaya Android source same app/version hai (package + versionName + label + icon hashes match). Source tokens ko APK ka truth mana ja sakta hai.

---

## 2. Android exact design tokens

⚠️ Android me **teen parallel token systems** hain jo aapas me conflict karte hain. iOS ne teeno ko mix karke uthaya hai — yehi confusion ki jad hai:
1. `Color.kt` adaptive vals (`BackgroundLight`, `TextMain`, …)
2. `Theme.kt` `AppColors` object (asli kaam ka system: `surface` 111 uses, `textPrimary` 97, `border` 17, `background` 17)
3. `Theme.kt` Material3 `LightColorScheme`/`DarkColorScheme` (Material components ke defaults)
Plus `LiquidGlass.kt` ke `IOS27LiquidTokens`. Usage counts (theme files ke bahar): `BrandPrimary` 252, `TextMain` 155, `AppColors.surface` 111, `AppColors.textPrimary` 97, `AppColors.textSecondary` 62, `AccentCoral` 26, `AppColors.background` 17, `AppColors.border` 17, `AccentSuccess` 16, `BrandPurple` 12, `BorderLight` 2, `AppColors.headerBg` 2, `AppColors.chipBg` 1; `surfaceElevated/surfaceVariant/textMuted/divider/bottomNavBg/cardBorder/liquidGlassSurface/liquidGlassBorder/BackgroundLight/CardBackgroundLight/AccentGold` = **0 uses** (defined but dead).

### 2.1 Brand + accents (`Color.kt`, mode-independent)
| Token | Hex |
|---|---|
| BrandPrimary | `0xFF6C63FF` |
| BrandPurple | `0xFF8A2BE2` |
| BrandDeepIndigo | `0xFF4B0082` |
| BrandDarkSidebar | `0xFF1A1A2E` |
| AccentCoral | `0xFFFF6B6B` |
| AccentCoralDark | `0xFFEE5D5D` |
| AccentSuccess | `0xFF00B894` |
| AccentGold | `0xFFFFD166` (0 uses; sirf DarkColorScheme tertiary + sun icon stroke) |

### 2.2 `AppColors` (`Theme.kt`) — primary system, alpha sahit
| Token | Light | Dark | Alpha light/dark |
|---|---|---|---|
| background | `0xFFF6F8FD` | `0xFF090A14` | 100% / 100% |
| surface | `0xF7FFFFFF` | `0xD014162B` | 96.9% / 81.6% |
| surfaceElevated | `Color.White` (`0xFFFFFFFF`) | `0xE01E2038` | 100% / 87.8% |
| surfaceVariant | `0xFFEFF2F8` | `0xFF232542` | 100% / 100% |
| textPrimary | `0xFF1E272E` | `0xFFF8F9FA` | 100% |
| textSecondary | `0xFF57606F` | `0xFFA4B0BE` | 100% |
| textMuted | `0xFF8F9BB3` | `0xFF718093` | 100% |
| border | `0x256366F1` | `0x35818CF8` | 14.5% / 20.8% (indigo tint, grey nahi) |
| chipBg | `0x90F1F3F9` | `0x80222442` | 56.5% / 50.2% |
| divider | `0x206366F1` | `0x25818CF8` | 12.5% / 14.5% |
| headerBg | `0xF0FFFFFF` | `0xE0101222` | 94.1% / 87.8% |
| bottomNavBg | `0xEBFFFFFF` | `0xD40C0E1A` | 92.2% / 83.1% (dead token — asal dock §2.6) |
| cardBorder | `0x256366F1` | `0x35818CF8` | = border |
| liquidGlassSurface | `0xEEFFFFFF` | `0xC014162B` | 93.3% / 75.3% |
| liquidGlassBorder | `0x306366F1` | `0x40818CF8` | 18.8% / 25.1% |

Screen header asal me `StudentScreen.kt:528-529` ke local colors use karta hai, `headerBg` nahi: header80 = light `0xCCFFFFFF` (80%) / dark `0xCC0E1022`; header40 = light `0x66FFFFFF` (40%) / dark `0x660E1022`; vertical gradient header80→header40 + sheen `0x35FFFFFF → 0x0AFFFFFF → Transparent` (startY 0).

### 2.3 `Color.kt` adaptive vals (doosra system — `TextMain` 155 uses, baaki lagbhag dead)
| Token | Light | Dark |
|---|---|---|
| BackgroundLight | `0xFFF4F7FC` | `0xFF0F0F1A` |
| CardBackgroundLight | `0xFFFFFFFF` | `0xFF1E1E2F` |
| TextMain | `0xFF1E293B` | `0xFFF1F5F9` |
| TextSecondary | `0xFF64748B` | `0xFF94A3B8` |
| TextMuted | `0xFF94A3B8` | `0xFF64748B` |
| BorderLight | `0xFFEFF0F6` | `0xFF2D2D44` |
| DarkBackground (const) | — | `0xFF12121E` |
| DarkSurface (const) | — | `0xFF1E1E2F` |
| DarkBorder (const) | — | `0xFF2D2D44` |

Note conflict: `TextMain` light `1E293B` vs `AppColors.textPrimary` light `1E272E`; dark `F1F5F9` vs `F8F9FA`. Dono screens me mix hote hain.

### 2.4 Material3 color schemes (`Theme.kt`, dynamicColor default false)
Light: primary `BrandPrimary 6C63FF`, onPrimary White, primaryContainer `0xFFECEBFF`, onPrimaryContainer `BrandDeepIndigo 4B0082`, secondary `BrandPurple 8A2BE2`, onSecondary White, tertiary `AccentCoral FF6B6B`, background `0xFFF6F8FB`, surface White, onBackground/onSurface `0xFF1E272E`, surfaceVariant `0xFFF1F3F9`, onSurfaceVariant `0xFF57606F`, outline `0xFFE5E7EB`, outlineVariant `0xFFEFF2F6`.
Dark: primary `0xFF8178FF`, onPrimary White, primaryContainer `0xFF2D235C`, onPrimaryContainer `0xFFE4E1FF`, secondary `0xFFA755F7`, onSecondary White, tertiary `AccentGold FFD166`, background `0xFF0F0F1A`, surface `0xFF1A1A2E`, onBackground/onSurface `0xFFF8F9FA`, surfaceVariant `0xFF26263F`, onSurfaceVariant `0xFFA4B0BE`, outline `0xFF2D2D46`, outlineVariant `0xFF222238`.
Theme icons: sun stroke `0xFFFFD166` width 2 round cap; moon fill `0xFFA5B4FC`.

### 2.5 Gradients (theme + main usages; direction Compose default = top-left→bottom-right for linearGradient bina start/end ke)
| Gradient | Stops (exact order) | Direction / kahan |
|---|---|---|
| Brand (Auth/Admin/MainActivity) | `BrandPurple 8A2BE2 → BrandPrimary 6C63FF` | `Brush.linearGradient` default diagonal TL→BR. AuthScreen:127, AdminDashboard:177, MainActivity:916 |
| Brand reversed (Admin card) | `BrandPrimary → BrandPurple`, shape `RoundedCornerShape(20.dp)` | AdminDashboard:750 |
| LiquidPillGradient | `6366F1 → 8B5CF6 → D946EF → EC4899` | horizontal (defined, dock me use nahi — dock solid violet hai) |
| LiquidSpecularGlow | `0x80FFFFFF → 0x30FFFFFF → 0x05FFFFFF → 0x40FFFFFF` | linear (0,0)→(400,400) |
| GlassBorderDark | `0xA5FFFFFF → 0x60818CF8 → 0x4038BDF8 → 0x55D946EF → 0x80FFFFFF` | linear (0,0)→(300,300) |
| GlassBorderLight | `0xD8FFFFFF → 0x65818CF8 → 0x4506B6D4 → 0xA5FFFFFF` | linear (0,0)→(300,300) |
| Ambient orbs dark | radial `0x184F46E5→transparent` center (0.85w, 0.15h) r=0.75w; `0x147C3AED→transparent` center (0.15w, 0.65h) r=0.8w | `ios27LiquidBackground`, StudentScreen root |
| Ambient orbs light | radial `0x0F6366F1→transparent` (0.85w,0.12h) r=0.7w; `0x0DEC4899→transparent` (0.15w,0.65h) r=0.75w | same |
| Avatar violet | `7C3AED → 9333EA` linear, CircleShape | StudentScreen:2083 |
| Light card wash | `EDE9FE (alpha 0.7) → F8FAFC → White` linear (0,0)→…; aur `EDE9FE → F3E8FF → White` (0,0)→(1000,1000), padding 18dp | StudentScreen:2004, 2061 |
| Chart bars | vertical `818CF8 → BrandPrimary`; green `34D399 → 059669`; zero `E2E8F0 → E2E8F0` | AnalyticsSection:539, 699 |
| Image scrims | vertical `33000000 → Transparent → DD000000`; `55000000 → Transparent → EE000000`; player `CC000000 → Transparent` / reverse | StudentScreen:2303, 5664; InAppCourseVideoPlayer |

Liquid accent palette (`IOS27LiquidTokens`): SelectedTabViolet `0xFF7C3AED`, LiquidPrimary `0xFF6366F1`, LiquidViolet `0xFF7C3AED`, LiquidMagenta `0xFFD946EF`, LiquidRose `0xFFF43F5E`, LiquidCyan `0xFF06B6D4`, LiquidGreen `0xFF10B981`, LiquidAmber `0xFFF59E0B`.

### 2.6 LiquidGlass effect parameters — **real blur NAHI hai**
Poore codebase me `.blur(` ke **0 uses** hain. "Liquid glass" = translucent fill + white sheen gradient overlay + gradient/solid border. iOS par `.ultraThinMaterial`/blur lagana original se **alag** dikhega; same-to-same ke liye translucent color + sheen hi replicate karna hai.

- `ios27LiquidCard(isDark, shape=RoundedCornerShape(22.dp), borderWidth=1.dp)`: fill dark `0xB814162B` (72.2%) / light `0xEEFFFFFF` (93.3%); border GlassBorderDark/Light gradient (§2.5). (Defined hai; grep me call-site nahi mila — cards asal me `AppColors.surface` + `AppColors.border` use karte hain.)
- `liquidGlassFrost(shape=RoundedCornerShape(50) [=50%], borderWidth=1.dp, borderColor=0x45FFFFFF, sheenAlpha=0.32f)`: border solid; sheen vertical gradient White alpha 0.32 → 0.064 (0.32×0.2) → Transparent, 0→0.62×height. Call-site example CreatorQuizScreen:489: shape 16dp, borderColor dark `0x20818CF8` / light `0x30FFFFFF`.
- `IOS27LiquidActionButton`: default container `0xFF7C3AED`, content White, shape `RoundedCornerShape(50)` (pill), height param 46dp (note: height modifier code me apply nahi hota — asal height padding se banti hai), contentPadding horizontal 20dp / vertical 8dp, border 1dp horizontal gradient `0x80FFFFFF → 0x30FFFFFF → 0x75FFFFFF`, sheen vertical `0x40FFFFFF → 0x10FFFFFF → Transparent` 0→0.65×height, icon 18dp + 6dp gap, text Bold 13.5sp letterSpacing −0.1sp. Press scale 0.93 (spring NoBouncy/StiffnessHigh), tap bounce 0.88 in 30ms → spring damping 0.48 stiffness 850. 16 call-sites (StudentScreen).
- Background orbs: §2.5.

### 2.7 Bottom nav — floating capsule dock (`IOS27LiquidFooterDock`, StudentScreen:917)
Ye standard bottom bar **nahi** hai:
- Outer: full width, `navigationBarsPadding`, padding bottom 2dp / start 10dp / end 10dp, center aligned, wrap-content width.
- Dock surface: `CircleShape` (full capsule), fill dark `DockFrostDark 0x99121528` (60%) / light `DockFrostLight 0x99FFFFFF` (60%), border 1dp dark `0x55475569` / light `0x22475569`, **shadowElevation 0dp**, color animate 300ms FastOutSlowIn. Size animate spring damping 0.75 stiffness 600.
- Sheen: vertical `0x18FFFFFF → 0x04FFFFFF → Transparent` 0→0.55×height; dark me top edge line y=1, x 0.15w→0.85w, horizontal `00FFFFFF→40FFFFFF→AAFFFFFF→40FFFFFF→00FFFFFF`, strokeWidth 1.
- Row padding horizontal 6dp / vertical 5dp, item spacing 4dp.
- Tabs (order/label/icon): Home/`Home`/Home icon, Course/`Course`/PlayArrow, App/`App`/GridView, Software/`Software`/Laptop, Me/`Me`/Person. (Material filled icons.)
- Selected item: pill `CircleShape` solid `0xFF7C3AED`, border 0.8dp `0x60FFFFFF`, sheen `0x38FFFFFF→0x08FFFFFF→Transparent` 0→0.65h, padding start 5 / end 12 / top 4 / bottom 4 dp; andar white circle badge 34dp, icon 20dp tint `0xFF7C3AED`; label sirf selected par dikhta hai: White, Bold, 12.5sp, letterSpacing −0.2sp, 6dp gap.
- Unselected: transparent bg, padding 4dp sab taraf, icon 20dp in 34dp box, tint dark `0xFF94A3B8` / light `0xFF64748B`, **koi label nahi**.
- Motion: press scale 0.88; tap bounce 0.80 (35ms) → spring damping 0.46 stiffness 850; icon scale 0.70 (30ms) → spring 0.42/950; icon rotate ±7° (35ms) → spring 0.52/800; ripple alpha (1−p)×0.45 radius 0.5×minDim×(0.8+0.6p), 240ms; label enter fade 120ms + expand spring 0.65/500, exit fade 80ms + shrink spring NoBouncy/600; item size spring 0.70/480; haptic TextHandleMove.

### 2.8 Corner radii (actual usage frequency, poora codebase)
`RoundedCornerShape`: 12dp ×130, 10dp ×116, 8dp ×59, 16dp ×42, 14dp ×41, 20dp ×32, 6dp ×27, 18dp ×20, 4dp ×14, 24dp ×10, 3dp ×7, 22dp ×7, 2dp ×5, 50% ×4, 26dp ×2. `CircleShape` dock/pills/avatars ke liye.
Matlab dominant card radius **12dp**, phir 10dp; 16dp secondary. Koi single radius token nahi hai — per-component hardcoded hai.

### 2.9 Spacing / padding scale (actual frequency)
- `.padding(16.dp)` ×50 (sabse common screen/card padding), 14dp ×26, 12dp ×19, 20dp ×12, 18dp ×7, 10dp ×8, 8dp ×8, 24dp ×6, 40dp ×7 (empty states).
- Chip/badge padding: horizontal 6 / vertical 2 ×26; horizontal 8 / vertical 4 ×16; horizontal 12 / vertical 8 ×12; horizontal 10 / vertical 6 ×8; horizontal 10 / vertical 5 ×7; horizontal 4 / vertical 2 ×7.
- `spacedBy`: 8dp ×30, 10dp ×30, 6dp ×16, 14dp ×10, 12dp ×9, 16dp ×5, 4dp ×2, 18dp ×1.
- Screen horizontal padding aam taur par 16dp ya 18dp (header wash card 18dp).

### 2.10 Typography
- `Type.kt`: sirf `bodyLarge` override — FontFamily.Default, Normal, 16sp, lineHeight 24sp, letterSpacing 0.5sp. Baaki Material3 defaults. **Koi custom font file nahi** (APK `res/` me font entries nahi dikhe; system font = Roboto Android par).
- Actual fontSize frequency: 12sp ×196, 11sp ×142, 13sp ×115, 14sp ×68, 10sp ×54, 15sp ×38, 16sp ×35, 18sp ×33, 9sp ×22, 17sp ×22, 20sp ×12, 24sp ×6, 22sp ×6, 32sp ×4, 8sp ×2, 19sp ×2, 34sp ×1, 28sp ×1, 13.5sp ×1 (liquid button), 12.5sp ×1 (dock label).
- FontWeight frequency: **Bold ×451**, SemiBold ×64, ExtraBold ×28, Medium ×21, Black ×9, Normal ×8. UI overwhelmingly bold hai, chhote sizes (11–13sp) par.
- LetterSpacing negative sirf dock (−0.2sp) aur liquid button (−0.1sp) me.

### 2.11 Elevation / shadow / border
- Card elevation: `cardElevation(defaultElevation = 2.dp)` ×45 (+ `cardElevation(2.dp)` ×7), 1dp ×7, 3dp ×4, 1.5dp ×2. Button elevation 4dp ×1.
- Surface shadowElevation: 2dp ×3, 8dp ×2, 0dp ×2 (dock 0), 0.5dp ×1.
- BorderStroke widths: 1dp ×54, 1.2dp ×7, 1.5dp ×5, 1.8dp ×2. Border color aam taur par `AppColors.border` (translucent indigo, §2.2).

### 2.12 Button / chip / card styles (summary)
- Primary action: `IOS27LiquidActionButton` (§2.6) — violet `7C3AED` pill, white bold 13.5sp. Note ye BrandPrimary `6C63FF` nahi hai.
- Material `Button(` ×208 call-sites (grep count, includes variants) — Material3 defaults + scheme primary `6C63FF` light / `8178FF` dark.
- Chips: `FilterChip` ×10, `AssistChip` ×1; chip bg token `chipBg` (§2.2) sirf 1 use — zyada tar chips hardcoded tinted bg use karte hain (neeche §2.13).
- Cards: `Card(` ×135; typical = `AppColors.surface` (translucent) fill, 12dp radius, 1dp `AppColors.border`, elevation 2dp, padding 16/14dp.
- Hardcoded status/tint palette (theme ke bahar, frequency): green text `16A34A` ×53, `00875A` ×26, `2E7D32` ×13, `22C55E` ×11, `10B981` ×15; green bg `DCFCE7` ×29, `E8F5E9` ×11, `F0FDF4` ×7; violet bg `EDE9FE` ×40; slate bg `F1F5F9` ×42, `E2E8F0` ×46, `F8FAFC` ×13, `CBD5E1` ×14; amber `D97706` ×26, `F59E0B` ×16, bg `FEF3C7` ×15; red `EF4444` ×12, `DC2626` ×10, bg `FEE2E2` ×8; violet `7C3AED` ×20; slate text `94A3B8` ×22, `64748B` ×11, `475569` ×6, `334155` ×6, `0F172A` ×6, `1E293B` ×6; dark surfaces `1E1E34` ×7, `1E1B4B` ×7, `33334D` ×6, `222442` ×6. Ye colors dark mode me bhi aksar same rehte hain (hardcoded, adaptive nahi) — iOS me inhe "fix" karke adaptive karna original se alag hoga.

---

## 3. iOS `Theme.swift` vs Android — har token ka diff

### 3.1 Root cause: alpha system hi missing hai
`Theme.swift` ka `Color(light:dark:)` → `UIColor(rgb:)` alpha **hamesha 1.0** set karta hai. `Color(hex:alpha:)` init hai lekin koi token use nahi karta. Android ke core surface/border/chip/header/dock tokens translucent hain (14.5%–96.9%); iOS me sab opaque ho gaye → glass feel gayab, borders zyada hard, cards flat. Fix: `Color(light:dark:)` ko ARGB (alpha sahit) lena hoga, jaise `init(lightARGB: UInt32, darkARGB: UInt32)`.

### 3.2 Token-by-token table
| Token | Android exact | iOS Theme.swift | Diff / Fix |
|---|---|---|---|
| brandPrimary | `FF6C63FF` | `6C63FF` opaque | ✅ same |
| brandPurple | `FF8A2BE2` | `8A2BE2` | ✅ |
| brandDeepIndigo | `FF4B0082` | `4B0082` | ✅ |
| brandDarkSidebar | `FF1A1A2E` | `1A1A2E` | ✅ |
| accentCoral | `FFFF6B6B` | `FF6B6B` | ✅ |
| accentCoralDark | `FFEE5D5D` | `EE5D5D` | ✅ |
| accentSuccess | `FF00B894` | `00B894` | ✅ (par Android status green asal me `16A34A`/`00875A` hai, §2.12) |
| accentGold | `FFFFD166` | `FFD166` | ✅ |
| background | light `FFF6F8FD` / dark `FF090A14` (AppColors) | light `F6F8FD` / dark `090A14` | ✅ exact (AppColors wala; Color.kt wala `F4F7FC/0F0F1A` nahi liya — sahi choice, AppColors 17 uses) |
| surface | light `F7FFFFFF` (96.9%) / dark `D014162B` (81.6%) | light `FFFFFF` / dark `14162B`, dono opaque | ❌ alpha lost. Fix: light white @0.969, dark `14162B` @0.816. 111 Android uses — sabse zyada impact |
| surfaceElevated | light White / dark `E01E2038` (87.8%) | light `FFFFFF` / dark `1E2038` opaque | ❌ dark alpha lost (token Android me dead hai, low priority) |
| surfaceVariant | light `FFEFF2F8` / dark `FF232542` | same hex opaque | ✅ (Android dead token; iOS me 13 uses — Android se zyada use ho raha hai) |
| cardBackground | Color.kt: light `FFFFFFFF` / dark `FF1E1E2F` | light `FFFFFF` / dark `1E1E2F` | ✅ hex same, par ye doosre system ka token hai; asal cards `surface` use karte hain. iOS me sirf 3 uses |
| textPrimary | AppColors light `FF1E272E` / dark `FFF8F9FA` | same | ✅ — lekin Android ka sabse zyada use hone wala text `TextMain` hai: light `1E293B` / dark `F1F5F9` (155 uses), jo iOS me **hai hi nahi**. Dono tokens chahiye |
| textSecondary | AppColors light `FF57606F` / dark `FFA4B0BE` | same | ✅ hex; Color.kt wala `64748B/94A3B8` missing (dock unselected tint yahi hai) |
| textMuted | AppColors light `FF8F9BB3` / dark `FF718093` | same | ✅ (Android dead, iOS 46 uses — overused) |
| border | AppColors light `256366F1` (14.5% indigo) / dark `35818CF8` (20.8%) | light `EFF0F6` / dark `2D2D44` opaque (= Color.kt BorderLight) | ❌❌ **galat token uthaya**: rang bhi alag (grey vs indigo tint), alpha bhi gayab. Fix: light `6366F1`@0.145, dark `818CF8`@0.208. iOS 12 uses |
| chipBackground | light `90F1F3F9` (56.5%) / dark `80222442` (50.2%) | light `F1F3F9` / dark `222442` opaque | ❌ alpha lost (chip 2× zyada solid) |
| darkBackground | `FF12121E` | `12121E` | ✅ |
| darkSurface | `FF1E1E2F` | `1E1E2F` | ✅ |
| darkBorder | `FF2D2D44` | `2D2D44` | ✅ |
| brandGradient | `BrandPurple → BrandPrimary`, linear TL→BR (Auth/Admin/Main) | `[brandPrimary, brandPurple]` topLeading→bottomTrailing | ❌ **order ulta**. Fix: `[brandPurple, brandPrimary]`. iOS 25 uses — headers/buttons ka gradient direction ulta dikhega. (Ek Admin card Android me bhi Primary→Purple hai, wo exception hai) |
| divider | light `206366F1` / dark `25818CF8` | ❌ missing | Add (Android dead token, low) |
| headerBg | light `F0FFFFFF` / dark `E0101222`; asal header `CCFFFFFF/CC0E1022 → 66FFFFFF/660E1022` + sheen | ❌ missing | Add header gradient tokens (§2.2) |
| bottomNavBg | light `EBFFFFFF` / dark `D40C0E1A` (dead) | ❌ missing | Asal dock token neeche hai |
| Dock frost | light `99FFFFFF` (60%) / dark `99121528` (60%), border light `22475569` / dark `55475569`, capsule, shadow 0 | ❌ missing; iOS `ContentView` native `TabView` use karta hai | ❌❌ sabse bada visual diff (§3.3 #1) |
| Selected tab | pill `FF7C3AED` + white 34dp badge + violet 20dp icon + white bold 12.5 label (sirf selected) | native tabItem, tint `brandPrimary 6C63FF` (MrAarifStoreApp:13) | ❌ rang bhi alag (`7C3AED` vs `6C63FF`), structure bhi |
| liquidGlassSurface/Border | light `EEFFFFFF`/`306366F1`, dark `C014162B`/`40818CF8` | ❌ missing | Add |
| ios27LiquidCard fill | light `EEFFFFFF` / dark `B814162B`, radius 22, border gradient GlassBorderLight/Dark 1dp | ❌ missing | Add (§2.5/2.6 exact stops) |
| Liquid palette | `7C3AED, 6366F1, D946EF, F43F5E, 06B6D4, 10B981, F59E0B` + LiquidPillGradient `6366F1→8B5CF6→D946EF→EC4899` horizontal | ❌ saare missing | Add — primary button/dock ka asal rang `7C3AED` hai, iOS me hai hi nahi |
| Ambient background orbs | §2.5 radial orbs light/dark | ❌ missing (iOS plain `background`) | Add — bina iske translucent surface ka effect bhi nahi dikhega |
| Liquid action button | pill `7C3AED`, sheen `40FFFFFF→10FFFFFF→clear` 0–65%, border gradient `80/30/75 FFFFFF`, padding 20×8, bold 13.5, press 0.93 | ❌ missing (brandGradient buttons use ho rahe hain, 25 uses) | Add component token set |
| Material scheme colors | §2.4 (primary dark `8178FF`, containers, outline…) | ❌ missing | Material-default components (textfield/chip/switch) ke liye chahiye honge |
| Typography | Default font, bodyLarge 16/24/0.5; asal UI 11–13sp Bold dominant | Theme.swift me koi font token nahi; iOS views `.font(.system(size:))` sirf ~11 jagah, baaki SwiftUI text styles (Dynamic Type sizes Android se bade) | ❌ Add size scale 9/10/11/12/13/14/15/16/18/20 + bold default. SF vs Roboto difference unavoidable hai, size/weight match karna hai |
| Corner radius | dominant 12dp ×130, 10dp ×116, 8/16/14/20… | Theme me radius token nahi; iOS usage: 16 ×23, 12 ×17, 14 ×7, 22 ×5, 8/10 ×2-2 | ❌ iOS cards zyada rounded (16 dominant vs Android 12). Fix: card 12, inner 10, sheet/liquid 22 |
| Spacing | padding 16 dominant, spacedBy 8/10 | koi token nahi | Add scale 4/6/8/10/12/14/16/18/20/24 |
| Elevation/shadow | card 2dp, dock 0, surface 0.5–8dp | iOS me `.shadow(` **0 uses** | ❌ Cards bilkul flat. Fix: card shadow ~2dp equivalent (radius ~4, y ~1–2, black ~8–10% — exact Compose→SwiftUI conversion nahi hota, ye approximation hai, guess ke taur par mark kiya) |
| Blur/material | Android: **koi blur nahi**, translucent+sheen | iOS: `.ultraThinMaterial` 3 jagah (StudentCourseDetail:402, StudentAppDetail:313, SupportChat:220) | ❌ Original me blur hai hi nahi — material hata kar translucent token + sheen lagana same-to-same hoga |
| Window/splash bg | black (`windowBackground`) | Theme me nahi | Check iOS launch bg black hai ya nahi |
| Icon | `ic_app_icon.png` 512×512, adaptive bg `#000E23` | Theme me nahi (asset catalog alag) | Verify iOS icon wahi PNG + bg `#000E23` |

### 3.3 Sabse bade 10 diffs (impact order)
1. **Bottom nav structure**: Android floating capsule dock (60% frost, selected violet pill + white badge + sirf selected label) vs iOS native `TabView` full-width bar. Ek nazar me alag app lagta hai.
2. **Alpha gayab**: `surface` (111 Android uses) opaque ho gaya — glass/translucent feel khatam; chipBg, surfaceElevated bhi.
3. **Border token galat**: opaque grey `EFF0F6/2D2D44` vs translucent indigo `6366F1@14.5% / 818CF8@20.8%`.
4. **`7C3AED` violet missing**: dock pill, primary liquid buttons, avatar gradient ka rang iOS theme me hai hi nahi; iOS tint/buttons `6C63FF` use kar rahe hain.
5. **Brand gradient order ulta**: Android Purple→Primary, iOS Primary→Purple (25 uses).
6. **Ambient orbs + header glass gradient missing**: background plain hai, isliye translucent surfaces ka depth bhi nahi banta.
7. **Typography scale**: Android 11–13sp Bold dominant; iOS SwiftUI default text styles bade/regular — density bilkul alag.
8. **Corner radius**: Android card 12dp dominant, iOS 16 dominant — cards zyada gol.
9. **Shadow/elevation missing**: Android card elevation 2dp; iOS zero shadow — flat.
10. **Blur ulta laga hai**: Android me blur 0 hai, iOS me `.ultraThinMaterial` 3 jagah — jahan original solid-translucent hai wahan iOS frosted hai, aur jahan original glass hai (dock/cards) wahan iOS opaque hai.

### 3.4 Fix ka order (coordinator ke liye suggestion)
1. `Theme.swift` me ARGB-aware adaptive init + upar table ke saare missing tokens (dock, liquid palette, header, orbs, TextMain/TextSecondary-Color.kt, divider, material scheme).
2. `brandGradient` order flip; primary action/dock ke liye `selectedViolet 7C3AED` token.
3. Custom floating dock component (§2.7 exact numbers) native TabView ki jagah; tab labels/icons same order: Home, Course, App, Software, Me.
4. Radius/spacing/font scale tokens + card shadow; `.ultraThinMaterial` hata kar translucent+sheen.
5. Hardcoded status palette (§2.12) as-is copy — adaptive "fix" mat karna, original me bhi hardcoded hai.

---

## 4. Limits / jo confirm nahi hua
- `aapt` na hone se APK binary XML/arsc ka full parse nahi hua; versionCode/minSdk/targetSdk APK se integer-confirm nahi (source values diye, package/versionName/label/icon-hash APK se verified).
- HTML/CSS assets (`prompt_posts.css` aadi) ke colors audit nahi hue.
- Compose elevation → SwiftUI shadow ka exact conversion exist nahi karta; §3.2 me diya shadow approximation hai, baaki saare values exact copy hain.
- Usage counts grep-based hain (call-site approximations, jaise `Button(` me variants bhi gine gaye hain).
