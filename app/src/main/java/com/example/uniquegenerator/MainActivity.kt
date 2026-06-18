package com.example.uniquegenerator

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import kotlin.random.Random

class MainActivity : AppCompatActivity() {

    private lateinit var etCount: EditText
    private lateinit var etMin: EditText
    private lateinit var etMax: EditText
    private lateinit var btnGenerate: Button
    private lateinit var tvError: TextView
    private lateinit var tvResult: TextView

    companion object {
        private const val MIN_COUNT = 1
        private const val MAX_COUNT = 10000
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        initViews()

        btnGenerate.setOnClickListener {
            processGeneration()
        }
    }

    private fun initViews() {
        etCount = findViewById(R.id.etCount)
        etMin = findViewById(R.id.etMin)
        etMax = findViewById(R.id.etMax)
        btnGenerate = findViewById(R.id.btnGenerate)
        tvError = findViewById(R.id.tvError)
        tvResult = findViewById(R.id.tvResult)
    }

    private fun processGeneration() {
        // Сброс состояния UI
        tvError.visibility = View.GONE
        tvResult.visibility = View.GONE

        // Парсинг ввода
        val count = etCount.text.toString().toIntOrNull()
        val min = etMin.text.toString().toIntOrNull()
        val max = etMax.text.toString().toIntOrNull()

        // 1. Базовая валидация на пустоту и тип данных
        if (count == null || min == null || max == null) {
            showError("Пожалуйста, заполните все поля корректными целыми числами.")
            return
        }

        // 2. Валидация бизнес-правил
        if (!validateInputs(count, min, max)) {
            return
        }

        // 3. Генерация
        val uniqueNumbers = generateUniqueNumbers(count, min, max)

        // 4. Отображение
        tvResult.text = uniqueNumbers.joinToString(", ")
        tvResult.visibility = View.VISIBLE
    }

    private fun validateInputs(count: Int, min: Int, max: Int): Boolean {
        if (count !in MIN_COUNT..MAX_COUNT) {
            showError("Количество чисел должно быть от $MIN_COUNT до $MAX_COUNT.")
            return false
        }

        if (min > max) {
            showError("Минимальное значение не может быть больше максимального.")
            return false
        }

        // Вычисляем размер диапазона (Long используется для предотвращения переполнения Int)
        val rangeSize = max.toLong() - min.toLong() + 1
        if (count.toLong() > rangeSize) {
            showError("Невозможно сгенерировать $count уникальных чисел в диапазоне от $min до $max. Доступно только $rangeSize вариантов.")
            return false
        }

        return true
    }

    private fun generateUniqueNumbers(count: Int, min: Int, max: Int): Set<Int> {
        // Используем HashSet для проверки уникальности за O(1)
        val generatedNumbers = HashSet<Int>()

        while (generatedNumbers.size < count) {
            // Если min == max, добавляем единственное число. Иначе генерируем в диапазоне.
            val nextNumber = if (min == max) min else Random.nextInt(min, max + 1)
            generatedNumbers.add(nextNumber)
        }

        return generatedNumbers
    }

    private fun showError(message: String) {
        tvError.text = message
        tvError.visibility = View.VISIBLE
    }
}