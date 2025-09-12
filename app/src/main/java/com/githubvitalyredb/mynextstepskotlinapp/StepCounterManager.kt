package com.githubvitalyredb.mynextstepskotlinapp

import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import com.githubvitalyredb.mynextstepskotlinapp.DataPersistenceManager

// Этот класс будет управлять логикой подсчета шагов
class StepCounterManager(
    private val sensorManager: SensorManager,
    private val dataPersistenceManager: DataPersistenceManager,
    private val onStepsUpdated: (totalRunningSteps: Int, totalDailySteps: Int) -> Unit
) : SensorEventListener {

    // Переменные для текущего замера
    private var initialSteps = 0f
    private var runningSteps = 0f
    private var startTime: Long = 0L

    // Переменные для ежедневного счетчика
    private var dayResetInitialSteps = 0f

    init {
        // Инициализация данных при создании класса
        val savedData = dataPersistenceManager.loadRunningStepData()
        initialSteps = savedData.initialSteps
        runningSteps = savedData.runningSteps
        startTime = savedData.startTime
        dayResetInitialSteps = dataPersistenceManager.getDayResetInitialSteps()
    }

    fun registerSensorListener() {
        val stepSensor: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)
        stepSensor?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)
        }
    }

    fun unregisterSensorListener() {
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event?.sensor?.type == Sensor.TYPE_STEP_COUNTER) {
            val totalStepsFromSensor = event.values[0]

            // Инициализация начальных шагов дня при первом получении данных
            if (dayResetInitialSteps == 0f) {
                dayResetInitialSteps = dataPersistenceManager.getDayResetInitialSteps()
                if (dayResetInitialSteps == 0f) {
                    dayResetInitialSteps = totalStepsFromSensor
                    dataPersistenceManager.saveDayResetInitialSteps(dayResetInitialSteps)
                }
            }
            if (initialSteps == 0f) {
                initialSteps = totalStepsFromSensor
                startTime = System.currentTimeMillis()
                dataPersistenceManager.saveRunningStepData(initialSteps, runningSteps, startTime)
            }

            // Расчет шагов за день
            val totalDailySteps = (totalStepsFromSensor - dayResetInitialSteps).toInt().coerceAtLeast(0)
            dataPersistenceManager.saveTotalDailySteps(totalDailySteps)

            // Расчет шагов для текущего замера
            val newRunningSteps = totalStepsFromSensor - initialSteps
            if (newRunningSteps >= runningSteps) {
                runningSteps = newRunningSteps
                dataPersistenceManager.saveRunningStepData(initialSteps, runningSteps, startTime)
            }

            onStepsUpdated(runningSteps.toInt(), totalDailySteps)
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        // Не используется, но необходим для интерфейса
    }

    fun getRunningSteps(): Int {
        return runningSteps.toInt()
    }

    fun getStartTime(): Long {
        return startTime
    }

    fun resetRunningSteps(): String {
        val newResult: String
        if (runningSteps > 0) {
            val endTime = System.currentTimeMillis()
            val durationMillis = endTime - startTime
            val durationString = Utils.formatDuration(durationMillis)
            newResult = "$durationString - ${runningSteps.toInt()} шагов"

            dataPersistenceManager.updateLastResults(newResult)
        } else {
            newResult = ""
        }
        initialSteps = 0f
        runningSteps = 0f
        startTime = System.currentTimeMillis()
        dataPersistenceManager.saveRunningStepData(initialSteps, runningSteps, startTime)
        return newResult
    }
}
