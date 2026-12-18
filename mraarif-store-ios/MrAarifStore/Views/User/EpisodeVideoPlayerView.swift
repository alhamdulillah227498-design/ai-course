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
//   3. Secure-layer trick (UITextField isSecureTextEntry ke layer me
//      video layer) jaan-bujh kar NAHI lagaya: AVPlayerLayer ko secure
//      canvas me reparent karne se PiP controller ka layer hierarchy se
//      rishta toot sakta hai (PiP start/restore fail), private sublayer
//      structure iOS version ke hisaab se badalta hai, aur PiP window
//      phir bhi protect nahi hoti. Player/PiP todne ka risk fayde se
//      zyada hai.
// - Protection sirf playing state me active hai: paused episode par
//   screenshot/recording normal chalega (Android ki tarah).

/// AVPlayerLayer ko host karne wala UIView. PiP controller isi layer
/// se banta hai, isliye layer ka object session ke paas rehta hai —
/// SwiftUI view hatne ke baad bhi PiP isi layer se chalta hai.
final class EpisodePlayerLayerView: UIView {
    override class var layerClass: AnyClass { AVPlayerLayer.self }

    var playerLayer: AVPlayerLayer {
        // layerClass AVPlayerLayer hai, isliye ye cast hamesha chalega.
        layer as! AVPlayerLayer
    }

    init(player: AVPlayer) {
        super.init(frame: .zero)
        backgroundColor = .black
        playerLayer.player = player
        playerLayer.videoGravity = .resizeAspect
    }

    required init?(coder: NSCoder) {
        super.init(coder: coder)
        backgroundColor = .black
        playerLayer.videoGravity = .resizeAspect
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
    /// lagta hai), PiP phir bhi milta hai.
    let protectContent: Bool
    let layerView: EpisodePlayerLayerView
    private(set) var pipController: AVPictureInPictureController?

    @Published private(set) var isPlaying = false
    @Published private(set) var isBuffering = false
    @Published private(set) var isPiPActive = false
    @Published private(set) var isPiPPossible = false
    @Published private(set) var captureBlocked = false
    @Published private(set) var screenshotFlash = false
    @Published private(set) var hasEnded = false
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

    init(player: AVPlayer, protectContent: Bool) {
        self.player = player
        self.protectContent = protectContent
        self.layerView = EpisodePlayerLayerView(player: player)
        super.init()

        if AVPictureInPictureController.isPictureInPictureSupported() {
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
            player.pause()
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
            player.pause()
            return
        }
        captureBlocked = false
        if hasEnded {
            hasEnded = false
            player.seek(to: .zero)
        }
        player.play()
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

    private func updatePlaybackState() {
        isPlaying = player.timeControlStatus == .playing
        isBuffering = player.timeControlStatus == .waitingToPlayAtSpecifiedRate
        if isPlaying { hasEnded = false }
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
                player.pause()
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
        // iOS screenshot pehle save karta hai, notification baad me
        // aata hai — ye flash sirf deterrent hai, woh screenshot
        // wapas nahi hoga. Paused state me flash bhi nahi.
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
    }

    /// Inline view gaya aur PiP bhi nahi chala (paused tha ya PiP
    /// possible nahi tha, jaise buffering ke pehle pal me) — pause.
    func pauseForDisappear() {
        guard !isPiPActive, !pipStartRequested,
              fullscreenController == nil else { return }
        player.pause()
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
    }
}

extension EpisodePlayerSession: AVPictureInPictureControllerDelegate {
    func pictureInPictureControllerWillStartPictureInPicture(
        _ pictureInPictureController: AVPictureInPictureController
    ) {
        isPiPActive = true
        restoringFromPiP = false
        EpisodePiPManager.shared.retain(self)
    }

    func pictureInPictureControllerDidStartPictureInPicture(
        _ pictureInPictureController: AVPictureInPictureController
    ) {
        isPiPActive = true
        pipStartRequested = false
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

    var body: some View {
        EpisodePlayerContentView(player: player,
                                 protectContent: protectContent)
            .id(ObjectIdentifier(player))
    }
}

private struct EpisodePlayerContentView: View {
    @StateObject private var session: EpisodePlayerSession
    @State private var controlsVisible = true
    @State private var isScrubbing = false
    @State private var scrubTime: Double = 0
    @State private var hideControlsTask: Task<Void, Never>?

    init(player: AVPlayer, protectContent: Bool) {
        _session = StateObject(wrappedValue: EpisodePlayerSession(
            player: player, protectContent: protectContent))
    }

    var body: some View {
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
            if controlsVisible {
                controls
            }
        }
        .animation(.easeInOut(duration: 0.2), value: session.captureBlocked)
        .animation(.easeInOut(duration: 0.2), value: session.screenshotFlash)
        .contentShape(Rectangle())
        .onTapGesture {
            withAnimation(.easeInOut(duration: 0.2)) {
                controlsVisible.toggle()
            }
            scheduleHideControls()
        }
        .onAppear {
            session.isInlineVisible = true
            EpisodePiPManager.shared.register(session)
            session.enforceCaptureProtectionIfNeeded()
            scheduleHideControls()
        }
        .onDisappear {
            session.isInlineVisible = false
            hideControlsTask?.cancel()
            // Swipe-back / tab switch: playing hai to PiP me bhejo,
            // warna pause. Back button pehle hi PiP start kar chuka
            // hota hai, tab startPiPIfPlaying true dekar pause rokta hai.
            if !session.startPiPIfPlaying() {
                session.pauseForDisappear()
            }
        }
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
                controlButton(systemImage: "arrow.up.left.and.arrow.down.right",
                              label: "Full screen") {
                    session.presentFullscreen()
                }
            }
            Spacer()
            if !session.wantsToPlay && !session.captureBlocked {
                Button {
                    session.play()
                    scheduleHideControls()
                } label: {
                    Image(systemName: "play.circle.fill")
                        .font(.system(size: 56))
                        .foregroundStyle(.white.opacity(0.92))
                }
                .buttonStyle(.plain)
                .accessibilityLabel("Play")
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
    private var cancellables: Set<AnyCancellable> = []

    init(session: EpisodePlayerSession) {
        self.session = session
        super.init(nibName: nil, bundle: nil)
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    override var prefersStatusBarHidden: Bool { true }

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

        let tap = UITapGestureRecognizer(
            target: self, action: #selector(togglePlay))
        tap.delegate = self
        view.addGestureRecognizer(tap)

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

        let topBar = UIStackView(arrangedSubviews: [closeButton, UIView(),
                                                    pipButton])
        topBar.axis = .horizontal
        topBar.alignment = .center
        topBar.translatesAutoresizingMaskIntoConstraints = false
        view.addSubview(topBar)

        play.translatesAutoresizingMaskIntoConstraints = false
        view.addSubview(play)

        NSLayoutConstraint.activate([
            topBar.topAnchor.constraint(
                equalTo: view.safeAreaLayoutGuide.topAnchor, constant: 8),
            topBar.leadingAnchor.constraint(
                equalTo: view.leadingAnchor, constant: 12),
            topBar.trailingAnchor.constraint(
                equalTo: view.trailingAnchor, constant: -12),
            play.centerXAnchor.constraint(equalTo: view.centerXAnchor),
            play.bottomAnchor.constraint(
                equalTo: view.safeAreaLayoutGuide.bottomAnchor, constant: -24)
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
    }

    private func updateCaptureOverlay() {
        captureOverlay?.isHidden = !(session.captureBlocked
                                     || session.screenshotFlash)
    }

    private func makeButton(systemImage: String, label: String,
                            action: Selector,
                            size: CGFloat = 38) -> UIButton {
        let button = UIButton(type: .system)
        button.setImage(UIImage(systemName: systemImage), for: .normal)
        button.tintColor = .white
        button.backgroundColor = UIColor.black.withAlphaComponent(0.35)
        button.layer.cornerRadius = size / 2
        button.accessibilityLabel = label
        button.addTarget(self, action: action, for: .touchUpInside)
        button.widthAnchor.constraint(equalToConstant: size).isActive = true
        button.heightAnchor.constraint(equalToConstant: size).isActive = true
        return button
    }

    /// Button par tap ho to peeche wala tap-to-play/pause na chale.
    func gestureRecognizer(_ gestureRecognizer: UIGestureRecognizer,
                           shouldReceive touch: UITouch) -> Bool {
        !(touch.view is UIButton)
    }

    private func updatePlayButton(isPlaying: Bool) {
        playButton?.setImage(
            UIImage(systemName: isPlaying ? "pause.fill" : "play.fill"),
            for: .normal)
    }

    @objc private func togglePlay() {
        session.togglePlay()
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
