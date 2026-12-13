import UIKit
import WebKit

@main
final class App: UIResponder, UIApplicationDelegate {
    func application(
        _ application: UIApplication,
        configurationForConnecting session: UISceneSession,
        options: UIScene.ConnectionOptions
    ) -> UISceneConfiguration {
        let configuration = UISceneConfiguration(name: "Recorte", sessionRole: session.role)
        configuration.delegateClass = RecorteSceneDelegate.self
        return configuration
    }
}

@objc(RecorteSceneDelegate)
final class RecorteSceneDelegate: UIResponder, UIWindowSceneDelegate {
    var window: UIWindow?

    func scene(
        _ scene: UIScene,
        willConnectTo session: UISceneSession,
        options: UIScene.ConnectionOptions
    ) {
        guard let windowScene = scene as? UIWindowScene else { return }
        let window = UIWindow(windowScene: windowScene)
        window.rootViewController = Reader()
        window.makeKeyAndVisible()
        self.window = window
    }
}

final class Reader: UIViewController, WKNavigationDelegate {
    override var preferredStatusBarStyle: UIStatusBarStyle { .lightContent }

    override func viewDidLoad() {
        super.viewDidLoad()
        let background = UIColor(red: 21 / 255, green: 20 / 255, blue: 23 / 255, alpha: 1)
        view.backgroundColor = background
        let web = WKWebView(frame: .zero)
        web.isOpaque = false
        web.backgroundColor = background
        web.scrollView.contentInsetAdjustmentBehavior = .never
        web.navigationDelegate = self
        web.translatesAutoresizingMaskIntoConstraints = false
        view.addSubview(web)
        let safe = view.safeAreaLayoutGuide
        NSLayoutConstraint.activate([
            web.leadingAnchor.constraint(equalTo: safe.leadingAnchor),
            web.trailingAnchor.constraint(equalTo: safe.trailingAnchor),
            web.topAnchor.constraint(equalTo: safe.topAnchor),
            web.bottomAnchor.constraint(equalTo: safe.bottomAnchor)
        ])
        guard let directory = Bundle.main.resourceURL?.appendingPathComponent("web", isDirectory: true) else { return }
        web.loadFileURL(directory.appendingPathComponent("index.html"), allowingReadAccessTo: directory)
    }

    func webView(
        _ webView: WKWebView,
        decidePolicyFor navigationAction: WKNavigationAction,
        decisionHandler: @escaping (WKNavigationActionPolicy) -> Void
    ) {
        let url = navigationAction.request.url
        decisionHandler(url?.isFileURL == true ? .allow : .cancel)
    }

    func webView(_ webView: WKWebView, didFinish navigation: WKNavigation!) {
        let arguments = ProcessInfo.processInfo.arguments
        guard let flag = arguments.firstIndex(of: "--qa"), arguments.indices.contains(flag + 1) else { return }
        let scenario = arguments[flag + 1]
        let assertion: String
        switch scenario {
        case "inicio":
            assertion = "document.querySelector('main h2')?.textContent === 'Sintonia fina'"
        case "grade":
            assertion = """
                document.querySelector('[data-action="layout"][data-value="grid"]')?.click();
                document.querySelectorAll('.thumb').length === 6
                """
        case "conversa":
            assertion = """
                document.querySelector('[data-action="comments"]')?.click();
                document.querySelector('#sheet-title')?.textContent === 'Conversa'
                """
        default:
            return
        }
        webView.evaluateJavaScript(assertion) { value, error in
            guard error == nil, (value as? Bool) == true else {
                NSLog("Recorte QA failed: %@ — %@", scenario, String(describing: error))
                return
            }
            DispatchQueue.main.asyncAfter(deadline: .now() + .milliseconds(300)) {
                let marker = FileManager.default.temporaryDirectory.appendingPathComponent("recorte-qa-ready")
                do {
                    try Data(scenario.utf8).write(to: marker, options: .atomic)
                } catch {
                    NSLog("Recorte QA marker: %@", error.localizedDescription)
                }
            }
        }
    }
}
