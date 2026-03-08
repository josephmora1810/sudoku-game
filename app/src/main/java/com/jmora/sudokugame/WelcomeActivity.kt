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

class WelcomeActivity : AppCompatActivity() {

    lateinit var textScoreEasy : TextView
    lateinit var buttonEasy: ImageView
    lateinit var buttonHard: ImageView
    lateinit var buttonExit: Button
    lateinit var sharedPreferences: SharedPreferences


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_welcome)

        textScoreEasy = findViewById(R.id.textScoreEasy)
        buttonEasy = findViewById(R.id.buttonEasy)
        buttonHard = findViewById(R.id.buttonHard)
        buttonExit = findViewById(R.id.buttonExit)
        // Buscamos el ID que añadiremos al layout a continuación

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
        val savedScore = sharedPreferences.getInt("score", 0)
        val minutes = savedScore / 60
        val seconds = savedScore % 60
        textScoreEasy.text = "Best Time: ${String.format("%02d:%02d", minutes, seconds)}"
    }
}
