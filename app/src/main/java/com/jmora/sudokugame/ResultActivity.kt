package com.jmora.sudokugame

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class ResultActivity : AppCompatActivity() {

    private lateinit var textResults: TextView
    private lateinit var btnBack: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_result)

        textResults = findViewById(R.id.textResults)
        btnBack = findViewById(R.id.btnBack)

        btnBack.setOnClickListener {
            finish()
        }

        displayTopScores()

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    private fun displayTopScores() {
        val sharedPreferences = getSharedPreferences("sharedPrefs", MODE_PRIVATE)
        
        // Obtenemos los puntajes guardados. Usamos una cadena separada por comas "120,150,200..."
        val scoresString = sharedPreferences.getString("top_scores", "") ?: ""
        
        if (scoresString.isEmpty()) {
            textResults.text = "¡Aún no hay récords!\n¡Empieza a jugar!"
            return
        }

        // Convertimos la cadena en una lista de enteros y la ordenamos de menor a mayor (mejores tiempos)
        val scoresList = scoresString.split(",")
            .filter { it.isNotEmpty() }
            .map { it.toInt() }
            .sorted()
            .take(5) // Solo los 5 mejores

        val resultText = StringBuilder()
        scoresList.forEachIndexed { index, score ->
            val minutes = score / 60
            val seconds = score % 60
            val timeFormatted = String.format("%02d:%02d", minutes, seconds)
            resultText.append("${index + 1}. $timeFormatted\n")
        }

        textResults.text = resultText.toString()
    }
}
