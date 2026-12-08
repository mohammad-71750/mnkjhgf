# جدول باز — پروژهٔ اندروید

بازی (HTML/JS) داخل یک WebView ساده اجرا می‌شود و تبلیغ جایزه‌ای Tapsell Mediation از طریق `TapsellBridge` به آن وصل است.

## قبل از ساخت
۱. در `gradle.properties` (یا بهتر: `~/.gradle/gradle.properties`) مقدار `TAPSELL_APP_KEY` را بگذارید.
۲. `TAPSELL_REWARDED_ZONE` شناسهٔ جایگاه تبلیغ جایزه‌ای است و `TAPSELL_MARKET` بازار انتشار (CafeBazaar / Myket / GooglePlay).
۳. نام پکیج برنامه در پنل Tapsell باید دقیقاً `ir.mohammad.jadvalbaz` باشد (یا `applicationId` را در `app/build.gradle.kts` عوض کنید).

## ساخت
Android Studio ← Open ← پوشهٔ پروژه ← Sync ← Build > Build APK(s).
بدون Android Studio: با Gradle 8.9 و JDK 17 دستور `gradle assembleDebug`.

## جریان تبلیغ
دکمهٔ «افزایش امتیاز» ← `AndroidAds.show(token)` ← پخش تبلیغ ← `window.__adResult({...})`.
امتیاز فقط وقتی داده می‌شود که Tapsell رویداد `onRewarded` (یا `COMPLETED`) را برگرداند.


## تغییرات نسخه ۲۰ مرحله‌ای
- ۲۰ مرحله مستقل، هر مرحله دقیقاً ۱۵ واژه از فایل جدول ارسالی
- حذف انتخاب رده سنی و موضوع
- باز شدن مرحله بعد پس از تکمیل مرحله فعلی
- حفظ منطق امتیازدهی و راهنماهای نسخه قبلی
