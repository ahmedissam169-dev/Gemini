package com.gemna.automation

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

/**
 * Fills a prompt only on a Gemini page/app detected by visible page text.
 * It does not submit, click, or upload anything.
 */
class GemnaAccessibilityService : AccessibilityService() {
    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return
        val pkg = event.packageName?.toString() ?: return
        if (pkg !in SUPPORTED_PACKAGES) return

        val prefs = getSharedPreferences(PREFS, MODE_PRIVATE)
        val pending = prefs.getString(KEY_PENDING, null) ?: return
        val root = rootInActiveWindow ?: return

        if (!containsGeminiMarker(root)) return
        if (fillFirstEditable(root, pending)) {
            prefs.edit().remove(KEY_PENDING).putBoolean(KEY_FILLED, true).apply()
        }
    }

    private fun containsGeminiMarker(node: AccessibilityNodeInfo): Boolean {
        val text = node.text?.toString()?.lowercase() ?: ""
        val desc = node.contentDescription?.toString()?.lowercase() ?: ""
        if (text.contains("gemini") || text.contains("gemini.google.com") ||
            desc.contains("gemini") || desc.contains("gemini.google.com")) return true
        for (i in 0 until node.childCount) {
            val child = node.getChild(i) ?: continue
            val found = containsGeminiMarker(child)
            child.recycle()
            if (found) return true
        }
        return false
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
        val SUPPORTED_PACKAGES = setOf(
            "com.google.android.apps.bard",
            "com.google.android.googlequicksearchbox",
            "com.android.chrome",
            "com.huawei.browser",
            "com.android.browser"
        )
    }
}
