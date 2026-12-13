import AppKit

let application = NSApplication.shared
application.setActivationPolicy(.regular)
let window = NSWindow(
    contentRect: NSRect(x: 0, y: 0, width: 640, height: 420),
    styleMask: [.titled, .closable, .miniaturizable],
    backing: .buffered,
    defer: false
)
window.title = "Device Lab"
window.backgroundColor = NSColor(red: 0.08, green: 0.15, blue: 0.28, alpha: 1)
let label = NSTextField(labelWithString: "Device Lab · macOS")
label.font = .systemFont(ofSize: 32)
label.textColor = .white
label.translatesAutoresizingMaskIntoConstraints = false
let view = NSView()
view.addSubview(label)
NSLayoutConstraint.activate([
    label.centerXAnchor.constraint(equalTo: view.centerXAnchor),
    label.centerYAnchor.constraint(equalTo: view.centerYAnchor)
])
window.contentView = view
window.center()
window.makeKeyAndOrderFront(nil)
application.activate(ignoringOtherApps: true)
if let idPath = CommandLine.arguments.dropFirst().first {
    DispatchQueue.main.async {
        window.displayIfNeeded()
        do {
            try String(window.windowNumber).write(toFile: idPath, atomically: true, encoding: .utf8)
        } catch {
            NSLog("Device Lab window ID: %@", error.localizedDescription)
        }
    }
}
application.run()
