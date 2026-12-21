import SwiftUI

@main
struct MrAarifPromptsApp: App {
    var body: some Scene {
        WindowGroup {
            ContentView()
        }
    }
}

struct ContentView: View {
    @StateObject private var model = WebViewModel()
    @State private var showSplash = true

    var body: some View {
        ZStack {
            Color.black.ignoresSafeArea()
            // Full-screen edge-to-edge: WebView notch/status-bar se
            // home-indicator tak poori screen bhare, neeche khali
            // gap na bache. Site viewport-fit=cover + env(safe-area-*)
            // padding use karti hai, aur WebView.swift header/body ke
            // liye safe-area-top padding inject karta hai taaki title
            // notch ke neeche na ghuse.
            WebView(model: model)
                .ignoresSafeArea()

            if model.progress > 0 && model.progress < 0.95 && !showSplash {
                VStack {
                    ProgressView(value: model.progress)
                        .progressViewStyle(.linear)
                        .tint(.red)
                        .animation(nil, value: model.progress)
                    Spacer()
                }
            }

            if model.loadFailed {
                VStack(spacing: 16) {
                    Text("MrAarif")
                        .font(.system(size: 34, weight: .heavy))
                        .foregroundColor(.white)
                    Text("Internet connection check karo")
                        .foregroundColor(.gray)
                    Button("Retry") { model.reload() }
                        .font(.headline)
                        .foregroundColor(.white)
                        .padding(.horizontal, 32)
                        .padding(.vertical, 12)
                        .background(Color.red)
                        .cornerRadius(24)
                }
                .frame(maxWidth: .infinity, maxHeight: .infinity)
                .background(Color.black)
                .ignoresSafeArea()
            }

            if showSplash {
                VStack(spacing: 10) {
                    (Text("Mr").foregroundColor(.white)
                        + Text("A").foregroundColor(.red)
                        + Text("arif").foregroundColor(.white))
                        .font(.system(size: 44, weight: .heavy))
                    Text("P R O M P T S")
                        .font(.system(size: 15, weight: .bold))
                        .foregroundColor(.gray)
                    ProgressView()
                        .tint(.red)
                        .padding(.top, 18)
                }
                .frame(maxWidth: .infinity, maxHeight: .infinity)
                .background(Color.black)
                .ignoresSafeArea()
                .transition(.opacity)
            }
        }
        .onReceive(model.$didCommitFirstLoad) { done in
            if done {
                withAnimation(.easeOut(duration: 0.25)) { showSplash = false }
            }
        }
        .onAppear {
            // Safety timeout: network slow ho to bhi splash 3.5s se
            // zyada na ruke.
            DispatchQueue.main.asyncAfter(deadline: .now() + 3.5) {
                withAnimation(.easeOut(duration: 0.25)) { showSplash = false }
            }
        }
    }
}
