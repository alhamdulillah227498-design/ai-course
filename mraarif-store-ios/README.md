# MrAarif Store — iPhone App (SwiftUI)

Ye Android wale MrAarif Store (Supabase version) ka iPhone version hai.
Wahi Supabase project use hota hai, isliye admin jo post karega wo
refresh karne par iPhone app me bhi dikhega.

## Abhi is phase me kya hai

- Project skeleton (XcodeGen, iOS 16+, koi external dependency nahi)
- Supabase REST client (`SupabaseClient.swift`) — select/insert/upsert/update/delete
- Saare models (`Models.swift`) Android `Models.kt` se
- Auth (`AuthManager.swift`) — admin login, student login/sign up, resend verification
- Data layer (`StoreRepository.swift`) — `refresh()` pull-to-refresh ready
- Navigation shell: Home / Courses / Apps / Software / Profile tabs,
  admin login par seedha Admin Dashboard
- Screens abhi placeholder hain (`MrAarifStore/Views/`), UI phase me bharengi

## Structure

```
project.yml                  XcodeGen project definition
MrAarifStore/
  MrAarifStoreApp.swift      @main app entry
  ContentView.swift          navigation shell (tabs / admin)
  Config.swift               Supabase URL + publishable key
  Theme.swift                Android colors (light/dark)
  Models.swift               saare Codable models
  SupabaseClient.swift       URLSession REST client
  AuthManager.swift          login/sign up/session
  StoreRepository.swift      data fetch + refresh()
  Views/                     placeholder screens (UI phase)
```

## Build kaise karein

Mac par:

```bash
brew install xcodegen
xcodegen generate
open MrAarifStore.xcodeproj
```

Ya GitHub Actions (Reel Planner jaisa workflow): repo me ye files push karo,
workflow XcodeGen se project bana kar unsigned IPA build karega, phir
Sideloadly/AltStore se iPhone me install hoga (free Apple ID par 7 din
me refresh karna padta hai).

- Bundle ID: `com.mraarif.store.supabase`
- Signing: off (`CODE_SIGNING_ALLOWED=NO`), Developer account nahi chahiye
