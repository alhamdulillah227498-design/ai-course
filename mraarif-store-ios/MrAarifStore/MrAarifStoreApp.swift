import SwiftUI
import AVFoundation

/// Video sound fix: default AVAudioSession category (.soloAmbient)
/// silent switch ON hone par in-app video ka sound band kar deti hai —
/// video stream hota tha par awaaz nahi aati thi. .playback category
/// silent switch par bhi sound deti hai (Android ExoPlayer jaisa
/// behavior). App launch par set karo, aur player play karne se pehle
/// dobara activate karo (koi aur feature session deactivate kar de to).
enum AudioSessionManager {
    static func activatePlayback() {
        let session = AVAudioSession.sharedInstance()
        do {
            try session.setCategory(.playback, mode: .moviePlayback)
            try session.setActive(true)
        } catch {
            // Audio session fail ho to bhi app/video chalta rahe.
        }
    }
}

@main
struct MrAarifStoreApp: App {
    @StateObject private var auth = AuthManager()
    @StateObject private var repository = StoreRepository()
    @Environment(\.scenePhase) private var scenePhase

    init() {
        AudioSessionManager.activatePlayback()
        // Local notifications (admin add/update par): permission
        // launch par ek baar, background refresh handler launch
        // khatam hone se pehle register (BGTaskScheduler requirement).
        // Asli APNs push sideload IPA me nahi ho sakta — detail
        // NotificationsView.swift me LocalNotificationCenter par hai.
        LocalNotificationCenter.requestAuthorizationOnce()
        BackgroundRefreshScheduler.register()
    }

    var body: some Scene {
        WindowGroup {
            ContentView()
                .environmentObject(auth)
                .environmentObject(repository)
                .tint(AppTheme.selectedViolet)
                .onOpenURL { url in
                    auth.handleGoogleCallback(url)
                }
        }
        .onChange(of: scenePhase) { phase in
            if phase == .background {
                BackgroundRefreshScheduler.schedule()
            }
        }
    }
}
