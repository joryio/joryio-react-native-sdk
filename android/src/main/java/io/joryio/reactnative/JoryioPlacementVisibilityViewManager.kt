package io.joryio.reactnative

import android.content.Context
import com.facebook.react.bridge.Arguments
import com.facebook.react.bridge.ReactContext
import com.facebook.react.uimanager.ThemedReactContext
import com.facebook.react.uimanager.ViewGroupManager
import com.facebook.react.uimanager.annotations.ReactProp
import com.facebook.react.uimanager.events.RCTEventEmitter
import com.facebook.react.views.view.ReactViewGroup
import io.joryio.sdk.ui.JoryioPlacementVisibility

/**
 * The native view behind `<JoryioPlacementVisibility item={...}>` (D500): a
 * plain container for the app's own React views, measured by the Android
 * SDK's JoryioPlacementVisibility - the rule its PlacementView applies. When
 * the rule is met it tells JS (`onPlacementViewable`), which calls the item's
 * markDisplayed(), so the report goes through the bridge's usual path.
 */
class JoryioPlacementVisibilityViewManager : ViewGroupManager<JoryioPlacementVisibilityHost>() {
    override fun getName() = "JoryioPlacementVisibilityView"

    override fun createViewInstance(context: ThemedReactContext) = JoryioPlacementVisibilityHost(context)

    @ReactProp(name = "trackKey")
    fun setTrackKey(view: JoryioPlacementVisibilityHost, key: String?) {
        view.setTrackKey(key ?: "")
    }

    override fun onDropViewInstance(view: JoryioPlacementVisibilityHost) {
        view.stop()
        super.onDropViewInstance(view)
    }

    override fun getExportedCustomDirectEventTypeConstants(): Map<String, Any> = mapOf(
        "onPlacementViewable" to mapOf("registrationName" to "onPlacementViewable"),
    )
}

class JoryioPlacementVisibilityHost(context: Context) : ReactViewGroup(context) {
    private var trackKey = ""
    private var tracking: JoryioPlacementVisibility? = null

    /** What is shown (`item:<id>` / `control:<key>`, empty for nothing): a new value is a new display. */
    fun setTrackKey(key: String) {
        if (key == trackKey) return
        trackKey = key
        stop()
        if (key.isEmpty()) return
        tracking = JoryioPlacementVisibility.track(this) {
            if (trackKey != key) return@track
            val ctx = context as? ReactContext ?: return@track
            ctx.getJSModule(RCTEventEmitter::class.java)
                .receiveEvent(id, "onPlacementViewable", Arguments.createMap().apply { putString("trackKey", key) })
        }
    }

    fun stop() {
        tracking?.cancel()
        tracking = null
    }
}
