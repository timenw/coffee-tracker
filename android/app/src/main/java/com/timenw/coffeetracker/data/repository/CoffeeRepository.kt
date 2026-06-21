package com.timenw.coffeetracker.data.repository

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.timenw.coffeetracker.data.model.*
import java.time.LocalDate

class CoffeeRepository(private val context: Context) {
    private val prefs = context.getSharedPreferences("coffee_tracker", Context.MODE_PRIVATE)
    private val gson = Gson()

    fun getCoffeeRecords(date: LocalDate = LocalDate.now()): List<CoffeeRecord> {
        val key = "coffees_${date}"
        val json = prefs.getString(key, "[]") ?: "[]"
        val type = object : TypeToken<List<CoffeeRecord>>() {}.type
        return gson.fromJson(json, type) ?: emptyList()
    }

    fun addCoffeeRecord(record: CoffeeRecord) {
        val records = getCoffeeRecords(LocalDate.parse(record.date)).toMutableList()
        records.add(record.copy(caffeineMg = record.calcCaffeine()))
        saveCoffeeRecords(records, LocalDate.parse(record.date))
    }

    fun removeCoffeeRecord(id: Long, date: LocalDate = LocalDate.now()) {
        val records = getCoffeeRecords(date).toMutableList()
        records.removeAll { it.id == id }
        saveCoffeeRecords(records, date)
    }

    private fun saveCoffeeRecords(records: List<CoffeeRecord>, date: LocalDate) {
        val key = "coffees_${date}"
        prefs.edit().putString(key, gson.toJson(records)).apply()
    }

    fun getDailySummary(date: LocalDate = LocalDate.now()): DailyCoffeeSummary {
        val records = getCoffeeRecords(date)
        val totalMl = records.sumOf { it.amountMl }
        val totalCaffeine = records.sumOf { it.caffeineMg }
        return DailyCoffeeSummary(
            date = date.toString(),
            totalMl = totalMl,
            totalCaffeineMg = totalCaffeine,
            drinkCount = records.size,
            records = records
        )
    }

    fun getWeeklyData(): List<DailyCoffeeSummary> {
        val today = LocalDate.now()
        return (0..6).map { daysAgo ->
            val date = today.minusDays(daysAgo.toLong())
            getDailySummary(date)
        }.reversed()
    }

    fun getMonthlyData(): List<DailyCoffeeSummary> {
        val today = LocalDate.now()
        return (0..29).map { daysAgo ->
            val date = today.minusDays(daysAgo.toLong())
            getDailySummary(date)
        }.reversed()
    }

    fun getDrinkFrequency(days: Int = 30): Map<String, Int> {
        val today = LocalDate.now()
        val freq = mutableMapOf<String, Int>()
        for (i in 0 until days) {
            val date = today.minusDays(i.toLong())
            val records = getCoffeeRecords(date)
            records.forEach { record ->
                val type = record.coffeeType
                freq[type] = (freq[type] ?: 0) + 1
            }
        }
        return freq
    }

    data class CategoryTotal(
        val coffeeType: String,
        val totalMl: Int,
        val totalCaffeineMg: Int,
        val drinkCount: Int,
        val firstDate: String,
        val lastDate: String,
        val daysSpan: Int
    )

    fun getCategoryTotals(): List<CategoryTotal> {
        val today = LocalDate.now()
        val earliestDate = today.minusDays(365)
        val categoryMap = mutableMapOf<String, MutableList<CoffeeRecord>>()

        var date = earliestDate
        while (!date.isAfter(today)) {
            val records = getCoffeeRecords(date)
            records.forEach { record ->
                categoryMap.getOrPut(record.coffeeType) { mutableListOf() }.add(record)
            }
            date = date.plusDays(1)
        }

        return categoryMap.map { (typeName, records) ->
            val totalMl = records.sumOf { it.amountMl }
            val totalCaffeine = records.sumOf { it.caffeineMg }
            val dates = records.map { it.date }.sorted()
            val firstDate = dates.firstOrNull() ?: today.toString()
            val lastDate = dates.lastOrNull() ?: today.toString()
            val daysSpan = try {
                val first = LocalDate.parse(firstDate)
                val last = LocalDate.parse(lastDate)
                java.time.temporal.ChronoUnit.DAYS.between(first, last).toInt()
            } catch (e: Exception) { 0 }

            CategoryTotal(
                coffeeType = typeName,
                totalMl = totalMl,
                totalCaffeineMg = totalCaffeine,
                drinkCount = records.size,
                firstDate = firstDate,
                lastDate = lastDate,
                daysSpan = daysSpan
            )
        }.sortedByDescending { it.totalMl }
    }

    fun getSettings(): UserSettings {
        val json = prefs.getString("settings", null)
        return if (json != null) {
            gson.fromJson(json, UserSettings::class.java)
        } else {
            UserSettings()
        }
    }

    fun saveSettings(settings: UserSettings) {
        prefs.edit().putString("settings", gson.toJson(settings)).apply()
    }
}
