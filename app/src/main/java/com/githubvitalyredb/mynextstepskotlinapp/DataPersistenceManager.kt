package com.githubvitalyredb.mynextstepskotlinapp

import android.content.Context
import android.content.SharedPreferences
import android.icu.util.Calendar
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale



class DataPersistenceManager(context: Context) {
    private val sharedPreferences: SharedPreferences = context.getSharedPreferences("StepCounterPrefs", Context.MODE_PRIVATE)

    // Константы для ключей SharedPreferences
    private val HISTORY_KEY_PREFIX = "dailyHistory_"
    private val LAST_RESULT_KEY = "lastResultKey"
    private val PREVIOUS_RESULT_KEY = "previousResultKey"
    private val TOTAL_DAILY_STEPS_KEY = "totalDailySteps"
    private val LAST_SAVE_DATE_KEY = "lastSaveDate"
    private val DAY_RESET_INITIAL_STEPS_KEY = "dayResetInitialSteps"
    private val INITIAL_STEPS_KEY = "initialSteps"
    private val RUNNING_STEPS_KEY = "runningSteps"
    private val START_TIME_KEY = "startTime"

    fun loadMemorySafe() {
        val dateFormat = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())
        val todayDateString = dateFormat.format(Date())

        val allPrefs = sharedPreferences.all
        val oldTotalDailySteps = allPrefs[TOTAL_DAILY_STEPS_KEY] as? Int ?: 0
        val oldLastSaveDateString = allPrefs[LAST_SAVE_DATE_KEY] as? String ?: ""

        // Используем mutableMapOf, чтобы иметь возможность добавлять данные
        val historyData = allPrefs.filterKeys { it.startsWith(HISTORY_KEY_PREFIX) }.toMutableMap()

        if (oldLastSaveDateString != todayDateString && oldLastSaveDateString.isNotEmpty()) {
            val historyKey = "$HISTORY_KEY_PREFIX$oldLastSaveDateString"
            historyData[historyKey] = oldTotalDailySteps
            saveTotalDailySteps(0)
            saveDayResetInitialSteps(0f)
            // При смене дня также сбрасываем данные текущего замера
            saveRunningStepData(0f, 0f, 0L)
        }

        val calendar = Calendar.getInstance()
        val editor = sharedPreferences.edit()

        // Сначала удаляем все старые ключи истории, чтобы не дублировать
        for (key in allPrefs.keys) {
            if (key.startsWith(HISTORY_KEY_PREFIX)) {
                editor.remove(key)
            }
        }

        // Затем сохраняем только 10 последних дней
        for (i in 9 downTo 0) {
            calendar.time = Date()
            calendar.add(Calendar.DAY_OF_MONTH, -i)
            val dayDateString = dateFormat.format(calendar.time)
            val historyKey = "$HISTORY_KEY_PREFIX$dayDateString"
            val steps = historyData[historyKey] as? Int ?: 0
            editor.putInt(historyKey, steps)
        }

        editor.putString(LAST_SAVE_DATE_KEY, todayDateString)
        editor.apply()
    }

    fun loadLastResults(): Pair<String, String> {
        val lastResult = sharedPreferences.getString(LAST_RESULT_KEY, "нет данных") ?: "нет данных"
        val previousResult = sharedPreferences.getString(PREVIOUS_RESULT_KEY, "нет данных") ?: "нет данных"
        return Pair(lastResult, previousResult)
    }

    fun updateLastResults(newResult: String) {
        val previousResult = sharedPreferences.getString(LAST_RESULT_KEY, "нет данных")
        sharedPreferences.edit().apply {
            putString(PREVIOUS_RESULT_KEY, previousResult)
            putString(LAST_RESULT_KEY, newResult)
            apply()
        }
    }

    fun saveTotalDailySteps(steps: Int) {
        sharedPreferences.edit().putInt(TOTAL_DAILY_STEPS_KEY, steps).apply()
    }

    fun getTotalDailySteps(): Int {
        return sharedPreferences.getInt(TOTAL_DAILY_STEPS_KEY, 0)
    }

    fun saveDayResetInitialSteps(steps: Float) {
        sharedPreferences.edit().putFloat(DAY_RESET_INITIAL_STEPS_KEY, steps).apply()
    }

    fun getDayResetInitialSteps(): Float {
        return sharedPreferences.getFloat(DAY_RESET_INITIAL_STEPS_KEY, 0f)
    }

    fun saveRunningStepData(initialSteps: Float, runningSteps: Float, startTime: Long) {
        sharedPreferences.edit().apply {
            putFloat(INITIAL_STEPS_KEY, initialSteps)
            putFloat(RUNNING_STEPS_KEY, runningSteps)
            putLong(START_TIME_KEY, startTime)
            apply()
        }
    }

    fun loadRunningStepData(): StepData {
        val initialSteps = sharedPreferences.getFloat(INITIAL_STEPS_KEY, 0f)
        val runningSteps = sharedPreferences.getFloat(RUNNING_STEPS_KEY, 0f)
        val startTime = sharedPreferences.getLong(START_TIME_KEY, 0L)
        return StepData(initialSteps, runningSteps, startTime)
    }

    fun getDailyHistory(): Map<String, Int> {
        return sharedPreferences.all
            .filterKeys { it.startsWith(HISTORY_KEY_PREFIX) }
            .mapValues { it.value as? Int ?: 0 }
    }
}

