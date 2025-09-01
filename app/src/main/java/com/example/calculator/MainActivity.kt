package com.example.calculator

import android.content.Intent   // 👈 needed for screen switching
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    private lateinit var output: EditText
    private var expression: String = ""
    private var openParenNext = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        output = findViewById(R.id.editText)

        val buttons = listOf(
            R.id.buttonZero, R.id.buttonOne, R.id.buttonTwo, R.id.buttonThree,
            R.id.buttonFour, R.id.buttonFive, R.id.buttonSix, R.id.buttonSeven,
            R.id.buttonEight, R.id.buttonNine, R.id.buttonPoint,
            R.id.buttonPlus, R.id.buttonMinus, R.id.buttonProduct, R.id.buttonDiv,
            R.id.buttonPercent, R.id.buttonAC, R.id.buttonEqual, R.id.buttonParent,
            R.id.buttonChangeTab
        )

        buttons.forEach { id ->
            findViewById<Button>(id).setOnClickListener {
                val b = it as Button
                when (id) {
                    R.id.buttonAC -> {
                        expression = ""
                        output.setText("")
                        openParenNext = true
                    }
                    R.id.buttonEqual -> {
                        try {
                            var expr = expression.replace("%", "/100")
                            expr = preprocess(expr)
                            val result = eval(expr)
                            output.setText(result.toString())
                            expression = result.toString()
                        } catch (e: Exception) {
                            output.setText("Erro")
                            expression = ""
                            openParenNext = true
                        }
                    }
                    R.id.buttonProduct -> {
                        expression += "*"
                        output.setText(expression)
                    }
                    R.id.buttonDiv -> {
                        expression += "/"
                        output.setText(expression)
                    }
                    R.id.buttonMinus -> {
                        expression += "-"
                        output.setText(expression)
                    }
                    R.id.buttonPlus -> {
                        expression += "+"
                        output.setText(expression)
                    }
                    R.id.buttonParent -> {
                        val paren = if (openParenNext) "(" else ")"
                        expression += paren
                        output.setText(expression)
                        openParenNext = !openParenNext
                    }
                    R.id.buttonPoint -> {
                        expression += "."
                        output.setText(expression)
                    }
                    R.id.buttonChangeTab -> {
                        val intent = Intent(this, Conversor::class.java)
                        startActivity(intent)
                    }
                    else -> { // números
                        expression += b.text
                        output.setText(expression)
                    }
                }
            }
        }
    }

    private fun preprocess(expr: String): String {
        var result = ""
        for (i in expr.indices) {
            val current = expr[i]
            val prev = if (i > 0) expr[i - 1] else null

            if (current == '(' && prev != null && (prev.isDigit() || prev == ')')) {
                result += "*"
            }

            if (prev != null && prev == ')' && (current.isDigit() || current == '(')) {
                result += "*"
            }

            result += current
        }
        return result
    }

    private fun eval(expr: String): Double {
        return object {
            var pos = -1
            var ch = 0

            fun nextChar() { ch = if (++pos < expr.length) expr[pos].code else -1 }
            fun eat(charToEat: Int): Boolean {
                while (ch == ' '.code) nextChar()
                if (ch == charToEat) { nextChar(); return true }
                return false
            }

            fun parse(): Double {
                nextChar()
                val x = parseExpression()
                if (pos < expr.length) throw RuntimeException("Unexpected: " + expr[pos])
                return x
            }

            fun parseExpression(): Double {
                var x = parseTerm()
                while (true) {
                    x = when {
                        eat('+'.code) -> x + parseTerm()
                        eat('-'.code) -> x - parseTerm()
                        else -> return x
                    }
                }
            }

            fun parseTerm(): Double {
                var x = parseFactor()
                while (true) {
                    x = when {
                        eat('*'.code) -> x * parseFactor()
                        eat('/'.code) -> x / parseFactor()
                        else -> return x
                    }
                }
            }

            fun parseFactor(): Double {
                if (eat('+'.code)) return parseFactor()
                if (eat('-'.code)) return -parseFactor()

                var x: Double
                val startPos = pos
                if (eat('('.code)) {
                    x = parseExpression()
                    if (!eat(')'.code)) throw RuntimeException("Parêntese não fechado")
                } else if ((ch in '0'.code..'9'.code) || ch == '.'.code) {
                    while ((ch in '0'.code..'9'.code) || ch == '.'.code) nextChar()
                    x = expr.substring(startPos, pos).toDouble()
                } else {
                    throw RuntimeException("Unexpected: " + ch.toChar())
                }
                return x
            }
        }.parse()
    }
}
