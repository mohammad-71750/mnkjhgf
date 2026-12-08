#!/bin/bash
set -e

echo "=========================================="
echo "   ساخت Release APK برای کافه‌بازار"
echo "=========================================="
echo ""

# رنگ‌ها برای خروجی
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

echo "[1/4] بررسی Java..."
if ! command -v keytool &> /dev/null; then
    echo -e "${RED}❌ خطا: Java JDK نصب نیست!${NC}"
    echo ""
    echo "لطفاً Java JDK 17 را نصب کنید:"
    echo "  Ubuntu/Debian: sudo apt install openjdk-17-jdk"
    echo "  macOS: brew install openjdk@17"
    echo "  Windows: از https://adoptium.net دانلود کنید"
    echo ""
    exit 1
fi

echo "[2/4] ایجاد keystore..."
if [ ! -f "jadval-release.jks" ]; then
    keytool -genkey -v \
        -keystore jadval-release.jks \
        -keyalg RSA \
        -keysize 2048 \
        -validity 10000 \
        -alias jadval-release \
        -storepass 123456 \
        -keypass 123456 \
        -dname "CN=Jadval,O=Jadval,C=IR"
    echo -e "${GREEN}✓ keystore ایجاد شد${NC}"
else
    echo -e "${YELLOW}⚠ keystore از قبل موجود است${NC}"
fi

echo ""
echo "[3/4] ساخت Release APK (ممکن است چند دقیقه طول بکشد)..."
./gradlew assembleRelease

echo ""
echo "[4/4] بررسی فایل نهایی..."
if [ -f "app/build/outputs/apk/release/app-release.apk" ]; then
    echo ""
    echo -e "${GREEN}✅ موفقیت! فایل آماده است:${NC}"
    echo "   app/build/outputs/apk/release/app-release.apk"
    echo ""
    echo "این فایل را به کافه‌بازار آپلود کنید."
    echo ""
    echo -e "${YELLOW}⚠️ نکته مهم: فایل jadval-release.jks را نگه دارید!${NC}"
    echo "   برای هر آپدیت بعدی به همین keystore نیاز دارید."
    echo ""
    
    # نمایش اطلاعات فایل
    ls -lh app/build/outputs/apk/release/app-release.apk
else
    echo ""
    echo -e "${RED}❌ خطا در ساخت فایل!${NC}"
    echo ""
    exit 1
fi
