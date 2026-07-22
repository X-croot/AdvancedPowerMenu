package com.xcroot.advancedpowermenu

import com.topjohnwu.superuser.Shell

/**
 * Root helper built on top of **libsu** (topjohnwu / the Magisk author).
 * A single persistent root shell is reused across the whole app, which gives
 * fast, reliable privileged access on any Magisk-rooted device.
 */
object RootUtils {

    /** True when a root shell (su) is available and access was granted. */
    fun isRootAvailable(): Boolean = try {
        Shell.getShell().isRoot
    } catch (e: Exception) {
        false
    }

    /** Runs one or more commands inside the shared root shell. */
    fun runAsRoot(vararg commands: String): Boolean = try {
        Shell.cmd(*commands).exec().isSuccess
    } catch (e: Exception) {
        false
    }
}
