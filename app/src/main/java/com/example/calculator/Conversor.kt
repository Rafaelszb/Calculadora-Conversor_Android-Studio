package com.example.calculator

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class Conversor : AppCompatActivity() {

    private val exchangeRate = 0.18  // 1 real = 0.18 USD 29 de agosto

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_conversor)

        val editTextReais = findViewById<EditText>(R.id.editText)   // onde o usuário digita R$
        val textViewDolares = findViewById<TextView>(R.id.textViewDollar) // apenas exibe US$
        val buttonConvert = findViewById<Button>(R.id.buttonZero)
        val buttonGoCalculator = findViewById<Button>(R.id.buttonChangeTab)

        // Converter
        buttonConvert.setOnClickListener {
            val realText = editTextReais.text.toString()
            if (realText.isEmpty()) {
                Toast.makeText(this, "Digite um valor em Reais!", Toast.LENGTH_SHORT).show()
            } else {
                val reais = realText.toDouble()
                val dolares = reais * exchangeRate
                textViewDolares.text = "US$ %.2f".format(dolares)
            }
        }

        // Voltar para Calculadora
        buttonGoCalculator.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
            finish()
        }
    }
}
