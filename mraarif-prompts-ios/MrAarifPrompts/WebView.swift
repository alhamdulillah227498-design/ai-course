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

        // Download bridge (v1.3 fix): site iOS par skill .md aur
        // reference image ke liye navigator.share({files}) try karti
        // hai, warna blob: anchor download. WKWebView me dono hi
        // reliable nahi hain (share aksar unavailable/fail, blob
        // anchor chup-chaap kuch nahi karta) — isliye dono ko yahin
        // intercept karke file native share sheet ko bhejte hain.
        // Script atDocumentStart par hai taaki page ke apne code se
        // pehle share/createObjectURL wrap ho jaye. Badi image ke
        // liye data chunks me jata hai.
        let bridgeJS = """
        (function(){
          if (window.__mrDownloadBridge) return;
          window.__mrDownloadBridge = true;
          var blobs = {};
          var seq = 0;
          var origCreate = URL.createObjectURL.bind(URL);
          var origRevoke = URL.revokeObjectURL.bind(URL);
          URL.createObjectURL = function(obj){
            var u = origCreate(obj);
            try { if (obj instanceof Blob) blobs[u] = obj; } catch(e){}
            return u;
          };
          URL.revokeObjectURL = function(u){
            setTimeout(function(){ delete blobs[u]; }, 120000);
            return origRevoke(u);
          };
          function post(msg){
            try { window.webkit.messageHandlers.mrDownload.postMessage(msg); } catch(e){}
          }
          function sendBlob(blob, name){
            return new Promise(function(resolve, reject){
              var id = 'dl' + (++seq) + '-' + Date.now();
              var reader = new FileReader();
              reader.onerror = function(){ reject(new Error('read failed')); };
              reader.onloadend = function(){
                var dataURL = String(reader.result || '');
                var comma = dataURL.indexOf(',');
                var b64 = comma >= 0 ? dataURL.slice(comma + 1) : '';
                var CH = 524288;
                var total = Math.max(1, Math.ceil(b64.length / CH));
                post({kind:'start', id:id, name:name || 'download',
                      type:blob.type || '', size:blob.size || 0, total:total});
                for (var i = 0; i < total; i++) {
                  post({kind:'chunk', id:id, index:i,
                        data:b64.slice(i * CH, (i + 1) * CH)});
                }
                post({kind:'end', id:id});
                resolve();
              };
              reader.readAsDataURL(blob);
            });
          }
          function dataUriToBlob(uri){
            var comma = uri.indexOf(',');
            var meta = uri.slice(5, comma), data = uri.slice(comma + 1);
            var type = meta.split(';')[0] || 'application/octet-stream';
            var bin = /;base64/i.test(meta) ? atob(data.replace(/\\s/g,''))
                                             : decodeURIComponent(data);
            var bytes = new Uint8Array(bin.length);
            for (var i = 0; i < bin.length; i++) bytes[i] = bin.charCodeAt(i) & 255;
            return new Blob([bytes], {type:type});
          }
          // Site ka iOS path: navigator.share({files:[file]}) — native
          // share sheet se save karwao, WKWebView ke share par bharosa nahi.
          var origShare = navigator.share ? navigator.share.bind(navigator) : null;
          var origCanShare = navigator.canShare ? navigator.canShare.bind(navigator) : null;
          try {
            Object.defineProperty(navigator, 'canShare', {
              configurable:true,
              value:function(data){
                if (data && data.files && data.files.length) return true;
                return origCanShare ? origCanShare(data) : false;
              }
            });
            Object.defineProperty(navigator, 'share', {
              configurable:true,
              value:function(data){
                if (data && data.files && data.files.length) {
                  var f = data.files[0];
                  return sendBlob(f, f.name || 'download');
                }
                if (origShare) return origShare(data);
                return Promise.reject(new Error('share unavailable'));
              }
            });
          } catch(e){}
          // Anchor download path (blob/data/http): capture phase me roko.
          document.addEventListener('click', function(e){
            // Download Skill File (.zip): site CORS fetch Drive/Archive par
            // fail hota hai - native download seedha bridge se.
            var sdb = e.target && e.target.closest ? e.target.closest('#skillDlBtn') : null;
            if (sdb && typeof detailPrompt !== 'undefined' && detailPrompt && detailPrompt.skillZip) {
              e.preventDefault(); e.stopPropagation(); e.stopImmediatePropagation();
              var zu = String(detailPrompt.skillZip).trim();
              var zn = (typeof skillZipFilename === 'function')
                ? skillZipFilename(detailPrompt, zu) : 'skill-file.zip';
              post({kind:'url', name:zn, url:zu});
              return;
            }
            // Reference image (site ab direct anchor hai): href se native download,
            // detailRefImages par depend nahi.
            var btn = e.target && e.target.closest ? e.target.closest('[data-dlidx]') : null;
            if (btn) {
              var u = (typeof detailRefImages !== 'undefined' && detailRefImages)
                ? detailRefImages[parseInt(btn.getAttribute('data-dlidx'), 10)] : null;
              if (!u) u = btn.getAttribute('href') || btn.href || null;
              if (u) {
                e.preventDefault(); e.stopPropagation(); e.stopImmediatePropagation();
                var nm = (btn.getAttribute('data-dlname') || btn.getAttribute('download')
                  || 'reference-image').replace(/[.][a-z0-9]+$/i, '');
                if (/^data:/i.test(u)) {
                  try { sendBlob(dataUriToBlob(u), nm + '.jpg'); } catch(err){}
                } else {
                  post({kind:'url', name:nm + '.jpg', url:u});
                }
                return;
              }
            }
            var a = e.target && e.target.closest ? e.target.closest('a[download]') : null;
            if (!a) return;
            var href = a.getAttribute('href') || '';
            if (!href) return;
            var name = a.getAttribute('download') || 'download';
            if (href.indexOf('blob:') === 0) {
              e.preventDefault(); e.stopPropagation();
              var blob = blobs[href] || blobs[a.href];
              if (blob) { sendBlob(blob, name); return; }
              fetch(href).then(function(r){ return r.blob(); })
                .then(function(b){ return sendBlob(b, name); })
                .catch(function(){ post({kind:'url', name:name, url:href}); });
            } else if (href.indexOf('data:') === 0) {
              e.preventDefault(); e.stopPropagation();
              try { sendBlob(dataUriToBlob(href), name); } catch(err){}
            } else if (/^https?:\\/\\//i.test(href)) {
              e.preventDefault(); e.stopPropagation();
              (/[.](zip|md|pdf|txt|json|jpe?g|png|webp|gif|avif)([?#]|$)/i.test(href)
                ? Promise.reject(new Error('native'))
                : fetch(href, {mode:'cors', credentials:'omit'}))
                .then(function(r){ if (!r.ok) throw new Error('fetch'); return r.blob(); })
                .then(function(b){ return sendBlob(b, name); })
                .catch(function(){ post({kind:'url', name:name, url:href}); });
            }
          }, true);
        })();
        """
        let script = WKUserScript(source: bridgeJS, injectionTime: .atDocumentStart, forMainFrameOnly: true)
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
        webView.customUserAgent = "Mozilla/5.0 (iPhone; CPU iPhone OS 17_0 like Mac OS X) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/17.0 Mobile/15E148 Safari/604.1 MrAarifPrompts/1.4"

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
        private var downloadDestinations: [ObjectIdentifier: URL] = [:]
        private struct PendingDownload {
            var name: String
            var type: String
            var size: Int
            var total: Int
            var chunks: [Int: String] = [:]
        }
        private var pendingDownloads: [String: PendingDownload] = [:]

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
            let lowerPath = url.path.lowercased()
            if ["zip","md","pdf","txt","json"].contains((lowerPath as NSString).pathExtension)
                || url.absoluteString.contains("export=download") {
                downloadDirect(url: url, name: url.lastPathComponent.isEmpty ? "download" : url.lastPathComponent)
                decisionHandler(.cancel); return
            }
            if navigationAction.shouldPerformDownload {
                decisionHandler(.download); return
            }
            if scheme != "http" && scheme != "https" && scheme != "blob" && scheme != "data" && scheme != "about" {
                UIApplication.shared.open(url, options: [:], completionHandler: nil)
                decisionHandler(.cancel); return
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

        // MARK: - Download bridge (chunked blob/share + direct URL)

        func userContentController(_ userContentController: WKUserContentController,
                                   didReceive message: WKScriptMessage) {
            guard message.name == "mrDownload",
                  let body = message.body as? [String: Any] else { return }
            let kind = body["kind"] as? String ?? ""
            switch kind {
            case "start":
                guard let id = body["id"] as? String else { return }
                pendingDownloads[id] = PendingDownload(
                    name: body["name"] as? String ?? "download",
                    type: body["type"] as? String ?? "",
                    size: (body["size"] as? NSNumber)?.intValue ?? 0,
                    total: max(1, (body["total"] as? NSNumber)?.intValue ?? 1))
            case "chunk":
                guard let id = body["id"] as? String,
                      let index = (body["index"] as? NSNumber)?.intValue,
                      let data = body["data"] as? String,
                      pendingDownloads[id] != nil else { return }
                pendingDownloads[id]?.chunks[index] = data
            case "end":
                guard let id = body["id"] as? String,
                      let pending = pendingDownloads.removeValue(forKey: id) else { return }
                var base64 = ""
                base64.reserveCapacity(pending.chunks.values.reduce(0) { $0 + $1.count })
                for i in 0..<pending.total {
                    guard let part = pending.chunks[i] else { return }
                    base64 += part
                }
                guard let data = Data(base64Encoded: base64), !data.isEmpty else { return }
                saveAndShare(data: data, name: pending.name, type: pending.type)
            case "url":
                // CORS se fetch fail hua http(s) file: native download.
                guard let urlString = body["url"] as? String,
                      let url = URL(string: urlString),
                      url.scheme == "http" || url.scheme == "https" else { return }
                downloadDirect(url: url, name: body["name"] as? String ?? "download")
            default:
                // Legacy single-message format (name + data URL).
                guard let name = body["name"] as? String,
                      let dataURL = body["data"] as? String,
                      let comma = dataURL.firstIndex(of: ","),
                      let data = Data(base64Encoded: String(dataURL[dataURL.index(after: comma)...])),
                      !data.isEmpty else { return }
                saveAndShare(data: data, name: name, type: body["type"] as? String ?? "")
            }
        }

        private func safeFilename(_ name: String, type: String) -> String {
            var safe = name
                .replacingOccurrences(of: "/", with: "-")
                .replacingOccurrences(of: "\\", with: "-")
                .replacingOccurrences(of: ":", with: "-")
                .trimmingCharacters(in: .whitespacesAndNewlines)
            if safe.isEmpty { safe = "download" }
            if (safe as NSString).pathExtension.isEmpty {
                let ext: String
                switch type.lowercased().split(separator: ";").first.map(String.init) ?? "" {
                case "text/markdown", "text/x-markdown": ext = "md"
                case "image/jpeg", "image/jpg": ext = "jpg"
                case "image/png": ext = "png"
                case "image/webp": ext = "webp"
                case "image/gif": ext = "gif"
                case "application/pdf": ext = "pdf"
                case "application/zip", "application/x-zip-compressed": ext = "zip"
                case "text/plain": ext = "txt"
                default: ext = ""
                }
                if !ext.isEmpty { safe += "." + ext }
            }
            return safe
        }

        private func uniqueDestination(name: String, type: String = "") -> URL {
            let dir = FileManager.default.temporaryDirectory
                .appendingPathComponent("mr-downloads-\(UUID().uuidString)", isDirectory: true)
            try? FileManager.default.createDirectory(at: dir, withIntermediateDirectories: true)
            return dir.appendingPathComponent(safeFilename(name, type: type))
        }

        private func saveAndShare(data: Data, name: String, type: String) {
            let dest = uniqueDestination(name: name, type: type)
            do {
                try data.write(to: dest, options: .atomic)
                presentShare(for: dest)
            } catch {
                // ignore: share sheet hi save ka rasta hai
            }
        }

        private func downloadDirect(url: URL, name: String) {
            let task = URLSession.shared.downloadTask(with: url) { [weak self] tempURL, response, _ in
                guard let self, let tempURL else { return }
                var filename = name
                if (filename as NSString).pathExtension.isEmpty,
                   let suggested = response?.suggestedFilename,
                   !(suggested as NSString).pathExtension.isEmpty {
                    filename += "." + (suggested as NSString).pathExtension
                }
                let dest = self.uniqueDestination(name: filename,
                                                  type: response?.mimeType ?? "")
                do {
                    try FileManager.default.moveItem(at: tempURL, to: dest)
                    self.presentShare(for: dest)
                } catch {
                    if let data = try? Data(contentsOf: tempURL) {
                        self.saveAndShare(data: data, name: filename,
                                          type: response?.mimeType ?? "")
                    }
                }
            }
            task.resume()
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
            let dest = uniqueDestination(name: suggestedFilename,
                                         type: response.mimeType ?? "")
            downloadDestinations[ObjectIdentifier(download)] = dest
            completionHandler(dest)
        }

        func downloadDidFinish(_ download: WKDownload) {
            if let dest = downloadDestinations.removeValue(forKey: ObjectIdentifier(download)),
               FileManager.default.fileExists(atPath: dest.path) {
                presentShare(for: dest)
            }
        }

        func download(_ download: WKDownload, didFailWithError error: Error, resumeData: Data?) {
            downloadDestinations.removeValue(forKey: ObjectIdentifier(download))
        }

        // MARK: - Share sheet

        func presentShare(for fileURL: URL, attempt: Int = 0) {
            DispatchQueue.main.async {
                let scenes = UIApplication.shared.connectedScenes
                    .compactMap { $0 as? UIWindowScene }
                let scene = scenes.first(where: { $0.activationState == .foregroundActive })
                    ?? scenes.first
                guard let root = scene?.windows.first(where: { $0.isKeyWindow })?.rootViewController
                        ?? scene?.windows.first?.rootViewController else {
                    if attempt < 5 {
                        DispatchQueue.main.asyncAfter(deadline: .now() + 0.5) {
                            self.presentShare(for: fileURL, attempt: attempt + 1)
                        }
                    }
                    return
                }
                var top = root
                while let presented = top.presentedViewController { top = presented }
                // Koi aur sheet khuli ho to thoda ruk kar dobara try karo,
                // warna present chup-chaap fail ho jata hai.
                if top !== root && attempt < 5 {
                    DispatchQueue.main.asyncAfter(deadline: .now() + 0.6) {
                        self.presentShare(for: fileURL, attempt: attempt + 1)
                    }
                    return
                }
                let sheet = UIActivityViewController(activityItems: [fileURL], applicationActivities: nil)
                if let pop = sheet.popoverPresentationController {
                    pop.sourceView = top.view
                    pop.sourceRect = CGRect(x: top.view.bounds.midX, y: top.view.bounds.midY, width: 0, height: 0)
                    pop.permittedArrowDirections = []
                }
                top.present(sheet, animated: true)
            }
        }
    }
}
