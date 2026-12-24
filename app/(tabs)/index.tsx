import { useEffect, useMemo, useState } from "react";
import { Platform, Pressable, ScrollView, StyleSheet, Switch, Text, View } from "react-native";
import { SafeAreaView } from "react-native-safe-area-context";

import { clearScheduledAlarms, prepareNotifications, scheduleDailyAlarm } from "@/lib/notifications";
import { CITIES, formatRemaining, getNextPrayer, getPrayerTimes, isMainPrayer, type CityKey, type MadhabKey } from "@/lib/prayer-times";

const palette = { background: "#F7F8F4", ink: "#16231F", muted: "#71817A", green: "#167A63", greenSoft: "#DDEFE8", gold: "#D49B3A", card: "#FFFFFF", line: "#E4E9E5" };
const mainPrayerKeys = ["fajr", "dhuhr", "asr", "maghrib", "isha"] as const;

type AlarmState = Record<(typeof mainPrayerKeys)[number], boolean>;

const initialAlarms: AlarmState = { fajr: true, dhuhr: false, asr: false, maghrib: true, isha: true };

function persianDate(date: Date) {
  return new Intl.DateTimeFormat("fa-IR", { weekday: "long", day: "numeric", month: "long" }).format(date);
}

export default function HomeScreen() {
  const [now, setNow] = useState(new Date());
  const [cityKey, setCityKey] = useState<CityKey>("tehran");
  const [madhab, setMadhab] = useState<MadhabKey>("shafi");
  const [alarms, setAlarms] = useState<AlarmState>(initialAlarms);
  const [settingsOpen, setSettingsOpen] = useState(false);
  const [notice, setNotice] = useState("");

  useEffect(() => {
    const timer = setInterval(() => setNow(new Date()), 30_000);
    return () => clearInterval(timer);
  }, []);

  const prayers = useMemo(() => getPrayerTimes(now, cityKey, madhab), [now, cityKey, madhab]);
  const nextPrayer = getNextPrayer(prayers, now);
  const city = CITIES.find((item) => item.key === cityKey) ?? CITIES[0];

  async function toggleAlarm(key: keyof AlarmState, enabled: boolean) {
    const next = { ...alarms, [key]: enabled };
    setAlarms(next);
    setNotice(enabled ? "آلارم این اذان فعال شد" : "آلارم این اذان خاموش شد");
    if (Platform.OS !== "web") {
      const granted = await prepareNotifications();
      if (granted) {
        await clearScheduledAlarms();
        for (const prayer of prayers) {
          if (isMainPrayer(prayer.key) && next[prayer.key as keyof AlarmState]) {
            await scheduleDailyAlarm(prayer.time.getHours(), prayer.time.getMinutes(), `اذان ${prayer.label} در ${city.name}`);
          }
        }
      }
    }
    setTimeout(() => setNotice(""), 2200);
  }

  return (
    <SafeAreaView style={styles.safe}>
      <ScrollView contentContainerStyle={styles.content} showsVerticalScrollIndicator={false}>
        <View style={styles.header}>
          <View>
            <Text style={styles.eyebrow}>آلارم اذان</Text>
            <Text style={styles.date}>{persianDate(now)}</Text>
          </View>
          <Pressable accessibilityLabel="باز کردن تنظیمات" onPress={() => setSettingsOpen((open) => !open)} style={styles.settingsButton}>
            <Text style={styles.settingsIcon}>⚙</Text>
          </Pressable>
        </View>

        <View style={styles.heroCard}>
          <View style={styles.heroTop}>
            <View style={styles.liveDot} />
            <Text style={styles.heroCaption}>اذان بعدی</Text>
          </View>
          <Text style={styles.nextName}>{nextPrayer.label}</Text>
          <Text style={styles.nextTime}>{nextPrayer.displayTime}</Text>
          <View style={styles.divider} />
          <View style={styles.heroBottom}>
            <Text style={styles.remaining}>تا {nextPrayer.label}، {formatRemaining(nextPrayer.time, now)}</Text>
            <Text style={styles.location}>{city.name} · روش تهران</Text>
          </View>
        </View>

        {notice ? <View style={styles.notice}><Text style={styles.noticeText}>{notice}</Text></View> : null}

        <View style={styles.sectionHeading}>
          <Text style={styles.sectionTitle}>اوقات امروز</Text>
          <Text style={styles.sectionHint}>آلارم سریع</Text>
        </View>

        <View style={styles.prayerList}>
          {prayers.filter((prayer) => isMainPrayer(prayer.key)).map((prayer) => (
            <View key={prayer.key} style={[styles.prayerRow, prayer.key === nextPrayer.key && styles.activeRow]}>
              <View style={[styles.prayerMark, prayer.key === nextPrayer.key && styles.activeMark]}><Text style={styles.prayerMarkText}>{prayer.arabicLabel.slice(0, 1)}</Text></View>
              <View style={styles.prayerInfo}><Text style={styles.prayerName}>{prayer.label}</Text><Text style={styles.prayerSub}>{prayer.key === nextPrayer.key ? "نوبت بعدی" : "زمان شرعی"}</Text></View>
              <Text style={styles.prayerTime}>{prayer.displayTime}</Text>
              <Switch value={alarms[prayer.key as keyof AlarmState]} onValueChange={(value) => toggleAlarm(prayer.key as keyof AlarmState, value)} trackColor={{ false: "#D9E0DC", true: "#9BCDBB" }} thumbColor={alarms[prayer.key as keyof AlarmState] ? palette.green : "#FFFFFF"} />
            </View>
          ))}
        </View>

        <Pressable style={styles.reminderCard} onPress={() => setNotice("یادآوری‌های شخصی در گام بعد اضافه می‌شوند") }>
          <View style={styles.reminderPlus}><Text style={styles.plus}>＋</Text></View>
          <View style={{ flex: 1 }}><Text style={styles.reminderTitle}>یادآوری شخصی بسازید</Text><Text style={styles.reminderText}>برای کارهای روزانه آلارم جدا تنظیم کنید</Text></View>
          <Text style={styles.arrow}>‹</Text>
        </Pressable>

        {settingsOpen ? <View style={styles.settingsPanel}>
          <Text style={styles.settingsTitle}>تنظیمات اوقات شرعی</Text>
          <Text style={styles.fieldLabel}>شهر</Text>
          <View style={styles.choiceRow}>{CITIES.map((item) => <Pressable key={item.key} onPress={() => setCityKey(item.key)} style={[styles.choice, cityKey === item.key && styles.choiceSelected]}><Text style={[styles.choiceText, cityKey === item.key && styles.choiceTextSelected]}>{item.name}</Text></Pressable>)}</View>
          <Text style={styles.fieldLabel}>مذهب فقهی برای محاسبهٔ عصر</Text>
          <View style={styles.choiceRow}><Pressable onPress={() => setMadhab("shafi")} style={[styles.choice, madhab === "shafi" && styles.choiceSelected]}><Text style={[styles.choiceText, madhab === "shafi" && styles.choiceTextSelected]}>شافعی</Text></Pressable><Pressable onPress={() => setMadhab("hanafi")} style={[styles.choice, madhab === "hanafi" && styles.choiceSelected]}><Text style={[styles.choiceText, madhab === "hanafi" && styles.choiceTextSelected]}>حنفی</Text></Pressable></View>
          <Text style={styles.settingsFootnote}>در نسخهٔ بعد، انتخاب موقعیت GPS و روش‌های محاسبهٔ بیشتر اضافه می‌شود.</Text>
        </View> : null}

        <Text style={styles.footer}>آلارم‌های فعال فردا نیز به‌صورت خودکار تکرار می‌شوند.</Text>
      </ScrollView>
    </SafeAreaView>
  );
}

const styles = StyleSheet.create({
  safe: { flex: 1, backgroundColor: palette.background },
  content: { paddingHorizontal: 20, paddingTop: 16, paddingBottom: 36 },
  header: { flexDirection: "row-reverse", justifyContent: "space-between", alignItems: "center", marginBottom: 22 },
  eyebrow: { color: palette.green, fontSize: 15, fontWeight: "700", textAlign: "right" },
  date: { color: palette.ink, fontSize: 22, fontWeight: "800", marginTop: 5, textAlign: "right" },
  settingsButton: { width: 46, height: 46, borderRadius: 16, backgroundColor: palette.card, borderWidth: 1, borderColor: palette.line, justifyContent: "center", alignItems: "center" },
  settingsIcon: { fontSize: 22, color: palette.green },
  heroCard: { backgroundColor: palette.green, borderRadius: 28, padding: 24, shadowColor: palette.green, shadowOpacity: 0.22, shadowRadius: 18, shadowOffset: { width: 0, height: 8 }, elevation: 6 },
  heroTop: { flexDirection: "row-reverse", alignItems: "center", gap: 8 },
  liveDot: { width: 8, height: 8, borderRadius: 4, backgroundColor: "#F2C76E" },
  heroCaption: { color: "#CBE9DD", fontSize: 14, fontWeight: "700" },
  nextName: { color: "#FFFFFF", fontSize: 30, fontWeight: "800", textAlign: "right", marginTop: 20 },
  nextTime: { color: "#FFFFFF", fontSize: 54, fontWeight: "300", letterSpacing: 1, textAlign: "right", marginTop: 2 },
  divider: { height: 1, backgroundColor: "rgba(255,255,255,0.2)", marginVertical: 18 },
  heroBottom: { flexDirection: "row-reverse", justifyContent: "space-between", alignItems: "center" },
  remaining: { color: "#FFFFFF", fontSize: 14, fontWeight: "700" },
  location: { color: "#CBE9DD", fontSize: 12 },
  notice: { backgroundColor: palette.gold, borderRadius: 12, paddingVertical: 10, paddingHorizontal: 14, marginTop: 14 },
  noticeText: { color: "#FFFFFF", textAlign: "center", fontWeight: "700" },
  sectionHeading: { flexDirection: "row-reverse", justifyContent: "space-between", alignItems: "center", marginTop: 28, marginBottom: 12 },
  sectionTitle: { color: palette.ink, fontSize: 20, fontWeight: "800" },
  sectionHint: { color: palette.muted, fontSize: 13 },
  prayerList: { gap: 9 },
  prayerRow: { minHeight: 76, backgroundColor: palette.card, borderWidth: 1, borderColor: palette.line, borderRadius: 20, paddingHorizontal: 14, flexDirection: "row-reverse", alignItems: "center", gap: 11 },
  activeRow: { borderColor: "#9BCDBB", backgroundColor: "#F0F9F4" },
  prayerMark: { width: 40, height: 40, borderRadius: 14, backgroundColor: "#EFF2EE", justifyContent: "center", alignItems: "center" },
  activeMark: { backgroundColor: palette.greenSoft },
  prayerMarkText: { color: palette.green, fontSize: 17, fontWeight: "800" },
  prayerInfo: { flex: 1 },
  prayerName: { color: palette.ink, fontSize: 16, fontWeight: "800", textAlign: "right" },
  prayerSub: { color: palette.muted, fontSize: 11, marginTop: 3, textAlign: "right" },
  prayerTime: { color: palette.ink, fontSize: 18, fontWeight: "700", minWidth: 62, textAlign: "center" },
  reminderCard: { marginTop: 20, backgroundColor: "#FFF9ED", borderWidth: 1, borderColor: "#F3E2B9", borderRadius: 20, padding: 15, flexDirection: "row-reverse", alignItems: "center", gap: 12 },
  reminderPlus: { width: 42, height: 42, borderRadius: 14, backgroundColor: "#F4D89B", justifyContent: "center", alignItems: "center" },
  plus: { color: "#815B18", fontSize: 25, lineHeight: 28 },
  reminderTitle: { color: palette.ink, fontSize: 15, fontWeight: "800", textAlign: "right" },
  reminderText: { color: palette.muted, fontSize: 12, marginTop: 4, textAlign: "right" },
  arrow: { color: palette.gold, fontSize: 30, transform: [{ rotate: "180deg" }] },
  settingsPanel: { marginTop: 18, backgroundColor: palette.card, borderWidth: 1, borderColor: palette.line, borderRadius: 22, padding: 17 },
  settingsTitle: { color: palette.ink, fontSize: 18, fontWeight: "800", textAlign: "right", marginBottom: 16 },
  fieldLabel: { color: palette.muted, fontSize: 12, fontWeight: "700", textAlign: "right", marginTop: 10, marginBottom: 8 },
  choiceRow: { flexDirection: "row-reverse", flexWrap: "wrap", gap: 8 },
  choice: { paddingHorizontal: 14, paddingVertical: 9, borderRadius: 12, borderWidth: 1, borderColor: palette.line, backgroundColor: palette.background },
  choiceSelected: { backgroundColor: palette.greenSoft, borderColor: "#9BCDBB" },
  choiceText: { color: palette.muted, fontSize: 13, fontWeight: "700" },
  choiceTextSelected: { color: palette.green },
  settingsFootnote: { color: palette.muted, fontSize: 11, lineHeight: 18, textAlign: "right", marginTop: 15 },
  footer: { color: palette.muted, fontSize: 11, textAlign: "center", marginTop: 22 },
});
