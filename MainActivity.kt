package com.example.cigarettetap

import android.app.Activity
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.content.Context
import android.graphics.*
import android.view.MotionEvent
import android.view.View
import kotlin.math.max
import kotlin.math.min
import kotlin.random.Random

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setStatusBarColor(Color.BLACK)
        window.setNavigationBarColor(Color.BLACK)
        setContentView(CigaretteView(this))
    }
}

class CigaretteView(context: Context) : View(context) {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private var burn = 0f
    private var ashNoise = Random(42)
    private var lastTouch = 0L

    private val bg = Color.rgb(16, 16, 16)
    private val paper = Color.rgb(238, 230, 202)
    private val filter = Color.rgb(205, 132, 66)
    private val ember = Color.rgb(255, 75, 12)

    override fun onDraw(c: Canvas) {
        super.onDraw(c)
        c.drawColor(bg)

        val w = width.toFloat()
        val h = height.toFloat()
        val cigaretteLength = min(w * 0.78f, 900f)
        val bodyH = max(34f, w * 0.105f)
        val left = (w - cigaretteLength) / 2f
        val top = h * 0.48f - bodyH / 2f
        val filterW = cigaretteLength * 0.18f
        val totalBodyW = cigaretteLength - filterW

        // Cigarette paper
        paint.style = Paint.Style.FILL
        paint.color = paper
        c.drawRoundRect(left, top, left + totalBodyW, top + bodyH, bodyH/2, bodyH/2, paint)

        // Filter
        paint.color = filter
        c.drawRect(left + totalBodyW - 2, top, left + cigaretteLength, top + bodyH, paint)

        // Filter bands
        paint.color = Color.argb(90, 90, 45, 20)
        c.drawRect(left + totalBodyW + filterW*0.18f, top, left + totalBodyW + filterW*0.22f, top+bodyH, paint)
        c.drawRect(left + totalBodyW + filterW*0.28f, top, left + totalBodyW + filterW*0.32f, top+bodyH, paint)

        // Burned section grows from the lit end
        val burnW = totalBodyW * burn
        if (burnW > 0) {
            paint.color = Color.rgb(65, 65, 65)
            c.drawRect(left + totalBodyW - burnW, top, left + totalBodyW, top + bodyH, paint)
            paint.color = ember
            c.drawRect(left + totalBodyW - burnW - 5, top, left + totalBodyW - burnW + 3, top + bodyH, paint)

            // small ash fragments
            paint.color = Color.rgb(110,110,110)
            repeat(10) { i ->
                val x = left + totalBodyW - burnW + ashNoise.nextFloat()*10f - 5f
                val y = top + ashNoise.nextFloat()*bodyH
                c.drawCircle(x, y, 1.5f + ashNoise.nextFloat()*2f, paint)
            }
        }

        // Label
        paint.color = Color.WHITE
        paint.textSize = 34f
        paint.textAlign = Paint.Align.CENTER
        c.drawText("DOTKNIJ EKRANU", w/2f, h*0.72f, paint)

        paint.color = Color.GRAY
        paint.textSize = 22f
        c.drawText("spalanie: ${(burn*100).toInt()}%", w/2f, h*0.77f, paint)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.action == MotionEvent.ACTION_DOWN) {
            val now = System.currentTimeMillis()
            if (now - lastTouch > 35) {
                vibrate()
                burn += 0.035f
                if (burn >= 1f) burn = 0f
                lastTouch = now
                invalidate()
            }
            return true
        }
        return true
    }

    private fun vibrate() {
        val vibrator = if (android.os.Build.VERSION.SDK_INT >= 31) {
            val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
            vm.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        }
        if (android.os.Build.VERSION.SDK_INT >= 26) {
            vibrator.vibrate(VibrationEffect.createOneShot(28, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(28)
        }
    }
}
