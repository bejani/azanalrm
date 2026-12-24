# Azan Alarm — پروژهٔ خالص Android Studio

این ریپو اکنون فقط شامل پروژهٔ native اندروید با Kotlin و Jetpack Compose است. هیچ وابستگی به Expo، React Native، Node.js یا TypeScript ندارد.

## اجرای پروژه

1. ریپو را clone کنید:

```bash
git clone -b kotlin-native https://github.com/bejani/azanalrm.git
```

2. در Android Studio گزینهٔ **Open** را بزنید و خود پوشهٔ `azanalrm/` را انتخاب کنید.
3. صبر کنید تا Gradle Sync کامل شود و وابستگی‌ها دریافت شوند.
4. یک Emulator یا گوشی Android با API 26 به بالا انتخاب کنید.
5. روی **Run** بزنید.

اگر پروژه قبلاً clone شده است، از ترمینال Android Studio اجرا کنید:

```bash
git fetch origin
git checkout kotlin-native
git pull origin kotlin-native
```

## قابلیت‌های نسخهٔ اول

این نسخه رابط فارسی و راست‌چین، محاسبهٔ اوقات شرعی با کتابخانهٔ Adhan، شهرهای تهران/مشهد/اصفهان/شیراز، انتخاب شافعی یا حنفی، نمایش اذان بعدی، فعال‌سازی آلارم هر نماز و اعلان محلی روزانه با `AlarmManager` را شامل می‌شود.

مجوز اعلان در Android 13 و بالاتر هنگام اولین اجرا درخواست می‌شود. پخش صوت کامل اذان، GPS و ذخیرهٔ پایدار تنظیمات برای گام بعدی در نظر گرفته شده‌اند.
