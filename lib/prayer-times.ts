import { CalculationMethod, Coordinates, Madhab, Prayer, PrayerTimes } from "adhan";

export type CityKey = "tehran" | "mashhad" | "isfahan" | "shiraz";
export type MadhabKey = "shafi" | "hanafi";

export type City = {
  key: CityKey;
  name: string;
  latitude: number;
  longitude: number;
};

export type PrayerItem = {
  key: "fajr" | "sunrise" | "dhuhr" | "asr" | "maghrib" | "isha";
  label: string;
  arabicLabel: string;
  time: Date;
  displayTime: string;
};

export const CITIES: City[] = [
  { key: "tehran", name: "تهران", latitude: 35.6892, longitude: 51.389 },
  { key: "mashhad", name: "مشهد", latitude: 36.2605, longitude: 59.6168 },
  { key: "isfahan", name: "اصفهان", latitude: 32.6546, longitude: 51.668 },
  { key: "shiraz", name: "شیراز", latitude: 29.5918, longitude: 52.5837 },
];

const formatter = new Intl.DateTimeFormat("fa-IR", {
  hour: "2-digit",
  minute: "2-digit",
  hour12: false,
});

export function getPrayerTimes(date: Date, cityKey: CityKey, madhabKey: MadhabKey): PrayerItem[] {
  const city = CITIES.find((item) => item.key === cityKey) ?? CITIES[0];
  const coordinates = new Coordinates(city.latitude, city.longitude);
  const params = CalculationMethod.Tehran();
  params.madhab = madhabKey === "hanafi" ? Madhab.Hanafi : Madhab.Shafi;
  const prayerTimes = new PrayerTimes(coordinates, date, params);

  const rows: Array<[PrayerItem["key"], string, string, Date]> = [
    ["fajr", "صبح", "فجر", prayerTimes.fajr],
    ["sunrise", "طلوع آفتاب", "طلوع", prayerTimes.sunrise],
    ["dhuhr", "ظهر", "ظهر", prayerTimes.dhuhr],
    ["asr", "عصر", "عصر", prayerTimes.asr],
    ["maghrib", "مغرب", "مغرب", prayerTimes.maghrib],
    ["isha", "عشاء", "عشاء", prayerTimes.isha],
  ];

  return rows.map(([key, label, arabicLabel, time]) => ({
    key,
    label,
    arabicLabel,
    time,
    displayTime: formatter.format(time),
  }));
}

export function getNextPrayer(items: PrayerItem[], now = new Date()): PrayerItem {
  return items.find((item) => item.time.getTime() > now.getTime()) ?? items[0];
}

export function formatRemaining(target: Date, now = new Date()): string {
  let milliseconds = target.getTime() - now.getTime();
  if (milliseconds < 0) milliseconds += 24 * 60 * 60 * 1000;
  const totalMinutes = Math.max(0, Math.floor(milliseconds / 60000));
  const hours = Math.floor(totalMinutes / 60);
  const minutes = totalMinutes % 60;
  return hours > 0 ? `${hours} ساعت و ${minutes} دقیقه` : `${minutes} دقیقه`;
}

export function isMainPrayer(key: PrayerItem["key"]): boolean {
  return key !== "sunrise";
}

export function prayerForKey(items: PrayerItem[], key: PrayerItem["key"]): PrayerItem | undefined {
  return items.find((item) => item.key === key);
}

export { Prayer };
