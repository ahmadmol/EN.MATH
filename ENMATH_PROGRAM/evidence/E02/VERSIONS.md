# E02 — المكتبات المضافة (R-ENG-08، D-006)

**تاريخ التحقق:** 2026-12-09، من ملفات `maven-metadata.xml` وتواريخ نشر ملفات POM على `dl.google.com` و`repo1.maven.org`. استُبعدت `alpha` و`beta` و`rc`.

**D-006:** نُفّذ الخيار (أ) المعتمد في `G-ARCH`: Room 3 + DataStore، والجواهر خلف Adapter. Room 3 مستقر منذ 3.0.0 (1 تموز 2026)، و3.0.3 صدر في 9 أيلول 2026. خط 3.1 ما زال alpha. البديل (ب) Room 2.8.5 لم يكن ضروريًا، لأن Room 3 عمل مع KSP2 وAGP 8.13.2 وKotlin 2.3.21 وR8 دون مشاكل.

| المكتبة | الإصدار | أحدث مستقر | لماذا هذا الإصدار | الرخصة | أين |
|---|---|---|---|---|---|
| `androidx.room3:room3-runtime` + `room3-compiler` (KSP) + إضافة Gradle `androidx.room3` | **3.0.3** | 3.0.3 | آخر إصدار مستقر. واجهة coroutines أصلية، و`SQLiteDriver`، و`MigrationTestHelper` يقرأ المخطط المصدَّر | Apache-2.0 | `:core:data` |
| `androidx.room3:room3-testing` | 3.0.3 | 3.0.3 | اختبار المخطط والترحيل | Apache-2.0 | اختبارات `:core:data` |
| KSP (`com.google.devtools.ksp`) | **2.3.13** | 2.3.15 | Room 3 يدعم KSP2 فقط. 2.3.13 عمره أكثر من شهر. الإصداران الأحدث صدرا في تشرين الثاني، ويمكن الترقية إليهما بعد أن ينضجا | Apache-2.0 | أداة بناء فقط |
| `androidx.datastore:datastore-preferences` | **1.2.1** | 1.3.0 | 1.3.0 صدر في 21 تشرين الأول 2026. 1.2.1 مستقر منذ آذار، ويكفي لإعدادات المفتاح والقيمة | Apache-2.0 | `:core:data` |
| `org.jetbrains.kotlinx:kotlinx-coroutines-core/android` | **1.11.0** | 1.11.0 | Room 3 وDataStore يعتمدان عليه أصلًا. صار تبعية صريحة لـ `:core:model` (واجهات `Flow` و`suspend`) | Apache-2.0 | `:core:model`، `:core:data` |
| `kotlinx-coroutines-test` | 1.11.0 | 1.11.0 | اختبارات | Apache-2.0 | اختبارات فقط |

**التبعيات المتعدية الجديدة في الـ APK:** `androidx.sqlite` 2.7.1 (sqlite و sqlite-framework و sqlite-async) و`okio` 3.9.1 (عبر DataStore). كلها Apache-2.0.

## الحجم

| | E01 | E02 |
|---|---:|---:|
| Release (غير موقّع، R8 مع تقليص الموارد) | 8,960,124 بايت | **9,185,890 بايت (+225,766، +2.5%)** |

- **الزيادة** هي Room 3 وsqlite-async وDataStore وokio، وطبقة `:core:data`. الحجم أعلى من خط أساس S00 (9,121,868) بـ 0.7%. لا يمكن خفضها دون التخلي عن D-006.
- **R8:** `assembleRelease` و`lintRelease` نجحا. قواعد keep تأتي من المكتبات نفسها، ولم أضف قواعد. **لم يُشغَّل الـ APK المصغّر على جهاز** (التثبيت محجوب). فتح Room داخل نسخة R8 بند مفتوح للهاتف.
- **`ciCheck`:** نجح في 11 دقيقة و47 ثانية، من دون ذاكرة بناء دافئة لوحدة `:core:data` الجديدة. نُفّذ 2,357 اختبارًا في كل المتغيرات، بلا أي فشل. 10 متخطاة، وهي نفسها المتخطاة في E01. 0 خطأ Lint، وktlint نظيف.
