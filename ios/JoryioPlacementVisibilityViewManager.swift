import UIKit
import React
import Joryio
import JoryioUI

/// The native view behind `<JoryioPlacementVisibility item={...}>` (D500): a
/// plain container for the app's own React views, measured by the iOS SDK's
/// JoryioPlacementVisibility - the rule its PlacementView applies. When the
/// rule is met it tells JS (`onPlacementViewable`), which calls the item's
/// markDisplayed(), so the report goes through the bridge's usual path.
@objc(JoryioPlacementVisibilityViewManager)
class JoryioPlacementVisibilityViewManager: RCTViewManager {
  override static func requiresMainQueueSetup() -> Bool { true }

  override func view() -> UIView! {
    JoryioPlacementVisibilityHostView()
  }
}

final class JoryioPlacementVisibilityHostView: RCTView {
  @objc var onPlacementViewable: RCTDirectEventBlock?

  private var tracking: JoryioPlacementVisibility?

  /// What is shown (`item:<id>` / `control:<key>`, empty for nothing): a new value is a new display.
  @objc var trackKey: NSString = "" {
    didSet {
      guard trackKey != oldValue else { return }
      restart()
    }
  }

  private func restart() {
    tracking?.cancel()
    tracking = nil
    guard trackKey.length > 0 else { return }
    let key = trackKey
    tracking = JoryioPlacementVisibility.track(view: self) { [weak self] in
      guard let self, self.trackKey == key else { return }
      self.onPlacementViewable?(["trackKey": key])
    }
  }

  override func removeFromSuperview() {
    super.removeFromSuperview()
    if superview == nil { tracking?.cancel(); tracking = nil }
  }
}
