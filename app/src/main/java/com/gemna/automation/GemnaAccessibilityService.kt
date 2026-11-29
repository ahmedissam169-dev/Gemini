package com.gemna.automation

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

/**
 * Scoped helper: fills an editable field in the supported Gemini app only.
 * It does not press Send, upload files, or click other controls.
 */
class GemnaAccessibilityService : AccessibilityService() {
    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return
        val pkg = event.packageName?.toString() ?: return
        if (pkg !in SUPPORTED_PACKAGES) return

        val prefs = getSharedPreferences(PREFS, MODE_PRIVATE)
        val pending = prefs.getString(KEY_PENDING, null) ?: return
        val root = rootInActiveWindow ?: return
        if (fillFirstEditable(root, pending)) {
            prefs.edit().remove(KEY_PENDING).apply()
            prefs.edit().putBoolean(KEY_FILLED, true).apply()
        }
    }

    private fun fillFirstEditable(node: AccessibilityNodeInfo, text: String): Boolean {
        if (node.isEditable && node.isEnabled) {
            return node.performAction(
                AccessibilityNodeInfo.ACTION_SET_TEXT,
                android.os.Bundle().apply {
                    putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, text)
                }
            )
        }
        for (i in 0 until node.childCount) {
            val child = node.getChild(i) ?: continue
            val done = fillFirstEditable(child, text)
            child.recycle()
            if (done) return true
        }
        return false
    }

    override fun onInterrupt() {}

    companion object {
        const val PREFS = "gemna_tasks"
        const val KEY_PENDING = "pending_text"
        const val KEY_FILLED = "text_filled"
        val SUPPORTED_PACKAGES = setOf("com.google.android.apps.bard", "com.google.android.googlequicksearchbox")
    }
}
