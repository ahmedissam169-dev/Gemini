package com.gemna.automation

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent

/** Minimal, user-enabled accessibility service. This starter observes UI events only. */
class GemnaAccessibilityService : AccessibilityService() {
    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // Future extensions should be transparent, user-initiated and scoped to supported workflows.
    }
    override fun onInterrupt() { }
}
