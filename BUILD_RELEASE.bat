@echo off
chcp 65001 >nul
echo ==========================================
echo    ساخت Release APK/AAB برای Cafe Bazaar
echo ==========================================
echo.

echo [1/4] ایجاد keystore...
keytool -genkey -v -keystore jadval-release.jks -keyalg RSA -keysize 2048 -validity 10000 -alias jadval-release -storepass 123456 -keypass 123456 -dname "CN=Jadval,O=Jadval,C=IR"
if errorlevel 1 (
    echo.
    echo ❌ خطا: Java نصب نیست!
    echo.
    echo Java را از اینجا دانلود کنید:
    echo https://www.oracle.com/java/technologies/downloads/#jdk17-windows
    echo.
    pause
    exit /b 1
)

echo.
echo [2/4] تنظیم رموز در gradle.properties...
echo STORE_PASSWORD=123456 >> gradle.properties
echo KEY_PASSWORD=123456 >> gradle.properties

echo.
echo [3/4] ساخت Release AAB (ممکن است چند دقیقه طول بکشد)...
call gradlew.bat bundleRelease

echo.
echo [4/4] بررسی فایل نهایی...
if exist "app\build\outputs\bundle\release\app-release.aab" (
    echo.
    echo ✅ موفقیت! فایل آماده است:
    echo    app\build\outputs\bundle\release\app-release.aab
    echo.
    echo این فایل را به Cafe Bazaar آپلود کنید.
    echo.
    echo ⚠️ نکته مهم: فایل jadval-release.jks را نگه دارید!
    echo.
    explorer.exe app\build\outputs\bundle\release
) else (
    echo.
    echo ❌ خطا در ساخت فایل!
    echo.
)

pause
