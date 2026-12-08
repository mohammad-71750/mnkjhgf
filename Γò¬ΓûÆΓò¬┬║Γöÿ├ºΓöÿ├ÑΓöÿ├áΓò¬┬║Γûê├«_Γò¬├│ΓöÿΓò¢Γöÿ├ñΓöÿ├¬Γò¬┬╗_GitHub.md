# راهنمای آپلود به GitHub

## 🎯 شما دو گزینه دارید:

### گزینه 1️⃣: آپلود مستقیم از کامپیوتر خودتون

1. **فایل `jadval_baz_github_ready.zip` رو دانلود و اکسترکت کنید**

2. **در GitHub یک repository جدید بسازید:**
   - به https://github.com/new برید
   - نام: `jadval-baz` (یا هر نام دیگه)
   - **مهم:** گزینه "Initialize with README" رو تیک نزنید
   - Create repository کنید

3. **ترمینال/CMD را در پوشه اکسترکت شده باز کنید و این دستورات رو اجرا کنید:**

```bash
# تنظیمات Git (فقط یک بار)
git config user.name "نام شما"
git config user.email "ایمیل_شما@example.com"

# تغییر نام branch به main
git branch -M main

# ساخت اولین commit
git commit -m "Initial commit: Jadval Baz Android app"

# اضافه کردن remote (URL رو از GitHub کپی کنید)
git remote add origin https://github.com/USERNAME/jadval-baz.git

# Push کردن
git push -u origin main
```

**نکته:** `USERNAME/jadval-baz` رو با آدرس واقعی repository خودتون جایگزین کنید.

---

### گزینه 2️⃣: استفاده از GitHub Desktop (ساده‌تر)

1. GitHub Desktop رو نصب کنید: https://desktop.github.com
2. File → Add Local Repository
3. پوشه اکسترکت شده رو انتخاب کنید
4. دکمه Publish repository رو بزنید

---

## ⚠️ نکات مهم:

✅ **فایل‌های زیر در Git نیستند (امنیت):**
- `*.jks` و `*.keystore` (فایل‌های امضا)
- `*.p12` و `*.pem` (گواهی‌نامه‌ها)
- فایل‌های build و فایل‌های موقت

✅ **این فایل‌ها در Git هستند:**
- کد منبع (Java و HTML)
- فایل‌های Gradle
- اسکریپت‌های ساخت APK
- راهنماها

🔐 **فایل keystore رو جدا نگه دارید!** این فایل برای آپدیت‌های بعدی ضروریه و نباید در GitHub بذاریدش.

---

## 🚀 بعد از push:

کد شما روی GitHub خواهد بود و می‌تونید:
- از GitHub Actions برای build خودکار استفاده کنید
- با دیگران همکاری کنید
- نسخه‌های مختلف رو مدیریت کنید
