package com.jmora.sudokugame

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import java.util.Locale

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

        val difficulty = intent.getStringExtra("DIFFICULTY") ?: "easy"
        displayTopScores(difficulty)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    private fun displayTopScores(difficulty: String) {
        val sharedPreferences = getSharedPreferences("sharedPrefs", MODE_PRIVATE)
        
        // Usamos la clave correspondiente a la dificultad
        val key = if (difficulty == "easy") "top_scores_easy" else "top_scores_hard"
        val scoresString = sharedPreferences.getString(key, "") ?: ""
        
        val titleText = if (difficulty == "easy") "¡TOP 5 FÁCIL!" else "¡TOP 5 DIFÍCIL!"
        
        if (scoresString.isEmpty()) {
            textResults.text = "$titleText\n\n¡Aún no hay récords!\n¡Empieza a jugar!"
            return
        }

        val scoresList = scoresString.split(",")
            .filter { it.isNotEmpty() }
            .map { it.toInt() }
            .sorted()
            .take(5)

        val resultText = StringBuilder()
        resultText.append("$titleText\n\n")
        scoresList.forEachIndexed { index, score ->
            val minutes = score / 60
            val seconds = score % 60
            val timeFormatted = String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds)
            resultText.append("${index + 1}. $timeFormatted\n")
        }

        textResults.text = resultText.toString()
    }
}
