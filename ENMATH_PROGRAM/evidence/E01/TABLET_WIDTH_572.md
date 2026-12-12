# B-02 — عرض الرئيسية على اللوحي 572dp بدل 640dp: السبب الجذري

**الاختبار:** `BacStudyAndFailureStateHostTest.bacTabletDark200KeepsReadableWidth`. يعمل على `en-w800dp-h1200dp` بمقياس خط 200%، ويتوقع أن يكون عرض `screen-home` مساويًا لـ 640dp.

## السبب
في `features/student/ModernJourneyHome.kt` تُطبَّق المعدِّلات على قائمة الرئيسية بهذا الترتيب:

```kotlin
LazyColumn(
    Modifier.widthIn(max = StudentExperienceTokens.contentWidth)   // 640dp
        .fillMaxSize()
        .absolutePadding(left = 68.dp)                            // ← هنا
        .testTag("screen-home"), …
```

- الحشوة `absolutePadding(left = 68.dp)` تأتي **بعد** سقف العرض، فيصير عرض العقدة الموسومة 640 − 68 = **572dp**.
- قيمة 68dp محجوزة للكبسولة العائمة `journey-floating-arrows`، وهي سهما الصعود والنزول: 8dp هامشًا + 52dp عرضًا + 8dp فاصلًا.
- لكن الكبسولة مثبّتة في `AbsoluteAlignment.BottomLeft` **للحاوية الكاملة بعرض الشاشة**، لا للقائمة.

## الأثر
- **على الهاتف** (عرض أقل من 640 + 2×68 = 776dp): الحجز صحيح، لأنه يمنع الكبسولة من تغطية بطاقات المسار. **لا عيب على الهواتف.**
- **على اللوحي والشاشات العريضة:** القائمة متمركزة وعرضها 640dp، فتقع الكبسولة خارجها أصلًا. ومع ذلك يقتطع الحجز 68dp من عرض القراءة بلا فائدة، فيصبح المحتوى أضيق، وغير متمركز بصريًا لأنه مزاح يمينًا بمقدار 34dp.
- الحجز «مطلق» (`absolute`)، أي يبقى في اليسار في العربية أيضًا. هذا مقصود لأن الكبسولة نفسها مطلقة، فلا خطأ اتجاه هنا.

## الإصلاح المقترح (سطر واحد، لا يغيّر شيئًا على الهواتف)
يُحجز الهامش فقط حين يتقاطع موضع الكبسولة مع القائمة:

```kotlin
BoxWithConstraints(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    val gutter = if (maxWidth < StudentExperienceTokens.contentWidth + 68.dp * 2) 68.dp else 0.dp
    LazyColumn(Modifier.widthIn(max = …).fillMaxSize().absolutePadding(left = gutter).testTag("screen-home"), …)
```

## القرار
- هذا تعديل في واجهة إنتاجية، والقاعدة تمنع ذلك قبل اعتماد `G-D3`، فلم يُطبَّق في E01.
- الاختبار **لم يُحذف ولم يُعطَّل**. صُنّف «عيبًا حقيقيًا في التخطيط»، وأُحيل إلى I-scripts، أو يُطبَّق الآن إن أذن صاحب المنتج.
- تصميم L1 (`SCR-HOME-*`) لا يستخدم كبسولة عائمة، فالمشكلة تختفي من التصميم الجديد أصلًا.
