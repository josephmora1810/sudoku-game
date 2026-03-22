package com.jmora.sudokugame

import android.graphics.Color
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.jmora.sudokugame.databinding.ActivityEasyBinding
import java.util.Locale

class EasyActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEasyBinding
    private var seconds = 0
    private var running = true
    private val handler = Handler(Looper.getMainLooper())
    var number : Int = 0
    private var solution = Array(4) { IntArray(4) }
    private lateinit var cells : Array<Array<TextView>>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityEasyBinding.inflate(layoutInflater)
        setContentView(binding.root)

        cells = arrayOf(
            arrayOf(binding.cell00, binding.cell01, binding.cell02, binding.cell03),
            arrayOf(binding.cell10, binding.cell11, binding.cell12, binding.cell13),
            arrayOf(binding.cell20, binding.cell21, binding.cell22, binding.cell23),
            arrayOf(binding.cell30, binding.cell31, binding.cell32, binding.cell33)
        )

        binding.btn1.setOnClickListener { selectNumber(1) }
        binding.btn2.setOnClickListener { selectNumber(2) }
        binding.btn3.setOnClickListener { selectNumber(3) }
        binding.btn4.setOnClickListener { selectNumber(4) }

        resetGame()

        binding.btnSurrender.setOnClickListener { finish() }
        binding.btnVerify.setOnClickListener { verifyGame() }


        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    private fun verifyGame() {
        var hasError = false
        var isFull = true

        // 1. Resetear colores y fondos
        for (i in 0..3) {
            for (j in 0..3) {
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

        // 2. Buscamos conflictos
        val conflictCells = mutableSetOf<TextView>()

        for (i in 0..3) {
            for (j in 0..3) {
                val val1 = cells[i][j].text.toString()
                if (val1.isEmpty()) continue

                // Check por fila y columna
                for (k in 0..3) {
                    // Check fila (diferente columna k)
                    if (k != j && val1 == cells[i][k].text.toString()) {
                        conflictCells.add(cells[i][j])
                        conflictCells.add(cells[i][k])
                        hasError = true
                    }
                    // Check columna (diferente fila k)
                    if (k != i && val1 == cells[k][j].text.toString()) {
                        conflictCells.add(cells[i][j])
                        conflictCells.add(cells[k][j])
                        hasError = true
                    }
                }

                // Check por cada cuadrante 2x2
                val startRow = (i / 2) * 2
                val startCol = (j / 2) * 2

                for (r in startRow until startRow + 2) {
                    for (c in startCol until startCol + 2) {
                        if ((i != r || j != c) && val1 == cells[r][c].text.toString()) {
                            conflictCells.add(cells[i][j])
                            conflictCells.add(cells[r][c])
                            hasError = true
                        }
                    }
                }
            }
        }

        // 3. Pintar de rojo los conflictos
        for (cell in conflictCells) {
            cell.setBackgroundColor(Color.RED)
        }

        // 4. Verificamos resultado final
        if (hasError) {
            showToast("Hay números repetidos")
        } else if (isFull) {
            // Si el tablero está lleno y no hay conflictos (hasError == false), 
            // el Sudoku es válido, aunque sea una solución distinta a la inicial.
            running = false
            showToast("¡Felicidades! Sudoku completado")
            saveFinalScore(seconds)
            finish()
        } else {
            showToast("Vas por buen camino")
        }
    }

    private fun saveFinalScore(timeInSeconds: Int) {
        val sharedPreferences = getSharedPreferences("sharedPrefs", MODE_PRIVATE)

        // 1. Guardar mejor tiempo absoluto para el menú principal
        val currentBest = sharedPreferences.getInt("score_easy", Int.MAX_VALUE)
        if (timeInSeconds < currentBest) {
            sharedPreferences.edit().putInt("score_easy", timeInSeconds).apply()
        }

        // 2. Gestionar el Top 5
        val scoresString = sharedPreferences.getString("top_scores_easy", "") ?: ""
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
        sharedPreferences.edit().putString("top_scores_easy", newScoresString).apply()
    }

    private fun isBoardFull(): Boolean {
        for (row in cells) {
            for (cell in row) {
                if (cell.text.isEmpty()) return false
            }
        }
        return true
    }

    private fun startTimer() {
        handler.post(object : Runnable{
            override fun run() {
                if (running){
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

    private fun selectNumber(n : Int){
        number = n
        val buttons = arrayOf(binding.btn1, binding.btn2, binding.btn3, binding.btn4)
        for (btn in buttons) btn.setBackgroundColor(getColor(com.google.android.material.R.color.design_default_color_primary))

        when(n) {
            1 -> binding.btn1.setBackgroundColor(getColor(R.color.blue))
            2 -> binding.btn2.setBackgroundColor(getColor(R.color.blue))
            3 -> binding.btn3.setBackgroundColor(getColor(R.color.blue))
            4 -> binding.btn4.setBackgroundColor(getColor(R.color.blue))
        }
    }

    private fun showToast(text : String) {
        Toast.makeText(this, text, Toast.LENGTH_SHORT).show()
    }

    private fun putRandomNumbers() {
        val base = arrayOf(
            intArrayOf(1, 2, 3, 4),
            intArrayOf(3, 4, 1, 2),
            intArrayOf(2, 1, 4, 3),
            intArrayOf(4, 3, 2, 1)
        )

        val permutation = (1..4).shuffled()
        solution = Array(4) { IntArray(4) }

        for (i in 0..3) {
            for (j in 0..3) {
                val originalValue = base[i][j]
                solution[i][j] = permutation[originalValue - 1]
            }
        }

        val cluePositions = mutableSetOf<Pair<Int, Int>>()
        val quadrants = listOf(
            listOf(0 to 0, 0 to 1, 1 to 0, 1 to 1),
            listOf(0 to 2, 0 to 3, 1 to 2, 1 to 3),
            listOf(2 to 0, 2 to 1, 3 to 0, 3 to 1),
            listOf(2 to 2, 2 to 3, 3 to 2, 3 to 3)
        )

        for (quadrant in quadrants) {
            val numClues = (2..3).random()
            val shuffledQuadrant = quadrant.shuffled()
            repeat(numClues) {
                if (it < shuffledQuadrant.size) cluePositions.add(shuffledQuadrant[it])
            }
        }

        while (cluePositions.size > 10) {
            cluePositions.remove(cluePositions.random())
        }

        for (i in 0..3) {
            for (j in 0..3) {
                val cell = cells[i][j]
                if (Pair(i, j) in cluePositions) {
                    cell.text = solution[i][j].toString()
                    cell.setTextColor(Color.BLACK)
                    cell.setBackgroundColor(Color.LTGRAY)
                    cell.isEnabled = false
                    cell.setOnClickListener(null)
                } else {
                    cell.text = ""
                    cell.isEnabled = true
                    cell.setOnClickListener {
                        if (number != 0) {
                            cell.text = number.toString()
                            cell.setTextColor(Color.BLUE)
                            if (isBoardFull()) verifyGame()
                        } else {
                            showToast("Número inválido, seleccione un número")
                        }
                    }
                }
            }
        }
    }

    private fun resetGame() { putRandomNumbers(); seconds = 0; running = true ; startTimer() }

    override fun onPause() { super.onPause(); running = false }
    override fun onResume() { super.onResume(); running = true }
    override fun onDestroy() { super.onDestroy(); handler.removeCallbacksAndMessages(null) }
}
