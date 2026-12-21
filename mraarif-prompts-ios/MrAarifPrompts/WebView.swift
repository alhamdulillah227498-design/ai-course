import SwiftUI
import WebKit
import UIKit

final class WebViewModel: ObservableObject {
    @Published var progress: Double = 0
    @Published var loadFailed = false
    @Published var didFinishFirstLoad = false
    // Splash first paint (didCommit) par hi hide ho, poora page
    // (images/fonts) load hone ka wait na kare.
    @Published var didCommitFirstLoad = false
    weak var webView: WKWebView?

    func reload() {
        loadFailed = false
        if webView?.url == nil {
            webView?.load(URLRequest(url: WebView.homeURL))
        } else {
            webView?.reload()
        }
    }
}

struct WebView: UIViewRepresentable {
    static let homeURL = URL(string: "https://mraarifxv.github.io/mraarif-prompts/")!
    let model: WebViewModel

    func makeCoordinator() -> Coordinator { Coordinator(model: model) }

    func makeUIView(context: Context) -> WKWebView {
        let config = WKWebViewConfiguration()
        config.allowsInlineMediaPlayback = true
        config.allowsAirPlayForMediaPlayback = true
        config.mediaTypesRequiringUserActionForPlayback = []
        config.defaultWebpagePreferences.allowsContentJavaScript = true
        // Persistent store: cache/cookies/login bane rahein, dobara
        // khulne par page cache se fast paint ho.
        config.websiteDataStore = .default()
        // Incremental rendering ON rakho taaki first paint jaldi aaye.
        config.suppressesIncrementalRendering = false
        config.dataDetectorTypes = []
        config.selectionGranularity = .dynamic
        config.ignoresViewportScaleLimits = false

        // Blob/data download bridge: site ke .md skill file aur reference
        // image downloads blob URL se hote hain, unhe native share sheet
        // se save karne ke liye intercept karo.
        let bridgeJS = """
        (function(){
          if (window.__mrDownloadBridge) return;
          window.__mrDownloadBridge = true;
          document.addEventListener('click', function(e){
            var a = e.target.closest ? e.target.closest('a[download]') : null;
            if (!a) return;
            var href = a.getAttribute('href') || '';
            if (href.indexOf('blob:') !== 0 && href.indexOf('data:') !== 0) return;
            e.preventDefault(); e.stopPropagation();
            var name = a.getAttribute('download') || 'download';
            fetch(href).then(function(r){ return r.blob(); }).then(function(blob){
              var reader = new FileReader();
              reader.onloadend = function(){
                window.webkit.messageHandlers.mrDownload.postMessage({
                  name: name, type: blob.type || '', data: reader.result
                });
              };
              reader.readAsDataURL(blob);
            }).catch(function(){});
          }, true);
        })();
        """
        let script = WKUserScript(source: bridgeJS, injectionTime: .atDocumentEnd, forMainFrameOnly: true)
        config.userContentController.addUserScript(script)

        // Smoothness + full-screen CSS: tap highlight/delay hatayo,
        // scroll native momentum par, aur edge-to-edge layout me
        // header/body ko notch (safe-area-top) ke neeche rakho jabki
        // page ka background home-indicator tak bhare — neeche khali
        // gap na bache. Site pehle se viewport-fit=cover aur
        // env(safe-area-inset-bottom) padding use karti hai.
        let smoothJS = """
        (function(){
          var s = document.createElement('style');
          s.textContent = '*{-webkit-tap-highlight-color:transparent}' +
            'html{-webkit-text-size-adjust:100%;min-height:100dvh}' +
            'body{overscroll-behavior-y:none;min-height:100dvh;' +
            'padding-top:calc(94px + env(safe-area-inset-top,0px))!important}' +
            'header{padding-top:calc(10px + env(safe-area-inset-top,0px))!important}' +
            '@media(max-width:719px){' +
            'body{padding-top:calc(80px + env(safe-area-inset-top,0px))!important}' +
            'header{padding-top:calc(8px + env(safe-area-inset-top,0px))!important}}' +
            'img{content-visibility:auto}';
          (document.head || document.documentElement).appendChild(s);
        })();
        """
        let smoothScript = WKUserScript(source: smoothJS, injectionTime: .atDocumentStart, forMainFrameOnly: true)
        config.userContentController.addUserScript(smoothScript)
        config.userContentController.add(context.coordinator, name: "mrDownload")

        let webView = WKWebView(frame: .zero, configuration: config)
        webView.navigationDelegate = context.coordinator
        webView.uiDelegate = context.coordinator
        webView.allowsBackForwardNavigationGestures = true
        // Full-screen: koi automatic safe-area inset nahi, WebView
        // poori screen (notch se home-indicator tak) bharta hai.
        // Content ki safe-area padding site CSS env() se handle hoti
        // hai, isliye neeche khali patti nahi bachegi.
        webView.scrollView.contentInsetAdjustmentBehavior = .never
        webView.scrollView.contentInset = .zero
        webView.scrollView.scrollIndicatorInsets = .zero
        webView.scrollView.verticalScrollIndicatorInsets = .zero
        webView.scrollView.horizontalScrollIndicatorInsets = .zero
        webView.autoresizingMask = [.flexibleWidth, .flexibleHeight]
        // Opaque rakho: transparent WebView har frame me extra
        // compositing karta hai, yahi sabse bada scroll-lag cause tha.
        // Background site ke default dark theme (#000) jaisa, taaki
        // overscroll/home-indicator area me alag rang ki patti na dikhe.
        webView.backgroundColor = .black
        webView.isOpaque = true
        webView.underPageBackgroundColor = .black
        webView.scrollView.backgroundColor = .black
        webView.scrollView.isOpaque = true
        // Native momentum scroll, bounce-lag nahi.
        webView.scrollView.decelerationRate = .normal
        webView.scrollView.alwaysBounceVertical = false
        webView.scrollView.alwaysBounceHorizontal = false
        webView.scrollView.bouncesZoom = false
        // Tap turant register ho, scroll ke liye touch delay na ho.
        webView.scrollView.delaysContentTouches = false
        webView.scrollView.canCancelContentTouches = true
        webView.scrollView.panGestureRecognizer.delaysTouchesBegan = false
        webView.customUserAgent = "Mozilla/5.0 (iPhone; CPU iPhone OS 17_0 like Mac OS X) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/17.0 Mobile/15E148 Safari/604.1 MrAarifPrompts/1.2"

        let refresh = UIRefreshControl()
        refresh.tintColor = .red
        refresh.addTarget(context.coordinator, action: #selector(Coordinator.pullRefresh(_:)), for: .valueChanged)
        webView.scrollView.refreshControl = refresh
        context.coordinator.refreshControl = refresh

        context.coordinator.observe(webView)
        model.webView = webView
        var request = URLRequest(url: Self.homeURL)
        request.cachePolicy = .useProtocolCachePolicy
        request.timeoutInterval = 30
        webView.load(request)
        return webView
    }

    func updateUIView(_ uiView: WKWebView, context: Context) {}

    final class Coordinator: NSObject, WKNavigationDelegate, WKUIDelegate, WKScriptMessageHandler, WKDownloadDelegate {
        let model: WebViewModel
        var refreshControl: UIRefreshControl?
        private var progressObservation: NSKeyValueObservation?
        private var downloadDestination: URL?

        init(model: WebViewModel) { self.model = model }

        func observe(_ webView: WKWebView) {
            // Progress throttle: har chhote update par SwiftUI re-render
            // scroll ko laggy karta tha. Sirf bada change publish karo.
            progressObservation = webView.observe(\.estimatedProgress, options: [.new]) { [weak self] wv, _ in
                guard let self else { return }
                let value = wv.estimatedProgress
                DispatchQueue.main.async {
                    if value >= 1.0 || abs(value - self.model.progress) >= 0.05 {
                        self.model.progress = value
                    }
                }
            }
        }

        @objc func pullRefresh(_ sender: UIRefreshControl) {
            model.webView?.reload()
        }

        // MARK: - Navigation policy

        func webView(_ webView: WKWebView,
                     decidePolicyFor navigationAction: WKNavigationAction,
                     decisionHandler: @escaping (WKNavigationActionPolicy) -> Void) {
            guard let url = navigationAction.request.url else {
                decisionHandler(.allow); return
            }
            let scheme = (url.scheme ?? "").lowercased()

            // UPI / payment / phone / mail apps external kholo
            let externalSchemes: Set<String> = ["upi", "phonepe", "gpay", "tez", "paytmmp", "paytm", "bhim", "tel", "sms", "mailto", "whatsapp"]
            if externalSchemes.contains(scheme) {
                UIApplication.shared.open(url, options: [:], completionHandler: nil)
                decisionHandler(.cancel); return
            }
            if scheme != "http" && scheme != "https" && scheme != "blob" && scheme != "data" && scheme != "about" {
                UIApplication.shared.open(url, options: [:], completionHandler: nil)
                decisionHandler(.cancel); return
            }

            if navigationAction.shouldPerformDownload {
                decisionHandler(.download); return
            }

            let host = (url.host ?? "").lowercased()
            let path = url.path.lowercased()

            // YouTube watch/shorts link aaye to in-app embed me badal do,
            // YouTube app par redirect kabhi nahi.
            if host.contains("youtube.com") || host == "youtu.be" {
                if path.hasPrefix("/embed/") {
                    decisionHandler(.allow); return
                }
                if let videoID = Self.youtubeVideoID(from: url) {
                    let embed = URL(string: "https://www.youtube-nocookie.com/embed/\(videoID)?rel=0&modestbranding=1&playsinline=1")!
                    webView.load(URLRequest(url: embed))
                    decisionHandler(.cancel); return
                }
                // Channel/subscribe page external browser/app me
                UIApplication.shared.open(url, options: [:], completionHandler: nil)
                decisionHandler(.cancel); return
            }

            // Social profiles external
            if host.contains("instagram.com") || host.contains("facebook.com") || host.contains("t.me") || host.contains("telegram.me") {
                UIApplication.shared.open(url, options: [:], completionHandler: nil)
                decisionHandler(.cancel); return
            }

            // Baaki sab (site, Supabase, fonts, thumbnails) in-app
            decisionHandler(.allow)
        }

        func webView(_ webView: WKWebView,
                     decidePolicyFor navigationResponse: WKNavigationResponse,
                     decisionHandler: @escaping (WKNavigationResponsePolicy) -> Void) {
            if !navigationResponse.canShowMIMEType {
                decisionHandler(.download); return
            }
            decisionHandler(.allow)
        }

        static func youtubeVideoID(from url: URL) -> String? {
            let host = (url.host ?? "").lowercased()
            if host == "youtu.be" {
                let id = url.path.trimmingCharacters(in: CharacterSet(charactersIn: "/"))
                return id.isEmpty ? nil : id
            }
            if url.path.hasPrefix("/shorts/") || url.path.hasPrefix("/live/") {
                let parts = url.path.split(separator: "/")
                if parts.count >= 2 { return String(parts[1]) }
            }
            if let comps = URLComponents(url: url, resolvingAgainstBaseURL: false),
               let v = comps.queryItems?.first(where: { $0.name == "v" })?.value, !v.isEmpty {
                return v
            }
            return nil
        }

        // MARK: - Load events

        func webView(_ webView: WKWebView, didCommit navigation: WKNavigation!) {
            // First paint aa gaya — splash turant hatao.
            if !model.didCommitFirstLoad {
                model.didCommitFirstLoad = true
            }
        }

        func webView(_ webView: WKWebView, didFinish navigation: WKNavigation!) {
            refreshControl?.endRefreshing()
            model.loadFailed = false
            model.didFinishFirstLoad = true
        }

        func webView(_ webView: WKWebView, didFail navigation: WKNavigation!, withError error: Error) {
            refreshControl?.endRefreshing()
        }

        func webView(_ webView: WKWebView, didFailProvisionalNavigation navigation: WKNavigation!, withError error: Error) {
            refreshControl?.endRefreshing()
            let nsError = error as NSError
            if nsError.code != NSURLErrorCancelled && webView.url == nil {
                model.loadFailed = true
                model.didFinishFirstLoad = true
                model.didCommitFirstLoad = true
            }
        }

        // MARK: - window.open / target=_blank in-app hi kholo

        func webView(_ webView: WKWebView,
                     createWebViewWith configuration: WKWebViewConfiguration,
                     for navigationAction: WKNavigationAction,
                     windowFeatures: WKWindowFeatures) -> WKWebView? {
            if let url = navigationAction.request.url {
                webView.load(URLRequest(url: url))
            }
            return nil
        }

        // MARK: - Blob download bridge

        func userContentController(_ userContentController: WKUserContentController,
                                   didReceive message: WKScriptMessage) {
            guard message.name == "mrDownload",
                  let body = message.body as? [String: Any],
                  let name = body["name"] as? String,
                  let dataURL = body["data"] as? String,
                  let comma = dataURL.firstIndex(of: ",") else { return }
            let base64 = String(dataURL[dataURL.index(after: comma)...])
            guard let data = Data(base64Encoded: base64) else { return }
            let safeName = name.replacingOccurrences(of: "/", with: "-")
            let dest = FileManager.default.temporaryDirectory.appendingPathComponent(safeName)
            do {
                try data.write(to: dest, options: .atomic)
                presentShare(for: dest)
            } catch {
                // ignore
            }
        }

        // MARK: - WKDownload

        func webView(_ webView: WKWebView, navigationAction: WKNavigationAction, didBecome download: WKDownload) {
            download.delegate = self
        }

        func webView(_ webView: WKWebView, navigationResponse: WKNavigationResponse, didBecome download: WKDownload) {
            download.delegate = self
        }

        func download(_ download: WKDownload,
                      decideDestinationUsing response: URLResponse,
                      suggestedFilename: String,
                      completionHandler: @escaping (URL?) -> Void) {
            let dest = FileManager.default.temporaryDirectory.appendingPathComponent(suggestedFilename)
            try? FileManager.default.removeItem(at: dest)
            downloadDestination = dest
            completionHandler(dest)
        }

        func downloadDidFinish(_ download: WKDownload) {
            if let dest = downloadDestination {
                presentShare(for: dest)
            }
        }

        func download(_ download: WKDownload, didFailWithError error: Error, resumeData: Data?) {}

        // MARK: - Share sheet

        func presentShare(for fileURL: URL) {
            DispatchQueue.main.async {
                guard let scene = UIApplication.shared.connectedScenes.first as? UIWindowScene,
                      let root = scene.windows.first(where: { $0.isKeyWindow })?.rootViewController else { return }
                var top = root
                while let presented = top.presentedViewController { top = presented }
                let sheet = UIActivityViewController(activityItems: [fileURL], applicationActivities: nil)
                if let pop = sheet.popoverPresentationController {
                    pop.sourceView = top.view
                    pop.sourceRect = CGRect(x: top.view.bounds.midX, y: top.view.bounds.midY, width: 0, height: 0)
                }
                top.present(sheet, animated: true)
            }
        }
    }
}
