package com.xcroot.advancedpowermenu

import android.accessibilityservice.AccessibilityService
import android.os.Handler
import android.os.Looper
import android.view.accessibility.AccessibilityEvent

/**
 * The heart of the "deep OS-level" integration.
 *
 * Instead of asking the user to press an extra button, this AccessibilityService
 * watches the whole UI. The moment Android's *stock* power dialog (long-press the
 * power button) appears, we dismiss it and draw our own beautiful, root-powered
 * power menu on top — even on the lock screen. No extra taps, no configuration.
 */
class PowerMenuAccessibilityService : AccessibilityService() {

    private var overlay: PowerMenuOverlay? = null
    private val main = Handler(Looper.getMainLooper())

    companion object {
        // Keeps a static reference so the QS tile / preview can reuse the overlay.
        @Volatile
        var instance: PowerMenuAccessibilityService? = null
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
        overlay = PowerMenuOverlay(this)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent) {
        if (event.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return

        val pkg = event.packageName?.toString() ?: return
        val cls = event.className?.toString() ?: ""

        if (isStockPowerDialog(pkg, cls)) {
            // Close the system dialog and immediately present ours on top.
            performGlobalAction(GLOBAL_ACTION_BACK)
            main.postDelayed({ showMenu() }, 40)
        }
    }

    /** Heuristic that matches the AOSP / most OEM global-actions (power) dialog. */
    private fun isStockPowerDialog(pkg: String, cls: String): Boolean {
        val c = cls.lowercase()
        val isSysUi = pkg == "com.android.systemui" || pkg == "android"
        return c.contains("globalactions") ||
            c.contains("poweraction") ||
            (isSysUi && c.contains("global") && c.contains("action"))
    }

    fun showMenu() {
        overlay?.show()
    }

    override fun onInterrupt() {}

    override fun onDestroy() {
        super.onDestroy()
        overlay?.hide()
        instance = null
    }
}
