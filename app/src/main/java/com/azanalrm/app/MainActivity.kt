package com.azanalrm.app

import android.Manifest
import android.app.TimePickerDialog
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.net.Uri
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.text.font.FontWeight
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.delay

private val Background = Color(0xFFF7F8F4)
private val Ink = Color(0xFF16231F)
private val Muted = Color(0xFF71817A)
private val Green = Color(0xFF167A63)
private val GreenSoft = Color(0xFFDDEFE8)
private val Gold = Color(0xFFD49B3A)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { AzanAlarmApp() }
    }
}

@Composable
private fun AzanAlarmApp() {
    val context = LocalContext.current
    var now by remember { mutableStateOf(Date()) }
    var city by remember { mutableStateOf(CityKey.TABRIZ) }
    var madhab by remember { mutableStateOf(MadhabKey.SHAFI) }
    var alarms by remember { mutableStateOf(mapOf(PrayerKey.FAJR to true, PrayerKey.DHUHR to false, PrayerKey.ASR to false, PrayerKey.MAGHRIB to true, PrayerKey.ISHA to true)) }
    var settingsOpen by remember { mutableStateOf(false) }
    var reminderOpen by remember { mutableStateOf(false) }
    var notice by remember { mutableStateOf<String?>(null) }

    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= 33) permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        while (true) { now = Date(); delay(30_000) }
    }

    val prayers = remember(now, city, madhab) { PrayerCalculator.calculate(now, city, madhab) }
    val next = PrayerCalculator.nextPrayer(prayers, now)

    CompositionLocalProvider(androidx.compose.ui.platform.LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme {
            Surface(modifier = Modifier.fillMaxSize(), color = Background) {
                LazyColumn(modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    item {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(horizontalAlignment = Alignment.End) {
                                Text("آلارم اذان", color = Green, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                Text(SimpleDateFormat("EEEE، d MMMM", Locale("fa", "IR")).format(now), color = Ink, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                            }
                            Button(onClick = { settingsOpen = true }) { Icon(Icons.Default.Settings, contentDescription = "تنظیمات") }
                        }
                    }
                    item {
                        Card(shape = RoundedCornerShape(28.dp), colors = CardDefaults.cardColors(containerColor = Green)) {
                            Column(modifier = Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.End) {
                                Text("اذان بعدی", color = GreenSoft, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(16.dp))
                                Text(next.key.title, color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold)
                                Text(PrayerCalculator.displayTime(next.time), color = Color.White, fontSize = 52.sp, fontWeight = FontWeight.Light)
                                Spacer(Modifier.height(14.dp))
                                Text("تا ${next.key.title}، ${PrayerCalculator.remaining(next.time, now)}", color = Color.White, fontWeight = FontWeight.Bold)
                                Text("${city.title} · روش محاسبه استاندارد", color = GreenSoft, fontSize = 12.sp)
                            }
                        }
                    }
                    notice?.let { message -> item { Card(colors = CardDefaults.cardColors(containerColor = Gold)) { Text(message, modifier = Modifier.fillMaxWidth().padding(10.dp), color = Color.White, fontWeight = FontWeight.Bold) } } }
                    item { Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) { Text("اوقات امروز", color = Ink, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold); Text("آلارم سریع", color = Muted, fontSize = 13.sp) } }
                    items(prayers.filter { it.isMainPrayer }) { prayer ->
                        val enabled = alarms[prayer.key] == true
                        Card(colors = CardDefaults.cardColors(containerColor = if (prayer.key == next.key) Color(0xFFF0F9F4) else Color.White), shape = RoundedCornerShape(20.dp)) {
                            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(PrayerCalculator.displayTime(prayer.time), color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.End) { Text(prayer.key.title, color = Ink, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold); Text(if (prayer.key == next.key) "نوبت بعدی" else "زمان شرعی", color = Muted, fontSize = 11.sp) }
                                Switch(checked = enabled, onCheckedChange = { checked ->
                                    alarms = alarms + (prayer.key to checked)
                                    if (checked) AlarmScheduler.schedule(context, prayer, prayer.key.ordinal, city.title) else AlarmScheduler.cancelAll(context)
                                    notice = if (checked) "آلارم این اذان فعال شد" else "آلارم این اذان خاموش شد"
                                })
                            }
                        }
                    }
                    item {
                        Card(
                            onClick = { reminderOpen = true },
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF9ED)),
                            shape = RoundedCornerShape(20.dp)
                        ) {
                            Row(modifier = Modifier.fillMaxWidth().padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Add, contentDescription = null, tint = Gold, modifier = Modifier.size(32.dp))
                                Spacer(Modifier.width(12.dp))
                                Column(horizontalAlignment = Alignment.End) {
                                    Text("یادآوری شخصی بسازید", color = Ink, fontWeight = FontWeight.ExtraBold)
                                    Text("برای کارهای روزانه آلارم جدا تنظیم کنید", color = Muted, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                    item { Text("آلارم‌های فعال فردا نیز به‌صورت خودکار تکرار می‌شوند.", modifier = Modifier.fillMaxWidth(), color = Muted, fontSize = 11.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center) }
                }
            }
        }
    }

    if (settingsOpen) SettingsDialog(city, madhab, { city = it }, { madhab = it }, { settingsOpen = false })
    if (reminderOpen) {
        PersonalReminderDialog(
            context = context,
            onSaved = { title, hour, minute ->
                AlarmScheduler.schedulePersonalReminder(context, title, hour, minute)
                reminderOpen = false
                notice = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                    !context.getSystemService(android.app.AlarmManager::class.java).canScheduleExactAlarms()
                ) {
                    context.startActivity(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:${context.packageName}")))
                    "برای اجرای دقیق آلارم، مجوز آلارم دقیق را در صفحهٔ بازشده فعال کنید."
                } else {
                    "یادآور «$title» برای ساعت %02d:%02d فعال شد".format(hour, minute)
                }
            },
            onClose = { reminderOpen = false }
        )
    }
}

@Composable
private fun PersonalReminderDialog(
    context: android.content.Context,
    onSaved: (String, Int, Int) -> Unit,
    onClose: () -> Unit
) {
    var title by remember { mutableStateOf("") }
    var hour by remember { mutableStateOf(java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)) }
    var minute by remember { mutableStateOf(java.util.Calendar.getInstance().get(java.util.Calendar.MINUTE)) }

    Dialog(onDismissRequest = onClose) {
        Card(shape = RoundedCornerShape(22.dp)) {
            Column(modifier = Modifier.padding(18.dp), horizontalAlignment = Alignment.End) {
                Text("یادآوری شخصی", color = Ink, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("عنوان یادآوری") },
                    singleLine = true
                )
                Spacer(Modifier.height(12.dp))
                Button(onClick = {
                    TimePickerDialog(context, { _, selectedHour, selectedMinute ->
                        hour = selectedHour
                        minute = selectedMinute
                    }, hour, minute, true).show()
                }) {
                    Text("انتخاب ساعت: %02d:%02d".format(hour, minute))
                }
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = onClose) { Text("انصراف") }
                    Button(onClick = { onSaved(title.trim(), hour, minute) }, enabled = title.isNotBlank()) { Text("ثبت یادآور") }
                }
            }
        }
    }
}

@Composable
private fun SettingsDialog(city: CityKey, madhab: MadhabKey, onCityChange: (CityKey) -> Unit, onMadhabChange: (MadhabKey) -> Unit, onClose: () -> Unit) {
    Dialog(onDismissRequest = onClose) {
        Card(shape = RoundedCornerShape(22.dp)) {
            Column(modifier = Modifier.padding(18.dp), horizontalAlignment = Alignment.End) {
                Text("تنظیمات اوقات شرعی", color = Ink, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                Spacer(Modifier.height(12.dp)); Text("شهر", color = Muted, fontSize = 12.sp)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    CityKey.entries.toList().chunked(2).forEach { rowCities ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            rowCities.forEach { cityOption ->
                                FilterChip(selected = cityOption == city, onClick = { onCityChange(cityOption) }, label = { Text(cityOption.title) })
                            }
                        }
                    }
                }
                Spacer(Modifier.height(12.dp)); Text("مذهب فقهی برای محاسبهٔ عصر", color = Muted, fontSize = 12.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { MadhabKey.entries.forEach { FilterChip(selected = it == madhab, onClick = { onMadhabChange(it) }, label = { Text(it.title) }) } }
                Spacer(Modifier.height(12.dp)); Text("در نسخهٔ بعد، انتخاب موقعیت GPS و روش‌های محاسبهٔ بیشتر اضافه می‌شود.", color = Muted, fontSize = 11.sp)
                Spacer(Modifier.height(8.dp)); Button(onClick = onClose) { Text("تأیید") }
            }
        }
    }
}
