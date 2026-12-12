# فحوص الهاتف المعلقة (E01 وE02)

**الحالة:** E01 وE02 مغلقتان بشرط، ولا تُعدّان مغلقتين نهائيًا قبل نجاح كل الفحوص أدناه (قرار صاحب المنتج، 2026-12-09، `DECISIONS.md`).

**تحديث 2026-12-12:** نُفّذت كل الفحوص أدناه على الهاتف. النتائج في `PHONE_RESULTS_2026-12-12.md`: نجحت E01-1 وE01-3 وE02-1 وE02-4 وE02-5. ونجحت E01-2 بقياس يدوي لأن MIUI يحجب بث Macrobenchmark. وجزئية: E01-4 (النص الطويل لم يظهر)، وE02-2 وE02-3 (Room نظيف، وقراءات Composition باقية: 4 و11).

## ما وُجد على الهاتف في 2026-12-09
- الهاتف `ac190123` (Redmi Note 13، `23129RAA4G`، Android 15).
- عليه `com.ahmadmol.enmath.w1qa` بـ versionCode 2، ثُبّت في 2026-12-09 الساعة 11:17 من E01، وفيه بيانات حقيقية لملف واحد.
- أُخذت نسخة احتياطية من هذه البيانات مع بصمات sha256 **خارج Git** (المجلد المؤقت للجلسة). المجلد المؤقت قد يُمسح، فتُنقل النسخة إلى مكان دائم خارج Git قبل أي تثبيت.
- نسخة E02 جاهزة: `app/build/outputs/apk/w1Qa/app-w1Qa.apk` (versionCode 2، وفيها شاشة QA للبيانات). أُعيد بناؤها في 2026-12-10، وبصمتها sha256 `58dab87e33acb2a16db50e06b72eb0953d4aa941aa7a0348c22c3ff093d9331a`. إن تغيّرت الشيفرة بعد ذلك يُعاد البناء: `./gradlew :app:assembleW1Qa`.

## قواعد ثابتة
- `com.ahmadmol.enmath` (التطبيق الأساسي) **لا يُمس أبدًا**. نسخة `debug` تحمل المعرّف نفسه، فلا تُثبَّت على الهاتف.
- التثبيت بـ `adb -s ac190123 install -r <apk>` فقط: لا `-d`، ولا إلغاء تثبيت، ولا `pm clear`. إن فشل بـ `INSTALL_FAILED_USER_RESTRICTED` فخيار «التثبيت عبر USB» في إعدادات المطور بيد صاحب الهاتف.
- لا شيء والهاتف قيد استخدام صاحبه. قبل كل جلسة: `adb -s ac190123 shell dumpsys activity activities | grep mResumedActivity`، ولا نكمل إن كان في المقدمة تطبيق غير EN.MATH.
- البصمات، قبل كل تثبيت وبعده:
  `adb -s ac190123 shell "run-as com.ahmadmol.enmath.w1qa sh -c 'sha256sum shared_prefs/* databases/*'"`
- السجلات ولقطات الشاشة والملفات المصدَّرة فيها بيانات طالب: تبقى خارج Git.
- حيث يوجد أكثر من جهاز: `export ANDROID_SERIAL=ac190123` قبل أوامر Gradle.

## E01 (BACKLOG B-14)
تُنفَّذ E01-3 وE01-4 **قبل** ترقية w1Qa، لأن الهاتف عليه نسخة E01 الآن.

**E01-1 جمع Baseline Profile** (على `com.ahmadmol.enmath.benchmark` فقط):
`./gradlew :macrobenchmark:connectedBenchmarkAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.ahmadmol.enmath.macrobenchmark.BaselineProfileGenerator -Pandroid.injected.androidTest.leaveApksInstalledAfterRun=true`
النجاح: ملف `*-baseline-prof.txt` غير فارغ في `macrobenchmark/build/outputs/connected_android_test_additional_output/`، فيه قواعد `Lcom/ahmadmol/enmath/`. يُنسخ إلى `app/src/main/baseline-prof.txt`.

**E01-2 البدء البارد قبل وبعد** (بعد E01-1 وإعادة البناء):
الأمر نفسه مع `class=com.ahmadmol.enmath.macrobenchmark.StartupBenchmark`.
النجاح: الاختباران ينجحان. وسيط `coldStartup` (مع الملف) لا يزيد على وسيط `coldStartupNoProfile`، وكلاهما ≤ 1.2 ث (ARCHITECTURE_PLAN §9). تُسجَّل الأرقام في `E01/`.

**E01-3 رحلة J08 مع StrictMode** (نسخة E01):
1. إن كان على الهاتف ملف واحد، أنشئ ملف اختبار تاسع باسم «QA اختبار». لا يُستخدم الملف الحقيقي في أي تمرين.
2. `adb -s ac190123 logcat -c`، ثم بدّل بين الملفين أثناء جلسة (تمرين مفتوح ← تبديل الملف ← رجوع).
3. `adb -s ac190123 logcat -d -s StrictMode` إلى ملف خارج Git.

النجاح: لا انهيار. تُعدّ المخالفات وتُجمَّع كجدول `E01/STRICTMODE.md`. هذه قراءة «قبل» لـ E02-2.

**E01-4 نص تقدّم التاسع عند 200%:**
1. سجّل الحجم الحالي: `adb -s ac190123 shell settings get system font_scale`.
2. اجعله 200% من إعدادات العرض (بإذن صاحب الهاتف)، وأعده كما كان بعد الفحص.
3. على ملف الاختبار: شاشة التقدّم، قسم «طبيعة الأعداد» (`Grade9NatureEvidenceSection`). لقطة: `adb -s ac190123 exec-out screencap -p > <خارج Git>.png`.

النجاح: نص التقدّم ظاهر كاملًا بالعربية، ملتفّ على أسطر، بلا قصّ ولا نقاط حذف. النتيجة تحل محل `@Ignore` في `BacStudyAndFailureStateHostTest.g9ProgressCopyWrapsCompletelyAt200Percent`، فيُحدَّث سبب التجاهل ليشير إليها.

## E02
**E02-1 رحلة J09: الترقية فوق التثبيت** (مسموحة بقرار `E02-1`):
1. البصمات «قبل».
2. `adb -s ac190123 install -r app/build/outputs/apk/w1Qa/app-w1Qa.apk`.
3. `adb -s ac190123 logcat -c` ثم `adb -s ac190123 shell am start -n com.ahmadmol.enmath.w1qa/com.ahmadmol.enmath.MainActivity`.
4. في التطبيق: الملف النشط نفسه، والأسماء، والتقدّم، والخطة، والتركيز، ورصيد الجواهر.
5. `adb -s ac190123 logcat -d -s ENMath.Data`، ثم `adb -s ac190123 logcat -d -b crash`.
6. البصمات «بعد».

النجاح: لا فقد، ولا شاشة «تعذّر القراءة»، ولا «Legacy import failed» ولا «Room unavailable»، وسجل الانهيار فارغ. البصمات مطابقة لكل ملف لم يُستخدم بعد الترقية، و`databases/enmath.db` صار موجودًا. شاشة QA (E02-5) تعرض الملفات نفسها.

**E02-2 رحلة J08 مع StrictMode وRoom:** خطوات E01-3 نفسها على نسخة E02.
النجاح: لا مخالفة على الـ Main في مكدسها `androidx.room3` أو `androidx.datastore` أو `com.ahmadmol.enmath.core.data.store`. مخالفات `commit()` القديمة (الصفوف 1–3 في `E01/STRICTMODE.md`) مسموحة بقرار `E02-2`، وتُعدّ فقط. الصف 4 (قراءات داخل Composition) قريب من الصفر. المقارنة مع E01-3.

**E02-3 إعادة قياس J01:** ملف تاسع جديد داخل التثبيت الحالي (مسح البيانات ممنوع)، ثم الرفيق، ثم الرئيسية، ثم أول خطوة تمرين. قبلها `logcat -c`، وبعدها `logcat -d -s StrictMode`.
النجاح: كمعيار E02-2، والعدد الكلي يُقارن بالـ 69 في `E01/STRICTMODE.md`. ليس تثبيتًا جديدًا، فشاشات التشغيل الأول لا تظهر.

**E02-4 نسخة R8 المصغّرة تفتح Room 3:** Release الحقيقية تحمل معرّف التطبيق الأساسي، فلا تُثبَّت. البديل نسخة `benchmark`: R8 مع تقليص الموارد، والمعرّف `com.ahmadmol.enmath.benchmark` المثبّت أصلًا منذ S00.
1. `./gradlew :app:assembleBenchmark`، ثم `adb -s ac190123 install -r app/build/outputs/apk/benchmark/app-benchmark.apk`.
2. `adb -s ac190123 logcat -c`، ثم `adb -s ac190123 shell am start -W -n com.ahmadmol.enmath.benchmark/com.ahmadmol.enmath.MainActivity`.
3. أنشئ ملفًا وأكمل خطوة تمرين، ثم `adb -s ac190123 shell am force-stop com.ahmadmol.enmath.benchmark` وافتحه ثانية.
4. `adb -s ac190123 logcat -d -s ENMath.Data`، و`adb -s ac190123 logcat -d -b crash`.

النجاح: لا «Room unavailable» ولا «Legacy import failed» ولا انهيار، والملف باقٍ بعد إعادة التشغيل. **حدّ الفحص:** `benchmark` لا يغيّر أسماء الأصناف (`-dontobfuscate`). فحص Release مع تغيير الأسماء يحتاج نوع بناء بمعرّف مستقل، وهذا قرار لصاحب المنتج.

**E02-5 التصدير والاستيراد والحذف في شاشة QA** (بعد E02-1. لا تُحذف بيانات الملف الحقيقي أبدًا):
`adb -s ac190123 shell am start -n com.ahmadmol.enmath.w1qa/com.ahmadmol.enmath.qa.QaProfileDataActivity`
1. البصمات «قبل»، وصدّر الملف الحقيقي (قراءة فقط) إلى `Download`.
2. صدّر ملف الاختبار ثم استورده: يظهر ملف جديد بمعرّف آخر، غير نشط، وبلا جواهر.
3. احذف النسخة المستوردة. النافذة الأولى تعرض الملخص (أحداث، مهام، ملفات، جواهر). الثانية ترفض اسمًا خاطئًا وتقبل الاسم الحرفي. بعدها احذف ملفات الاختبار بالطريقة نفسها، وللملف النشط إقرار إضافي.
4. البصمات «بعد»، وصدّر الملف الحقيقي ثانية. تُسحب الملفات المصدَّرة بـ `adb pull` إلى مكان خارج Git وتُقارن هناك.
5. `adb -s ac190123 logcat -d -s ENMATH_QA_DATA`.

النجاح: ملفات الملف الحقيقي و`enmath_demo.xml` بالبصمة نفسها. `enmath_local_identities_v1.xml` يفقد مدخلات الملفات المحذوفة فقط. التصديران للملف الحقيقي متطابقان إلا `exportedAt`، ورصيد جواهره لم يتغير. السجل يُظهر كل خطوة، ولا انهيار.
