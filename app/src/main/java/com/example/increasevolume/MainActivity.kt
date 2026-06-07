package com.example.increasevolume

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.chip.Chip

class MainActivity : AppCompatActivity() {

    private val prefs by lazy { getSharedPreferences("boost_prefs", MODE_PRIVATE) }

    private var currentGain: Int
        get() = prefs.getInt("gain", 1000)
        set(value) = prefs.edit().putInt("gain", value).apply()

    private var isBoostActive: Boolean
        get() = prefs.getBoolean("active", false)
        set(value) = prefs.edit().putBoolean("active", value).apply()

    private val step = 100
    private val minGain = 0
    private val maxGain = 1500

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val tvGain     = findViewById<TextView>(R.id.tvGain)
        val tvGainRaw  = findViewById<TextView>(R.id.tvGainRaw)
        val btnToggle  = findViewById<MaterialButton>(R.id.btnBoostToggle)
        val chipStatus = findViewById<Chip>(R.id.chipStatus)
        val btnPlus    = findViewById<MaterialButton>(R.id.btnIncrease)
        val btnMinus   = findViewById<MaterialButton>(R.id.btnDecrease)

        // Pedir permiso de overlay al abrir la app
        if (!Settings.canDrawOverlays(this)) {
            startActivity(
                Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:$packageName"))
            )
        }

        // Estado inicial
        tvGain.text = formatGain(currentGain)
        tvGainRaw.text = "$currentGain mB"

        btnPlus.setOnClickListener {
            if (currentGain < maxGain) {
                currentGain += step
                tvGain.text = formatGain(currentGain)
                tvGainRaw.text = "$currentGain mB"
                if (isBoostActive) {
                    sendBoostCommand(VolumeBoosterService.ACTION_BOOST_ON, currentGain)
                    startService(Intent(this, BubbleService::class.java).apply {
                        putExtra(VolumeBoosterService.EXTRA_GAIN, currentGain)
                    })
                }
            }
        }

        btnMinus.setOnClickListener {
            if (currentGain > minGain) {
                currentGain -= step
                tvGain.text = formatGain(currentGain)
                tvGainRaw.text = "$currentGain mB"
                if (isBoostActive) {
                    sendBoostCommand(VolumeBoosterService.ACTION_BOOST_ON, currentGain)
                    startService(Intent(this, BubbleService::class.java).apply {
                        putExtra(VolumeBoosterService.EXTRA_GAIN, currentGain)
                    })
                }
            }
        }

        btnToggle.setOnClickListener {
            if (isBoostActive) stopBoost() else startBoost()
            updateUI(btnToggle, chipStatus)
        }

        updateUI(btnToggle, chipStatus)
    }

    private fun startBoost() {
        sendBoostCommand(VolumeBoosterService.ACTION_BOOST_ON, currentGain)
        isBoostActive = true
        startService(Intent(this, BubbleService::class.java).apply {
            putExtra(VolumeBoosterService.EXTRA_GAIN, currentGain)
        })
    }

    private fun stopBoost() {
        val intent = Intent(this, VolumeBoosterService::class.java)
        intent.action = VolumeBoosterService.ACTION_BOOST_OFF
        startService(intent)
        isBoostActive = false
        stopService(Intent(this, BubbleService::class.java))
    }

    private fun sendBoostCommand(action: String, gain: Int) {
        val intent = Intent(this, VolumeBoosterService::class.java)
        intent.action = action
        intent.putExtra(VolumeBoosterService.EXTRA_GAIN, gain)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(intent)
        } else {
            startService(intent)
        }
    }

    private fun updateUI(btnToggle: MaterialButton, chipStatus: Chip) {
        if (isBoostActive) {
            btnToggle.text = "Desactivar boost"
            btnToggle.setIconResource(R.drawable.ic_stop)
            chipStatus.text = "Activo"
            chipStatus.setChipBackgroundColorResource(R.color.chip_active_bg)
            chipStatus.setTextColor(getColor(R.color.chip_active_text))
        } else {
            btnToggle.text = "Activar boost"
            btnToggle.setIconResource(R.drawable.ic_play)
            chipStatus.text = "Inactivo"
            chipStatus.setChipBackgroundColorResource(R.color.chip_inactive_bg)
            chipStatus.setTextColor(getColor(R.color.chip_inactive_text))
        }
    }

    private fun formatGain(gainMb: Int): String = "+${gainMb / 100} dB"
}