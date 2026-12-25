package com.example.kalkulatorai

import android.app.Activity
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.view.Gravity
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import java.util.Locale

class AskActivity : Activity(), TextToSpeech.OnInitListener {

    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private var pendingSpeech: String? = null

    private var calcMode = false
    private lateinit var modeCalc: Button
    private lateinit var modeVoice: Button
    private lateinit var input: EditText
    private lateinit var answer: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tts = TextToSpeech(this, this)
        setContentView(buildUi())
        setMode(false)
    }

    private fun buildUi(): LinearLayout {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#0F172A"))
            setPadding(dp(20), dp(20), dp(20), dp(20))
        }

        root.addView(TextView(this).apply {
            text = "AI KJ"
            textSize = 22f
            setTextColor(Color.WHITE)
            setTypeface(typeface, android.graphics.Typeface.BOLD)
        }, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(12) })

        val modeRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        modeCalc = modeButton("Kalkulator") { setMode(true) }
        modeVoice = modeButton("Suara") { setMode(false) }
        modeRow.addView(modeCalc, LinearLayout.LayoutParams(0, dp(44), 1f).apply { setMargins(0, 0, dp(6), 0) })
        modeRow.addView(modeVoice, LinearLayout.LayoutParams(0, dp(44), 1f).apply { setMargins(dp(6), 0, 0, 0) })
        root.addView(modeRow, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(12) })

        input = EditText(this).apply {
            setTextColor(Color.WHITE)
            setHintTextColor(Color.parseColor("#64748B"))
            background = round("#1E293B", 12)
            setPadding(dp(14), dp(12), dp(14), dp(12))
            textSize = 16f
            maxLines = 3
        }
        root.addView(input, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(12) })

        root.addView(Button(this).apply {
            text = "Tanya"
            isAllCaps = false
            setTextColor(Color.WHITE)
            background = round("#22C55E", 12)
            setOnClickListener { onAsk() }
        }, LinearLayout.LayoutParams(-1, dp(48)).apply { bottomMargin = dp(12) })

        val scroll = ScrollView(this)
        answer = TextView(this).apply {
            setTextColor(Color.parseColor("#22C55E"))
            textSize = 16f
            setPadding(dp(4), dp(4), dp(4), dp(4))
        }
        scroll.addView(answer)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f).apply { bottomMargin = dp(12) })

        root.addView(Button(this).apply {
            text = "Tutup"
            isAllCaps = false
            setTextColor(Color.WHITE)
            background = round("#64748B", 12)
            setOnClickListener { finish() }
        }, LinearLayout.LayoutParams(-1, dp(48)))

        return root
    }

    private fun setMode(calc: Boolean) {
        calcMode = calc
        modeCalc.background = round(if (calc) "#3B82F6" else "#1E293B", 12)
        modeVoice.background = round(if (!calc) "#3B82F6" else "#1E293B", 12)
        modeCalc.setTextColor(Color.WHITE)
        modeVoice.setTextColor(Color.WHITE)
        input.hint = if (calc) "Contoh: 12 + 8 × 3" else "Tanya jam, tanggal, atau apa saja..."
    }

    private fun onAsk() {
        val q = input.text.toString()
        if (q.isBlank()) return
        val reply = AiBrain.answer(q, calcMode)
        answer.text = reply
        if (!calcMode) speak(reply)

        val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(input.windowToken, 0)
    }

    private fun speak(text: String) {
        if (ttsReady) {
            tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "ai_kj_reply")
        } else {
            pendingSpeech = text
        }
    }

    override fun onInit(status: Int) {
        if (status != TextToSpeech.SUCCESS) return
        val result = tts?.setLanguage(Locale.forLanguageTag("id-ID"))
        if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
            tts?.language = Locale.US
        }
        ttsReady = true
        pendingSpeech?.let { speak(it) }
        pendingSpeech = null
    }

    override fun onDestroy() {
        tts?.stop()
        tts?.shutdown()
        super.onDestroy()
    }

    private fun modeButton(label: String, onClick: () -> Unit): Button {
        return Button(this).apply {
            text = label
            isAllCaps = false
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
