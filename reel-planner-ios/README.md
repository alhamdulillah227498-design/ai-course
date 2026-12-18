# Reel Planner — iPhone App (IPA GitHub se banao)

Ye tumhare Reel Planner ka iPhone app hai. Isme Orc Alaric, StorybyAarif,
MrAarif Gaming aur Instagram @mr_aarif_xv ke reels, unka schedule, status
(Idea → Script → Video Ready → Scheduled → Posted), views/likes/comments aur
stats track hote hain. Data phone par hi save hota hai, internet ki zaroorat
nahi. Pehli baar khulne par tumhare existing reels pehle se loaded milenge.

## IPA file kaise milegi? (Step by step)

IPA file is ZIP ke andar nahi hai — wo GitHub ke Mac computer par banti hai.
Bas ye steps follow karo, 5-10 minute lagenge:

### Step 1: GitHub par naya repo banao
1. GitHub kholo aur **New repository** banao (naam kuch bhi rakho, jaise
   `reel-planner-ios`). Private ya Public, dono chalega.
2. Repo banate time "Add a README" wala option **mat** tick karo — khaali repo rakho.

### Step 2: Is ZIP ki saari files repo me upload karo
1. Pehle is ZIP ko apne phone/computer par **extract** karo.
2. Extract ki hui **saari files aur folders** repo me upload karo —
   khaas taur par `.github` naam ka folder bhi. Ye folder kabhi-kabhi hidden
   dikhta hai, lekin yahi sabse zaroori hai, kyunki iske andar IPA banane
   wala workflow hai.
3. Dhyaan do: files repo ke **root** me honi chahiye. Matlab repo kholne par
   seedha `project.yml`, `README.md`, `ReelPlanner` folder aur `.github`
   folder dikhne chahiye — kisi ek extra folder ke andar band nahi.

Upload karne ke 2 tareeke:
- **Website se:** Repo page par **Add file → Upload files**, phir saari files
  drag karke daal do aur **Commit changes** dabao.
- **Git se (computer par):**
  ```
  git init
  git add .
  git commit -m "Reel Planner iOS"
  git branch -M main
  git remote add origin https://github.com/TUMHARA-USERNAME/reel-planner-ios.git
  git push -u origin main
  ```

### Step 3: GitHub Actions se IPA banao
1. Repo ke upar wale **Actions** tab par jao.
2. Agar GitHub puche to **"I understand my workflows, enable them"** dabao.
3. Left side me **"Build Unsigned IPA"** workflow chuno aur
   **Run workflow** dabao. (Files push karte hi ye apne aap bhi chal sakta hai.)
4. 3-6 minute wait karo. Green tick ✅ aane ka matlab hai IPA ban gayi.
5. Us run ko kholo, neeche **Artifacts** me **ReelPlanner-IPA** milega —
   use download karo. Uske andar **ReelPlanner.ipa** file hogi.

### Step 4: iPhone me install karo (Sideloadly / AltStore)
Ye IPA **unsigned** hai, matlab iPhone ise seedha install nahi karega.
Ise apni Apple ID se sign karke install karna hota hai:

- **Sideloadly** (Windows/Mac computer se): Sideloadly kholo, iPhone cable se
  jodo, `ReelPlanner.ipa` drag karo, apni Apple ID daalo aur **Start** dabao.
- **AltStore** (computer + iPhone dono par): AltServer computer par chalao,
  phir iPhone ke AltStore app se IPA install karo.

Install ke baad iPhone me **Settings → General → VPN & Device Management**
me jaakar apni Apple ID ko **Trust** karna pad sakta hai.

⚠️ **Zaroori note:** Free Apple ID se sign kiya gaya app **7 din** baad band
ho jata hai. Use dobara chalane ke liye Sideloadly/AltStore se phir se
refresh/install karna padta hai (data phone par hi rehta hai). Ye Apple ka
rule hai, iska koi shortcut nahi hai. Agar kabhi paid Apple Developer
account lo to ye 7-din wali dikkat khatam ho jati hai.

## App me kya-kya hai
- Reels ki list, search, aur channel/status filter
- Naya reel add, edit aur delete (list me left swipe karke bhi delete hota hai)
- Status: Idea, Script, Video Ready, Scheduled, Posted
- Schedule text (jaise "Aaj 9:00 PM IST") — Orc Alaric ka daily slot 9:00 PM IST hai
- Views, likes, comments update
- Stats: total views, sabse best reel, channel-wise performance
- Saara data phone par save (UserDefaults) — app band karke kholo, data waisa ka waisa

## Technical details
- SwiftUI, iOS 16 ya usse naya iPhone chahiye
- Project XcodeGen se banta hai (`project.yml`); workflow khud XcodeGen
  install karke `.xcodeproj` generate karta hai, isliye ZIP me `.xcodeproj`
  nahi hai — ghabrana mat, ye normal hai
- Build unsigned hoti hai (`CODE_SIGNING_ALLOWED=NO`), isliye koi Apple
  Developer account nahi chahiye
- Bundle ID: `com.mraarif.reelplanner`
