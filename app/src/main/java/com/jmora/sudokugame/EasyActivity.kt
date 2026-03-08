package com.jmora.sudokugame

import android.graphics.Color
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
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


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityEasyBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btn1.setOnClickListener { selectNumber(1) }
        binding.btn2.setOnClickListener { selectNumber(2) }
        binding.btn3.setOnClickListener { selectNumber(3) }
        binding.btn4.setOnClickListener { selectNumber(4) }

        val allCells = arrayOf(
            binding.cell00, binding.cell01, binding.cell02, binding.cell03,
            binding.cell10, binding.cell11, binding.cell12, binding.cell13,
            binding.cell20, binding.cell21, binding.cell22, binding.cell23,
            binding.cell30, binding.cell31, binding.cell32, binding.cell33
        )

        for (cell in allCells){
            cell.setOnClickListener {
                if (number != 0){
                    cell.text = number.toString()
                    cell.setTextColor(Color.BLUE)
                } else{
                    showToast()
                }
            }
        }

        resetGame()

        binding.btnSurrender.setOnClickListener { finish() }
        binding.btnVerify.setOnClickListener { TODO() }


        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    private fun startTimer() {
        handler.post(object : Runnable{
            override fun run() {
                if (running){
                    val minutes = seconds / 60
                    val secs = seconds % 60
                    binding.textViewTimer.text = String.format(Locale.getDefault(), "%02d:%02d", minutes, secs)
                    seconds++
                }
                handler.postDelayed(this, 1000)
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

    private fun showToast() {
        Toast.makeText(this, "Numero Invalido, seleccione un numero", Toast.LENGTH_SHORT).show()
    }

    private fun putRandomNumbers() {
        val cells = arrayOf(
            arrayOf(binding.cell00, binding.cell01, binding.cell02, binding.cell03),
            arrayOf(binding.cell10, binding.cell11, binding.cell12, binding.cell13),
            arrayOf(binding.cell20, binding.cell21, binding.cell22, binding.cell23),
            arrayOf(binding.cell30, binding.cell31, binding.cell32, binding.cell33)
        )

        // Tablero base válido (solución completa)
        val base = arrayOf(
            intArrayOf(1, 2, 3, 4),
            intArrayOf(3, 4, 1, 2),
            intArrayOf(2, 1, 4, 3),
            intArrayOf(4, 3, 2, 1)
        )

        // Crear una permutación aleatoria de números 1-4
        val permutation = (1..4).shuffled() // Ej: [3, 4, 1, 2]

        // Mapeo: posición 0->permutation[0], posición 1->permutation[1], etc.
        // Pero necesitamos mapear los VALORES, no las posiciones

        // Inicializar solution como copia de base
        solution = Array(4) { IntArray(4) }

        // Aplicar la permutación a CADA VALOR del tablero base
        for (i in 0..3) {
            for (j in 0..3) {
                val originalValue = base[i][j]
                // Mapeamos: 1->permutation[0], 2->permutation[1], 3->permutation[2], 4->permutation[3]
                solution[i][j] = permutation[originalValue - 1]
            }
        }

        // Ahora solution tiene la solución permutada correctamente
        // Por ejemplo, si permutation = [3,4,1,2]:
        // El 1 original se convierte en 3
        // El 2 original se convierte en 4
        // El 3 original se convierte en 1
        // El 4 original se convierte en 2

        // Para VERIFICAR que la solución es válida, imprimimos en log
        Log.d("Sudoku", "Solución generada:")
        for (i in 0..3) {
            Log.d("Sudoku", "${solution[i].joinToString()}")
        }

        // Seleccionar posiciones para las pistas
        val cluePositions = mutableSetOf<Pair<Int, Int>>()

        // Definir los 4 cuadrantes 2x2
        val quadrants = listOf(
            listOf(0 to 0, 0 to 1, 1 to 0, 1 to 1), // Cuadrante superior izquierdo
            listOf(0 to 2, 0 to 3, 1 to 2, 1 to 3), // Cuadrante superior derecho
            listOf(2 to 0, 2 to 1, 3 to 0, 3 to 1), // Cuadrante inferior izquierdo
            listOf(2 to 2, 2 to 3, 3 to 2, 3 to 3)  // Cuadrante inferior derecho
        )

        // Elegir 2-3 pistas por cuadrante
        for (quadrant in quadrants) {
            val numClues = (2..3).random() // 2 o 3 pistas por cuadrante para 4x4
            val shuffledQuadrant = quadrant.shuffled()
            repeat(numClues) {
                if (it < shuffledQuadrant.size) {
                    cluePositions.add(shuffledQuadrant[it])
                }
            }
        }

        // Limitar a un total de 8-10 pistas (apropiado para 4x4)
        // Si hay demasiadas, reducimos aleatoriamente
        while (cluePositions.size > 10) {
            cluePositions.remove(cluePositions.random())
        }

        Log.d("Sudoku", "Pistas en posiciones: $cluePositions")

        // Aplicar al UI
        for (i in 0..3) {
            for (j in 0..3) {
                val cell = cells[i][j]
                if (Pair(i, j) in cluePositions) {
                    // Mostrar el número de la solución
                    cell.text = solution[i][j].toString()
                    cell.setTextColor(Color.BLACK)
                    cell.setBackgroundColor(Color.LTGRAY)
                    cell.isEnabled = false // Bloquear la celda (mejor que setOnClickListener(null))
                    cell.setOnClickListener(null)
                } else {
                    cell.text = ""
                    cell.isEnabled = true
                    // Restaurar el click listener original
                    cell.setOnClickListener {
                        if (number != 0) {
                            cell.text = number.toString()
                            cell.setTextColor(Color.BLUE)
                        } else {
                            showToast()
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
