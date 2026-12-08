# راهنمای ساخت APK Release برای کافه‌بازار

## مشکل
وقتی فایل `app-debug.apk` را به کافه‌بازار آپلود می‌کنید، خطا می‌دهد:
> **بسته نباید با کلید دیباگ امضا (Sign) شده باشد**

## راه‌حل

### روش اول: استفاده از اسکریپت (Linux/macOS)

1. مطمئن شوید Java JDK 17 نصب است:
   ```bash
   java -version
   ```
   اگر نصب نیست:
   - **Ubuntu/Debian**: `sudo apt install openjdk-17-jdk`
   - **macOS**: `brew install openjdk@17`

2. اجرای اسکریپت:
   ```bash
   ./build_release.sh
   ```

3. فایل آماده در این مسیر خواهد بود:
   ```
   app/build/outputs/apk/release/app-release.apk
   ```

### روش دوم: استفاده از فایل BAT (Windows)

1. مطمئن شوید Java JDK 17 نصب است (از [adoptium.net](https://adoptium.net) دانلود کنید)

2. دابل‌کلیک روی فایل:
   ```
   BUILD_RELEASE.bat
   ```

3. فایل آماده در این مسیر خواهد بود:
   ```
   app\build\outputs\bundle\release\app-release.aab
   ```

### روش سوم: دستی با Gradle

```bash
# ایجاد keystore (فقط یک بار)
keytool -genkey -v -keystore jadval-release.jks -keyalg RSA -keysize 2048 -validity 10000 -alias jadval-release -storepass 123456 -keypass 123456 -dname "CN=Jadval,O=Jadval,C=IR"

# ساخت APK
./gradlew assembleRelease

# یا ساخت AAB (App Bundle)
./gradlew bundleRelease
```

### روش چهارم: استفاده از Android Studio

1. باز کردن پروژه در Android Studio
2. منوی **Build** → **Generate Signed Bundle / APK**
3. انتخاب **APK**
4. ایجاد keystore جدید یا استفاده از `jadval-release.jks` موجود
5. اطلاعات keystore:
   - **Store password**: 123456
   - **Key alias**: jadval-release
   - **Key password**: 123456

## ⚠️ نکات مهم

1. **فایل `jadval-release.jks` را نگه دارید!**  
   برای هر آپدیت بعدی به همین keystore نیاز دارید. اگر آن را گم کنید، نمی‌توانید اپلیکیشن را آپدیت کنید.

2. **رمزهای keystore را یادداشت کنید**  
   رمزهای پیش‌فرض: `123456`  
   برای امنیت بیشتر می‌توانید در `gradle.properties` رمزهای قوی‌تر تنظیم کنید.

3. **تفاوت APK و AAB**
   - **APK**: فایل نهایی که مستقیماً روی گوشی نصب می‌شود
   - **AAB (Android App Bundle)**: فرمت جدیدتر که کافه‌بازار هم پشتیبانی می‌کند و حجم کمتری دارد

4. **نام پکیج**  
   نام پکیج برنامه `ir.mohammad.jadvalbaz` است و باید در پنل Tapsell هم همین نام را ثبت کنید.

## مشکلات متداول

### خطا: Java command not found
Java نصب نیست. از لینک‌های بالا Java JDK 17 را نصب کنید.

### خطا: ANDROID_HOME not set
Android SDK نصب نیست. بهتر است از Android Studio استفاده کنید یا SDK را دستی نصب کنید.

### خطا: Keystore was tampered with
رمز keystore اشتباه است. مطمئن شوید در `gradle.properties` رمزهای درست را وارد کرده‌اید.

## پشتیبانی

اگر مشکلی پیش آمد:
1. ابتدا دستورات را در ترمینال اجرا کنید تا پیام‌های خطا را ببینید
2. مطمئن شوید Java JDK 17 نصب است
3. مطمئن شوید متغیرهای `TAPSELL_APP_KEY` و `TAPSELL_REWARDED_ZONE` در `gradle.properties` تنظیم شده‌اند
