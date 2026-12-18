# UI Diff — Android (original APK) vs iOS SwiftUI

Audit date: 2026-12-19. APK verified same app/version as Android source
(package com.aistudio.applet.mvcgqn, label "MrAarif Store", versionName 7.8.6,
launcher icons hash-match source). Detailed audits:
- ui-audit/tokens.md — design tokens (colors/alpha/gradients/radius/fonts)
- ui-audit/user-ui-diff.md — 177 user-side diffs, screen-wise
- ui-audit/admin-ui-diff.md — 156 admin-side diffs, section-wise

## Sabse bade differences jo mile (aur fix hue)
1. Bottom nav: Android floating liquid-glass capsule dock (60% frost, selected
   #7C3AED pill + white disc, sirf selected label) vs iOS native TabView bar.
   → Custom floating dock implement kiya.
2. Alpha gayab tha: translucent surface/chip/border tokens iOS me opaque the.
   → ARGB alpha tokens exact kiye, border translucent indigo.
3. #7C3AED violet + liquid palette iOS theme me missing tha; brand gradient
   order ulta tha (Android 8A2BE2→6C63FF). → Fix.
4. Ambient orbs + header glass missing; background plain tha. → Add.
5. Top bar: Android custom sticky header (Home avatar+"Hi, User", baaki tabs
   center title, App tab "Apps") vs iOS native navigation titles. → Custom header.
6. Home: empty sections iOS hide kar deta tha, extra Promotions section tha,
   highlights circular the (Android 96x148 portrait, green border). → Fix.
7. Course card: Android full-width (16:9 banner, price/validity/views,
   Buy Now/Start Now) vs iOS 2-column grid bina button. → Full-width redo.
8. App card: Android bada square logo + Free/Purchased/Validity vs iOS side
   logo + category/rating/size. → Redo.
9. Category chips: Android Recent/Free pehle, count badge pill, selected solid
   #7C3AED vs iOS All pehle gradient. → Fix.
10. Detail CTA: Android content ke andar capsule + coupon link/dialog vs iOS
    sticky bottom bar. → Fix.
11. Profile layout, stats (Watch Now/Lessons Done), Downloads card. → Fix.
12. Invented Hinglish UI strings har jagah; Android UI pure English. → Hata diye.
13. Admin navigation: Android dark drawer (#1A1A2E, 15 sections) vs iOS alag
    Admin Menu list + extra Users section. → Drawer overlay, Users menu se hata.
14. Admin Dashboard/Analytics redesign gaps (Welcome back Admin, quick buttons,
    TOTAL REVENUE hero, dark KPI header PROMPT VIEWS). → Android jaisa kiya.
15. Admin dialogs titles/buttons, list rows, Payments filter, Hinglish notes. → Fix.
16. Prompt & Posts black/white neutral design. → User side fix; admin editor
    abhi bhi native hai (Android HTML WebView), rows Android style me hain.

## Ab bhi Android se alag (sach)
- Compile/run test GitHub Mac build + device par hoga; yahan Swift nahi hai.
- Avatar photo: iOS user model me avatar URL nahi, person-icon fallback hai;
  profile avatar sirf local save hota hai, Supabase sync nahi.
- Prompt views data source iOS me nahi (Android local counter) — KPI 0 dikhega.
- Admin Prompt & Posts native editor hai, HTML WebView nahi.
- Save & Reconnect alag Supabase project par supported nahi (saaf error dikhta hai).
- Dialogs iOS sheets hain, center AlertDialog nahi; titles/buttons exact hain.
- Delete Android jaisa turant hai (confirmation nahi), Prompt Post par hai.
- Download manager/APK install iOS par nahi; browser download fallback hai.
- Google Sign-In asli SDK nahi, email prompt hai; G logo approximation hai.
- FCM/APNs asli push nahi, in-app notifications hain.
- Video player: direct mp4/hls inline, YouTube/external sheet/browser me.
- Notifications sheet corner radius 28 nahi (iOS 16.4+ API, target 16.0).
