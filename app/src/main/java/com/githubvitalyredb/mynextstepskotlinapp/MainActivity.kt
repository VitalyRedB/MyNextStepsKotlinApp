package com.githubvitalyredb.mynextstepskotlinapp

import android.content.Context
import android.content.Intent
import android.hardware.SensorManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide

class MainActivity : AppCompatActivity() {

    // Элементы UI
    private lateinit var stepsTextView: TextView
    private lateinit var lastResultTextView: TextView
    private lateinit var previousResultTextView: TextView
    private lateinit var resetButton: Button
    private lateinit var historyButton: Button
    private lateinit var developerImageView: ImageView
    private lateinit var dailyStepsTextView: TextView
    private lateinit var currentTimeTextView: TextView

    // Менеджеры
    private lateinit var dataPersistenceManager: DataPersistenceManager
    private lateinit var stepCounterManager: StepCounterManager
    private lateinit var soundManager: SoundManager

    // Handler для работы с потоками и временем
    private val handler = Handler(Looper.getMainLooper())

    // Runnable для обновления времени в реальном времени
    private val updateTimeRunnable = object : Runnable {
        override fun run() {
            currentTimeTextView.text = Utils.getCurrentTimeFormatted()
            handler.postDelayed(this, 1000)
        }
    }

    // Runnable для периодического сохранения данных (каждые 3 минуты)
    private val periodicSaveRunnable = object : Runnable {
        override fun run() {
            dataPersistenceManager.loadMemorySafe()
            handler.postDelayed(this, 3 * 60 * 1000)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Инициализация менеджеров
        dataPersistenceManager = DataPersistenceManager(this)
        stepCounterManager = StepCounterManager(
            getSystemService(Context.SENSOR_SERVICE) as SensorManager,
            dataPersistenceManager
        ) { runningSteps, totalDailySteps ->
            stepsTextView.text = "Шагов: $runningSteps"
            dailyStepsTextView.text = "Шагов за день: $totalDailySteps"
        }
        soundManager = SoundManager(this)

        // Инициализация UI
        stepsTextView = findViewById(R.id.stepsTextView)
        lastResultTextView = findViewById(R.id.lastResultTextView)
        previousResultTextView = findViewById(R.id.previousResultTextView)
        resetButton = findViewById(R.id.resetButton)
        historyButton = findViewById(R.id.historyButton)
        dailyStepsTextView = findViewById(R.id.dailyStepsTextView)
        currentTimeTextView = findViewById(R.id.currentTimeTextView)
        developerImageView = findViewById(R.id.developerImageView)

        // Загрузка GIF-анимации
        Glide.with(this)
            .asGif()
            .load(R.drawable.zoom_rotation_clockwise)
            .into(developerImageView)

        // Восстановление данных
        dataPersistenceManager.loadMemorySafe()
        val (lastResult, previousResult) = dataPersistenceManager.loadLastResults()
        lastResultTextView.text = lastResult
        previousResultTextView.text = previousResult
        dailyStepsTextView.text = "Шагов за день: ${dataPersistenceManager.getTotalDailySteps()}"
        stepsTextView.text = "Шагов: ${stepCounterManager.getRunningSteps()}"

        // Обработчики нажатий
        resetButton.setOnClickListener {
            soundManager.playClickSound()
            val newResult = stepCounterManager.resetRunningSteps()
            if (newResult.isNotEmpty()) {
                val (lastResult, previousResult) = dataPersistenceManager.loadLastResults()
                lastResultTextView.text = lastResult
                previousResultTextView.text = previousResult
            }
            stepsTextView.text = "Шагов: 0"
        }

        historyButton.setOnClickListener {
            soundManager.playHistorySound()
            startActivity(Intent(this, HistoryActivity::class.java))
        }

        // Запуск периодических задач
        handler.post(updateTimeRunnable)
        handler.post(periodicSaveRunnable)
    }

    override fun onResume() {
        super.onResume()
        stepCounterManager.registerSensorListener()
        handler.post(updateTimeRunnable)
        handler.post(periodicSaveRunnable)
    }

    override fun onPause() {
        super.onPause()
        stepCounterManager.unregisterSensorListener()
        handler.removeCallbacks(updateTimeRunnable)
        handler.removeCallbacks(periodicSaveRunnable)
    }

    override fun onDestroy() {
        super.onDestroy()
        soundManager.release()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        val stepData = dataPersistenceManager.loadRunningStepData()
        outState.putFloat("initialSteps", stepData.initialSteps)
        outState.putFloat("runningSteps", stepData.runningSteps)
        outState.putLong("startTime", stepData.startTime)
    }
}


