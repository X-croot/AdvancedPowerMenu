package com.xcroot.advancedpowermenu

import android.content.Context
import android.graphics.PixelFormat
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.WindowManager
import android.view.animation.AnimationUtils
import android.widget.Toast
import androidx.appcompat.view.ContextThemeWrapper
import androidx.recyclerview.widget.GridLayoutManager
import com.xcroot.advancedpowermenu.databinding.ActivityPowerMenuBinding

/**
 * Draws the custom power menu as a system-level overlay window
 * (TYPE_ACCESSIBILITY_OVERLAY) so it can appear over *anything* — including the
 * lock screen — the instant the stock power dialog is intercepted.
 */
class PowerMenuOverlay(context: Context) {

    private val themed = ContextThemeWrapper(context.applicationContext, R.style.Theme_APM)
    private val wm = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
    private val prefs = Prefs(context)
    private var binding: ActivityPowerMenuBinding? = null

    fun show() {
        if (binding != null) return

        val inflater = LayoutInflater.from(themed)
        val b = ActivityPowerMenuBinding.inflate(inflater)
        binding = b

        val accent = if (ThemeHelper.isMonochrome(prefs.theme))
            0xFFBDBDBD.toInt() else prefs.accent

        val actions = PowerAction.all.filter { prefs.isActionEnabled(it.id) }

        b.recycler.layoutManager = GridLayoutManager(themed, 3)
        b.recycler.adapter = PowerActionAdapter(actions, accent) { action ->
            onSelected(action)
        }

        b.scrim.setOnClickListener { hide() }
        b.btnClose.setOnClickListener { hide() }
        b.card.startAnimation(AnimationUtils.loadAnimation(themed, R.anim.menu_enter))

        val type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP_MR1)
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY
        else
            @Suppress("DEPRECATION") WindowManager.LayoutParams.TYPE_SYSTEM_ALERT

        val lp = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            type,
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED,
            PixelFormat.TRANSLUCENT
        ).apply { gravity = Gravity.TOP or Gravity.START }

        try {
            wm.addView(b.root, lp)
        } catch (e: Exception) {
            binding = null
        }
    }

    fun hide() {
        val b = binding ?: return
        try {
            wm.removeView(b.root)
        } catch (_: Exception) {
        }
        binding = null
    }

    private fun onSelected(action: PowerAction) {
        vibrate()
        val ctx = themed
        hide()
        Thread {
            val ok = RootUtils.runAsRoot(*action.commands.toTypedArray())
            if (!ok) {
                android.os.Handler(android.os.Looper.getMainLooper()).post {
                    Toast.makeText(ctx, R.string.root_failed, Toast.LENGTH_LONG).show()
                }
            }
        }.start()
    }

    private fun vibrate() {
        if (!prefs.haptics) return
        val vib = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            (themed.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager)?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            themed.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        } ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vib.vibrate(VibrationEffect.createOneShot(30, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            @Suppress("DEPRECATION") vib.vibrate(30)
        }
    }
}
