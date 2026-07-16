package com.example.jrjokkie

import android.content.Context
import android.content.SharedPreferences
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.os.SystemClock
import android.util.AttributeSet
import android.util.TypedValue
import android.view.MotionEvent
import android.view.View
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class SmartTouchView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    private val paint = Paint().apply {
        color = Color.parseColor("#55FF5722")
        isAntiAlias = true
    }

    private val prefs: SharedPreferences = context.getSharedPreferences("jrjokkie_prefs", Context.MODE_PRIVATE)
    private var downTime = 0L
    private var held = false
    private var spamJob: Job? = null
    private val scope = CoroutineScope(Dispatchers.Default)

    private val threshold = 200L // ms

    init {
        // size from prefs
        val sizeDp = prefs.getInt("overlay_size_dp", 64)
        val sizePx = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, sizeDp.toFloat(), resources.displayMetrics).toInt()
        layoutParams = LayoutParams(sizePx, sizePx)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val radius = (width.coerceAtMost(height) / 2).toFloat()
        canvas.drawCircle(width / 2f, height / 2f, radius, paint)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                downTime = SystemClock.uptimeMillis()
                held = false

                // start threshold watcher
                scope.launch {
                    delay(threshold)
                    if (SystemClock.uptimeMillis() - downTime >= threshold) {
                        held = true
                        startSpamming(event.x + (this@SmartTouchView.left), event.y + (this@SmartTouchView.top))
                    }
                }
                return true
            }

            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                val heldNow = held
                val upTime = SystemClock.uptimeMillis()
                if (!heldNow && (upTime - downTime) < threshold) {
                    // single tap
                    MyAccessibilityService.instance?.performClick(event.rawX, event.rawY)
                } else {
                    // stop spamming
                    stopSpamming()
                }
                held = false
                return true
            }
        }
        return super.onTouchEvent(event)
    }

    private fun startSpamming(x: Float, y: Float) {
        val cps = prefs.getInt("rapid_fire_cps", 10)
        val delayMs = (1000L / cps).coerceAtLeast(5L)
        spamJob = scope.launch {
            while (isActive) {
                MyAccessibilityService.instance?.performClick(x, y)
                delay(delayMs)
            }
        }
    }

    private fun stopSpamming() {
        spamJob?.cancel()
        spamJob = null
    }
}
