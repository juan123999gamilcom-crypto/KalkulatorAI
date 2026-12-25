package com.example.kalkulatorai

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.Switch
import android.widget.TextView
import java.math.BigDecimal
import java.math.RoundingMode
import kotlin.math.abs

class MainActivity : Activity() {

    private lateinit var expr: TextView
    private lateinit var result: TextView
    private lateinit var calcPanel: LinearLayout
    private lateinit var aiPanel: LinearLayout
    private lateinit var aiSwitch: Switch
    private lateinit var tabCalc: Button
    private lateinit var tabAi: Button

    private var current = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1)
        }
        setContentView(buildUi())
        showTab(false)
    }

    override fun onResume() {
        super.onResume()
        if (aiSwitch.isChecked) {
            if (Settings.canDrawOverlays(this)) {
                OverlayService.start(this)
            } else {
                aiSwitch.isChecked = false
            }
        }
    }

    private fun buildUi(): LinearLayout {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#0F172A"))
            setPadding(dp(16), dp(24), dp(16), dp(16))
        }

        // Tab
        val tabs = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            background = round("#1E293B", 14)
            setPadding(dp(4), dp(4), dp(4), dp(4))
        }
        tabCalc = tabButton("Kalkulator") { showTab(false) }
        tabAi = tabButton("AI KJ") { showTab(true) }
        tabs.addView(tabCalc, LinearLayout.LayoutParams(0, dp(44), 1f))
        tabs.addView(tabAi, LinearLayout.LayoutParams(0, dp(44), 1f))
        root.addView(tabs, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(16) })

        // Panel AI KJ
        aiPanel = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = round("#1E293B", 14)
            setPadding(dp(14), dp(12), dp(14), dp(12))
        }
        val aiLabel = TextView(this).apply {
            text = "Aktifkan AI KJ\nRobot kecil melayang di atas aplikasi lain. Ketuk robot untuk komentar."
            setTextColor(Color.WHITE)
            textSize = 15f
        }
        aiSwitch = Switch(this).apply {
            setOnCheckedChangeListener { _, on -> onAiToggled(on) }
        }
        aiPanel.addView(aiLabel, LinearLayout.LayoutParams(0, -2, 1f))
        aiPanel.addView(aiSwitch)
        root.addView(aiPanel, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(12) })

        // Panel kalkulator
        calcPanel = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }

        val display = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = round("#1E293B", 16)
            setPadding(dp(18), dp(18), dp(18), dp(18))
            gravity = Gravity.END
        }
        expr = TextView(this).apply {
            textSize = 16f
            setTextColor(Color.parseColor("#94A3B8"))
            gravity = Gravity.END
        }
        result = TextView(this).apply {
            text = "0"
            textSize = 40f
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.END
        }
        display.addView(expr, LinearLayout.LayoutParams(-1, -2))
        display.addView(result, LinearLayout.LayoutParams(-1, -2))
        calcPanel.addView(display, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(12) })

        val rows = listOf(
            listOf("AC", "⌫", "%", "÷"),
            listOf("7", "8", "9", "×"),
            listOf("4", "5", "6", "−"),
            listOf("1", "2", "3", "+"),
            listOf("0", ".", "=")
        )
        for (row in rows) {
            val rowLayout = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
            for (label in row) {
                val weight = if (label == "0") 2f else 1f
                rowLayout.addView(keyButton(label), LinearLayout.LayoutParams(0, dp(70), weight).apply {
                    setMargins(dp(4), dp(4), dp(4), dp(4))
                })
            }
            calcPanel.addView(rowLayout, LinearLayout.LayoutParams(-1, -2))
        }
        root.addView(calcPanel, LinearLayout.LayoutParams(-1, -2))

        return root
    }

    private fun showTab(ai: Boolean) {
        aiPanel.visibility = if (ai) View.VISIBLE else View.GONE
        calcPanel.visibility = if (ai) View.GONE else View.VISIBLE
        tabCalc.background = round(if (!ai) "#3B82F6" else "#1E293B", 10)
        tabAi.background = round(if (ai) "#3B82F6" else "#1E293B", 10)
        if (!ai && aiSwitch.isChecked) aiSwitch.isChecked = false
    }

    private fun onAiToggled(on: Boolean) {
        if (on) {
            if (Settings.canDrawOverlays(this)) {
                OverlayService.start(this)
            } else {
                startActivity(
                    Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName"))
                )
            }
        } else {
            OverlayService.stop(this)
        }
    }

    private fun onKey(k: String) {
        when (k) {
            "AC" -> {
                current = ""
                expr.text = ""
            }
            "⌫" -> current = current.dropLast(1)
            "=" -> calculate()
            "+", "−", "×", "÷" -> {
                if (current.isEmpty()) {
                    if (k == "−") current = k
                } else if (current.last() in "+−×÷") {
                    current = current.dropLast(1) + k
                } else {
                    current += k
                }
            }
            "%" -> if (current.isNotEmpty() && current.last().isDigit()) current += k
            else -> current += k
        }
        result.text = if (current.isEmpty()) "0" else current
    }

    private fun calculate() {
        if (current.isEmpty()) return
        try {
            val value = Calculator.eval(current)
            expr.text = "$current ="
            current = format(value)
        } catch (e: Exception) {
            expr.text = "Error"
            current = ""
        }
    }

    private fun format(v: Double): String {
        return if (v % 1.0 == 0.0 && abs(v) < 1e15) {
            v.toLong().toString()
        } else {
            BigDecimal(v).setScale(10, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString()
        }
    }

    private fun keyButton(label: String): Button {
        val isOp = label in listOf("÷", "×", "−", "+")
        val color = when {
            label == "=" -> "#3B82F6"
            isOp -> "#F59E0B"
            label in listOf("AC", "⌫", "%") -> "#64748B"
            else -> "#334155"
        }
        return Button(this).apply {
            text = label
            textSize = 22f
            isAllCaps = false
            setTextColor(if (isOp) Color.BLACK else Color.WHITE)
            background = round(color, 14)
            setOnClickListener { onKey(label) }
        }
    }

    private fun tabButton(text: String, onClick: () -> Unit): Button {
        return Button(this).apply {
            this.text = text
            isAllCaps = false
            setTextColor(Color.WHITE)
            setOnClickListener { onClick() }
        }
    }

    private fun round(color: String, radiusDp: Int): GradientDrawable {
        return GradientDrawable().apply {
            setColor(Color.parseColor(color))
            cornerRadius = dp(radiusDp).toFloat()
        }
    }

    private fun dp(v: Int): Int = (v * resources.displayMetrics.density).toInt()
}
