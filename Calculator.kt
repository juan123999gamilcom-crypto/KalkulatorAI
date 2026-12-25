package com.example.kalkulatorai

object Calculator {

    fun eval(input: String): Double {
        val s = input
            .replace('÷', '/')
            .replace('×', '*')
            .replace('−', '-')
            .replace(" ", "")
        val parser = Parser(s)
        val value = parser.parseExpr()
        if (parser.pos != s.length) throw IllegalArgumentException("Format salah")
        if (value.isNaN() || value.isInfinite()) throw ArithmeticException("Hasil tidak valid")
        return value
    }

    private class Parser(private val s: String) {
        var pos = 0

        fun parseExpr(): Double {
            var v = parseTerm()
            while (pos < s.length && (s[pos] == '+' || s[pos] == '-')) {
                val op = s[pos++]
                val r = parseTerm()
                v = if (op == '+') v + r else v - r
            }
            return v
        }

        private fun parseTerm(): Double {
            var v = parseUnary()
            while (pos < s.length && (s[pos] == '*' || s[pos] == '/')) {
                val op = s[pos++]
                val r = parseUnary()
                if (op == '/') {
                    if (r == 0.0) throw ArithmeticException("Dibagi nol")
                    v /= r
                } else {
                    v *= r
                }
            }
            return v
        }

        private fun parseUnary(): Double {
            if (pos < s.length && s[pos] == '-') {
                pos++
                return -parseUnary()
            }
            if (pos < s.length && s[pos] == '+') {
                pos++
                return parseUnary()
            }
            return parsePostfix()
        }

        private fun parsePostfix(): Double {
            var v = parseNumber()
            while (pos < s.length && s[pos] == '%') {
                pos++
                v /= 100.0
            }
            return v
        }

        private fun parseNumber(): Double {
            val start = pos
            while (pos < s.length && (s[pos].isDigit() || s[pos] == '.')) pos++
            if (start == pos) throw IllegalArgumentException("Angka diharapkan")
            return s.substring(start, pos).toDouble()
        }
    }
}
