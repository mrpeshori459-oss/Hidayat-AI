package com.hidayat.ai

import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = FrameLayout(this).apply {
            setBackgroundColor(Color.parseColor("#070D0A"))
        }

        val orbView = HidayatGreenOrbView(this).apply {
            layoutParams = FrameLayout.LayoutParams(420, 420, Gravity.TOP or Gravity.CENTER_HORIZONTAL).apply {
                topMargin = 140
            }
        }

        val pulse = ObjectAnimator.ofFloat(orbView, "alpha", 0.78f, 1.0f).apply {
            duration = 1800L
            repeatCount = ValueAnimator.INFINITE
            repeatMode = ValueAnimator.REVERSE
            start()
        }
        orbView.tag = pulse

        val controls = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.BOTTOM
            ).apply {
                bottomMargin = 120
            }
        }

        val title = TextView(this).apply {
            text = "Hidayat Siri"
            setTextColor(Color.parseColor("#4ADE80"))
            textSize = 24f
        }

        val status = TextView(this).apply {
            text = "Orb steady on screen • Silent/Fast mode ready"
            setTextColor(Color.parseColor("#B8E6C8"))
            textSize = 14f
        }

        val overlayBtn = Button(this).apply {
            text = "Enable Screen Overlay"
            setOnClickListener {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(this@MainActivity)) {
                    val intent = Intent(
                        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:$packageName")
                    )
                    startActivity(intent)
                } else {
                    status.text = "Screen Overlay already active"
                }
            }
        }

        controls.addView(title)
        controls.addView(status)
        controls.addView(overlayBtn)

        root.addView(orbView)
        root.addView(controls)
        setContentView(root)
    }
}

class HidayatGreenOrbView(context: android.content.Context) : View(context) {
    private val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#22C55E")
        style = Paint.Style.STROKE
        strokeWidth = 4f
        pathEffect = DashPathEffect(floatArrayOf(8f, 14f), 0f)
    }

    private val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#86EFAC")
        style = Paint.Style.FILL
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val cx = width / 2f
        val cy = height / 2f
        val baseRadius = (minOf(width, height) * 0.34f)

        canvas.drawCircle(cx, cy, baseRadius, ringPaint)
        canvas.drawCircle(cx, cy, baseRadius * 0.72f, ringPaint)

        val dotCount = 24
        for (i in 0 until dotCount) {
            val angle = (2.0 * PI * i / dotCount).toFloat()
            val r = if (i % 2 == 0) baseRadius * 0.88f else baseRadius * 0.56f
            val x = cx + r * cos(angle)
            val y = cy + r * sin(angle)
            canvas.drawCircle(x, y, if (i % 3 == 0) 6f else 4f, dotPaint)
        }
    }
}
