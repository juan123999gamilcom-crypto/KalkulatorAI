package com.example.kalkulatorai

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object AiBrain {

    fun answer(question: String, calcMode: Boolean): String {
        val text = question.trim()
        if (text.isEmpty()) return "Tulis pertanyaannya dulu ya."

        if (calcMode) return calc(text)

        val mathLike = Regex("""^[0-9+\-*/×÷−().%\s]+$""").matches(text) && text.any { it.isDigit() }
        if (mathLike) return calc(text)

        val q = text.lowercase(Locale.ROOT)
        val words = q.split(Regex("\\s+")).map { it.trim('?', '!', '.', ',') }

        return when {
            words.any { it == "halo" || it == "hai" || it == "hi" } ->
                "Halo! Aku AI KJ. Ada yang bisa aku bantu?"

            q.contains("siapa kamu") || q.contains("kamu siapa") || q.contains("nama kamu") ->
                "Aku AI KJ, robot kecil yang bisa menghitung dan menjawab pertanyaan sederhana."

            words.any { it == "jam" || it == "pukul" } ->
                "Sekarang pukul " + SimpleDateFormat("HH:mm", Locale("id", "ID")).format(Date()) + "."

            q.contains("tanggal") || q.contains("hari apa") ->
                "Hari ini " + SimpleDateFormat("EEEE, d MMMM yyyy", Locale("id", "ID")).format(Date()) + "."

            q.contains("terima kasih") || words.any { it == "makasih" } ->
                "Sama-sama!"

            else ->
                "Maaf, aku belum punya jawaban untuk itu. Coba tanya jam, tanggal, atau minta hitungan seperti 12 + 8."
        }
    }

    private fun calc(text: String): String {
        return try {
            val value = Calculator.eval(text)
            "Hasilnya: " + format(value)
        } catch (e: Exception) {
            "Itu belum bisa dihitung. Coba contoh: 12 + 8 × 3"
        }
    }

    private fun format(v: Double): String {
        return if (v % 1.0 == 0.0 && Math.abs(v) < 1e15) {
            v.toLong().toString()
        } else {
            java.math.BigDecimal(v).setScale(10, java.math.RoundingMode.HALF_UP)
                .stripTrailingZeros().toPlainString()
        }
    }
}
