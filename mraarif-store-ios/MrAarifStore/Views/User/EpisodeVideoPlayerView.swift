import SwiftUI
import AVKit
import AVFoundation
import UIKit
import Combine

// MARK: - Course episode player: PiP + capture protection
//
// Android behavior (MainActivity.kt / StudentScreen.kt) ka iOS version:
// - Episode play hote time Back/Close karne par Android floating mini
//   player me video chalta rehta hai; iOS par wahi kaam system
//   Picture-in-Picture (AVPictureInPictureController) karta hai.
//   Home jaane par canStartPictureInPictureAutomaticallyFromInline
//   (iOS 14.2+, deployment target iOS 16 hai isliye seedha use ho raha
//   hai) auto PiP start kar deta hai. Background audio ke liye
//   project.yml me UIBackgroundModes: audio hai aur AudioSession
//   .playback pehle se MrAarifStoreApp.swift me set hai.
// - Android FLAG_SECURE se playing episode ka screenshot/recording
//   block karta hai. iOS par screenshot OS level par roka NAHI ja
//   sakta — yahan best possible hai:
//   1. Screen recording/mirroring (UIScreen.isCaptured) start hote hi
//      player blur + black overlay + pause (capturedDidChangeNotification).
//   2. Screenshot lene ke BAAD notification aata hai
//      (userDidTakeScreenshotNotification) — turant blur overlay flash
//      hota hai, lekin woh screenshot already save ho chuka hota hai.
//   3. Secure-layer trick: AVPlayerLayer shuru se hi ek secure
//      UITextField (isSecureTextEntry) ke canvas layer ke andar host
//      hota hai (EpisodePlayerLayerView dekho). Playing par secure ON
//      hai, isliye screenshot/recording me sirf video area black/
//      blank aata hai (controls/UI phir bhi dikhte hain — sirf secure
//      layer subtree capture se bachta hai). Paused par secure OFF,
//      screenshot normal. PiP ko priority hai: PiP start hote hi
//      secure OFF ho jata hai (PiP window system ki alag window hai,
//      secure canvas wahan hota hi nahi, isliye PiP frame screenshot
//      me aa sakta hai — recording par upar wala blur+pause+PiP-stop
//      phir bhi rakha hai), PiP band hone par playing hai to secure
//      wapas ON. Ye private canvas-layer structure par nirbhar hai,
//      isliye har layout/window/secure-toggle par canvas dobara
//      dhoondh kar player layer wahi rakha jata hai; canvas na mile
//      to player text field ke layer me rehta hai aur protection
//      sirf blur/pause wali reh jati hai (video phir bhi chalta hai).
// - Protection sirf playing state me active hai: paused episode par
//   screenshot/recording normal chalega (Android ki tarah).

/// AVPlayerLayer ko host karne wala UIView. PiP controller isi layer
/// se banta hai, isliye layer ka object session ke paas rehta hai —
/// SwiftUI view hatne ke baad bhi PiP isi layer se chalta hai.
///
/// Secure-layer trick ka mechanism:
/// - Andar ek UITextField hai jo poori bounds cover karta hai.
///   AVPlayerLayer shuru se (init se) us text field ke canvas layer
///   (layer.sublayers.first — private structure) ka sublayer hai,
///   kabhi alag se reparent karke nahi laya jata. Isliye PiP
///   controller ka playerLayer reference (wahi ek object) aur layer
///   ka window tak ka rishta (canvas -> textField -> ye view -> host)
///   hamesha bana rehta hai; inline <-> fullscreen me sirf ye poora
///   view move hota hai, jaise pehle hota tha.
/// - Playing par session isSecureTextEntry = true karta hai. iOS
///   secure text field ke canvas subtree ko screenshot/screen
///   recording me render nahi karta, isliye video area black/blank
///   aata hai (peeche black background hai). Controls/overlay
///   SwiftUI me hain, woh capture me dikhenge — sirf video bachta hai.
/// - Paused/ended par secure OFF: paused frame ka screenshot normal
///   chalega (Android FLAG_SECURE sirf playing par wali parity).
/// - PiP active/start hone par secure OFF (PiP priority): PiP window
///   system ki alag window hai jisme ye canvas hota hi nahi, secure
///   ON rakhne se PiP transition me video blank hone ka risk hai aur
///   fayda bhi nahi (PiP frame phir bhi capture ho sakta hai).
///   PiP band hote hi playing hai to secure wapas ON ho jata hai.
/// - Canvas layer private hai: iOS version/secure-toggle par woh
///   badal ya der se ban sakta hai. Isliye layoutSubviews,
///   didMoveToWindow aur secure toggle (turant + agle runloop me)
///   par canvas dobara dhoondha jata hai. Secure ON hai to player
///   layer canvas me hona hi chahiye; secure OFF hai aur layer pehle
///   se text field ke andar hai to use chheda nahi jata — khaas taur
///   par PiP start ke pal me reparenting PiP transition tod sakti
///   hai. Canvas bilkul na mile to player layer text field ke layer
///   me rehta hai: video/PiP normal chalega, bas screenshot
///   protection blur/pause wali hi reh jayegi.
final class EpisodePlayerLayerView: UIView {
    /// Ek hi playerLayer object poori session life ke liye — PiP
    /// controller isi ko pakadta hai, ye kabhi replace nahi hota.
    let playerLayer = AVPlayerLayer()

    private let secureTextField = UITextField()
    private var secureContentEnabled = false
    /// PiP chalte time system player layer ko apni PiP window me
    /// le jata hai — tab attach/layout check layer ko wapas kheench
    /// na le, isliye session PiP state yahan bhi batata hai.
    var isLayerHostedByPiP = false

    init(player: AVPlayer) {
        super.init(frame: .zero)
        backgroundColor = .black
        clipsToBounds = true

        secureTextField.backgroundColor = .black
        secureTextField.borderStyle = .none
        secureTextField.textColor = .clear
        secureTextField.tintColor = .clear
        // Touch player tak nahi, upar wale gesture catcher / controls
        // tak jana chahiye; keyboard kabhi nahi khulna chahiye.
        secureTextField.isUserInteractionEnabled = false
        secureTextField.isAccessibilityElement = false
        secureTextField.accessibilityElementsHidden = true
        secureTextField.clipsToBounds = false
        addSubview(secureTextField)

        playerLayer.player = player
        playerLayer.videoGravity = .resizeAspect
        playerLayer.backgroundColor = UIColor.black.cgColor
        attachPlayerLayerToSecureCanvasIfNeeded()
    }

    required init?(coder: NSCoder) {
        super.init(coder: coder)
        backgroundColor = .black
        clipsToBounds = true
        secureTextField.backgroundColor = .black
        secureTextField.borderStyle = .none
        secureTextField.isUserInteractionEnabled = false
        secureTextField.clipsToBounds = false
        addSubview(secureTextField)
        playerLayer.videoGravity = .resizeAspect
        playerLayer.backgroundColor = UIColor.black.cgColor
        attachPlayerLayerToSecureCanvasIfNeeded()
    }

    /// Session playing/paused/PiP state ke hisaab se bulata hai.
    /// Sirf isSecureTextEntry toggle hota hai — player layer apni
    /// jagah (canvas ke andar) hi rehta hai, reparent nahi hota,
    /// isliye layout aur PiP controller ka reference nahi toot-ta.
    func setSecureContentEnabled(_ enabled: Bool) {
        guard secureContentEnabled != enabled
                || secureTextField.isSecureTextEntry != enabled else {
            attachPlayerLayerToSecureCanvasIfNeeded()
            return
        }
        secureContentEnabled = enabled
        secureTextField.isSecureTextEntry = enabled
        // Toggle par canvas layer badal/der se ban sakta hai — turant
        // aur agle runloop dono me check karo. Secure OFF karne par
        // (PiP start) attach wala logic layer ko chhedta nahi agar
        // woh pehle se text field ke andar hai.
        attachPlayerLayerToSecureCanvasIfNeeded()
        DispatchQueue.main.async { [weak self] in
            self?.attachPlayerLayerToSecureCanvasIfNeeded()
            self?.setNeedsLayout()
        }
    }

    override func layoutSubviews() {
        super.layoutSubviews()
        secureTextField.frame = bounds
        attachPlayerLayerToSecureCanvasIfNeeded()
        // Text field apna canvas is layout pass ke baad set karta
        // hai; canvas ka frame badla ho to player layer ka offset
        // agle runloop me theek kar lo (ye view layout dobara
        // trigger nahi karta, loop nahi banega).
        DispatchQueue.main.async { [weak self] in
            self?.attachPlayerLayerToSecureCanvasIfNeeded()
        }
    }

    override func didMoveToWindow() {
        super.didMoveToWindow()
        if window != nil {
            // Window me aane par hi canvas layer pakka banta hai.
            attachPlayerLayerToSecureCanvasIfNeeded()
            setNeedsLayout()
        }
    }

    /// Player layer ko secure canvas ke andar rakho (upar wale
    /// comments ke rules ke saath) aur frame poori bounds par set
    /// karo. Canvas ka frame text-rect jitna chhota ho sakta hai,
    /// isliye frame canvas ke origin ke hisaab se offset karke
    /// poora player area cover kiya jata hai aur canvas ka
    /// masksToBounds band rakha jata hai taaki video clip na ho.
    private func attachPlayerLayerToSecureCanvasIfNeeded() {
        // PiP window system ki hai; layer wahan hai to use bilkul
        // mat chhedo. PiP band hone par session flag saaf karke
        // refreshSecureMode bulata hai, tab attach/layout hoga.
        guard !isLayerHostedByPiP else { return }
        let canvasLayer = secureTextField.layer.sublayers?
            .first { $0 !== playerLayer }
        // Secure toggle par purana canvas hierarchy se hat sakta
        // hai — tab player layer orphan ho jayega (superlayer hai
        // lekin window tak rishta nahi). Woh haal PiP/video tod
        // dega, isliye tab reparent zaruri hai; warna secure OFF
        // par layer ko chheda nahi jata.
        let isInsideTextField = playerLayer.superlayer.map {
            Self.isLayer($0, inside: secureTextField.layer)
        } ?? false
        if let canvasLayer {
            canvasLayer.masksToBounds = false
            if secureContentEnabled {
                if playerLayer.superlayer !== canvasLayer {
                    playerLayer.removeFromSuperlayer()
                    canvasLayer.addSublayer(playerLayer)
                }
            } else if !isInsideTextField {
                // Shuru se container canvas hi hai, secure chahe OFF ho.
                playerLayer.removeFromSuperlayer()
                canvasLayer.addSublayer(playerLayer)
            }
            // Secure OFF + layer pehle se andar hai: kuch mat karo
            // (PiP start ke pal me reparenting risky hai).
        } else if !isInsideTextField {
            // Canvas abhi bana nahi — text field ke layer me rakho,
            // canvas bante hi (layout/window/toggle check me) secure
            // ON hone par layer canvas me chala jayega.
            playerLayer.removeFromSuperlayer()
            secureTextField.layer.addSublayer(playerLayer)
        }
        layoutPlayerLayer()
    }

    private static func isLayer(_ layer: CALayer,
                                inside ancestor: CALayer) -> Bool {
        var current: CALayer? = layer
        while let candidate = current {
            if candidate === ancestor { return true }
            current = candidate.superlayer
        }
        return false
    }

    private func layoutPlayerLayer() {
        guard let superlayer = playerLayer.superlayer else { return }
        let targetFrame: CGRect
        if superlayer === secureTextField.layer {
            targetFrame = bounds
        } else {
            // Canvas ke coordinate space me poori player bounds:
            // canvas ka origin text field ke andar jahan bhi ho,
            // uska ulta offset lagao.
            targetFrame = CGRect(
                x: superlayer.bounds.origin.x - superlayer.frame.origin.x,
                y: superlayer.bounds.origin.y - superlayer.frame.origin.y,
                width: bounds.width,
                height: bounds.height)
        }
        guard playerLayer.frame != targetFrame else { return }
        // Rotation/fullscreen par implicit layer animation video ko
        // peeche kheench na le.
        CATransaction.begin()
        CATransaction.setDisableActions(true)
        playerLayer.frame = targetFrame
        CATransaction.commit()
    }
}

/// Ek episode playback ka session: player, PiP controller, capture
/// protection aur controls ki state. SwiftUI view (@StateObject) isey
/// rakhta hai; PiP chalne par EpisodePiPManager isey retain kar leta
/// hai taaki Back karne ke baad view hatne par bhi video na ruke.
final class EpisodePlayerSession: NSObject, ObservableObject {
    let player: AVPlayer
    /// Featured video jaise non-episode content par protection off
    /// rehta hai (Android me bhi FLAG_SECURE sirf course episode par
    /// lagta hai).
    let protectContent: Bool
    /// Featured video me PiP bilkul band hai (user ki requirement):
    /// PiP button nahi dikhega, auto PiP bhi nahi hoga, tab/home
    /// jaane par video pause ho jayega. Episode me default ON hai.
    let allowsPiP: Bool
    let layerView: EpisodePlayerLayerView
    private(set) var pipController: AVPictureInPictureController?

    @Published private(set) var isPlaying = false
    @Published private(set) var isBuffering = false
    @Published private(set) var isPiPActive = false
    @Published private(set) var isPiPPossible = false
    @Published private(set) var captureBlocked = false
    @Published private(set) var screenshotFlash = false
    @Published private(set) var hasEnded = false
    /// Long-press hold par 2x chal raha hai (indicator ke liye).
    @Published private(set) var isTwoXActive = false
    @Published var currentTime: Double = 0
    @Published private(set) var duration: Double = 0

    /// Inline SwiftUI view screen par hai ya nahi (PiP restore aur
    /// didStop par pause/release decide karne ke kaam aata hai).
    var isInlineVisible = false
    /// startPictureInPicture() call ho chuka hai, willStart abhi aana
    /// baaki hai — is beech view disappear ho to pause mat karo.
    private(set) var pipStartRequested = false

    private weak var inlineHostView: UIView?
    private weak var fullscreenController: EpisodeFullscreenPlayerViewController?
    private var ignorePiPStopPause = false
    /// Restore tap se PiP band ho raha hai (X se nahi) — tab inline
    /// playback continue rahega, warna pause hoga.
    private var restoringFromPiP = false
    private var timeObserver: Any?
    private var statusObservation: NSKeyValueObservation?
    private var pipPossibleObservation: NSKeyValueObservation?
    private var notificationTokens: [NSObjectProtocol] = []
    private var flashWorkItem: DispatchWorkItem?
    /// 2x se pehle ki rate — long press chhodne par yahi wapas hogi.
    private var rateBeforeTwoX: Float = 1

    var assetURL: URL? {
        (player.currentItem?.asset as? AVURLAsset)?.url
    }

    /// Play dabane ka intent hai (playing ya buffering) — capture
    /// protection aur PiP trigger isi par decide hote hain, sirf
    /// isPlaying par nahi, warna buffering ke pal me back karne se
    /// PiP miss ho jata.
    var wantsToPlay: Bool {
        player.timeControlStatus != .paused
    }

    init(player: AVPlayer, protectContent: Bool, allowsPiP: Bool = true) {
        self.player = player
        self.protectContent = protectContent
        self.allowsPiP = allowsPiP
        self.layerView = EpisodePlayerLayerView(player: player)
        super.init()

        if allowsPiP && AVPictureInPictureController.isPictureInPictureSupported() {
            let controller = AVPictureInPictureController(
                playerLayer: layerView.playerLayer)
            controller?.delegate = self
            // Home jaane / app background hone par playing video
            // khud PiP me chala jayega (iOS 14.2+ API, target iOS 16).
            controller?.canStartPictureInPictureAutomaticallyFromInline = true
            pipController = controller
            pipPossibleObservation = controller?.observe(
                \.isPictureInPicturePossible, options: [.initial, .new]
            ) { [weak self] controller, _ in
                DispatchQueue.main.async {
                    self?.isPiPPossible = controller.isPictureInPicturePossible
                }
            }
        }

        statusObservation = player.observe(
            \.timeControlStatus, options: [.initial, .new]
        ) { [weak self] _, _ in
            DispatchQueue.main.async { self?.updatePlaybackState() }
        }

        timeObserver = player.addPeriodicTimeObserver(
            forInterval: CMTime(seconds: 0.5, preferredTimescale: 600),
            queue: .main
        ) { [weak self] time in
            guard let self else { return }
            self.currentTime = time.seconds.isFinite ? time.seconds : 0
            if let itemDuration = self.player.currentItem?.duration.seconds,
               itemDuration.isFinite, itemDuration > 0 {
                self.duration = itemDuration
            }
        }

        let center = NotificationCenter.default
        notificationTokens.append(center.addObserver(
            forName: UIScreen.capturedDidChangeNotification,
            object: nil, queue: .main
        ) { [weak self] _ in
            self?.handleCaptureChange()
        })
        notificationTokens.append(center.addObserver(
            forName: UIApplication.userDidTakeScreenshotNotification,
            object: nil, queue: .main
        ) { [weak self] _ in
            self?.handleScreenshot()
        })
        if !allowsPiP {
            // PiP nahi hai, to Home/background jaane par featured
            // video pause ho jaye — peeche awaaz na chalti rahe.
            notificationTokens.append(center.addObserver(
                forName: UIApplication.didEnterBackgroundNotification,
                object: nil, queue: .main
            ) { [weak self] _ in
                self?.endTwoX()
                self?.player.pause()
                self?.refreshSecureMode()
            })
        }
        notificationTokens.append(center.addObserver(
            forName: AVPlayerItem.didPlayToEndTimeNotification,
            object: player.currentItem, queue: .main
        ) { [weak self] _ in
            self?.hasEnded = true
            self?.updatePlaybackState()
        })

        updatePlaybackState()
        // Recording pehle se ON hai aur autoplay shuru ho chuka hai
        // to pehle frame se hi block karo.
        enforceCaptureProtectionIfNeeded()
    }

    deinit {
        if let timeObserver {
            player.removeTimeObserver(timeObserver)
        }
        statusObservation?.invalidate()
        pipPossibleObservation?.invalidate()
        notificationTokens.forEach {
            NotificationCenter.default.removeObserver($0)
        }
        flashWorkItem?.cancel()
    }

    // MARK: - Playback controls

    func togglePlay() {
        if wantsToPlay {
            // 2x hold ke beech pause ho to rate/flag saaf karo,
            // warna resume par video 2x par atka rahega.
            endTwoX()
            player.pause()
            refreshSecureMode()
        } else {
            play()
        }
    }

    func play() {
        AudioSessionManager.activatePlayback()
        // Recording/mirroring chal raha hai to play hi mat hone do —
        // warna overlay hat-te hi content record ho jayega.
        if protectContent && UIScreen.main.isCaptured {
            captureBlocked = true
            isTwoXActive = false
            player.pause()
            refreshSecureMode()
            return
        }
        captureBlocked = false
        if hasEnded {
            hasEnded = false
            player.seek(to: .zero)
        }
        // play() rate ko 1 par le aata hai — purana 2x flag saaf karo.
        isTwoXActive = false
        player.play()
        refreshSecureMode()
    }

    func seek(to seconds: Double) {
        guard duration > 0 else { return }
        let target = min(max(seconds, 0), duration)
        currentTime = target
        if target < duration { hasEnded = false }
        player.seek(
            to: CMTime(seconds: target, preferredTimescale: 600),
            toleranceBefore: CMTime(seconds: 0.5, preferredTimescale: 600),
            toleranceAfter: CMTime(seconds: 0.5, preferredTimescale: 600)
        )
    }

    /// ±10s buttons / double-tap seek. currentTime 0.5s wale
    /// observer se purana ho sakta hai, isliye base player ki asal
    /// position hai; bounds clamp seek(to:) karta hai (0...duration).
    /// Duration pata na ho to false — UI indicator nahi dikhayega.
    @discardableResult
    func seek(by delta: Double) -> Bool {
        guard duration > 0 else { return false }
        let now = player.currentTime().seconds
        seek(to: (now.isFinite ? now : currentTime) + delta)
        return true
    }

    // MARK: - Long-press 2x

    /// Hold shuru: sirf playing/buffering (wantsToPlay) par rate 2x.
    /// Paused par kuch nahi hota — rate set karna AVPlayer ko play
    /// kar deta, isliye paused long-press bilkul ignore hai.
    @discardableResult
    func beginTwoX() -> Bool {
        guard wantsToPlay else { return false }
        guard !isTwoXActive else { return true }
        rateBeforeTwoX = player.rate > 0 ? player.rate : 1
        isTwoXActive = true
        player.rate = 2
        return true
    }

    /// Hold chhoda: purani rate wapas. Beech me pause ho gaya ho to
    /// rate set mat karo (woh playback resume kar dega), sirf flag
    /// saaf karo.
    func endTwoX() {
        guard isTwoXActive else { return }
        isTwoXActive = false
        if wantsToPlay {
            player.rate = rateBeforeTwoX
        }
    }

    /// Secure layer sirf tab ON jab protected episode playing/
    /// buffering ho aur PiP na chal raha ho na start ho raha ho
    /// (PiP priority — EpisodePlayerLayerView ke comments dekho).
    /// Har state change par bulaya jata hai taaki koi raasta
    /// (pause, end, capture block, PiP start/stop/fail) choot na jaye.
    private func refreshSecureMode() {
        let secureEnabled = protectContent && wantsToPlay
            && !isPiPActive && !pipStartRequested
        if isPiPActive || pipStartRequested {
            // Pehle secure OFF + attach check (layer abhi inline
            // hierarchy me hai), phir PiP flag — taaki PiP ke dauraan
            // layout check layer ko PiP window se wapas na kheenche.
            layerView.setSecureContentEnabled(secureEnabled)
            layerView.isLayerHostedByPiP = true
        } else {
            // PiP band: pehle flag saaf, phir secure/attach/layout —
            // system layer ko inline hierarchy me lauta chuka hota hai.
            layerView.isLayerHostedByPiP = false
            layerView.setSecureContentEnabled(secureEnabled)
        }
    }

    private func updatePlaybackState() {
        isPlaying = player.timeControlStatus == .playing
        isBuffering = player.timeControlStatus == .waitingToPlayAtSpecifiedRate
        if isPlaying { hasEnded = false }
        if player.timeControlStatus == .paused {
            // End/capture/PiP-X se pause: 2x flag saaf, rate ko haath
            // nahi (rate > 0 set karna resume kar dega).
            isTwoXActive = false
        }
        refreshSecureMode()
    }

    // MARK: - Capture protection (sirf playing state me)

    /// View appear / session bante time: recording ON hai aur video
    /// chal raha hai to turant block + pause. Paused hai to kuch
    /// mat karo — screenshot normal rahega.
    func enforceCaptureProtectionIfNeeded() {
        guard protectContent, UIScreen.main.isCaptured, wantsToPlay else {
            return
        }
        captureBlocked = true
        player.pause()
        refreshSecureMode()
    }

    private func handleCaptureChange() {
        guard protectContent else { return }
        if UIScreen.main.isCaptured {
            // Sirf playing episode block hoga; paused par overlay
            // nahi aayega. Lekin captureBlocked ke kaaran pause hue
            // baad overlay recording band hone tak rehta hai, warna
            // paused frame record hota rahega.
            if wantsToPlay {
                captureBlocked = true
                // Pause se pehle secure ON tha, isliye recording ke
                // pehle frame me bhi video black hi gaya hoga; ab
                // paused hai to secure OFF, overlay protection hai.
                player.pause()
                refreshSecureMode()
                // PiP window par overlay nahi lag sakta — recording
                // start ho to PiP bhi band karo, warna paused frame
                // PiP window me record hota rahega.
                if isPiPActive || pipStartRequested {
                    pipController?.stopPictureInPicture()
                }
            }
        } else {
            captureBlocked = false
        }
    }

    private func handleScreenshot() {
        // Playing par secure layer ki wajah se us screenshot me
        // video area black aaya hoga; ye flash uske upar deterrent
        // hai. Paused state me na secure hai na flash — screenshot
        // normal chalega.
        guard protectContent, wantsToPlay else { return }
        screenshotFlash = true
        flashWorkItem?.cancel()
        let workItem = DispatchWorkItem { [weak self] in
            self?.screenshotFlash = false
        }
        flashWorkItem = workItem
        DispatchQueue.main.asyncAfter(deadline: .now() + 1.2,
                                      execute: workItem)
    }

    // MARK: - Picture in Picture

    /// Back/Close/Home par trigger: sirf playing (ya buffering)
    /// episode PiP me jayega, paused video peeche nahi chalega.
    @discardableResult
    func startPiPIfPlaying() -> Bool {
        guard wantsToPlay else { return false }
        return startPiP()
    }

    /// Manual PiP button / back trigger. Paused par bhi chal sakta
    /// hai (button ke liye), lekin capture ke time nahi — PiP window
    /// par overlay nahi lag sakta, frame record ho jayega.
    @discardableResult
    func startPiP() -> Bool {
        guard allowsPiP else { return false }
        if isPiPActive || pipStartRequested { return true }
        guard let pipController,
              pipController.isPictureInPicturePossible else {
            return false
        }
        if protectContent && UIScreen.main.isCaptured {
            // PiP window par overlay nahi lag sakta; playing hai to
            // capture handler pehle hi block + pause kar chuka hoga.
            return false
        }
        // View hatne ke baad bhi session/player/controller zinda
        // rahein, warna PiP turant band ho jata hai.
        pipStartRequested = true
        // PiP priority: transition snapshot se pehle secure OFF,
        // warna PiP window me video blank dikh sakta hai. PiP band/
        // fail hone par delegate refreshSecureMode se wapas ON karega
        // agar tab bhi playing hai.
        refreshSecureMode()
        EpisodePiPManager.shared.retain(self)
        AudioSessionManager.activatePlayback()
        pipController.startPictureInPicture()
        return true
    }

    func togglePiP() {
        if isPiPActive || pipStartRequested {
            pipController?.stopPictureInPicture()
        } else {
            startPiP()
        }
    }

    /// Naya episode/session aa gaya hai to purana PiP band karo —
    /// do episode ki awaaz ek saath nahi chalni chahiye.
    func stopPiPAndPauseForReplacement() {
        ignorePiPStopPause = true
        pipStartRequested = false
        pipController?.stopPictureInPicture()
        player.pause()
        refreshSecureMode()
    }

    /// Inline view gaya aur PiP bhi nahi chala (paused tha ya PiP
    /// possible nahi tha, jaise buffering ke pehle pal me) — pause.
    func pauseForDisappear() {
        guard !isPiPActive, !pipStartRequested,
              fullscreenController == nil else { return }
        player.pause()
        refreshSecureMode()
    }

    // MARK: - Layer hosting (inline <-> fullscreen)

    func attachLayer(to host: UIView) {
        inlineHostView = host
        // Fullscreen khula hai to SwiftUI update layer ko wapas
        // inline kheench na le.
        guard fullscreenController == nil else { return }
        pinLayerView(to: host)
    }

    func inlineHostDidDismantle(_ host: UIView) {
        if inlineHostView === host {
            inlineHostView = nil
        }
    }

    private func pinLayerView(to host: UIView) {
        guard layerView.superview !== host else { return }
        layerView.removeFromSuperview()
        layerView.translatesAutoresizingMaskIntoConstraints = false
        host.addSubview(layerView)
        NSLayoutConstraint.activate([
            layerView.topAnchor.constraint(equalTo: host.topAnchor),
            layerView.bottomAnchor.constraint(equalTo: host.bottomAnchor),
            layerView.leadingAnchor.constraint(equalTo: host.leadingAnchor),
            layerView.trailingAnchor.constraint(equalTo: host.trailingAnchor)
        ])
    }

    // MARK: - Fullscreen (native VideoPlayer ke fullscreen ka badla)

    func presentFullscreen(completion: ((Bool) -> Void)? = nil) {
        if fullscreenController != nil {
            // Fullscreen pehle se khula hai (PiP wahi se start hua
            // tha) — restore ka matlab bas PiP band hona hai.
            completion?(true)
            return
        }
        guard let presenter = EpisodePiPManager.topViewController() else {
            completion?(false)
            return
        }
        let controller = EpisodeFullscreenPlayerViewController(session: self)
        fullscreenController = controller
        controller.modalPresentationStyle = .fullScreen
        presenter.present(controller, animated: false) {
            completion?(true)
        }
    }

    /// Fullscreen VC ne layer ko apne view me lagaya hai.
    func attachLayerToFullscreen(_ host: UIView) {
        pinLayerView(to: host)
    }

    func fullscreenDidClose() {
        fullscreenController = nil
        if let inlineHostView {
            pinLayerView(to: inlineHostView)
        } else {
            layerView.removeFromSuperview()
        }
        // Inline bhi nahi, PiP bhi nahi — user ne player band kiya
        // hai, pause karke retention chhodo.
        if !isInlineVisible && !isPiPActive && !pipStartRequested {
            player.pause()
            EpisodePiPManager.shared.release(self)
        }
        refreshSecureMode()
    }
}

extension EpisodePlayerSession: AVPictureInPictureControllerDelegate {
    func pictureInPictureControllerWillStartPictureInPicture(
        _ pictureInPictureController: AVPictureInPictureController
    ) {
        isPiPActive = true
        restoringFromPiP = false
        // Auto-PiP (Home jaane par) yahi se aata hai, startPiP()
        // se nahi — secure yahan bhi OFF karo (PiP priority).
        refreshSecureMode()
        EpisodePiPManager.shared.retain(self)
    }

    func pictureInPictureControllerDidStartPictureInPicture(
        _ pictureInPictureController: AVPictureInPictureController
    ) {
        isPiPActive = true
        pipStartRequested = false
        refreshSecureMode()
    }

    func pictureInPictureController(
        _ pictureInPictureController: AVPictureInPictureController,
        failedToStartPictureInPictureWithError error: Error
    ) {
        isPiPActive = false
        pipStartRequested = false
        if !isInlineVisible && fullscreenController == nil {
            player.pause()
        }
        // PiP nahi chala — inline playing hai to secure wapas ON.
        refreshSecureMode()
        EpisodePiPManager.shared.release(self)
    }

    func pictureInPictureController(
        _ pictureInPictureController: AVPictureInPictureController,
        restoreUserInterfaceForPictureInPictureStopWithCompletionHandler
            completionHandler: @escaping (Bool) -> Void
    ) {
        restoringFromPiP = true
        // Inline player abhi screen par hai (PiP button se gaya tha)
        // to system khud wahi animate kar dega.
        if isInlineVisible {
            completionHandler(true)
            return
        }
        // Back karke gaya tha, inline view ja chuka hai — fullscreen
        // player present karke usi me restore karo, warna PiP band
        // hote hi video bina screen ke reh jata.
        presentFullscreen { success in
            completionHandler(success)
        }
    }

    func pictureInPictureControllerDidStopPictureInPicture(
        _ pictureInPictureController: AVPictureInPictureController
    ) {
        isPiPActive = false
        pipStartRequested = false
        if ignorePiPStopPause {
            ignorePiPStopPause = false
            refreshSecureMode()
            EpisodePiPManager.shared.release(self)
            return
        }
        if restoringFromPiP || fullscreenController != nil {
            // Restore tap se wapas inline/fullscreen aa gaya —
            // playback continue, manager ki retention chhodo.
            restoringFromPiP = false
            EpisodePiPManager.shared.release(self)
        } else {
            // PiP window ke X se band hua — inline view peeche ho
            // tab bhi playback roko, warna background me awaaz
            // chalti rahegi.
            player.pause()
            EpisodePiPManager.shared.release(self)
        }
        // Restore par playing hai to secure wapas ON; X se band
        // hua hai to paused hai, secure OFF rahega.
        refreshSecureMode()
    }
}

// MARK: - PiP manager (view ke baad bhi session zinda rakhta hai)

final class EpisodePiPManager {
    static let shared = EpisodePiPManager()

    private weak var currentSession: EpisodePlayerSession?
    private var retainedSession: EpisodePlayerSession?

    private init() {}

    /// Naya episode player screen par aaya. Purana PiP chal raha hai
    /// to use band karo; wahi episode dobara khula hai to position
    /// aur playing state naye player ko de do.
    func register(_ session: EpisodePlayerSession) {
        // Featured (PiP-off) session manager me register hi nahi
        // hota — episode PiP/currentSession ko haath nahi lagega.
        guard session.allowsPiP else { return }
        if let old = retainedSession, old !== session {
            let sameContent = old.player === session.player
                || (old.assetURL != nil && old.assetURL == session.assetURL)
            // Naya episode aaya hai ya wahi content dobara khula hai
            // tabhi purana PiP band karo; featured video khulne se
            // episode PiP nahi marna chahiye.
            guard session.protectContent || sameContent else {
                currentSession = session
                return
            }
            let oldTime = old.player.currentTime()
            let oldWasPlaying = old.wantsToPlay
            old.stopPiPAndPauseForReplacement()
            retainedSession = nil
            if sameContent {
                session.player.seek(to: oldTime)
                if oldWasPlaying {
                    session.play()
                }
            }
        }
        currentSession = session
    }

    func retain(_ session: EpisodePlayerSession) {
        retainedSession = session
        currentSession = session
    }

    func release(_ session: EpisodePlayerSession) {
        if retainedSession === session {
            retainedSession = nil
        }
        if currentSession === session && !session.isInlineVisible {
            currentSession = nil
        }
    }

    /// Course detail ke Back/Close button se: dismiss se pehle call
    /// karo, jab player layer abhi screen par hai (PiP possible hai).
    @discardableResult
    func startPiPIfPlaying() -> Bool {
        currentSession?.startPiPIfPlaying() ?? false
    }

    static func topViewController() -> UIViewController? {
        let scenes = UIApplication.shared.connectedScenes
            .compactMap { $0 as? UIWindowScene }
        let window = scenes.flatMap { $0.windows }.first { $0.isKeyWindow }
            ?? scenes.first?.windows.first
        var top = window?.rootViewController
        while true {
            if let presented = top?.presentedViewController {
                top = presented
            } else if let navigation = top as? UINavigationController,
                      let visible = navigation.visibleViewController {
                top = visible
            } else if let tab = top as? UITabBarController,
                      let selected = tab.selectedViewController {
                top = selected
            } else {
                break
            }
        }
        return top
    }
}

// MARK: - SwiftUI player view

/// Course episode ka inline player. `player` badalte hi (.id) naya
/// session banta hai, purana session PiP me hai to manager sambhalta
/// hai, warna pause ho jata hai.
struct EpisodeVideoPlayerView: View {
    let player: AVPlayer
    var protectContent: Bool = true
    /// Featured video ke liye false: PiP button/auto-PiP band,
    /// baaki controls episode jaise hi.
    var allowsPiP: Bool = true

    var body: some View {
        EpisodePlayerContentView(player: player,
                                 protectContent: protectContent,
                                 allowsPiP: allowsPiP)
            .id(ObjectIdentifier(player))
    }
}

private struct EpisodePlayerContentView: View {
    @StateObject private var session: EpisodePlayerSession
    @State private var controlsVisible = true
    @State private var isScrubbing = false
    @State private var scrubTime: Double = 0
    @State private var hideControlsTask: Task<Void, Never>?
    /// Double-tap/button seek ka chhota indicator ("-10s"/"+10s").
    @State private var seekIndicatorText: String?
    @State private var seekIndicatorOnLeft = false
    @State private var seekIndicatorTask: Task<Void, Never>?
    /// Long-press: pressing shuru hone par timer, 0.35s hold pura
    /// ho tabhi 2x (chhota tap galti se 2x na kare).
    @State private var longPressTask: Task<Void, Never>?
    @State private var longPressTwoXStarted = false
    /// Long-press chhodne par tap gesture controls toggle na kar de.
    /// Timestamp isliye ki tap fire hi na ho to agla asli tap na mare.
    @State private var suppressTapUntil = Date.distantPast

    init(player: AVPlayer, protectContent: Bool, allowsPiP: Bool) {
        _session = StateObject(wrappedValue: EpisodePlayerSession(
            player: player, protectContent: protectContent,
            allowsPiP: allowsPiP))
    }

    var body: some View {
        GeometryReader { geometry in
            ZStack {
                Color.black
                EpisodePlayerLayerHost(session: session)
                    .blur(radius: session.captureBlocked
                          || session.screenshotFlash ? 24 : 0)
                if session.captureBlocked {
                    captureOverlay
                } else if session.screenshotFlash {
                    screenshotOverlay
                }
                if session.isBuffering && !session.captureBlocked {
                    ProgressView()
                        .tint(.white)
                }
                // Gesture catcher controls ke NEECHE hai: buttons/
                // slider par tap/hold unhi ko milega, khaali video
                // area par single-tap (controls toggle), double-tap
                // (±10s) aur long-press (2x) yahan aayenge.
                gestureCatcher(width: geometry.size.width)
                if controlsVisible {
                    controls
                }
                if let seekIndicatorText {
                    seekIndicator(text: seekIndicatorText)
                }
                if session.isTwoXActive {
                    twoXIndicator
                }
            }
            .frame(width: geometry.size.width,
                   height: geometry.size.height)
            .animation(.easeInOut(duration: 0.2),
                       value: session.captureBlocked)
            .animation(.easeInOut(duration: 0.2),
                       value: session.screenshotFlash)
            .animation(.easeInOut(duration: 0.15),
                       value: seekIndicatorText)
            .animation(.easeInOut(duration: 0.15),
                       value: session.isTwoXActive)
            .onAppear {
                session.isInlineVisible = true
                EpisodePiPManager.shared.register(session)
                session.enforceCaptureProtectionIfNeeded()
                scheduleHideControls()
            }
            .onDisappear {
                session.isInlineVisible = false
                hideControlsTask?.cancel()
                seekIndicatorTask?.cancel()
                longPressTask?.cancel()
                session.endTwoX()
                // Swipe-back / tab switch: episode playing hai to PiP
                // me bhejo, warna pause. Featured (allowsPiP=false)
                // me startPiPIfPlaying false dega, video pause hoga.
                // Back button pehle hi PiP start kar chuka hota hai,
                // tab startPiPIfPlaying true dekar pause rokta hai.
                if !session.startPiPIfPlaying() {
                    session.pauseForDisappear()
                }
            }
        }
    }

    // MARK: Gestures (single/double tap + long-press 2x)

    private func gestureCatcher(width: CGFloat) -> some View {
        Color.clear
            .contentShape(Rectangle())
            // Double-tap ko priority: single-tap tabhi chalega jab
            // double-tap fail ho jaye, isliye controls toggle me
            // halki si (double-tap window jitni) der lagti hai —
            // badle me double-tap par controls flicker nahi karte.
            // SpatialTapGesture iOS 16+ hai (location chahiye tha,
            // onTapGesture ka location wala version iOS 17+ hai).
            .gesture(
                SpatialTapGesture(count: 2)
                    .exclusively(before: TapGesture(count: 1))
                    .onEnded { value in
                        switch value {
                        case .first(let spatial):
                            handleDoubleTap(locationX: spatial.location.x,
                                            width: width)
                        case .second(_):
                            handleSingleTap()
                        }
                    }
            )
            // pressing=true touch-down par aata hai, isliye 2x turant
            // nahi — 0.35s hold pura hone par timer se shuru hota
            // hai; usse pehle chhod diya to timer cancel, tap normal.
            .onLongPressGesture(
                minimumDuration: 0.35,
                pressing: { pressing in
                    handleLongPressPressing(pressing)
                },
                perform: {}
            )
    }

    private func handleSingleTap() {
        // Long-press chhodne wala tap controls toggle na kare.
        guard Date() >= suppressTapUntil else { return }
        withAnimation(.easeInOut(duration: 0.2)) {
            controlsVisible.toggle()
        }
        scheduleHideControls()
    }

    private func handleDoubleTap(locationX: CGFloat, width: CGFloat) {
        guard !session.captureBlocked else { return }
        let onLeft = locationX < width / 2
        seekAndShowIndicator(by: onLeft ? -10 : 10, onLeft: onLeft)
        scheduleHideControls()
    }

    private func handleLongPressPressing(_ pressing: Bool) {
        if pressing {
            longPressTask?.cancel()
            longPressTask = Task {
                try? await Task.sleep(nanoseconds: 350_000_000)
                guard !Task.isCancelled else { return }
                // Slider scrub karte hue hold ho raha hai to 2x nahi.
                guard !isScrubbing, !session.captureBlocked else { return }
                // Paused par beginTwoX false dega (play nahi hoga),
                // lekin hold pura hua hai isliye release wala tap
                // phir bhi suppress rahega.
                longPressTwoXStarted = session.beginTwoX()
                suppressTapUntil = Date().addingTimeInterval(0.6)
            }
        } else {
            longPressTask?.cancel()
            longPressTask = nil
            if longPressTwoXStarted {
                session.endTwoX()
                longPressTwoXStarted = false
                suppressTapUntil = Date().addingTimeInterval(0.6)
            }
        }
    }

    private func seekAndShowIndicator(by delta: Double, onLeft: Bool) {
        guard session.seek(by: delta) else { return }
        seekIndicatorOnLeft = onLeft
        seekIndicatorText = delta < 0 ? "-10s" : "+10s"
        seekIndicatorTask?.cancel()
        seekIndicatorTask = Task {
            try? await Task.sleep(nanoseconds: 650_000_000)
            guard !Task.isCancelled else { return }
            seekIndicatorText = nil
        }
    }

    private func seekIndicator(text: String) -> some View {
        HStack {
            if seekIndicatorOnLeft {
                seekIndicatorPill(text: text)
            }
            Spacer()
            if !seekIndicatorOnLeft {
                seekIndicatorPill(text: text)
            }
        }
        .padding(.horizontal, 28)
        .allowsHitTesting(false)
        .transition(.opacity)
    }

    private func seekIndicatorPill(text: String) -> some View {
        VStack(spacing: 2) {
            Image(systemName: seekIndicatorOnLeft
                  ? "gobackward.10" : "goforward.10")
                .font(.system(size: 26, weight: .semibold))
            Text(text)
                .font(.system(size: 12, weight: .bold))
                .monospacedDigit()
        }
        .foregroundStyle(.white)
        .padding(.horizontal, 14)
        .padding(.vertical, 10)
        .background(Color.black.opacity(0.45))
        .clipShape(RoundedRectangle(cornerRadius: 14))
    }

    private var twoXIndicator: some View {
        VStack {
            HStack(spacing: 4) {
                Text("2x")
                    .font(.system(size: 13, weight: .bold))
                    .monospacedDigit()
                Image(systemName: "forward.fill")
                    .font(.system(size: 10, weight: .bold))
            }
            .foregroundStyle(.white)
            .padding(.horizontal, 10)
            .padding(.vertical, 5)
            .background(Color.black.opacity(0.5))
            .clipShape(Capsule())
            Spacer()
        }
        .padding(.top, 12)
        .allowsHitTesting(false)
        .transition(.opacity)
    }

    // MARK: Overlays

    private var captureOverlay: some View {
        ZStack {
            Color.black.opacity(0.92)
            VStack(spacing: 8) {
                Image(systemName: "eye.slash.fill")
                    .font(.system(size: 32))
                    .foregroundStyle(.white)
                Text("Screen recording blocked")
                    .font(.system(size: 15, weight: .bold))
                    .foregroundStyle(.white)
                Text("Recording band karke play dabao.")
                    .font(.system(size: 12))
                    .foregroundStyle(Color.white.opacity(0.75))
            }
            .padding(.horizontal, 24)
            .multilineTextAlignment(.center)
        }
    }

    private var screenshotOverlay: some View {
        ZStack {
            Color.black.opacity(0.92)
            VStack(spacing: 8) {
                Image(systemName: "camera.fill")
                    .font(.system(size: 30))
                    .foregroundStyle(.white)
                Text("Screenshots are not allowed while playing")
                    .font(.system(size: 14, weight: .bold))
                    .foregroundStyle(.white)
            }
            .padding(.horizontal, 24)
            .multilineTextAlignment(.center)
        }
        .transition(.opacity)
    }

    // MARK: Controls (native VideoPlayer ki jagah custom, taaki
    // AVPlayerLayer seedha PiP controller ko mil sake)

    private var controls: some View {
        VStack {
            HStack(spacing: 8) {
                Spacer()
                // Native VideoPlayer hatne se AirPlay na jaye.
                EpisodeRoutePicker()
                    .frame(width: 38, height: 38)
                    .background(Color.black.opacity(0.35))
                    .clipShape(Circle())
                if session.allowsPiP {
                    controlButton(
                        systemImage: session.isPiPActive
                            ? "pip.exit" : "pip.enter",
                        label: session.isPiPActive
                            ? "Exit Picture in Picture"
                            : "Picture in Picture"
                    ) {
                        session.togglePiP()
                        scheduleHideControls()
                    }
                    .disabled(!session.isPiPPossible && !session.isPiPActive)
                    .opacity(session.isPiPPossible || session.isPiPActive
                             ? 1 : 0.4)
                }
                controlButton(systemImage: "arrow.up.left.and.arrow.down.right",
                              label: "Full screen") {
                    session.presentFullscreen()
                }
            }
            Spacer()
            if !session.captureBlocked {
                // Center row: -10s, bada play/pause, +10s.
                HStack(spacing: 36) {
                    seekButton(systemImage: "gobackward.10",
                               label: "Back 10 seconds", delta: -10)
                    Button {
                        session.togglePlay()
                        scheduleHideControls()
                    } label: {
                        Image(systemName: session.wantsToPlay
                              ? "pause.circle.fill" : "play.circle.fill")
                            .font(.system(size: 56))
                            .foregroundStyle(.white.opacity(0.92))
                    }
                    .buttonStyle(.plain)
                    .accessibilityLabel(session.wantsToPlay
                                        ? "Pause" : "Play")
                    seekButton(systemImage: "goforward.10",
                               label: "Forward 10 seconds", delta: 10)
                }
                Spacer()
            }
            HStack(spacing: 10) {
                Button {
                    session.togglePlay()
                    scheduleHideControls()
                } label: {
                    Image(systemName: session.wantsToPlay
                          ? "pause.fill" : "play.fill")
                        .font(.system(size: 20, weight: .semibold))
                        .foregroundStyle(.white)
                        .frame(width: 36, height: 36)
                        .contentShape(Rectangle())
                }
                .buttonStyle(.plain)
                .accessibilityLabel(session.wantsToPlay ? "Pause" : "Play")

                Text(Self.timeText(isScrubbing
                                   ? scrubTime : session.currentTime))
                    .font(.system(size: 11, weight: .semibold))
                    .foregroundStyle(.white)
                    .monospacedDigit()

                Slider(
                    value: Binding(
                        get: {
                            min(isScrubbing ? scrubTime : session.currentTime,
                                max(session.duration, 1))
                        },
                        set: { scrubTime = $0 }
                    ),
                    in: 0...max(session.duration, 1)
                ) { editing in
                    isScrubbing = editing
                    if !editing {
                        session.seek(to: scrubTime)
                    }
                    scheduleHideControls()
                }
                .tint(.white)
                .disabled(session.duration <= 0)

                Text(Self.timeText(session.duration))
                    .font(.system(size: 11, weight: .semibold))
                    .foregroundStyle(Color.white.opacity(0.8))
                    .monospacedDigit()
            }
        }
        .padding(10)
        .background(
            VStack(spacing: 0) {
                LinearGradient(colors: [.black.opacity(0.45), .clear],
                               startPoint: .top, endPoint: .bottom)
                    .frame(height: 56)
                Spacer()
                LinearGradient(colors: [.clear, .black.opacity(0.55)],
                               startPoint: .top, endPoint: .bottom)
                    .frame(height: 72)
            }
            .allowsHitTesting(false)
        )
        .transition(.opacity)
    }

    private func seekButton(systemImage: String, label: String,
                            delta: Double) -> some View {
        Button {
            seekAndShowIndicator(by: delta, onLeft: delta < 0)
            scheduleHideControls()
        } label: {
            Image(systemName: systemImage)
                .font(.system(size: 34, weight: .semibold))
                .foregroundStyle(.white.opacity(0.92))
                .frame(width: 48, height: 48)
                .contentShape(Rectangle())
        }
        .buttonStyle(.plain)
        .accessibilityLabel(label)
        .disabled(session.duration <= 0)
        .opacity(session.duration > 0 ? 1 : 0.4)
    }

    private func controlButton(systemImage: String, label: String,
                               action: @escaping () -> Void) -> some View {
        Button(action: action) {
            Image(systemName: systemImage)
                .font(.system(size: 17, weight: .semibold))
                .foregroundStyle(.white)
                .frame(width: 38, height: 38)
                .background(Color.black.opacity(0.35))
                .clipShape(Circle())
                .contentShape(Circle())
        }
        .buttonStyle(.plain)
        .accessibilityLabel(label)
    }

    private func scheduleHideControls() {
        hideControlsTask?.cancel()
        hideControlsTask = Task {
            try? await Task.sleep(nanoseconds: 3_000_000_000)
            guard !Task.isCancelled else { return }
            // Paused par controls dikhte rahein, playing par chhup jayein.
            if session.wantsToPlay && !isScrubbing {
                withAnimation(.easeInOut(duration: 0.2)) {
                    controlsVisible = false
                }
            }
        }
    }

    private static func timeText(_ seconds: Double) -> String {
        guard seconds.isFinite, seconds > 0 else { return "0:00" }
        let total = Int(seconds)
        let hours = total / 3600
        let minutes = (total % 3600) / 60
        let secs = total % 60
        if hours > 0 {
            return String(format: "%d:%02d:%02d", hours, minutes, secs)
        }
        return String(format: "%d:%02d", minutes, secs)
    }
}

/// Session ke layerView ko SwiftUI me host karta hai. Fullscreen/PiP
/// restore ke time wahi layerView dusre host me chala jata hai.
private struct EpisodePlayerLayerHost: UIViewRepresentable {
    let session: EpisodePlayerSession

    final class Coordinator {
        weak var session: EpisodePlayerSession?
        init(session: EpisodePlayerSession) { self.session = session }
    }

    func makeCoordinator() -> Coordinator {
        Coordinator(session: session)
    }

    func makeUIView(context: Context) -> UIView {
        let container = UIView()
        container.backgroundColor = .black
        session.attachLayer(to: container)
        return container
    }

    func updateUIView(_ uiView: UIView, context: Context) {
        session.attachLayer(to: uiView)
    }

    static func dismantleUIView(_ uiView: UIView,
                                coordinator: Coordinator) {
        coordinator.session?.inlineHostDidDismantle(uiView)
    }
}

// MARK: - Fullscreen player (restore + expand button)

/// PiP se restore hone par ya expand dabane par ye fullscreen player
/// khulta hai — wahi layerView yahan reparent ho jata hai, isliye
/// playback bina ruke continue rehta hai.
final class EpisodeFullscreenPlayerViewController: UIViewController,
    UIGestureRecognizerDelegate {
    private let session: EpisodePlayerSession
    private var playButton: UIButton?
    private var captureOverlay: UIView?
    private var seekIndicatorLabel: UILabel?
    private var seekIndicatorCenterX: NSLayoutConstraint?
    private var twoXLabel: UILabel?
    private var longPressRecognizer: UILongPressGestureRecognizer?
    private var seekIndicatorWorkItem: DispatchWorkItem?
    /// Long-press chhodne wala tap play/pause toggle na kar de.
    private var suppressTapUntil = Date.distantPast
    private var cancellables: Set<AnyCancellable> = []

    init(session: EpisodePlayerSession) {
        self.session = session
        super.init(nibName: nil, bundle: nil)
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    override var prefersStatusBarHidden: Bool { true }

    override func viewWillDisappear(_ animated: Bool) {
        super.viewWillDisappear(animated)
        // Fullscreen band/PiP me jaate time 2x atka na rahe.
        session.endTwoX()
    }

    override func viewDidLoad() {
        super.viewDidLoad()
        view.backgroundColor = .black
        session.attachLayerToFullscreen(view)

        // Fullscreen me bhi capture protection: recording/screenshot
        // par black overlay (inline wala overlay yahan nahi dikhta).
        let overlay = UIView()
        overlay.backgroundColor = UIColor.black.withAlphaComponent(0.92)
        overlay.isHidden = true
        overlay.translatesAutoresizingMaskIntoConstraints = false
        let overlayLabel = UILabel()
        overlayLabel.text = "Screen recording blocked"
        overlayLabel.textColor = .white
        overlayLabel.font = .boldSystemFont(ofSize: 16)
        overlayLabel.textAlignment = .center
        overlayLabel.translatesAutoresizingMaskIntoConstraints = false
        overlay.addSubview(overlayLabel)
        view.addSubview(overlay)
        captureOverlay = overlay
        NSLayoutConstraint.activate([
            overlay.topAnchor.constraint(equalTo: view.topAnchor),
            overlay.bottomAnchor.constraint(equalTo: view.bottomAnchor),
            overlay.leadingAnchor.constraint(equalTo: view.leadingAnchor),
            overlay.trailingAnchor.constraint(equalTo: view.trailingAnchor),
            overlayLabel.centerXAnchor.constraint(
                equalTo: overlay.centerXAnchor),
            overlayLabel.centerYAnchor.constraint(
                equalTo: overlay.centerYAnchor)
        ])

        // Double-tap left/right = -10s/+10s. Single-tap (play/pause)
        // double ke fail hone par hi chalega, isliye usme halki der
        // hai — badle me double-tap par play/pause flicker nahi hota.
        let doubleTap = UITapGestureRecognizer(
            target: self, action: #selector(handleDoubleTap(_:)))
        doubleTap.numberOfTapsRequired = 2
        doubleTap.delegate = self
        view.addGestureRecognizer(doubleTap)

        let tap = UITapGestureRecognizer(
            target: self, action: #selector(togglePlay))
        tap.delegate = self
        tap.require(toFail: doubleTap)
        view.addGestureRecognizer(tap)

        // Long-press hold = 2x, chhodne par 1x (paused par session
        // khud ignore karta hai, play nahi hota).
        let longPress = UILongPressGestureRecognizer(
            target: self, action: #selector(handleLongPress(_:)))
        longPress.minimumPressDuration = 0.35
        longPress.delegate = self
        longPressRecognizer = longPress
        view.addGestureRecognizer(longPress)

        let closeButton = makeButton(systemImage: "xmark",
                                     label: "Close player",
                                     action: #selector(close))
        let pipButton = makeButton(systemImage: "pip.enter",
                                   label: "Picture in Picture",
                                   action: #selector(startPiP))
        let play = makeButton(systemImage: "pause.fill",
                              label: "Play or pause",
                              action: #selector(togglePlay),
                              size: 56)
        playButton = play
        let backButton = makeButton(systemImage: "gobackward.10",
                                    label: "Back 10 seconds",
                                    action: #selector(seekBackward),
                                    size: 48, symbolPointSize: 26)
        let forwardButton = makeButton(systemImage: "goforward.10",
                                       label: "Forward 10 seconds",
                                       action: #selector(seekForward),
                                       size: 48, symbolPointSize: 26)

        // Featured (allowsPiP=false) fullscreen me PiP button hi
        // nahi dikhega, baaki controls same rahenge.
        pipButton.isHidden = !session.allowsPiP
        let topBar = UIStackView(arrangedSubviews: [closeButton, UIView(),
                                                    pipButton])
        topBar.axis = .horizontal
        topBar.alignment = .center
        topBar.translatesAutoresizingMaskIntoConstraints = false
        view.addSubview(topBar)

        // Bottom row: -10s, play/pause, +10s.
        let bottomBar = UIStackView(
            arrangedSubviews: [backButton, play, forwardButton])
        bottomBar.axis = .horizontal
        bottomBar.alignment = .center
        bottomBar.spacing = 28
        bottomBar.translatesAutoresizingMaskIntoConstraints = false
        view.addSubview(bottomBar)

        // Seek indicator ("-10s"/"+10s") aur 2x pill.
        let seekLabel = makeIndicatorLabel()
        seekIndicatorLabel = seekLabel
        view.addSubview(seekLabel)
        let seekCenterX = seekLabel.centerXAnchor.constraint(
            equalTo: view.centerXAnchor)
        seekIndicatorCenterX = seekCenterX

        let twoX = makeIndicatorLabel()
        twoX.text = "  2x >>  "
        twoXLabel = twoX
        view.addSubview(twoX)

        NSLayoutConstraint.activate([
            topBar.topAnchor.constraint(
                equalTo: view.safeAreaLayoutGuide.topAnchor, constant: 8),
            topBar.leadingAnchor.constraint(
                equalTo: view.leadingAnchor, constant: 12),
            topBar.trailingAnchor.constraint(
                equalTo: view.trailingAnchor, constant: -12),
            bottomBar.centerXAnchor.constraint(
                equalTo: view.centerXAnchor),
            bottomBar.bottomAnchor.constraint(
                equalTo: view.safeAreaLayoutGuide.bottomAnchor, constant: -24),
            seekCenterX,
            seekLabel.centerYAnchor.constraint(
                equalTo: view.centerYAnchor),
            twoX.centerXAnchor.constraint(equalTo: view.centerXAnchor),
            twoX.topAnchor.constraint(
                equalTo: view.safeAreaLayoutGuide.topAnchor, constant: 12)
        ])

        session.$isPlaying
            .receive(on: DispatchQueue.main)
            .sink { [weak self] isPlaying in
                self?.updatePlayButton(isPlaying: isPlaying)
            }
            .store(in: &cancellables)
        updatePlayButton(isPlaying: session.isPlaying)

        session.$captureBlocked
            .receive(on: DispatchQueue.main)
            .sink { [weak self] _ in self?.updateCaptureOverlay() }
            .store(in: &cancellables)
        session.$screenshotFlash
            .receive(on: DispatchQueue.main)
            .sink { [weak self] _ in self?.updateCaptureOverlay() }
            .store(in: &cancellables)
        updateCaptureOverlay()

        session.$isTwoXActive
            .receive(on: DispatchQueue.main)
            .sink { [weak self] isActive in
                self?.twoXLabel?.isHidden = !isActive
            }
            .store(in: &cancellables)
        twoXLabel?.isHidden = !session.isTwoXActive
    }

    private func updateCaptureOverlay() {
        captureOverlay?.isHidden = !(session.captureBlocked
                                     || session.screenshotFlash)
    }

    private func makeIndicatorLabel() -> UILabel {
        let label = UILabel()
        label.textColor = .white
        label.font = .boldSystemFont(ofSize: 15)
        label.textAlignment = .center
        label.backgroundColor = UIColor.black.withAlphaComponent(0.5)
        label.layer.cornerRadius = 14
        label.layer.masksToBounds = true
        label.isHidden = true
        label.translatesAutoresizingMaskIntoConstraints = false
        label.heightAnchor.constraint(equalToConstant: 32).isActive = true
        return label
    }

    private func makeButton(systemImage: String, label: String,
                            action: Selector,
                            size: CGFloat = 38,
                            symbolPointSize: CGFloat? = nil) -> UIButton {
        let button = UIButton(type: .system)
        if let symbolPointSize {
            let config = UIImage.SymbolConfiguration(
                pointSize: symbolPointSize, weight: .semibold)
            button.setImage(
                UIImage(systemName: systemImage, withConfiguration: config),
                for: .normal)
        } else {
            button.setImage(UIImage(systemName: systemImage), for: .normal)
        }
        button.tintColor = .white
        button.backgroundColor = UIColor.black.withAlphaComponent(0.35)
        button.layer.cornerRadius = size / 2
        button.accessibilityLabel = label
        button.addTarget(self, action: action, for: .touchUpInside)
        button.widthAnchor.constraint(equalToConstant: size).isActive = true
        button.heightAnchor.constraint(equalToConstant: size).isActive = true
        return button
    }

    /// Button par tap ho to peeche wale tap/double-tap/long-press
    /// gesture na chalein.
    func gestureRecognizer(_ gestureRecognizer: UIGestureRecognizer,
                           shouldReceive touch: UITouch) -> Bool {
        !(touch.view is UIButton)
    }

    /// Long-press tap/double-tap ke saath saath pehchana jaye, taaki
    /// hold ke baad release wala tap suppressTapUntil se ruk sake.
    func gestureRecognizer(
        _ gestureRecognizer: UIGestureRecognizer,
        shouldRecognizeSimultaneouslyWith
            otherGestureRecognizer: UIGestureRecognizer
    ) -> Bool {
        gestureRecognizer === longPressRecognizer
            || otherGestureRecognizer === longPressRecognizer
    }

    private func updatePlayButton(isPlaying: Bool) {
        playButton?.setImage(
            UIImage(systemName: isPlaying ? "pause.fill" : "play.fill"),
            for: .normal)
    }

    @objc private func togglePlay() {
        // Long-press chhodne wala tap pause na kar de. (Button se
        // aaya togglePlay bhi yahi se guzarta hai, lekin button par
        // long-press gesture chalta hi nahi, isliye woh kabhi
        // suppress window me nahi aayega.)
        guard Date() >= suppressTapUntil else { return }
        session.togglePlay()
    }

    @objc private func seekBackward() {
        seekAndShowIndicator(by: -10)
    }

    @objc private func seekForward() {
        seekAndShowIndicator(by: 10)
    }

    @objc private func handleDoubleTap(
        _ recognizer: UITapGestureRecognizer
    ) {
        guard !session.captureBlocked else { return }
        let onLeft = recognizer.location(in: view).x < view.bounds.width / 2
        seekAndShowIndicator(by: onLeft ? -10 : 10)
    }

    @objc private func handleLongPress(
        _ recognizer: UILongPressGestureRecognizer
    ) {
        switch recognizer.state {
        case .began:
            // Paused par beginTwoX false dega — play nahi hoga,
            // lekin release wala tap phir bhi suppress rahega.
            _ = session.beginTwoX()
            suppressTapUntil = Date().addingTimeInterval(0.6)
        case .ended, .cancelled, .failed:
            session.endTwoX()
            suppressTapUntil = Date().addingTimeInterval(0.6)
        default:
            break
        }
    }

    private func seekAndShowIndicator(by delta: Double) {
        guard session.seek(by: delta) else { return }
        seekIndicatorLabel?.text = delta < 0 ? "  -10s  " : "  +10s  "
        seekIndicatorCenterX?.constant = delta < 0 ? -90 : 90
        seekIndicatorLabel?.isHidden = false
        seekIndicatorWorkItem?.cancel()
        let workItem = DispatchWorkItem { [weak self] in
            self?.seekIndicatorLabel?.isHidden = true
        }
        seekIndicatorWorkItem = workItem
        DispatchQueue.main.asyncAfter(deadline: .now() + 0.65,
                                      execute: workItem)
    }

    @objc private func startPiP() {
        // PiP window aa jayega; ye fullscreen peeche khula rahega,
        // restore dabane par wapas yahi dikhega.
        session.startPiP()
    }

    @objc private func close() {
        dismiss(animated: true) { [session] in
            session.fullscreenDidClose()
        }
    }
}

/// AirPlay route picker (native VideoPlayer controls ka badla).
private struct EpisodeRoutePicker: UIViewRepresentable {
    func makeUIView(context: Context) -> AVRoutePickerView {
        let picker = AVRoutePickerView()
        picker.tintColor = .white
        picker.activeTintColor = .white
        picker.accessibilityLabel = "AirPlay"
        return picker
    }

    func updateUIView(_ uiView: AVRoutePickerView, context: Context) {}
}
