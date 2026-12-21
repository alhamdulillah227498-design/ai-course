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
            WebView(model: model)
                .ignoresSafeArea(.container, edges: .bottom)

            if model.progress < 1.0 && !showSplash {
                VStack {
                    ProgressView(value: model.progress)
                        .progressViewStyle(.linear)
                        .tint(.red)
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
        .onReceive(model.$didFinishFirstLoad) { done in
            if done {
                withAnimation(.easeOut(duration: 0.4)) { showSplash = false }
            }
        }
        .onAppear {
            DispatchQueue.main.asyncAfter(deadline: .now() + 6) {
                withAnimation(.easeOut(duration: 0.4)) { showSplash = false }
            }
        }
    }
}
