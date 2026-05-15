package com.example.increasevolume

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.chip.Chip
import com.google.android.material.slider.Slider

class MainActivity : AppCompatActivity() {

    private val prefs by lazy { getSharedPreferences("boost_prefs", MODE_PRIVATE) }

    private var currentGain: Int
        get() = prefs.getInt("gain", 1000)
        set(value) = prefs.edit().putInt("gain", value).apply()

    private var isBoostActive: Boolean
        get() = prefs.getBoolean("active", false)
        set(value) = prefs.edit().putBoolean("active", value).apply()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val slider     = findViewById<Slider>(R.id.seekBarGain)
        val tvGain     = findViewById<TextView>(R.id.tvGain)
        val btnToggle  = findViewById<MaterialButton>(R.id.btnBoostToggle)
        val chipStatus = findViewById<Chip>(R.id.chipStatus)

        // Slider trabaja con Float, no Int
        slider.value = currentGain.toFloat()
        tvGain.text = formatGain(currentGain)

        slider.addOnChangeListener { _, value, _ ->
            currentGain = value.toInt()
            tvGain.text = formatGain(currentGain)
            if (isBoostActive) {
                sendBoostCommand(VolumeBoosterService.ACTION_BOOST_ON, currentGain)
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
    }

    private fun stopBoost() {
        val intent = Intent(this, VolumeBoosterService::class.java)
        intent.action = VolumeBoosterService.ACTION_BOOST_OFF
        startService(intent)
        isBoostActive = false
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