#import <React/RCTViewManager.h>

// <JoryioPlacementVisibility item={...}> (D500). The view is Swift
// (JoryioPlacementVisibilityViewManager.swift); this exposes its props and events.
@interface RCT_EXTERN_MODULE(JoryioPlacementVisibilityViewManager, RCTViewManager)

RCT_EXPORT_VIEW_PROPERTY(trackKey, NSString)
RCT_EXPORT_VIEW_PROPERTY(onPlacementViewable, RCTDirectEventBlock)

@end
