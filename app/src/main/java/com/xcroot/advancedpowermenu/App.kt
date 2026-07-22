package com.xcroot.advancedpowermenu

import android.app.Application
import android.content.Context
import com.topjohnwu.superuser.Shell

/**
 * Advanced Power Menu
 * Created by https://github.com/X-croot
 */
class App : Application() {

    companion object {
        init {
            try {
                // Configure libsu once for the whole process.
                Shell.enableVerboseLogging = false
                Shell.setDefaultBuilder(
                    Shell.Builder.create()
                        .setFlags(Shell.FLAG_MOUNT_MASTER)
                        .setTimeout(10)
                )
            } catch (_: Throwable) {
                // Builder may already be set; ignore.
            }
        }
    }

    override fun attachBaseContext(base: Context) {
        val ctx = try {
            LocaleHelper.wrap(base)
        } catch (_: Throwable) {
            base
        }
        super.attachBaseContext(ctx)
    }

    override fun onCreate() {
        super.onCreate()
        try {
            ThemeHelper.apply(Prefs(this).theme)
        } catch (_: Throwable) {
        }
    }
}
