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
    var window: UIWindow?

    func application(
        _ application: UIApplication,
        didFinishLaunchingWithOptions options: [UIApplication.LaunchOptionsKey: Any]?
    ) -> Bool {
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
        let window = UIWindow(frame: UIScreen.main.bounds)
        window.rootViewController = controller
        window.makeKeyAndVisible()
        self.window = window
        return true
    }
}
