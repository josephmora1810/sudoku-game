package com.jmora.sudokugame

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import java.util.Locale

class WelcomeActivity : AppCompatActivity() {

    lateinit var textScoreEasy : TextView
    lateinit var textScoreHard : TextView
    lateinit var buttonEasy: ImageView
    lateinit var buttonHard: ImageView
    lateinit var buttonExit: Button
    lateinit var sharedPreferences: SharedPreferences


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_welcome)

        textScoreEasy = findViewById(R.id.textScoreEasy)
        textScoreHard = findViewById(R.id.textScoreHard)
        buttonEasy = findViewById(R.id.buttonEasy)
        buttonHard = findViewById(R.id.buttonHard)
        buttonExit = findViewById(R.id.buttonExit)

        buttonExit.setOnClickListener {
            finish()
        }

        buttonEasy.setOnClickListener {
            val intent = Intent(this, EasyActivity::class.java)
            startActivity(intent)
        }

        buttonHard.setOnClickListener {
            val intent = Intent(this, HardActivity::class.java)
            startActivity(intent)
        }

        // Al hacer clic en los récords, vamos a la pantalla de mejores tiempos
        textScoreEasy.setOnClickListener {
            val intent = Intent(this, ResultActivity::class.java)
            intent.putExtra("DIFFICULTY", "easy")
            startActivity(intent)
        }
        
        textScoreHard.setOnClickListener {
            val intent = Intent(this, ResultActivity::class.java)
            intent.putExtra("DIFFICULTY", "hard")
            startActivity(intent)
        }


        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    override fun onResume() {
        super.onResume()
        loadSavedScore()
    }

    fun loadSavedScore(){
        sharedPreferences = getSharedPreferences("sharedPrefs", MODE_PRIVATE)
        
        // Cargar mejor tiempo Fácil
        val savedScoreEasy = sharedPreferences.getInt("score_easy", 0)
        if (savedScoreEasy > 0) {
            val minutes = savedScoreEasy / 60
            val seconds = savedScoreEasy % 60
            textScoreEasy.text = "Easy Best: ${String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds)}"
        } else {
            textScoreEasy.text = "Easy Best: --:--"
        }

        // Cargar mejor tiempo Difícil
        val savedScoreHard = sharedPreferences.getInt("score_hard", 0)
        if (savedScoreHard > 0) {
            val minutes = savedScoreHard / 60
            val seconds = savedScoreHard % 60
            textScoreHard.text = "Hard Best: ${String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds)}"
        } else {
            textScoreHard.text = "Hard Best: --:--"
        }
    }
}
