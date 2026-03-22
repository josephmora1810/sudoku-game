package com.jmora.sudokugame

import android.graphics.Color
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.style.LocaleSpan
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.jmora.sudokugame.databinding.ActivityHardBinding
import java.util.Locale

class HardActivity : AppCompatActivity() {

    lateinit var binding: ActivityHardBinding
    private var seconds = 0
    private var running = true
    private val handler = Handler(Looper.getMainLooper())

    var number : Int = 0

    private var solution = Array(9) { IntArray(9) }
    private lateinit var cells : Array<Array<TextView>>


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityHardBinding.inflate(layoutInflater)
        val view = binding.root
        setContentView(view)

        cells = arrayOf(
            arrayOf(binding.cell00, binding.cell01, binding.cell02, binding.cell03, binding.cell04, binding.cell05, binding.cell06, binding.cell07, binding.cell08),
            arrayOf(binding.cell10, binding.cell11, binding.cell12, binding.cell13, binding.cell14, binding.cell15, binding.cell16, binding.cell17, binding.cell18),
            arrayOf(binding.cell20, binding.cell21, binding.cell22, binding.cell23, binding.cell24, binding.cell25, binding.cell26, binding.cell27, binding.cell28),
            arrayOf(binding.cell30, binding.cell31, binding.cell32, binding.cell33, binding.cell34, binding.cell35, binding.cell36, binding.cell37, binding.cell38),
            arrayOf(binding.cell40, binding.cell41, binding.cell42, binding.cell43, binding.cell44, binding.cell45, binding.cell46, binding.cell47, binding.cell48),
            arrayOf(binding.cell50, binding.cell51, binding.cell52, binding.cell53, binding.cell54, binding.cell55, binding.cell56, binding.cell57, binding.cell58),
            arrayOf(binding.cell60, binding.cell61, binding.cell62, binding.cell63, binding.cell64, binding.cell65, binding.cell66, binding.cell67, binding.cell68),
            arrayOf(binding.cell70, binding.cell71, binding.cell72, binding.cell73, binding.cell74, binding.cell75, binding.cell76, binding.cell77, binding.cell78),
            arrayOf(binding.cell80, binding.cell81, binding.cell82, binding.cell83, binding.cell84, binding.cell85, binding.cell86, binding.cell87, binding.cell88),
        )

        binding.btn1.setOnClickListener { selectNumber(1) }
        binding.btn2.setOnClickListener { selectNumber(2) }
        binding.btn3.setOnClickListener { selectNumber(3) }
        binding.btn4.setOnClickListener { selectNumber(4) }
        binding.btn5.setOnClickListener { selectNumber(5) }
        binding.btn6.setOnClickListener { selectNumber(6) }
        binding.btn7.setOnClickListener { selectNumber(7) }
        binding.btn8.setOnClickListener { selectNumber(8) }
        binding.btn9.setOnClickListener { selectNumber(9) }


        binding.btnSurrender.setOnClickListener { finish() }
        binding.btnVerify.setOnClickListener { verifyGame() }

        resetGame()


        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    private fun putRandomNumbers() {
        //Se Genera un tablero resuelto para empezar
        val base = arrayOf(
            intArrayOf(1, 2, 3, 4, 5, 6, 7, 8, 9),
            intArrayOf(4, 5, 6, 7, 8, 9, 1, 2, 3),
            intArrayOf(7, 8, 9, 1, 2, 3, 4, 5, 6),
            intArrayOf(2, 3, 4, 5, 6, 7, 8, 9, 1),
            intArrayOf(5, 6, 7, 8, 9, 1, 2, 3, 4),
            intArrayOf(8, 9, 1, 2, 3, 4, 5, 6, 7),
            intArrayOf(3, 4, 5, 6, 7, 8, 9, 1, 2),
            intArrayOf(6, 7, 8, 9, 1, 2, 3, 4, 5),
            intArrayOf(9, 1, 2, 3, 4, 5, 6, 7, 8)
        )

        //Permutacion para mezclar el tablero
        val permutation = (1..9).shuffled()
        solution = Array(9) { IntArray(9) }

        for (i in 0..8) {
            for (j in 0..8) {
                val originalValue = base[i][j]
                solution[i][j] = permutation[originalValue - 1]
            }
        }

        val cluePositions = mutableSetOf<Pair<Int, Int>>()
        val quadrants = listOf(
            listOf(0 to 0, 0 to 1, 0 to 2, 1 to 0, 1 to 1, 1 to 2, 2 to 0, 2 to 1, 2 to 2),
            listOf(3 to 0, 3 to 1, 3 to 2, 4 to 0, 4 to 1, 4 to 2, 5 to 0, 5 to 1, 5 to 2),
            listOf(6 to 0, 6 to 1, 6 to 2, 7 to 0, 7 to 1, 7 to 2, 8 to 0, 8 to 1, 8 to 2),
            listOf(0 to 3, 0 to 4, 0 to 5, 1 to 3, 1 to 4, 1 to 5, 2 to 3, 2 to 4, 2 to 5),
            listOf(3 to 3, 3 to 4, 3 to 5, 4 to 3, 4 to 4, 4 to 5, 5 to 3, 5 to 4, 5 to 5),
            listOf(6 to 3, 6 to 4, 6 to 5, 7 to 3, 7 to 4, 7 to 5, 8 to 3, 8 to 4, 8 to 5),
            listOf(0 to 6, 0 to 7, 0 to 8, 1 to 6, 1 to 7, 1 to 8, 2 to 6, 2 to 7, 2 to 8),
            listOf(3 to 6, 3 to 7, 3 to 8, 4 to 6, 4 to 7, 4 to 8, 5 to 6, 5 to 7, 5 to 8),
            listOf(6 to 6, 6 to 7, 6 to 8, 7 to 6, 7 to 7, 7 to 8, 8 to 6, 8 to 7, 8 to 8)
        )

        for (quadrant in quadrants) {
            val numClues = (3..5).random()
            val shuffledQuadrant = quadrant.shuffled()
            repeat(numClues) {
                if (it < shuffledQuadrant.size) cluePositions.add(shuffledQuadrant[it])
            }
        }

        while (cluePositions.size > 45) {
            cluePositions.remove(cluePositions.random())
        }

        for (i in 0..8) {
            for (j in 0..8) {
                val cell = cells[i][j]
                if (Pair(i, j) in cluePositions) {
                    cell.text = solution[i][j].toString()
                    cell.setTextColor(Color.BLACK)
                    cell.setBackgroundColor(Color.LTGRAY)
                    cell.isEnabled = false
                    cell.setOnClickListener(null)
                }else{
                    cell.text = ""
                    cell.isEnabled = true
                    cell.setOnClickListener {
                        if (number != 0){
                            cell.text = number.toString()
                            cell.setTextColor(Color.BLUE)
                            if (isBoardFull()) verifyGame()
                        }else{
                            showToast("Número inválido, seleccione un número")
                        }
                    }
                }
            }
        }

    }

    private fun verifyGame(){
        var hasError = false
        var isFull = true

        // 1. Resetear Colores y Fondos
        for (i in 0..8) {
            for (j in 0..8){
                if (cells[i][j].isEnabled) {
                    cells[i][j].setTextColor(Color.BLUE)
                    cells[i][j].setBackgroundColor(Color.WHITE)
                }else{
                    cells[i][j].setTextColor(Color.BLACK)
                    cells[i][j].setBackgroundColor(Color.LTGRAY)
                }
                if (cells[i][j].text.isEmpty()) isFull = false
            }
        }

        //2. Buscamos conflictos
        val conflictCells = mutableSetOf<TextView>()
        for (i in 0..8){
            for (j in 0..8){
                val val1 = cells[i][j].text.toString()
                if (val1.isEmpty()) continue

                //Check por fila y columna
                for (k in 0..8){
                    //Check fila (diferente columna k)
                    if (k != j && val1 == cells[i][k].text.toString()){
                        conflictCells.add(cells[i][j])
                        conflictCells.add(cells[i][k])
                        hasError = true
                    }
                    //Check columna (diferente fila k)
                    if (k != i && val1 == cells[k][j].text.toString()){
                        conflictCells.add(cells[i][j])
                        conflictCells.add(cells[k][j])
                        hasError = true
                    }
                }

                //Check por cada cuadrante 3x3
                val startRow = (i / 3) * 3
                val startCol = (j / 3) * 3
                for (r in startRow until startRow + 3){
                    for (c in startCol until startCol + 3){
                        if ((i != r || j != c) && val1 == cells[r][c].text.toString()) {
                            conflictCells.add(cells[i][j])
                            conflictCells.add(cells[r][c])
                            hasError = true
                        }
                    }
                }
            }
        }

        //3. pintar de Rojo los conflictos
        for (cell in conflictCells){
            cell.setBackgroundColor(Color.RED)
        }

        //4. Verificamos Resultado Final
        if (hasError){
            showToast("Hay números repetidos")
        }else if (isFull){
            //Si el tablero está lleno y no hay conflictos (hasError == false),
            //el Sudoku es válido, aunque sea una solución distinta a la inicial.
            running = false
            showToast("¡Felicidades! Sudoku completado")
            saveFinalScore(seconds)
            finish()
        }else{
            showToast("Vas por buen camino")
        }
    }

    private fun saveFinalScore(timeInSeconds: Int) {
        val sharedPreferences = getSharedPreferences("sharedPrefs", MODE_PRIVATE)
        //1. Guardar Mejor Tiempo Absoluto para el menú principal
        val currentBest = sharedPreferences.getInt("score_hard", Int.MAX_VALUE)
        if (timeInSeconds < currentBest) {
            sharedPreferences.edit().putInt("score_hard", timeInSeconds).apply()
        }

        //2.Gestionar el Top 5
        val scoresString = sharedPreferences.getString("top_scores_hard", "") ?: ""
        val scoresList = if (scoresString.isEmpty()) {
            mutableListOf<Int>()
        } else {
            scoresString.split(",")
                .filter { it.isNotEmpty() }
                .map { it.toInt() }
                .toMutableList()
        }

        scoresList.add(timeInSeconds)
        val top5 = scoresList.sorted().take(5)

        val newScoresString = top5.joinToString(",")
        sharedPreferences.edit().putString("top_scores_hard", newScoresString).apply()
    }
    private fun isBoardFull() : Boolean {
        for (row in cells) {
            for (cell in row) {
                if (cell.text.isEmpty()) return false
            }
        }
        return true
    }

    private fun showToast(text : String){
        Toast.makeText(this, text, Toast.LENGTH_SHORT).show()
    }
    private fun resetGame(){ putRandomNumbers(); seconds = 0; running = true ; startTimer() }

    private fun selectNumber(n : Int) {
        number = n
        val buttons = arrayOf(binding.btn1, binding.btn2, binding.btn3, binding.btn4, binding.btn5, binding.btn6, binding.btn7, binding.btn8, binding.btn9)
        for (btn in buttons) btn.setBackgroundColor(getColor(com.google.android.material.R.color.design_default_color_primary))
        when(n) {
            1 -> binding.btn1.setBackgroundColor(getColor(R.color.blue))
            2 -> binding.btn2.setBackgroundColor(getColor(R.color.blue))
            3 -> binding.btn3.setBackgroundColor(getColor(R.color.blue))
            4 -> binding.btn4.setBackgroundColor(getColor(R.color.blue))
            5 -> binding.btn5.setBackgroundColor(getColor(R.color.blue))
            6 -> binding.btn6.setBackgroundColor(getColor(R.color.blue))
            7 -> binding.btn7.setBackgroundColor(getColor(R.color.blue))
            8 -> binding.btn8.setBackgroundColor(getColor(R.color.blue))
            9 -> binding.btn9.setBackgroundColor(getColor(R.color.blue))
        }
    }

    private fun startTimer(){
        handler.post(object : Runnable{
            override fun  run(){
                if (running) {
                    val minutes = seconds / 60
                    val secs = seconds % 60
                    binding.textViewTimer.text = String.format(
                        Locale.getDefault(),
                        "Time: %02d:%02d",
                        minutes, secs
                    )
                    seconds++
                    handler.postDelayed(this, 1000)
                }
            }
        })
    }

    override fun onPause() { super.onPause(); running = false }
    override fun onResume() { super.onResume(); running = true  }
    override fun onDestroy() { super.onDestroy(); handler.removeCallbacksAndMessages(null) }
}