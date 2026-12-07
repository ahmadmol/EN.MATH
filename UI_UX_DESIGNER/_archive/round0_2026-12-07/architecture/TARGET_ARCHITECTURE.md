# البنية المستهدفة

أول شريحة تعليمية تفصل فهرس المرجع وحارس الإتاحة ومشغّل النشاط وسجل المحاولة. يوضع الفصل داخل `:app` قبل استخراج وحدات Gradle مستقلة.

```mermaid
flowchart LR
  UI[Compose screens] --> VM[UI state and events]
  VM --> UC[Use cases and scoped policies]
  UC --> API[Domain repository interfaces]
  LC[Application composition root] --> IMPL[Android local adapters]
  IMPL -. implements .-> API
  IMPL --> DB[Local records and reward ledger]
  IMPL --> SAF[Android document access]
  UC --> MATH[Deterministic math services]
```

| المسؤولية | العقد وملكية الحالة | خطوة الإدخال |
|---|---|---|
| UI | JourneyUiState وPlayerUiState وToolsUiState مع Error/Empty/Ready/Loading. تُحوّل أحداث المستخدم في ViewModel إلى حالة قابلة للملاحظة | اعتماد tokens V3 وتصغير ENMathApp إلى composition root والتنقل |
| دورة الحياة | StateFlow immutable وviewModelScope وflatMapLatest عند تبديل النطاق. يُحفظ معرّف المسودة في SavedStateHandle وتُقرأ بياناتها من المخزن | تحقق من الجيل عند بدء وعند تثبيت الحدث، وأوقف الأعمال القديمة |
| النطاق | StudentScope وContentAvailability وسياسات الاستحقاق | حارس مجال مستقل عن مسارات Compose يرد بنوع الرفض والإجراء المتاح |
| البيانات | سجلات نسخة وملف ومرحلة، ووظائف تعيد Committed/Replay/Rejected/Retryable | محولات SharedPreferences/SQLite وSAF. تثبيت السلوك الحالي قبل تغيير التنسيق |
| الرياضيات | Grader وCalculator وSolver وGraphSampler حتمية، لها أخطاء وحدود معلنة | محرك إدخال مقيد واختبارات أمثلة، وقياس للرسم والذاكرة خارج مسار التفاعل |
| الانتشار | Offline-first، عقود مصدر محلي | عقد مصدر سحابي مستقبلي مرتبط بنطاق معتمد وموافقة بيانات |

اعتماد constructor injection في composition root أولًا. تستحق وحدة مجال مستقلة عند وجود مستهلك آخر أو تحسن مقاس في البناء. وحدة macrobenchmark تدير الاختبار على APK قابل للقياس.
