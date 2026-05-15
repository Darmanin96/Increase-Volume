package com.example.increasevolume

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.SeekBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private var currentGain = 1000

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val seekBar = findViewById<SeekBar>(R.id.seekBarGain)
        val tvGain  = findViewById<TextView>(R.id.tvGain)
        val btnOn   = findViewById<Button>(R.id.btnBoostOn)
        val btnOff  = findViewById<Button>(R.id.btnBoostOff)

        seekBar.max = 2000
        seekBar.progress = currentGain
        tvGain.text = "+10 dB"

        seekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(sb: SeekBar, progress: Int, fromUser: Boolean) {
                currentGain = progress
                tvGain.text = "+${progress / 100} dB"
            }
            override fun onStartTrackingTouch(sb: SeekBar) {}
            override fun onStopTrackingTouch(sb: SeekBar) {}
        })

        btnOn.setOnClickListener {
            val intent = Intent(this, VolumeBoosterService::class.java)
            intent.action = VolumeBoosterService.ACTION_BOOST_ON
            intent.putExtra(VolumeBoosterService.EXTRA_GAIN, currentGain)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                startForegroundService(intent)
            } else {
                startService(intent)
            }
        }

        btnOff.setOnClickListener {
            val intent = Intent(this, VolumeBoosterService::class.java)
            intent.action = VolumeBoosterService.ACTION_BOOST_OFF
            startService(intent)
        }
    }
}