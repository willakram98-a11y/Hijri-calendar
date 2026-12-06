<div dir="rtl">

# تقويم هلال — Hilal Calendar 🌙

[![Build Android App](https://github.com/willakram98-a11y/Hijri-calendar/actions/workflows/build.yml/badge.svg)](https://github.com/willakram98-a11y/Hijri-calendar/actions/workflows/build.yml)
![Platform](https://img.shields.io/badge/Platform-Android%207.0%2B%20(API%2024)-0E5A46)
![Kotlin](https://img.shields.io/badge/Kotlin-Jetpack%20Compose-7F52FF)
![Material 3](https://img.shields.io/badge/UI-Material%20Design%203-B38222)
![Offline](https://img.shields.io/badge/Mode-Offline%20First-234763)

**تقويم هلال** هو تطبيق أندرويد للتقويم الهجري والميلادي باللغة العربية، مصمّم بهوية أندلسية زمردية وذهبية تدعم الوضعين الفاتح والداكن والشاشات المختلفة (الهواتف، الأجهزة القابلة للطي، والأجهزة اللوحية). يعمل التطبيق بالكامل **دون الحاجة للاتصال بالإنترنت** اعتماداً على مكتبة ICU المدمجة في أندرويد.

---

## ✨ المميزات الرئيسية

- **التقويم الهجري الشهري المتفاعل**
  - بطاقة بارزة لتاريخ اليوم الهجري والميلادي واسم اليوم مع العودة السريعة إلى اليوم.
  - شبكة شهرية تدعم السحب الأفقي للتنقل بين الأشهر ونافذة لاختيار أي شهر وسنة هجرية (`1300` – `1550 هـ`).
  - عرض اليوم الميلادي المقابل أسفل كل يوم هجري مع تمييز الأيام البيض (`١٣، ١٤، ١٥`) ويوم الجمعة والمناسبات الإسلامية والأشهر الحرم.
  - بطاقة تفاصيل اليوم المحدد مع سنن الصيام (الأيام البيض، الإثنين والخميس) وإمكانية **نسخ** التاريخ أو **مشاركته**.

- **أطوار القمر الحية**
  - رسم فلكي مخصص لقرص القمر باستخدام `Compose Canvas` يعرض شكل الطور ونسبة الإضاءة والاسم العربي للطور متوافقاً مع تعديل رؤية الهلال.

- **محول التاريخ وحاسبة العمر**
  - تحويل فوري ثنائي الاتجاه بين **الهجري والميلادي** مع زر عكس الاتجاه واختيار سريع للسنة.
  - عرض اسم اليوم وطور القمر والمناسبات الموافقة وزر **«عرض في التقويم»** للانتقال مباشرة إلى ذلك التاريخ.
  - حاسبة دقيقة للفرق/العمر بالسنوات والأشهر والأيام (بالهجري وبالميلادي) وإجمالي الأيام.

- **المناسبات الإسلامية ودليل الأشهر**
  - بطاقة عدّ تنازلي لأقرب مناسبة إسلامية قادمة.
  - قائمة شاملة للمناسبات لكل عام هجري مع تصفية حسب الفئة (`الكل`، `أعياد`، `رمضان`، `الأشهر الحرم`، `مناسبات`) وتفاصيل قابلة للتوسيع.
  - دليل تفاعلي للأشهر الهجرية الاثني عشر يبيّن عدد أيام كل شهر (`٢٩` أو `٣٠`) ونطاقه الميلادي والأشهر الحرم.

- **إعدادات مرنة ومحفوظة محلياً (DataStore)**
  - تعديل رؤية الهلال (`-٢` إلى `+٢` يوم) مع معاينة فورية لتاريخ اليوم.
  - اختيار طريقة الحساب الهجري: **أم القرى**، المدني (الجدولي)، الفلكي، والجدولي (بداية الخميس).
  - تخصيص شكل الأرقام (عربية مشرقية `١٢٣` أو إنجليزية `123`)، وأسماء الأشهر الميلادية (العالمية أو الشامية)، وبداية الأسبوع (السبت / الأحد / الإثنين)، وإظهار التاريخ الميلادي أو تمييز الأيام البيض، ومظهر التطبيق (تلقائي / فاتح / داكن).

---

## 🛠️ التقنيات المستخدمة

| المكون | التقنية |
| :--- | :--- |
| اللغة | Kotlin |
| واجهة المستخدم | Jetpack Compose + Material Design 3 |
| المعمارية | MVVM (`ViewModel` + `StateFlow`) |
| التنقل | Navigation Compose (`NavigationBar` / `NavigationRail` تكيّفي) |
| حساب التقويم | `android.icu.util.IslamicCalendar` (تقويم أم القرى، API 24+) |
| حفظ الإعدادات | Jetpack DataStore (Preferences) |
| الخطوط المدمجة | **Amiri** (للعناوين والتواريخ) و **Cairo** (للنصوص والواجهات) |
| الاختبارات | JUnit 4 + Robolectric |
| البناء الآلي | GitHub Actions (`.github/workflows/build.yml`) |

---

## 📁 هيكل المشروع

```text
app/src/main/
├── java/com/example/
│   ├── MainActivity.kt              # نقطة الدخول وضبط Edge-to-Edge
│   ├── model/CalendarModels.kt      # نماذج البيانات والتفضيلات
│   ├── data/
│   │   ├── HijriCalendarEngine.kt   # محرك التحويل وحساب الشبكة وأطوار القمر
│   │   ├── IslamicOccasionsProvider.kt # دليل المناسبات الإسلامية
│   │   └── PreferencesRepository.kt # تخزين الإعدادات عبر DataStore
│   ├── viewmodel/CalendarViewModel.kt
│   ├── navigation/HilalNavigation.kt
│   └── ui/
│       ├── theme/                   # الألوان، الخطوط، والأشكال
│       ├── components/              # قرص القمر، منتقي الشهر، بطاقة اليوم
│       └── screens/                 # التقويم، المحول، المناسبات، الإعدادات
└── res/
    ├── font/                        # خطوط Amiri و Cairo المدمجة
    ├── drawable/                    # الرسومات وأيقونة التطبيق التكيفية
    └── values/strings.xml           # النصوص العربية الكاملة
```

---

## 💻 البناء المحلي (Local Build)

### المتطلبات
- **Android Studio** (إصدار حديث يدعم AGP 9.1+)
- **JDK 21** (أو JDK 17+)
- **Android SDK 36 (minor 1)** (`minSdk = 24`, `targetSdk = 36`)

### الخطوات

1. استنساخ المستودع:
   ```bash
   git clone https://github.com/willakram98-a11y/Hijri-calendar.git
   cd Hijri-calendar
   ```

2. إنشاء ملف `debug.keystore` محلي (مطلوب مرة واحدة فقط لأنه مُستثنى في `.gitignore`):
   ```bash
   keytool -genkeypair -v \
     -keystore debug.keystore \
     -storepass android \
     -alias androiddebugkey \
     -keypass android \
     -keyalg RSA \
     -keysize 2048 \
     -validity 10000 \
     -dname "CN=Android Debug,O=Android,C=US"
   ```

3. تشغيل الاختبارات وبناء ملف Debug APK:
   ```bash
   chmod +x ./gradlew
   ./gradlew :app:testDebugUnitTest
   ./gradlew :app:assembleDebug
   ```
   سيتم حفظ ملف الـ APK في:
   `app/build/outputs/apk/debug/app-debug.apk`

---

## ⚙️ البناء الآلي عبر GitHub Actions

يحتوي المستودع على ملف [`.github/workflows/build.yml`](.github/workflows/build.yml) الذي يقوم تلقائياً بما يلي:

1. **عند كل Push أو Pull Request على فرع `main` (أو تشغيل يدوي):**
   - إعداد JDK 21 وGradle 9.3.1 مع تفعيل التخزين المؤقت.
   - إنشاء `debug.keystore` تلقائياً داخل بيئة البناء.
   - تشغيل اختبارات الوحدة (`:app:testDebugUnitTest`).
   - بناء ملف **Debug APK** ورفعه ضمن الـ Artifacts باسم `hilal-calendar-debug-apk` لمدة 30 يوماً.

2. **بناء نسخة Release موقّعة (APK & AAB) اختيارياً:**
   - تُشغَّل عند دفع وسم إصدار مثل `v1.0.0` أو عبر التشغيل اليدوي (`Run workflow`) مع تفعيل خيار `build_release`.
   - لتفعيل التوقيع ونشر GitHub Release تلقائياً، أضف الأسرار التالية في **Settings → Secrets and variables → Actions**:
     - `KEYSTORE_BASE64`: ناتج الأمر `base64 -w 0 my-upload-key.jks` (يجب أن يكون اسم المفتاح `keyAlias` هو `upload`).
     - `STORE_PASSWORD`: كلمة مرور ملف الـ Keystore.
     - `KEY_PASSWORD`: كلمة مرور المفتاح `upload`.

</div>
