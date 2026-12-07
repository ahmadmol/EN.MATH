# تسليم SCRIPT 01

تضم الحزمة 162 معرّفًا للشاشات والحالات و1049 صورة PNG في manifests المستويات، بالإضافة إلى 9 بدائل و11 مقتطفًا تاريخيًا مع وسم المصدر. عولج نطاق تطوير العروض وفق حراس النسخة الحالية، وأضيفت حالات التصميم المستقبلية مع وسمها. للتدقيق البرمجي 90 تسجيل وجهة و515 موضع تحكم مرشحًا مستخرجًا من الشيفرة، بما في ذلك استدعاءات الأغلفة والأجزاء القديمة. رُبطت كل وجهة مسجلة أو حلقة بصف شاشة أو استثناء. [جرد الوجهات](../audit/ROUTE_REGISTRATIONS.csv)

| تسليم | الفتح |
|---|---|
| المعرض المحلي المقارن | [مقارنة V1 وV2 وV3](../comparisons/index.html) |
| المستوى الأول | [المعرض](../level_01_current_ui_refinement/gallery/index.html) · [V1](../level_01_current_ui_refinement/design-system/V1.md) |
| المستوى الثاني | [المعرض](../level_02_research_driven_redesign/gallery/index.html) · [V2](../level_02_research_driven_redesign/design-system/V2.md) · [البدائل](../comparisons/alternatives/index.html) |
| المستوى الثالث | [المعرض](../level_03_premium_educational_experience/gallery/index.html) · [V3](../level_03_premium_educational_experience/design-system/V3.md) |
| تحويل التصميم إلى Compose | [المواصفات](../comparisons/INTERACTIONS.md) · [التتبع](../TRACEABILITY_MATRIX.csv) · [خطة الهندسة](../architecture/TARGET_ARCHITECTURE.md) |
| نتائج الفحص | [البوابات](../qa/GATES.md) · [أدلة الفحص](../qa/visual-verification.json) · [خط الأساس](../audit/BASELINE.md) |

**القرار المقترح للمالك** اعتماد V3 وإبقاء تطبيق Android Native مع فصل المجال واختبار الترقية تدريجيًا. حاسبة bounded وأوضاع التحدي والامتحانات توسعات مقترحة. تبقى إتاحة محتوى Release وفق نشر مستقل بعد مراجعة الحقوق والرياضيات. تبقى الحسابات السحابية وOCR وAI العام خارج النطاق المعتمد في هذه المرحلة. [المعمارية](../architecture/ADR_NATIVE_VS_KMP.md) · [قرارات الميزات](../research/FEATURE_DECISIONS.md)

تشمل حدود التحقق الحالي الحاجة إلى مراجعة تربوية مستقلة وQA بصري أصلي واختبار ترقية Android. حالة جهاز USB موثقة في [خط الأساس](../audit/BASELINE.md). يبدأ تعديل التطبيق بعد قبول المالك للاتجاه النهائي وفق بوابة المرجع. الأرشيف في `D:/ENMATH/delivery/ENMATH_UI_UX_LEVELS_01_03.zip`. بعد فك الضغط، افتح `UI_UX_DESIGNER/comparisons/index.html` مباشرة دون إنترنت.

نجح بناء وLint النسختين واختبار 491 حالة وحدة لكل نسخة. وأظهر Robolectric فشل 12 من 544 تنفيذًا في Debug مع نجاح 493 تنفيذًا في Release. تشمل الحالات الفاشلة التمرير، دلالات النص، وجهة الأدوات، وحالة نتيجة التدريب. هذه مدخلات تحقق للسكريبت التالي. [سجل المضيف](../qa/baseline-host-qa-online.log) · [الحالات التفصيلية](../qa/BASELINE_HOST_FAILURES.csv)
