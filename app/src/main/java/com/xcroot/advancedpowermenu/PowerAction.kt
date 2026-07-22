package com.xcroot.advancedpowermenu

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes

/**
 * A single entry in the power menu.
 *
 * The list is intentionally data-driven so the menu is easily *extensible*:
 * to add a new capability just append a new PowerAction to [all].
 */
data class PowerAction(
    val id: String,
    @StringRes val titleRes: Int,
    @DrawableRes val iconRes: Int,
    val commands: List<String>,
    val confirm: Boolean = false
) {
    companion object {
        val all: List<PowerAction> = listOf(
            PowerAction(
                id = "power_off",
                titleRes = R.string.action_power_off,
                iconRes = R.drawable.ic_power,
                commands = listOf("svc power shutdown"),
                confirm = true
            ),
            PowerAction(
                id = "reboot",
                titleRes = R.string.action_reboot,
                iconRes = R.drawable.ic_reboot,
                commands = listOf("svc power reboot")
            ),
            PowerAction(
                id = "recovery",
                titleRes = R.string.action_recovery,
                iconRes = R.drawable.ic_recovery,
                commands = listOf("reboot recovery")
            ),
            PowerAction(
                id = "bootloader",
                titleRes = R.string.action_bootloader,
                iconRes = R.drawable.ic_bootloader,
                commands = listOf("reboot bootloader")
            ),
            PowerAction(
                id = "fastboot",
                titleRes = R.string.action_fastboot,
                iconRes = R.drawable.ic_bootloader,
                commands = listOf("reboot fastboot")
            ),
            PowerAction(
                id = "soft_reboot",
                titleRes = R.string.action_soft_reboot,
                iconRes = R.drawable.ic_soft_reboot,
                commands = listOf("setprop ctl.restart zygote")
            ),
            PowerAction(
                id = "safe_mode",
                titleRes = R.string.action_safe_mode,
                iconRes = R.drawable.ic_lock,
                commands = listOf("setprop persist.sys.safemode 1", "reboot"),
                confirm = true
            ),
            PowerAction(
                id = "screenshot",
                titleRes = R.string.action_screenshot,
                iconRes = R.drawable.ic_screenshot,
                commands = listOf("input keyevent 120")
            ),
            PowerAction(
                id = "lock",
                titleRes = R.string.action_lock,
                iconRes = R.drawable.ic_lock,
                commands = listOf("input keyevent 26")
            )
        )
    }
}
