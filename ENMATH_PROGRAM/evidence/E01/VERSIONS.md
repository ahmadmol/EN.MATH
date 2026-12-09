# E01 — قرارات الإصدارات (AC-E01-01)

**تاريخ التحقق:** 2026-12-07. **الطريقة:**
- أحدث الإصدارات المستقرة قُرئت من ملفات `maven-metadata.xml` الرسمية ومن `services.gradle.org/versions/all`، بعد استبعاد `alpha` و`beta` و`rc` و`dev` و`M`. السكربت المستخدم مذكور في `COMMANDS.md`.
- حدود التوافق قُرئت من جداول التوافق الرسمية، ومن ملف `aar-metadata.properties` داخل كل مكتبة (`minCompileSdk` و`minAndroidGradlePluginVersion`).

## 1. القرار: آخر خط مستقر من AGP 8، لا AGP 9

| المكوّن | قبل (S00) | بعد (E01) | أحدث مستقر عمومًا | سبب الاختيار | المصدر |
|---|---|---|---|---|---|
| Gradle | 8.11.1 | **8.14.8** | 9.9.3 | آخر 8.x. وثائق 8.14.8 تقول إنه مُختبَر مع AGP من 7.3 إلى 8.13 | https://services.gradle.org/versions/all ، https://docs.gradle.org/8.14.8/userguide/compatibility.html |
| AGP | 8.9.2 | **8.13.2** | 9.5.3 | آخر 8.x. أدنى Gradle له 8.13، وأعلى API يدعمه 36.1 | https://developer.android.com/build/releases/about-agp ، https://developer.android.com/build/releases/agp-8-13-0-release-notes ، https://dl.google.com/dl/android/maven2/com/android/tools/build/gradle/maven-metadata.xml |
| Kotlin (KGP وإضافة Compose) | 2.1.20 | **2.3.21** | 2.5.0 (صدر 2026-12-02) | جدول KGP 2.3.20–2.3.21: Gradle من 7.6.3 إلى 9.3.0، وAGP من 8.2.2 إلى 9.0.0. جدول R8: Kotlin 2.3 يحتاج R8 8.13.19، وهو المضمَّن في AGP 8.13.2. أما Kotlin 2.4 فيحتاج R8 9.1.29 غير الموجود في AGP 8.13، وKotlin 2.5 غير مذكور في الجدول | https://kotlinlang.org/docs/gradle-configure-project.html ، https://developer.android.com/build/kotlin-support ، https://repo1.maven.org/maven2/org/jetbrains/kotlin/kotlin-gradle-plugin/maven-metadata.xml |
| compileSdk / targetSdk | 35 / 35 | **36 / 36** | 37.1 | سياسة Google Play: التحديثات منذ 31 آب 2026 يجب أن تستهدف API 36، وانتهت مهلة التمديد في 1 تشرين الثاني 2026. AGP 8.13 يدعم حتى 36.1 | https://developer.android.com/google/play/requirements/target-sdk |
| minSdk | 24 | **24** (دون تغيير، `D-016`) | — | لا مكتبة مختارة تطلب أعلى من 24. Robolectric 4.18 جعل حده الأدنى 24 | Robolectric release notes |
| Compose BOM | 2025.04.01 | **2026.06.01** (ui 1.11.4، material3 1.4.0) | 2026.12.00 (ui 1.13.1، material3 1.5.0) | أحدث BOM تكتفي مكتباته بـ compileSdk 35 وAGP 8.6. من BOM 2026.08.00 فصاعدًا تتطلب ui 1.12+ compileSdk 37 وAGP 9.1 | https://dl.google.com/dl/android/maven2/androidx/compose/compose-bom/maven-metadata.xml ، https://developer.android.com/jetpack/androidx/releases/compose-ui |
| activity-compose | 1.10.1 | **1.13.0** | 1.13.0 | يتطلب compileSdk 36 وAGP 8.9.1 | maven-metadata + aar-metadata |
| navigation-compose | 2.8.9 | **2.9.8** | 2.10.2 | 2.10 يتطلب compileSdk 37 وAGP 9.1 | maven-metadata + aar-metadata |
| lifecycle (viewmodel/runtime-compose) | 2.8.7 | **2.10.0** | 2.11.1 | 2.11 يتطلب compileSdk 37 وAGP 9.1 | maven-metadata + aar-metadata |
| Robolectric | 4.14.1 | **4.18.1** | 4.18.1 | يدعم SDK 36 (منذ 4.16، مع JDK 21) | https://github.com/robolectric/robolectric/releases |
| Roborazzi (مكتبة وإضافة `io.github.takahirom.roborazzi`) | — | **1.81.0** | 1.81.0 | بناء Roborazzi نفسه يستخدم AGP 8.13.2 وKotlin 2.3.21 وRobolectric 4.18.1، وهي التركيبة المختارة هنا بالضبط | https://github.com/takahirom/roborazzi/releases ، https://repo1.maven.org/maven2/io/github/takahirom/roborazzi/roborazzi/maven-metadata.xml |
| benchmark-macro-junit4 | 1.3.4 | **1.5.0** | 1.5.0 | — | https://developer.android.com/jetpack/androidx/releases/benchmark |
| androidx.baselineprofile (إضافة) | — | **غير مستخدمة** | 1.5.0 | AGP يضمّن `src/main/baseline-prof.txt` مباشرة، ويثبّته profileinstaller. يُنسخ الملف من مخرجات المولّد يدويًا، فلا حاجة للإضافة | — |
| profileinstaller | — | **1.4.1** | 1.4.1 | — | maven-metadata |
| androidx.test (ext-junit / runner / uiautomator) | 1.2.1 / 1.6.2 / — | **1.3.0 / 1.7.0 / 2.4.1** | نفسها | — | maven-metadata |
| junit | 4.13.2 | 4.13.2 | 4.13.2 | — | maven-metadata |
| JDK للبناء | JBR 21.0.11 | JBR 21.0.11 | — | مستهدف البايت كود يبقى Java 17 | — |

**الرخص:** Robolectric بـ MIT، وRoborazzi بـ Apache-2.0، ومكتبات androidx بـ Apache-2.0. كلها مقبولة وفق `R-ENG-08`. المكتبات الجديدة الوحيدة هي أدوات اختبار وقياس، وprofileinstaller المضمّن في التطبيق (Apache-2.0، بحجم بضعة KB).

## 2. لماذا لم ننتقل إلى AGP 9 وGradle 9 (استثناء موثق من ARCHITECTURE_PLAN §12)

ARCHITECTURE_PLAN §12 يستهدف AGP 9.5 وGradle 9.6 وKotlin 2.5. التحقق وقت التنفيذ أظهر ما يلي:
1. **Kotlin 2.5.0 عمره خمسة أيام،** وأقصى ما اختُبر معه رسميًا هو AGP 9.4.1 وGradle 9.8.1. أي إن AGP 9.5.x وGradle 9.9.x أحدث من الحد المختبر.
2. **AGP 9 يفرض ترحيلات واسعة دفعة واحدة:**
   - Kotlin المدمج، وإزالة `org.jetbrains.kotlin.android`.
   - DSL الجديد، وفقدان `CommonExtension` لمعاملات النوع، وهذا يكسر build-logic.
   - `onlyEnableUnitTestForTheTestedBuildType=true`، فتختفي اختبارات `testReleaseUnitTest` التي نستخدمها لاختبار Release (`hostQaRelease`).
   - تقييد R8 الكامل لقواعد keep، وصفوف R غير ثابتة.
   - Roborazzi على AGP 9 مدعوم، لكن بناءه هو نفسه ما زال على 8.13.2، وطلب الترقية عنده مفتوح.
3. **أحدث مكتبات Jetpack** (Compose 1.12+، وlifecycle 2.11، وnavigation 2.10) تتطلب compileSdk 37 وAGP 9.1+. هذا يعني أن قفزة Compose الكبيرة لا تنفصل عن قفزة AGP 9.
4. **صاحب المنتج يفضّل الاستقرار على الجِدّة.** AGP 8.13 ما زال مدعومًا في Android Studio الحالي.

**الخطة:** ترقية AGP 9 وKotlin 2.5 وBOM 2026.12 وcompileSdk 37 في خطوة مستقلة لاحقة، عندما يصبح Kotlin 2.5 مختبرًا مع AGP 9.5، وعندما تنتقل Roborazzi إليه. البند مسجل في `BACKLOG.md` (B-12). **الخطر:** AGP 8.13 يتوقف عند API 36.1، فعندما ترفع Play الحد إلى 37 تصبح هذه الترقية إلزامية.

## 3. ما لم يُرقَّ عمدًا
- **Navigation 3** (`AD-05`): ليس ترقية أدوات. الانتقال إليه يغيّر بنية التنقل، فهو عمل I-scripts أو E-script مستقل، ويحتاج AGP 9 لأحدث إصداراته.
- **material-icons-extended:** يبقى من BOM. مكتبة كبيرة لكنها تُقلَّص بـ R8، واستبدالها عمل واجهات.
- **`g9Render`** (إضافة screenshot-test من Google بإصدار `0.0.1-alpha16`): مسار اختياري قديم لا يدخل البناء العادي. لم يُرقَّ، وRoborazzi يحل محله في `test`. حذفه قرار مؤجل (BACKLOG).

## حجم APK ونقطة التحقق (`ciCheck`)

| | S00 | E01 |
|---|---:|---:|
| Release (غير موقّع، R8 مع تقليص الموارد) | 9,121,868 بايت | **8,960,124 بايت (−1.8%)** |

- **الصافي:** الترقيات أضافت نحو 970 KB، والحذف الآمن في `DELETED.md` (KaTeX و40 صورة) أزال نحو 1.85 MB قبل الضغط. لذلك صار الحجم أصغر من خط أساس S00، فلا انحدار.
- **`ciCheck`:** نجح في 6 دقائق و8 ثوانٍ. نُفّذت 1718 اختبار JVM وDebug، و555 اختبار Release، بلا أي فشل.
- **التخطي:** 8 اختبارات Debug و2 Release متخطاة عمدًا. هي المولّدات و`@Ignore` الموثّقة في `TABLET_WIDTH_572.md`.
- **Lint وktlint:** 0 خطأ Lint، وktlint نظيف.
