package com.azanalrm.app

import com.batoulapps.adhan.CalculationMethod
import com.batoulapps.adhan.Coordinates
import com.batoulapps.adhan.Madhab
import com.batoulapps.adhan.PrayerTimes
import com.batoulapps.adhan.data.DateComponents
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

object PrayerCalculator {
    private val timeFormat = SimpleDateFormat("HH:mm", Locale("fa", "IR"))

    fun calculate(date: Date, city: CityKey, madhab: MadhabKey): List<PrayerItem> {
        val coordinates = Coordinates(city.latitude, city.longitude)
        val params = CalculationMethod.MUSLIM_WORLD_LEAGUE.getParameters().apply {
            this.madhab = if (madhab == MadhabKey.HANAFI) Madhab.HANAFI else Madhab.SHAFI
        }
        val prayerTimes = PrayerTimes(coordinates, DateComponents.from(date), params)
        return listOf(
            PrayerItem(PrayerKey.FAJR, prayerTimes.fajr),
            PrayerItem(PrayerKey.SUNRISE, prayerTimes.sunrise),
            PrayerItem(PrayerKey.DHUHR, prayerTimes.dhuhr),
            PrayerItem(PrayerKey.ASR, prayerTimes.asr),
            PrayerItem(PrayerKey.MAGHRIB, prayerTimes.maghrib),
            PrayerItem(PrayerKey.ISHA, prayerTimes.isha)
        )
    }

    fun displayTime(date: Date): String = timeFormat.format(date)

    fun nextPrayer(items: List<PrayerItem>, now: Date = Date()): PrayerItem {
        return items.firstOrNull { it.time.after(now) } ?: items.first()
    }

    fun remaining(target: Date, now: Date = Date()): String {
        var minutes = (target.time - now.time) / 60_000L
        if (minutes < 0) minutes += 24 * 60
        val hours = minutes / 60
        val rest = minutes % 60
        return if (hours > 0) "$hours ساعت و $rest دقیقه" else "$rest دقیقه"
    }
}
