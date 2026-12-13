import UIKit

// Synthetic probe: where does iOS 26's soft scroll edge effect appear for a bottom UIScrollEdgeElementContainerInteraction,
// depending on where the container sits in the hierarchy and what it contains? The layout mimics a React Native screen:
// root -> tabs (full screen) -> screen -> scroll; root -> bar (bottom) -> container -> icons.
enum Variant: String, CaseIterable {
  case fora            // container in the bar's branch, icons only
  case foraRise        // + a 48 pt rise view at 1% alpha above the icons
  case foraRiseLabel   // + a 48 pt rise label (clear text) above the icons
  case foraRiseGlass   // + a 48 pt rise that is a clear UIVisualEffectView
  case dentro          // container inside the screen, sibling of the scroll
  case dentroRise      // inside + 1% rise
  case vazio           // inside, container with height but no subviews
  case reapontar       // bar container first bound to another scroll, then re-pointed
  case dentroLabel     // inside, container filled only by one clear-text label (band + 48 pt), no icons
  case foraPaiAlfa     // fora, but the scroll's ancestor has alpha 0.999 and a tiny transform (Reanimated-like)
  case reapontarAtivo  // bar container bound to a VISIBLE list first (effect drawn), then that list hides and it re-points
  case recriar         // as reapontarAtivo, but the interaction is removed and a new one added instead of re-pointing
  case dentroAlfa      // inside, only one label whose "." is black at 2% alpha, full size
  case dentroView      // inside, only one plain view at 1% black, full size
}

final class ProbeController: UIViewController {
  let variant: Variant
  init(_ variant: Variant) { self.variant = variant; super.init(nibName: nil, bundle: nil) }
  required init?(coder: NSCoder) { fatalError() }

  private let tabs = UIView()
  private let screen = UIView()
  private let scroll = UIScrollView()
  private let other = UIScrollView()
  private let bar = UIView()
  private let container = UIView()
  private var interaction: UIInteraction?

  override func viewDidLoad() {
    super.viewDidLoad()
    view.backgroundColor = .systemBackground
    for v in [tabs, bar] { v.translatesAutoresizingMaskIntoConstraints = true; view.addSubview(v) }
    tabs.addSubview(screen)
    screen.addSubview(other)
    screen.addSubview(scroll)
    other.isHidden = true
    var y: CGFloat = 70
    let palette: [UIColor] = [.systemRed, .systemOrange, .systemBlue, .systemGreen, .systemPurple]
    for i in 0..<40 {
      let block = UIView(frame: CGRect(x: 16, y: y, width: 360, height: 70))
      block.backgroundColor = palette[i % palette.count].withAlphaComponent(0.85)
      block.layer.cornerRadius = 16
      let label = UILabel(frame: block.bounds.insetBy(dx: 12, dy: 8))
      label.numberOfLines = 2
      label.text = "Linha \(i) · texto de exemplo para ver o desfoque da borda"
      label.textColor = .white
      label.font = .systemFont(ofSize: 17, weight: .semibold)
      block.addSubview(label)
      scroll.addSubview(block)
      y += 82
    }
    scroll.contentSize = CGSize(width: 390, height: y)
    let caption = UILabel(frame: CGRect(x: 16, y: 60, width: 360, height: 30))
    caption.text = "variante: \(variant.rawValue)"
    caption.font = .monospacedSystemFont(ofSize: 15, weight: .bold)
    caption.backgroundColor = .systemBackground
    view.addSubview(caption)
    bar.backgroundColor = .clear
    let inside = [.dentro, .dentroRise, .vazio, .dentroLabel, .dentroAlfa, .dentroView].contains(variant)
    if variant == .reapontarAtivo || variant == .recriar {
      other.isHidden = false
      screen.bringSubviewToFront(other)
      var y: CGFloat = 70
      for i in 0..<40 {
        let block = UIView(frame: CGRect(x: 16, y: y, width: 360, height: 70))
        block.backgroundColor = UIColor.systemTeal.withAlphaComponent(0.85)
        block.layer.cornerRadius = 16
        let label = UILabel(frame: block.bounds.insetBy(dx: 12, dy: 8))
        label.text = "Outra lista \(i)"
        label.textColor = .white
        block.addSubview(label)
        other.addSubview(block)
        y += 82
      }
      other.contentSize = CGSize(width: 390, height: y)
      other.backgroundColor = .systemBackground
    }
    if variant == .foraPaiAlfa {
      screen.alpha = 0.999
      screen.transform = CGAffineTransform(translationX: 0, y: 0.001)
    }
    (inside ? screen : bar).addSubview(container)
  }

  override func viewDidLayoutSubviews() {
    super.viewDidLayoutSubviews()
    let b = view.bounds
    tabs.frame = b
    screen.frame = b
    scroll.frame = b
    other.frame = b
    let barHeight: CGFloat = 64 + view.safeAreaInsets.bottom
    bar.frame = CGRect(x: 0, y: b.height - barHeight, width: b.width, height: barHeight)
    let rise: CGFloat = [.foraRise, .foraRiseLabel, .foraRiseGlass, .dentroRise, .dentroLabel, .dentroAlfa, .dentroView].contains(variant) ? 48 : 0
    let inside = container.superview === screen
    let origin = inside ? b.height - barHeight - rise : -rise
    container.frame = CGRect(x: 0, y: origin, width: b.width, height: barHeight + rise)
    if container.subviews.isEmpty { fill(rise: rise) }
    bind()
  }

  private func fill(rise: CGFloat) {
    if variant == .dentroView {
      let filler = UIView(frame: container.bounds)
      filler.backgroundColor = UIColor.black.withAlphaComponent(0.01)
      container.addSubview(filler)
      return
    }
    if variant == .dentroAlfa {
      let label = UILabel(frame: container.bounds)
      label.text = "."
      label.textColor = UIColor.black.withAlphaComponent(0.02)
      container.addSubview(label)
      return
    }
    if variant == .dentroLabel {
      let label = UILabel(frame: container.bounds)
      label.autoresizingMask = [.flexibleWidth, .flexibleHeight]
      label.text = "."
      label.textColor = .clear
      container.addSubview(label)
      return
    }
    if variant != .vazio {
      let names = ["bubble.left.and.bubble.right", "book", "envelope", "tag"]
      let w = container.bounds.width / CGFloat(names.count)
      for (i, name) in names.enumerated() {
        let icon = UIImageView(image: UIImage(systemName: name))
        icon.tintColor = .label
        icon.contentMode = .center
        icon.frame = CGRect(x: CGFloat(i) * w, y: rise + 10, width: w, height: 44)
        container.addSubview(icon)
      }
    }
    guard rise > 0 else { return }
    let frame = CGRect(x: 0, y: 0, width: container.bounds.width, height: rise)
    switch variant {
    case .foraRiseLabel:
      let label = UILabel(frame: frame)
      label.text = "."
      label.textColor = .clear
      container.addSubview(label)
    case .foraRiseGlass:
      let effect = UIVisualEffectView(effect: nil)
      effect.frame = frame
      container.addSubview(effect)
    default:
      let filler = UIView(frame: frame)
      filler.backgroundColor = UIColor.black.withAlphaComponent(0.01)
      container.addSubview(filler)
    }
  }

  private func bind() {
    guard #available(iOS 26, *), interaction == nil else { return }
    scroll.bottomEdgeEffect.style = .soft
    let edge = UIScrollEdgeElementContainerInteraction()
    edge.scrollView = variant == .reapontar ? other : scroll
    edge.edge = .bottom
    container.addInteraction(edge)
    interaction = edge
    if variant == .reapontar {
      DispatchQueue.main.asyncAfter(deadline: .now() + 0.5) { edge.scrollView = self.scroll }
    }
    if variant == .reapontarAtivo || variant == .recriar {
      other.bottomEdgeEffect.style = .soft
      edge.scrollView = other
      DispatchQueue.main.asyncAfter(deadline: .now() + 1.0) {
        self.other.isHidden = true
        if self.variant == .recriar {
          self.container.removeInteraction(edge)
          let fresh = UIScrollEdgeElementContainerInteraction()
          fresh.scrollView = self.scroll
          fresh.edge = .bottom
          self.container.addInteraction(fresh)
          self.interaction = fresh
        } else {
          edge.scrollView = self.scroll
        }
      }
    }
  }
}

@main
final class App: UIResponder, UIApplicationDelegate {
  func application(_ application: UIApplication, configurationForConnecting session: UISceneSession,
                   options: UIScene.ConnectionOptions) -> UISceneConfiguration {
    let configuration = UISceneConfiguration(name: "Smoke", sessionRole: session.role)
    configuration.delegateClass = SmokeSceneDelegate.self
    return configuration
  }
}

@objc(SmokeSceneDelegate)
final class SmokeSceneDelegate: UIResponder, UIWindowSceneDelegate {
  var window: UIWindow?
  func scene(_ scene: UIScene, willConnectTo session: UISceneSession, options: UIScene.ConnectionOptions) {
    guard let scene = scene as? UIWindowScene else { return }
    let name = UserDefaults.standard.string(forKey: "variant") ?? "fora"
    let window = UIWindow(windowScene: scene)
    window.rootViewController = ProbeController(Variant(rawValue: name) ?? .fora)
    window.makeKeyAndVisible()
    self.window = window
  }
}
