package com.mja.calculator

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.GridLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode

class MainActivity : Activity() {
    private lateinit var expressionView: TextView
    private lateinit var resultView: TextView
    private var expression = ""
    private val history = mutableListOf<String>()
    private val displayContext = MathContext(120, RoundingMode.HALF_UP)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildUi()
    }

    private fun buildUi() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(20, 28, 20, 18)
            setBackgroundColor(Color.rgb(12, 16, 25))
        }

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val brand = TextView(this).apply {
            text = "MJA"
            textSize = 23f
            setTextColor(Color.rgb(91, 174, 255))
            typeface = Typeface.DEFAULT_BOLD
        }
        val title = TextView(this).apply {
            text = "  CALCULATOR"
            textSize = 13f
            letterSpacing = 0.12f
            setTextColor(Color.LTGRAY)
        }
        header.addView(brand)
        header.addView(title)
        root.addView(header)

        val display = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.BOTTOM or Gravity.END
            setPadding(8, 24, 8, 22)
            layoutParams = LinearLayout.LayoutParams(-1, 0, 1.15f)
        }
        expressionView = TextView(this).apply {
            textSize = 20f
            gravity = Gravity.END
            setTextColor(Color.rgb(150, 164, 184))
            text = "آماده محاسبه"
        }
        resultView = TextView(this).apply {
            textSize = 38f
            gravity = Gravity.END
            setTextColor(Color.WHITE)
            typeface = Typeface.create("sans-serif", Typeface.BOLD)
            text = "0"
            maxLines = 3
        }
        display.addView(expressionView)
        display.addView(resultView)
        root.addView(display)

        val keys = arrayOf(
            arrayOf("AC", "⌫", "(", ")"),
            arrayOf("7", "8", "9", "÷"),
            arrayOf("4", "5", "6", "×"),
            arrayOf("1", "2", "3", "−"),
            arrayOf("±", "0", ".", "+"),
            arrayOf("HISTORY", "=", "=", "=")
        )
        val grid = GridLayout(this).apply {
            columnCount = 4
            rowCount = keys.size
            layoutParams = LinearLayout.LayoutParams(-1, 0, 1.65f)
            useDefaultMargins = false
        }
        keys.forEachIndexed { row, values ->
            if (row == 5) {
                val historyButton = makeButton("HISTORY", false)
                val historyParams = GridLayout.LayoutParams().apply {
                    width = 0; height = dp(58); columnSpec = GridLayout.spec(0, 2, 1f)
                    setMargins(dp(4), dp(4), dp(4), dp(4))
                }
                historyButton.layoutParams = historyParams
                historyButton.textSize = 12f
                historyButton.setOnClickListener { showHistory() }
                grid.addView(historyButton)

                val equalsButton = makeButton("=", true)
                val equalsParams = GridLayout.LayoutParams().apply {
                    width = 0; height = dp(58); columnSpec = GridLayout.spec(2, 2, 1f)
                    setMargins(dp(4), dp(4), dp(4), dp(4))
                }
                equalsButton.layoutParams = equalsParams
                equalsButton.setOnClickListener { calculate() }
                grid.addView(equalsButton)
            } else {
                values.forEach { key ->
                    val special = key in listOf("÷", "×", "−", "+", "AC", "⌫", "=", "(", ")")
                    val button = makeButton(key, key == "=")
                    val params = GridLayout.LayoutParams().apply {
                        width = 0; height = dp(58)
                        columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1, 1f)
                        setMargins(dp(4), dp(4), dp(4), dp(4))
                    }
                    button.layoutParams = params
                    button.setTextColor(when {
                        key == "=" -> Color.WHITE
                        special -> Color.rgb(112, 184, 255)
                        else -> Color.rgb(235, 240, 248)
                    })
                    button.setOnClickListener { onKey(key) }
                    grid.addView(button)
                }
            }
        }
        root.addView(grid)
        val footer = TextView(this).apply {
            text = "محاسبات دقیق با اعداد بزرگ  •  آفلاین"
            textSize = 11f
            gravity = Gravity.CENTER
            setTextColor(Color.rgb(112, 124, 145))
            setPadding(0, dp(10), 0, 0)
        }
        root.addView(footer)
        setContentView(root)
    }

    private fun makeButton(label: String, primary: Boolean): Button = Button(this).apply {
        text = label
        isAllCaps = false
        textSize = if (label == "HISTORY") 12f else 20f
        typeface = Typeface.DEFAULT_BOLD
        setTextColor(if (primary) Color.WHITE else Color.rgb(235, 240, 248))
        background = android.graphics.drawable.GradientDrawable().apply {
            cornerRadius = dp(17).toFloat()
            setColor(if (primary) Color.rgb(35, 126, 235) else Color.rgb(25, 33, 48))
        }
        stateListAnimator = null
        minHeight = 0
        minimumHeight = 0
        minWidth = 0
        minimumWidth = 0
        setPadding(0, 0, 0, 0)
    }

    private fun onKey(key: String) {
        when (key) {
            "AC" -> { expression = ""; expressionView.text = "آماده محاسبه"; resultView.text = "0" }
            "⌫" -> { if (expression.isNotEmpty()) expression = expression.dropLast(1); updateDisplay() }
            "±" -> {
                expression = if (expression.startsWith("-")) expression.drop(1) else "-$expression"
                updateDisplay()
            }
            "=" -> calculate()
            "÷" -> append("/")
            "×" -> append("*")
            "−" -> append("-")
            else -> append(key)
        }
    }

    private fun append(value: String) {
        if (expression.length >= 1000) return
        expression += value
        updateDisplay()
    }

    private fun updateDisplay() {
        expressionView.text = expression.ifEmpty { "آماده محاسبه" }
        if (expression.isEmpty()) resultView.text = "0"
    }

    private fun calculate() {
        if (expression.isBlank()) return
        try {
            val value = ExpressionParser(expression).parse()
            val output = value.stripTrailingZeros().toPlainString()
            expressionView.text = expression
            resultView.text = output
            history.add(0, "$expression = $output")
            if (history.size > 30) history.removeAt(history.lastIndex)
            expression = output
        } catch (_: Exception) {
            resultView.text = "عبارت نامعتبر"
        }
    }

    private fun showHistory() {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(18), dp(18), dp(18))
            setBackgroundColor(Color.rgb(18, 24, 36))
        }
        val heading = TextView(this).apply {
            text = "تاریخچه محاسبات"
            textSize = 20f
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
        }
        box.addView(heading)
        val scroll = ScrollView(this)
        val list = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        if (history.isEmpty()) {
            list.addView(TextView(this).apply {
                text = "هنوز محاسبه‌ای ثبت نشده است"
                setTextColor(Color.LTGRAY)
                setPadding(0, dp(18), 0, dp(18))
            })
        } else history.forEach { item ->
            list.addView(TextView(this).apply {
                text = item
                textSize = 14f
                setTextColor(Color.rgb(210, 220, 235))
                setPadding(0, dp(12), 0, dp(12))
            })
        }
        scroll.addView(list)
        box.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        val close = makeButton("بستن", true).apply {
            setOnClickListener { setContentView(rootViewFromCurrent()) }
        }
        // Rebuild the calculator when the history screen is closed.
        close.setOnClickListener { buildUi() }
        box.addView(close, LinearLayout.LayoutParams(-1, dp(52)))
        setContentView(box)
    }

    private fun rootViewFromCurrent(): View = window.decorView

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    private class ExpressionParser(private val source: String) {
        private var pos = 0
        private val mc = MathContext(120, RoundingMode.HALF_UP)

        fun parse(): BigDecimal {
            val result = expression()
            skipSpaces()
            if (pos != source.length) error("Unexpected character")
            return result
        }

        private fun expression(): BigDecimal {
            var value = term()
            while (true) {
                skipSpaces()
                value = when {
                    eat('+') -> value.add(term(), mc)
                    eat('-') -> value.subtract(term(), mc)
                    else -> return value
                }
            }
        }

        private fun term(): BigDecimal {
            var value = factor()
            while (true) {
                skipSpaces()
                value = when {
                    eat('*') -> value.multiply(factor(), mc)
                    eat('/') -> {
                        val divisor = factor()
                        if (divisor.compareTo(BigDecimal.ZERO) == 0) error("Division by zero")
                        value.divide(divisor, 50, RoundingMode.HALF_UP)
                    }
                    else -> return value
                }
            }
        }

        private fun factor(): BigDecimal {
            skipSpaces()
            if (eat('+')) return factor()
            if (eat('-')) return factor().negate()
            if (eat('(')) {
                val value = expression()
                skipSpaces()
                if (!eat(')')) error("Missing )")
                return value
            }
            val start = pos
            var dotSeen = false
            while (pos < source.length) {
                val c = source[pos]
                if (c.isDigit()) pos++
                else if (c == '.' && !dotSeen) { dotSeen = true; pos++ }
                else break
            }
            if (start == pos) error("Number expected")
            return BigDecimal(source.substring(start, pos), mc)
        }

        private fun eat(c: Char): Boolean {
            if (pos < source.length && source[pos] == c) { pos++; return true }
            return false
        }
        private fun skipSpaces() { while (pos < source.length && source[pos].isWhitespace()) pos++ }
    }
}
