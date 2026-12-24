package com.azanalrm.app

import java.util.Date

enum class CityKey(val title: String, val latitude: Double, val longitude: Double) {
    TEHRAN("تهران", 35.6892, 51.3890),
    MASHHAD("مشهد", 36.2605, 59.6168),
    ISFAHAN("اصفهان", 32.6546, 51.6680),
    SHIRAZ("شیراز", 29.5918, 52.5837),
    TABRIZ("تبریز", 38.0962, 46.2738),
    MARAND("مرند", 38.4329, 45.7749)
}

enum class MadhabKey(val title: String) { SHAFI("شافعی"), HANAFI("حنفی") }

enum class PrayerKey(val title: String, val arabicTitle: String) {
    FAJR("صبح", "فجر"), SUNRISE("طلوع آفتاب", "طلوع"), DHUHR("ظهر", "ظهر"),
    ASR("عصر", "عصر"), MAGHRIB("مغرب", "مغرب"), ISHA("عشاء", "عشاء")
}

data class PrayerItem(val key: PrayerKey, val time: Date) {
    val isMainPrayer: Boolean get() = key != PrayerKey.SUNRISE
}
