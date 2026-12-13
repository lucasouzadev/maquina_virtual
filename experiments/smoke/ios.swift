import UIKit

final class SmokeViewController: UIViewController {
    override func viewDidAppear(_ animated: Bool) {
        super.viewDidAppear(animated)
        let marker = FileManager.default.temporaryDirectory.appendingPathComponent("device-lab-ready")
        do {
            try Data("ready".utf8).write(to: marker, options: .atomic)
        } catch {
            NSLog("Device Lab readiness marker: %@", error.localizedDescription)
        }
    }
}

@main
final class App: UIResponder, UIApplicationDelegate {
    func application(
        _ application: UIApplication,
        configurationForConnecting session: UISceneSession,
        options: UIScene.ConnectionOptions
    ) -> UISceneConfiguration {
        let configuration = UISceneConfiguration(name: "Smoke", sessionRole: session.role)
        configuration.delegateClass = SmokeSceneDelegate.self
        return configuration
    }
}

@objc(SmokeSceneDelegate)
final class SmokeSceneDelegate: UIResponder, UIWindowSceneDelegate {
    var window: UIWindow?

    func scene(
        _ scene: UIScene,
        willConnectTo session: UISceneSession,
        options: UIScene.ConnectionOptions
    ) {
        guard let scene = scene as? UIWindowScene else { return }
        let controller = SmokeViewController()
        controller.view.backgroundColor = UIColor(red: 0.08, green: 0.15, blue: 0.28, alpha: 1)
        let title = UILabel()
        title.text = "Device Lab · iOS"
        title.font = .preferredFont(forTextStyle: .title1)
        title.textColor = .white
        title.translatesAutoresizingMaskIntoConstraints = false
        controller.view.addSubview(title)
        NSLayoutConstraint.activate([
            title.centerXAnchor.constraint(equalTo: controller.view.centerXAnchor),
            title.centerYAnchor.constraint(equalTo: controller.view.centerYAnchor)
        ])
        let window = UIWindow(windowScene: scene)
        window.rootViewController = controller
        window.makeKeyAndVisible()
        self.window = window
    }
}
