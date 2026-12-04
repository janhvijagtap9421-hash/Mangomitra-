package com.example.data.repository

import android.util.Log
import com.example.data.agronomy.MangoAgronomyEngine
import com.example.data.local.PreferencesManager
import com.example.data.model.DailyForecast
import com.example.data.model.MangoWeatherData
import com.example.data.remote.WeatherApiService
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.first
import org.json.JSONArray
import org.json.JSONObject

class WeatherRepository(
    private val api: WeatherApiService,
    private val prefs: PreferencesManager
) {
    suspend fun fetchLiveWeather(talukaNameEn: String): Result<MangoWeatherData> {
        val taluka = MangoAgronomyEngine.nashikTalukas.firstOrNull {
            it.nameEn.equals(talukaNameEn, ignoreCase = true)
        } ?: MangoAgronomyEngine.nashikTalukas.first()

        return try {
            val resp = api.getForecast(
                latitude = taluka.latitude,
                longitude = taluka.longitude
            )
            val current = resp.current ?: error("Weather service returned empty current readings.")
            val daily = resp.daily

            val dailyList = if (daily != null) {
                val count = listOf(
                    daily.time.size,
                    daily.temperature2mMax.size,
                    daily.temperature2mMin.size,
                    daily.precipitationProbabilityMax.size
                ).minOrNull() ?: 0

                (0 until count).map { idx ->
                    DailyForecast(
                        dateLabel = daily.time.getOrElse(idx) { "" },
                        weatherCode = daily.weatherCode.getOrElse(idx) { 0 },
                        tempMaxC = daily.temperature2mMax.getOrElse(idx) { 0.0 },
                        tempMinC = daily.temperature2mMin.getOrElse(idx) { 0.0 },
                        rainProbPercent = daily.precipitationProbabilityMax.getOrElse(idx) { 0 },
                        windMaxKmh = daily.windSpeed10mMax.getOrElse(idx) { 0.0 }
                    )
                }
            } else {
                emptyList()
            }

            val data = MangoWeatherData(
                talukaName = taluka.nameEn,
                currentTempC = current.temperature2m,
                humidityPercent = current.relativeHumidity2m,
                windSpeedKmh = current.windSpeed10m,
                rainProbabilityPercent = current.precipitationProbability,
                weatherCode = current.weatherCode,
                dailyForecast = dailyList,
                fetchedAtMillis = System.currentTimeMillis(),
                isFromCache = false
            )
            prefs.saveCachedWeatherJson(encodeWeatherJson(data))
            Result.success(data)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Failed to fetch live Open-Meteo weather", e)
            Result.failure(e)
        }
    }

    suspend fun getCachedWeather(): MangoWeatherData? {
        val raw = prefs.cachedWeatherJsonFlow.first() ?: return null
        return decodeWeatherJson(raw)
    }

    private fun encodeWeatherJson(w: MangoWeatherData): String {
        val dailyArr = JSONArray()
        w.dailyForecast.forEach { d ->
            dailyArr.put(
                JSONObject().apply {
                    put("dateLabel", d.dateLabel)
                    put("weatherCode", d.weatherCode)
                    put("tempMaxC", d.tempMaxC)
                    put("tempMinC", d.tempMinC)
                    put("rainProbPercent", d.rainProbPercent)
                    put("windMaxKmh", d.windMaxKmh)
                }
            )
        }
        return JSONObject().apply {
            put("talukaName", w.talukaName)
            put("currentTempC", w.currentTempC)
            put("humidityPercent", w.humidityPercent)
            put("windSpeedKmh", w.windSpeedKmh)
            put("rainProbabilityPercent", w.rainProbabilityPercent)
            put("weatherCode", w.weatherCode)
            put("fetchedAtMillis", w.fetchedAtMillis)
            put("daily", dailyArr)
        }.toString()
    }

    private fun decodeWeatherJson(raw: String): MangoWeatherData? = try {
        val obj = JSONObject(raw)
        val arr = obj.optJSONArray("daily") ?: JSONArray()
        val daily = (0 until arr.length()).map { i ->
            val d = arr.getJSONObject(i)
            DailyForecast(
                dateLabel = d.optString("dateLabel"),
                weatherCode = d.optInt("weatherCode"),
                tempMaxC = d.optDouble("tempMaxC"),
                tempMinC = d.optDouble("tempMinC"),
                rainProbPercent = d.optInt("rainProbPercent"),
                windMaxKmh = d.optDouble("windMaxKmh")
            )
        }
        MangoWeatherData(
            talukaName = obj.optString("talukaName", "Nashik"),
            currentTempC = obj.optDouble("currentTempC"),
            humidityPercent = obj.optInt("humidityPercent"),
            windSpeedKmh = obj.optDouble("windSpeedKmh"),
            rainProbabilityPercent = obj.optInt("rainProbabilityPercent"),
            weatherCode = obj.optInt("weatherCode"),
            dailyForecast = daily,
            fetchedAtMillis = obj.optLong("fetchedAtMillis"),
            isFromCache = true
        )
    } catch (_: Exception) {
        null
    }

    companion object {
        private const val TAG = "WeatherRepository"
    }
}
