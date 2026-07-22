package com.xcroot.advancedpowermenu

import android.content.Context
import android.os.Build
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.animation.AnimationUtils
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import com.xcroot.advancedpowermenu.databinding.ActivityPowerMenuBinding

/**
 * Transparent activity rendered on top of everything, replacing the stock
 * Android power menu with a fully customized, root-powered version.
 */
class PowerMenuActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPowerMenuBinding
    private lateinit var prefs: Prefs

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.wrap(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        prefs = Prefs(this)
        binding = ActivityPowerMenuBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val accent = if (ThemeHelper.isMonochrome(prefs.theme))
            0xFFBDBDBD.toInt() else prefs.accent

        val actions = PowerAction.all.filter { prefs.isActionEnabled(it.id) }

        binding.recycler.layoutManager = GridLayoutManager(this, 3)
        binding.recycler.adapter = PowerActionAdapter(actions, accent) { action ->
            onActionSelected(action)
        }

        binding.card.startAnimation(
            AnimationUtils.loadAnimation(this, R.anim.menu_enter)
        )

        binding.scrim.setOnClickListener { finish() }
        binding.btnClose.setOnClickListener { finish() }
    }

    private fun onActionSelected(action: PowerAction) {
        vibrate()
        if (action.confirm) {
            AlertDialog.Builder(this)
                .setTitle(getString(action.titleRes))
                .setMessage(R.string.confirm_message)
                .setPositiveButton(R.string.confirm) { _, _ -> execute(action) }
                .setNegativeButton(R.string.cancel, null)
                .show()
        } else {
            execute(action)
        }
    }

    private fun execute(action: PowerAction) {
        Thread {
            val ok = RootUtils.runAsRoot(*action.commands.toTypedArray())
            runOnUiThread {
                if (!ok) {
                    Toast.makeText(
                        this,
                        R.string.root_failed,
                        Toast.LENGTH_LONG
                    ).show()
                }
                finish()
            }
        }.start()
    }

    private fun vibrate() {
        if (!prefs.haptics) return
        val vib = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            (getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager)?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        } ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vib.vibrate(VibrationEffect.createOneShot(30, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            @Suppress("DEPRECATION")
            vib.vibrate(30)
        }
    }
}
