# استراتيجية الاختبار

| طبقة | نطاق الحالات | الدليل |
|---|---|---|
| JVM | التكافؤ، المجال، مفاتيح الأوامر، حالة المحاولة والوقت | أمثلة وخصائص حتمية تشمل overflow ومقامًا صفرًا |
| مخزن | ملكية وترقية JSON/SQLite وSAF | حقن توقف وإعادة تشغيل والتأكد من المالك ومنع تكرار المكافأة |
| Robolectric/Navigation | حفظ ورفض تخزين، روابط عبر المراحل، Debug وRelease | حالة إيجابية وسلبية لكل حارس، فحص أصول الإصدار |
| هاتف USB | لمس وTalkBack وIME وBack وتكبير الخط وRTL/LTR ودوران | لقطات تحمل الجهاز والبناء والنتيجة |
| Benchmark | startup، المسار الطويل، الرسم، الذاكرة وAPK | 10 تشغيلات على الأقل لكل مقياس وmedian وp90 ونسبة الإطارات خارج الموعد |

ميزانية مؤقتة بعد قياس الأساس: p90 لزمن الفتح وstartup في حدود +10% عند نفس الجهاز والظروف، ولا يزيد معدل الإطارات خارج الموعد بأكثر من نقطتين مئويتين. قِس زمن استجابة الإدخال والذاكرة والحجم وأثبت شكل التراجع قبل تحديد ميزانية نشرها. لا يُنسب الرندر أو فحص المصدر إلى قياس أداء Android.

```powershell
.\gradlew.bat :app:testDebugUnitTest :app:testReleaseUnitTest :app:lintDebug :app:lintRelease :app:assembleDebug :app:assembleRelease
.\gradlew.bat :app:testDebugUnitTest :app:testReleaseUnitTest -PnatureHostQa=true
python -m unittest discover -s tools -p 'test_*.py' -v
adb devices -l
```

إجراءات Given/When/Then في [المصفوفة](../qa/SCENARIOS.csv). PASS يتطلب تنفيذ أسلوب الاختبار الملائم.
