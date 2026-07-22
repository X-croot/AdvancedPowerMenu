package com.xcroot.advancedpowermenu

import android.content.Intent
import android.service.quicksettings.TileService

/**
 * Quick Settings tile — an optional manual trigger.
 * If the accessibility service is running it reuses the system-level overlay
 * (so it also works over the lock screen); otherwise it falls back to the
 * translucent activity.
 */
class PowerMenuTileService : TileService() {

    override fun onClick() {
        super.onClick()

        val service = PowerMenuAccessibilityService.instance
        if (service != null) {
            service.showMenu()
            return
        }

        val intent = Intent(this, PowerMenuActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            val pi = android.app.PendingIntent.getActivity(
                this, 0, intent,
                android.app.PendingIntent.FLAG_IMMUTABLE or android.app.PendingIntent.FLAG_UPDATE_CURRENT
            )
            startActivityAndCollapse(pi)
        } else {
            @Suppress("DEPRECATION")
            startActivityAndCollapse(intent)
        }
    }
}
