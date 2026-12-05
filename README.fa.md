# OSIRIS AI برای اندروید

کلاینت متن‌باز و بومی اندروید برای نقشه زنده OSIRIS Intelligence.

> **نسخه توسعه 0.3.0** — این پروژه در حال توسعه فعال است. نقشه بومی MapLibre، کنترل لایه‌ها و اتصال تعدادی از فیدهای زنده پیاده‌سازی شده‌اند؛ این نسخه هنوز جایگزین کامل وب‌اپ OSIRIS نیست.

## قابلیت‌های پیاده‌سازی‌شده

- رابط بومی Kotlin و Jetpack Compose؛ بدون WebView.
- نقشه MapLibre با نقشه پایه تاریک CARTO.
- روشن و خاموش کردن لایه‌های نقشه.
- اتصال زنده به این منابع:
  - زلزله‌ها: OSIRIS API / USGS
  - آتش‌سوزی‌ها: OSIRIS API / NASA FIRMS
  - رخدادهای آب‌وهوایی: NASA EONET، NOAA/NWS و GDACS از طریق OSIRIS
  - موقعیت دوربین‌های عمومی: OSIRIS API
  - وسایل حمل‌ونقل عمومی: OSIRIS API بر اساس محدوده قابل مشاهده نقشه
  - کابل‌های زیردریایی: داده GeoJSON عمومی OSIRIS
  - باد: میدان باد NOAA GFS از طریق OSIRIS، با نمونه‌برداری برای نمایش روی نقشه
  - رادار باران: آخرین فریم RainViewer
  - پوشش ابر: تصویر ماهواره‌ای NOAA/NESDIS
  - SDK Air و SDK Naval: اتصال به جریان رویداد عمومی SSE؛ نمایش موجودیت‌ها منوط به ارسال داده توسط ناشران خارجی است.
- بارگذاری اولیه، تازه‌سازی دستی، نمایش وضعیت خطا و محدودسازی درخواست ترانزیت.
- آیکون و Splash اختصاصی.
- GitHub Actions برای ساخت APK آزمایشی.
- Dependabot، قالب گزارش باگ و درخواست قابلیت، راهنمای مشارکت و فهرست انتساب منابع.

## وضعیت لایه‌ها

| لایه | وضعیت |
|---|---|
| transit | نمایش موقعیت وسایل نقلیه در محدوده نقشه |
| cctv_previews | نمایش نقاط دوربین؛ پخش زنده هنوز پیاده‌سازی نشده |
| earthquakes | نقاط زلزله زنده |
| fires | نقاط آتش‌سوزی زنده |
| weather | نقاط رخدادهای آب‌وهوایی |
| cables | مسیر خطوط کابل زیردریایی |
| sdk_air / sdk_naval | اتصال SSE فعال؛ نمایش داده فقط در صورت وجود داده ورودی |
| live_clouds | لایه رستری NOAA |
| wind | نمونه‌برداری از شبکه باد NOAA و نمایش نقاط |
| rain | آخرین فریم رادار RainViewer |
| wind_controls / rain_controls | کنترل‌های زمانی هنوز تکمیل نشده‌اند |
| wind_particles | رندر ذرات متحرک هنوز تکمیل نشده است |

## آدرس اصلی و لایه‌های اولیه

آدرس و پارامتر اصلی که درخواست شده بود در پروژه حفظ شده است:

`https://osirisai.live/?layers=transit,cctv_previews,earthquakes,fires,weather,cables,sdk_air,sdk_naval,live_clouds,wind,rain,wind_controls,rain_controls,wind_particles`

## ساخت APK

نیازمندی‌ها:

- Android Studio
- JDK 17
- Android SDK Platform 36 و Build Tools 36.0.0
- Gradle 8.13

پروژه را در Android Studio باز کن و منتظر Gradle Sync بمان. برای ساخت APK دیباگ:

```bash
gradle :app:assembleDebug
```

فایل خروجی:

`app/build/outputs/apk/debug/app-debug.apk`

GitHub Actions نیز برای Push و Pull Request روی شاخه `main` ساخت APK را اجرا می‌کند و Artifact با نام `osiris-ai-debug-apk` در بخش Actions قرار می‌گیرد.

## حریم خصوصی و منابع داده

برنامه از طریق HTTPS به API عمومی OSIRIS و سرویس‌های نقشه و داده اشاره‌شده در [NOTICE](NOTICE) متصل می‌شود. در این نسخه، فقط موقعیت دوربین‌ها نمایش داده می‌شود و پخش یا ضبط تصویر دوربین انجام نمی‌شود. هیچ کلید API در برنامه قرار داده نشده است.

پیش از انتشار عمومی، شرایط استفاده، محدودیت نرخ درخواست، حریم خصوصی و الزامات انتساب هر ارائه‌دهنده را بررسی کن.

## مجوز

Apache License 2.0 — فایل [LICENSE](LICENSE) را ببین.

## مشارکت

راهنمای [CONTRIBUTING.md](CONTRIBUTING.md) را مطالعه کن. کلیدها، نشانی خصوصی دوربین‌ها و اطلاعات محرمانه را در Issueها منتشر نکن.
