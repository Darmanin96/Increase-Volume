package com.example.increasevolume

import android.app.Service
import android.content.Intent
import android.media.AudioManager
import android.media.audiofx.LoudnessEnhancer
import android.os.IBinder

class VolumeBoosterService : Service() {

    private lateinit var audioManager: AudioManager
    private var loudnessEnhancer: LoudnessEnhancer? = null

    companion object {
        const val ACTION_BOOST_ON  = "ACTION_BOOST_ON"
        const val ACTION_BOOST_OFF = "ACTION_BOOST_OFF"
        const val EXTRA_GAIN       = "EXTRA_GAIN"
    }

    override fun onCreate() {
        super.onCreate()
        audioManager = getSystemService(AUDIO_SERVICE) as AudioManager
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {

        val gain = intent?.getIntExtra(EXTRA_GAIN, 1000) ?: 1000
        startForeground(NotificationHelper.NOTIFICATION_ID, NotificationHelper.build(this, gain))

        when (intent?.action) {
            ACTION_BOOST_ON -> {
                val gain = intent.getIntExtra(EXTRA_GAIN, 1000)
                setVolumeMax()
                applyLoudnessBoost(gain)
            }
            ACTION_BOOST_OFF -> {
                removeLoudnessBoost()
                stopSelf()
            }
        }

        return START_STICKY
    }

    // Sube el volumen al máximo del sistema
    private fun setVolumeMax() {
        val maxVolume = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
        audioManager.setStreamVolume(
            AudioManager.STREAM_MUSIC,
            maxVolume,
            0 // sin UI
        )
    }

    // Amplifica más allá del máximo con LoudnessEnhancer
    private fun applyLoudnessBoost(gainMb: Int) {
        try {
            loudnessEnhancer?.release()
            loudnessEnhancer = LoudnessEnhancer(0).apply {
                setTargetGain(gainMb)
                enabled = true
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun removeLoudnessBoost() {
        loudnessEnhancer?.apply {
            enabled = false
            release()
        }
        loudnessEnhancer = null
    }

    override fun onDestroy() {
        removeLoudnessBoost()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}