package com.example.increasevolume

import android.app.Service
import android.content.Intent
import android.graphics.PixelFormat
import android.os.IBinder
import android.view.Gravity
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.WindowManager
import android.widget.TextView

class BubbleService : Service() {

    private lateinit var windowManager: WindowManager
    private lateinit var bubbleView: android.view.View

    private val params by lazy {
        WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 0
            y = 200
        }
    }

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val gain = intent?.getIntExtra(VolumeBoosterService.EXTRA_GAIN, 1000) ?: 1000

        if (::bubbleView.isInitialized) {
            updateGain(gain)
            return START_STICKY
        }

        bubbleView = LayoutInflater.from(this).inflate(R.layout.bubble_layout, null)
        updateGain(gain)

        // Mover la burbuja arrastrando
        var initialX = 0
        var initialY = 0
        var initialTouchX = 0f
        var initialTouchY = 0f

        bubbleView.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    initialX = params.x
                    initialY = params.y
                    initialTouchX = event.rawX
                    initialTouchY = event.rawY
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    params.x = initialX + (event.rawX - initialTouchX).toInt()
                    params.y = initialY + (event.rawY - initialTouchY).toInt()
                    windowManager.updateViewLayout(bubbleView, params)
                    true
                }
                else -> false
            }
        }

        windowManager.addView(bubbleView, params)
        return START_STICKY
    }

    fun updateGain(gain: Int) {
        if (::bubbleView.isInitialized) {
            val db = gain / 100
            bubbleView.findViewById<TextView>(R.id.tvBubbleGain).text = "+${db}dB"
        }
    }

    override fun onDestroy() {
        if (::bubbleView.isInitialized) {
            windowManager.removeView(bubbleView)
        }
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}