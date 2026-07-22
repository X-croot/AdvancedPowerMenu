package com.xcroot.advancedpowermenu

import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.CompoundButton
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.materialswitch.MaterialSwitch
import com.xcroot.advancedpowermenu.databinding.ActivityMainBinding

/**
 * Settings / customization screen.
 * Everything the user changes here is persisted via [Prefs] and immediately
 * reflected in the power menu.
 */
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var prefs: Prefs

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.wrap(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        prefs = Prefs(this)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)

        setupRootStatus()
        setupAccessibility()
        setupThemeSelector()
        setupLanguageSelector()
        setupHaptics()
        setupActionToggles()

        binding.btnPreview.setOnClickListener {
            startActivity(Intent(this, PowerMenuActivity::class.java))
        }
        binding.btnEnableAcc.setOnClickListener {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }
    }

    override fun onResume() {
        super.onResume()
        setupRootStatus()
        refreshAccessibilityStatus()
    }

    private fun setupAccessibility() {
        refreshAccessibilityStatus()
    }

    private fun refreshAccessibilityStatus() {
        val enabled = isAccessibilityEnabled()
        binding.accStatus.text = getString(
            if (enabled) R.string.acc_enabled else R.string.acc_disabled
        )
        binding.accStatus.setTextColor(
            if (enabled) 0xFF4CAF50.toInt() else 0xFFF44336.toInt()
        )
    }

    private fun isAccessibilityEnabled(): Boolean {
        val expected = "$packageName/${PowerMenuAccessibilityService::class.java.name}"
        val enabled = Settings.Secure.getString(
            contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ) ?: return false
        return enabled.split(':').any { it.equals(expected, ignoreCase = true) }
    }

    private fun setupRootStatus() {
        Thread {
            val root = RootUtils.isRootAvailable()
            runOnUiThread {
                binding.rootStatus.text = getString(
                    if (root) R.string.root_ok else R.string.root_missing
                )
                binding.rootStatus.setTextColor(
                    if (root) 0xFF4CAF50.toInt() else 0xFFF44336.toInt()
                )
            }
        }.start()
    }

    private fun setupThemeSelector() {
        binding.themeGroup.check(
            when (prefs.theme) {
                ThemeHelper.THEME_LIGHT -> R.id.theme_light
                ThemeHelper.THEME_MONOCHROME -> R.id.theme_mono
                else -> R.id.theme_dark
            }
        )
        binding.themeGroup.setOnCheckedChangeListener { _, checkedId ->
            prefs.theme = when (checkedId) {
                R.id.theme_light -> ThemeHelper.THEME_LIGHT
                R.id.theme_mono -> ThemeHelper.THEME_MONOCHROME
                else -> ThemeHelper.THEME_DARK
            }
            ThemeHelper.apply(prefs.theme)
            recreate()
        }
    }

    private fun setupLanguageSelector() {
        val names = listOf("English", "Türkçe", "Русский")
        val codes = LocaleHelper.supported
        binding.languageSpinner.adapter = ArrayAdapter(
            this, android.R.layout.simple_spinner_dropdown_item, names
        )
        binding.languageSpinner.setSelection(codes.indexOf(prefs.language).coerceAtLeast(0))
        binding.languageSpinner.onItemSelectedListener =
            object : android.widget.AdapterView.OnItemSelectedListener {
                override fun onItemSelected(
                    p: android.widget.AdapterView<*>?, v: View?, pos: Int, id: Long
                ) {
                    val newCode = codes[pos]
                    if (newCode != prefs.language) {
                        prefs.language = newCode
                        recreate()
                    }
                }

                override fun onNothingSelected(p: android.widget.AdapterView<*>?) {}
            }
    }

    private fun setupHaptics() {
        binding.hapticsSwitch.isChecked = prefs.haptics
        binding.hapticsSwitch.setOnCheckedChangeListener { _, checked ->
            prefs.haptics = checked
        }
    }

    private fun setupActionToggles() {
        binding.actionsContainer.removeAllViews()
        for (action in PowerAction.all) {
            val sw = MaterialSwitch(this).apply {
                text = getString(action.titleRes)
                isChecked = prefs.isActionEnabled(action.id)
                val pad = (16 * resources.displayMetrics.density).toInt()
                setPadding(pad, pad, pad, pad)
                setOnCheckedChangeListener(object : CompoundButton.OnCheckedChangeListener {
                    override fun onCheckedChanged(b: CompoundButton?, checked: Boolean) {
                        prefs.setActionEnabled(action.id, checked)
                    }
                })
            }
            binding.actionsContainer.addView(sw)
        }
    }
}
