const mount = document.querySelector('#prototype')
const escapeText = text => String(text ?? '').replace(/[&<>"']/g, c =>
  ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' })[c])

function renderScreen(s, config) {
  const { level, language, theme, profile = 'phone', alternative = false } = config
  const ar = language === 'ar'
  const bac = s.id.startsWith('BAC-')
  const t = (a, e) => escapeText(ar ? a : e)
  const title = t(s.ar, s.en)
  const desc = t(s.descAr, s.descEn)
  let action = t(s.actionAr, s.actionEn)
  const stage = bac ? t('البكالوريا العلمية', 'Scientific baccalaureate') : t('الصف التاسع', 'Grade 9')
  const rtl = ar ? '‹' : '›'
  const g = icon => '<span class="glyph" aria-hidden="true">' + icon + '</span>'
  const h = (name = title, detail = desc) => '<header class="heading"><h1>' + name + '</h1><p>' + detail + '</p></header>'
  const stack = html => '<div class="stack">' + html + '</div>'
  const section = (name, html) => '<section class="section stack"><h2>' + name + '</h2>' + html + '</section>'
  const box = (html, extra = '') => '<div class="surface ' + extra + '">' + html + '</div>'
  const button = (label, cls = '', attrs = '') => '<button class="button ' + cls + '" ' + attrs + '>' + label + '</button>'
  const chip = (label, selected = false) => '<button class="chip ' + (selected ? 'active' : '') + '" aria-pressed="' + selected + '">' + label + '</button>'
  const row = (name, sub = '', icon = '›') => '<button class="row">' + g(icon) + '<span><b>' + name + '</b>' +
    (sub ? '<small>' + (/^[0-9x].*=/.test(sub)?'<bdi dir="ltr">'+sub+'</bdi>':sub) + '</small>' : '') + '</span><span class="chev" aria-hidden="true">' + rtl + '</span></button>'
  const rows = entries => stack(entries.map(([a, e, subA, subE, icon]) => row(t(a, e), t(subA, subE), icon)).join(''))
  const tile = (a, e, da, de, icon) => '<button class="tile">' + g(icon) + '<strong>' + t(a, e) + '</strong><small>' + t(da, de) + '</small></button>'
  const notice = (head, detail, cls = '', icon = 'i') =>
    '<div class="notice ' + cls + '">' + g(icon) + '<div><strong>' + head + '</strong>' + (detail ? '<p>' + detail + '</p>' : '') + '</div></div>'
  const grid = (html, cols = 2) => '<div class="grid' + cols + '">' + html + '</div>'
  const math = (expr, large = false) => '<div class="math expression ' + (large ? 'large' : '') + '" dir="ltr"><span>' + expr + '</span></div>'
  const fraction = (n, d) => '<span class="fraction"><span>' + n + '</span><span>' + d + '</span></span>'
  const canvas = (figure, name, extra = '') => '<canvas class="draw ' + extra + '" data-figure="' + figure + '" role="img" aria-label="' + name + '"></canvas>'
  const field = (label, value, mathDir = false) => '<label class="field">' + label + '<input class="text-input" ' +
      (mathDir ? 'dir="ltr" inputmode="decimal" ' : '') + 'value="' + escapeText(value) + '"></label>'
  const steps = (n, max = 5) => '<div class="steps" role="progressbar" aria-valuenow="' + n +
    '" aria-valuemin="0" aria-valuemax="' + max + '" aria-label="' + t('خطوات النشاط','Activity steps') + '">' +
    Array.from({length:max},(_,i) => '<span class="' + (i<n ? 'hit' : '') + '"></span>').join('') + '</div>'
  const stat = (number, name) => '<div class="stat"><strong dir="ltr">' + number + '</strong><p>' + name + '</p></div>'
  const choices = (values, selected = -1, numeric = true) => stack(values.map((v, i) =>
    '<button class="choice ' + (i === selected ? 'selected' : '') + '" aria-pressed="' + (i === selected) + '">' +
    '<span class="mark" aria-hidden="true">' + (i === selected ? '✓' : i + 1) + '</span><span class="' +
    (numeric ? 'math' : '') + '">' + v + '</span></button>').join(''))
  const unitRows = bac ? [
    ['تذكرة بالمتتاليات، والإثبات بالتدريج', 'Sequences and proof by induction', 'الكتاب الأول', 'Book 1', 'Σ'],
    ['التوابع: النهايات والاستمرار', 'Functions: limits and continuity', 'الكتاب الأول', 'Book 1', '↗'],
    ['التوابع: الاشتقاق', 'Functions: derivatives', 'الكتاب الأول', 'Book 1', '∂'],
    ['نهاية متتالية', 'Limits of a sequence', 'الكتاب الأول', 'Book 1', '∞'],
    ['التابع اللوغاريتمي النيبري', 'Natural logarithms', 'الكتاب الأول', 'Book 1', 'ƒ'],
    ['التابع الأسي', 'The exponential function', 'الكتاب الأول', 'Book 1', 'ƒ'],
    ['التكامل والتوابع الأصلية', 'Integration and antiderivatives', 'الكتاب الأول', 'Book 1', '∫']
  ] : [
    ['الأعداد والكسور', 'Numbers and fractions', 'الجبر', 'Algebra', '∑'],
    ['قوى الأعداد العادية - الحساب بالرموز', 'Powers of rational numbers and symbolic arithmetic', 'الجبر', 'Algebra', 'x'],
    ['معادلات ومتراجحات', 'Equations and inequalities', 'الجبر', 'Algebra', '≈'],
    ['جمل المعادلات', 'Systems of equations', 'الجبر', 'Algebra', 'x'],
    ['التابع', 'Functions', 'الجبر', 'Algebra', 'ƒ'],
    ['مبادئ الاحتمال والإحصاء', 'Probability and statistics', 'الجبر', 'Algebra', '○']
  ]
  const isDebug = ['debug','internal'].includes(s.scope)
  const availability = s.scope === 'content' || s.scope === 'proposed'
  const flag = isDebug ? t('عرض داخلي', 'Internal preview') : availability ?
    t('تصوّر تصميمي', 'Design concept') : ''
  const docked = ['path','index','tools','plan','account','wallet','stats'].includes(s.family) && !s.id.startsWith('TCH-')
  const inPlayer = ['question','lesson','exam','game','feedback'].includes(s.family)
  let content = ''
  let before = ''
  let cancel = ''
  const panels = {
    stage: [['الصف التاسع','Grade 9','الجبر والهندسة','Algebra and geometry','△'],
      ['البكالوريا العلمية','Scientific baccalaureate','كتابان في الرياضيات','Two mathematics books','∫']],
    identity: [['ملف التاسع','Grade 9 profile','ملف على هذا الجهاز','Saved on this device','△'],
      ['ملف البكالوريا','Baccalaureate profile','ملف على هذا الجهاز','Saved on this device','∫'],
      ['إنشاء ملف','Create profile','ملف مستقل لمرحلتك','A separate file for your stage','+'],
      ['الدخول كزائر','Continue as guest','ملف زائر مستقل','A separate guest profile','→']],
    tools: [['محلّل المسائل','Problem solver','خطوات للأمثلة المدعومة','Steps for supported examples','x'],
      ['مختبر الرسم','Graph lab','استكشف الدوال المدعومة','Explore supported functions','↗'],
      ['جلسة تركيز','Focus session','مؤقت للدراسة','A study timer','◷'],
      ['المكتبة','Library','المفضلة والمستندات','Bookmarks and documents','▤']],
    account: [['الرفيق','Companion','تغيير الرفيق','Change companion','◇'],
      ['الإعدادات','Settings','اللغة والمظهر','Language and theme','⚙'],
      ['تبديل الملف','Switch profile','ملف محلي أو زائر','Local or guest profile','⇄'],
      ['المساعدة','Help','استخدام التطبيق','Using EN.MATH','?']],
    settings: [['اللغة','Language','العربية','Arabic','文'],['المظهر','Theme','حسب النظام','System setting','◐'],
      ['خصوصية الدراسة','Study privacy','بيانات الجهاز','On-device records','◇'],['المساعدة','Help','المنهج والأدوات','Curriculum and tools','?']],
  }
  const listByState = {
    laws:[['اختزال الكسور','Reducing fractions','قانون ومثال','Rule and example','÷'],['القاسم المشترك الأكبر','Greatest common divisor','طريقة إقليدس','Euclidean method','∑']],
    saved:[['طبيعة الأعداد','Types of numbers','جبر التاسع','Grade 9 algebra','◇'],['خطة المراجعة','Review plan','رابط محفوظ','Saved link','▤']],
    demo:[['مفهوم النهاية','Understanding limits','درس عرض','Demo lesson','↗'],['نهايات عند اللانهاية','Limits at infinity','درس عرض','Demo lesson','∞']],
    difficulty:[['سهل','Introductory','تعرّف إلى الفكرة','Recognize the concept','○'],['متوسط','Intermediate','طبّق قاعدة','Apply a rule','◧'],['متقدم','Advanced','فسّر الحل','Explain the solution','◇']],
    history:[['حل معادلة','Solve an equation','آخر عنصر محفوظ','Most recent item','x'],['اختزال كسر','Reduce a fraction','عنصر محفوظ','Saved item','÷']],
    files:[['قوانين هندسة.pdf','Geometry notes.pdf','رابط محلي','Local link','▤'],['ملاحظاتي.docx','My notes.docx','رابط محلي','Local link','▤']],
    link:unitRows,
    ledger:[['مكافأة تدريب مؤهل','Eligible practice reward','حركة محلية','Local entry','+'],['فتح عنصر متاح','Unlock an available item','حركة محلية','Local entry','−']],
    achievements:[['تدريب مكتمل','Practice completed','مبني على محاولة محفوظة','Based on a saved attempt','✓'],['مراجعة مهارة','Skill reviewed','بعد تأكيد المراجعة','After confirmed review','↻']],
    activity:[['جلسة تركيز','Focus session','٢٥ دقيقة','25 minutes','◷'],['مرجع محفوظ','Reference saved','محفوظات المنهج','Curriculum bookmarks','◇']],
    help:[['كيف أجد موضوعًا؟','How do I find a topic?','الفهرس والبحث','Index and search','?'],['كيف أستخدم الرسم؟','How do I use the graph?','الدوال المدعومة','Supported functions','↗']],
    notifications:[['واجب في بيانات العرض','Assignment notice','إشعار محلي تجريبي','Local demo notice','◇']],
    classes:[['صف الرياضيات','Math class','طلاب العرض المحلي','Local demo students','▤'],['مراجعة الاختبار','Exam review','صف محفوظ','Saved class','∑']],
    class:[['طلاب الصف','Class students','ملفات العرض','Demo profiles','◇'],['واجبات الصف','Class assignments','عرض الواجبات','Open assignments','▤']],
    assignments:[['تدريب النهايات','Limits practice','ردود محفوظة','Saved responses','↗'],['تمارين الجبر','Algebra exercises','مسودة محلية','Local draft','x']],
    resources:[['ملخص النهايات','Limits summary','مرجع داخلي','Internal reference','▤'],['أمثلة محلولة','Worked examples','مورد محلي','Local resource','∑']]
  }
  const limitTitle = t('النهايات واتصال الدوال','Limits and continuity')
  const emptyLabel = t('بانتظار محتوى معتمد','Awaiting approved content')
  switch (s.family) {
    case 'splash':
      content = '<div class="splash"><span class="brand-sign">∑</span><h1>EN.MATH</h1><p>' + desc + '</p></div>'
      break
    case 'intro':
      content = '<div class="intro-art hero">' + canvas(s.state === 'progress' ? 'bars' : s.state === 'planning' ? 'calendar' : 'geometry',
        t('رسم توضيحي للتعريف بالتطبيق','Illustration for the introduction')) + h() + '</div>' +
        '<div class="section">' + steps({learning:1,planning:2,progress:3}[s.state],3) + '</div>'
      cancel = t('تخطَّ التعريف','Skip introduction')
      break
    case 'stage': case 'identity': case 'account':
      content = h() + rows(s.state === 'demo-role' ? [
        ['طالب العرض','Demo student','ملف تجريبي','Demo profile','◇'],['معلم العرض','Demo teacher','صف محلي','Local class','▤']
      ] : panels[s.family])
      break
    case 'avatar':
      content = h() + grid([['لمى','Lama','L'],['وسيم','Waseem','W'],['سارة','Sara','S'],['عمر','Omar','O']].map(([a,e,x]) =>
        '<button class="tile avatar-tile"><span class="avatar-circle" aria-hidden="true">' + x + '</span><strong>' +
        t(a,e) + '</strong></button>').join(''))
      if (s.state === 'success') content += '<div class="section">' + notice(t('حُفظ ملفك على الجهاز','Your profile is saved'), '', 'good', '✓') + '</div>'
      break
    case 'path': {
      const current = s.state === 'geometry' ? t('بعض خواص التناسب','Properties of proportionality') : bac ?
        t('مفهوم النهاية','Understanding limits') : t('طبيعة الأعداد','Types of numbers')
      const topics = s.state === 'geometry' ? [['النسب المثلثية لزاوية حادة','Trigonometric ratios of an acute angle'],['علاقتان بين النسب المثلثية','Two trigonometric relationships'],['نسب زوايا شهيرة','Ratios for common angles']] :
        bac ? [['النهايات عند نقطة','Limits at a point'],['اتصال الدوال','Continuity'],['اختبار الوحدة','Unit exam']] :
          [['القواسم المشتركة لعددين صحيحين','Common divisors of two integers'],['كسور مختزلة','Reduced fractions'],['الجذر التربيعي لعدد موجب','Square root of a positive number']]
      const stageNote = level === 1 ? '' : '<div class="cluster">' + '<span class="flag">' + (level === 3 && bac ?
        t('الكتاب الأول','Book 1') : t('فهرس المرحلة','Stage index')) + '</span>' +
        (level === 3 ? '<span class="flag">' + t('متاح دون اتصال','Available offline') + '</span>' : '') + '</div>'
      const heroArt = '<div class="hero-shape" aria-hidden="true">' + canvas(bac ? 'curve' : 'geometry','') + '</div>'
      const statuses = [t('مرجع متاح','Reference available'),emptyLabel,emptyLabel,t('تتبع الإتاحة بعد الاعتماد','Availability follows approval')]
      const markers = s.state === 'geometry' ? ['△','∠','≈','↻'] : bac ? ['∫','↗','ƒ','◇'] : ['∑','÷','√','↻']
      const balances = level===3 ? '<div class="journey-balances">'+
        '<span>'+t('الجواهر','Gems')+' <bdi>—</bdi></span><span>'+t('الطاقة','Energy')+' <bdi>∞</bdi></span>'+
        '<span>'+t('محاولات مؤهلة','Eligible attempts')+' <bdi>0</bdi></span></div>' : ''
      content = '<div class="hero path-hero">' + h() + stageNote + heroArt + button(action) + '</div>' + balances +
        '<div class="route-head"><h2>' + t('محطات الوحدة','Unit stations') + '</h2>' + chip(t('خريطة الوحدات','Unit map')) + '</div>'
      if (level === 3) content += '<div class="cluster"><button class="chip active" data-journey="path" aria-pressed="true">'+
        t('المسار','Path')+'</button><button class="chip" data-journey="list" aria-pressed="false">'+t('عرض قائمة','List view')+'</button></div>'
      const names=[current,...topics.map(([a,e])=>t(a,e))]
      content += alternative ? grid(names.map((name,i)=>'<button class="tile">'+g(markers[i])+'<strong>'+name+
        '</strong><small>'+statuses[i]+'</small></button>').join('')) : '<div class="journey-path">'+names.map((name,i) =>
          '<div class="path-row ' + (!i ? 'current' : '') + '"><span class="node ' + (!i ? 'current' : 'wait') + '" aria-hidden="true">' +
          markers[i] + '</span>' + row(name,statuses[i],'•') + '</div>').join('')+'</div>'
      action = ''
      break
    }
    case 'map': {
      if(s.state==='text-list'){
        content=h()+rows([
          ['طبيعة الأعداد','Types of numbers','مرجع متاح','Reference available','∑'],
          ['القواسم المشتركة لعددين صحيحين','Common divisors of two integers','مرجع متاح','Reference available','÷'],
          ['كسور مختزلة','Reduced fractions','بانتظار اعتماد النشاط','Awaiting activity approval','≈'],
          ['الجذر التربيعي لعدد موجب','Square root of a positive number','مرجع متاح','Reference available','√']
        ])
        break
      }
      const secondaryUnits=bac?[
        ['الأشعة في الفراغ','Vectors in space','الكتاب الثاني','Book 2','↗'],
        ['الجداء السلمي في الفراغ','Dot product in space','الكتاب الثاني','Book 2','∑'],
        ['المستقيمات والمستويات في الفراغ','Lines and planes in space','الكتاب الثاني','Book 2','∥'],
        ['الأعداد العقدية','Complex numbers','الكتاب الثاني','Book 2','ƒ'],
        ['تطبيقات الأعداد العقدية في الهندسة','Complex numbers in geometry','الكتاب الثاني','Book 2','△'],
        ['التحليل التوافقي','Combinatorics','الكتاب الثاني','Book 2','∑'],
        ['الاحتمالات','Probability','الكتاب الثاني','Book 2','◇']
      ]:[
        ['النسب المثلثية لزاوية حادة','Trigonometric ratios of an acute angle','الهندسة','Geometry','△'],
        ['مبرهنة النسب الثلاث','Three ratios theorem','الهندسة','Geometry','∥'],
        ['الزوايا والمضلعات في الدائرة - المضلعات المنتظمة','Angles and polygons in a circle','الهندسة','Geometry','○'],
        ['مجسمات ومقاطع','Solids and cross sections','الهندسة','Geometry','◇']
      ]
      const languageLabels=bac?[t('الكتاب الأول','Book 1'),t('الكتاب الثاني','Book 2')]:[t('الجبر','Algebra'),t('الهندسة','Geometry')]
      content=h()+'<div class="cluster">'+languageLabels.map((label,i)=>'<button class="chip '+(i===0?'active':'')+
        '" data-map="'+i+'" aria-pressed="'+(i===0)+'">'+label+'</button>').join('')+'</div>'+
        '<section class="section stack"><h2>'+t('الوحدات','Units')+'</h2><div data-unit-list="0">'+rows(unitRows)+'</div>'+
        '<div data-unit-list="1" hidden>'+rows(secondaryUnits)+'</div></section>'
      break
    }
    case 'station': {
      const status = {unavailable:emptyLabel,resume:t('محاولة محفوظة','Saved attempt'),completed:t('مكتملة','Completed'),
        locked:t('متطلب سابق','Prerequisite'),ready:t('متاحة','Available'),review:t('للمراجعة','Due for review'),
        'unit-exam':t('اختبار الوحدة','Unit exam')}[s.state]
      content = '<section class="hero stack"><span class="flag">' + status + '</span>' + h() + '</section>' + (alternative ? '' :
        section(t('عن المحطة','About this station'),rows([
          [bac?'النهايات':'الأعداد والكسور',bac?'Limits':'Numbers and fractions','الوحدة المرتبطة','Related unit',bac?'∫':'∑'],
          ['مرجع الكتاب','Textbook reference','الطبعة والصفحات','Edition and pages','▤']
        ])))
      if (level > 1 && !alternative) content += '<div class="section">' + notice(status,desc,s.state==='completed'?'good':'') + '</div>'
      break
    }
    case 'index': {
      const entries = s.id === 'PRA-001' ? [
        ['اختزال الكسور','Reducing fractions','عرض داخلي عند توفره','Internal preview when available','÷'],
        ['مراجعة الأخطاء','Mistake review','اعرض ما سجلته','See saved feedback','↻']
      ] : s.id === 'GAME-001' ? [
        ['سباق الجبر','Algebra race','المعادلات الخطية','Linear equations','↗'],
        ['سفينة الكسور','Fraction ship','الكسور المتكافئة','Equivalent fractions','≈'],
        ['لغز المثلثات','Triangle puzzle','قياس الزوايا','Angle measures','△']
      ] : s.id === 'EXAM-001' ? [
        ['الأعداد والكسور','Numbers and fractions','مراجع الوحدة','Unit references','÷'],
        ['قوى الأعداد العادية','Powers of rational numbers','مراجع الوحدة','Unit references','∑'],
        ['معادلات ومتراجحات','Equations and inequalities','مراجع الوحدة','Unit references','x']
      ] : s.id.includes('EXAM') ? [
        ['اختبار البحث','Topic exam','بانتظار الأسئلة المعتمدة','Awaiting approved questions','▤'],
        ['اختبار الوحدة','Unit exam','بانتظار الأسئلة المعتمدة','Awaiting approved questions','◇'],
        ['نموذج شامل','Full practice exam','مواد قيد المراجعة','Material in review','✓']
      ] : s.state === 'book' ? unitRows : bac || s.state === 'reference' ? [
        ['الكتاب الأول','Book 1','المتتاليات والدوال','Sequences and functions','∫'],
        ['الكتاب الثاني','Book 2','موضوعات الجزء الثاني','Topics in the second part','∑']
      ] : [
        ['كتاب الجبر','Algebra book','٦ وحدات','6 units','x'],
        ['كتاب الهندسة','Geometry book','٤ وحدات','4 units','△'],
        ['خطتي الدراسية','My study plan','هدف الأسبوع','Weekly goal','◷'],
        ['مراجعة الامتحان','Exam review','المراجع المتاحة','Available references','↻']
      ]
      const rendered = level === 1 ? rows(entries) : grid(entries.map(([a,e,x,y,i])=>tile(a,e,x,y,i)).join(''))
      content = h() + (s.state === 'unavailable' ? notice(emptyLabel,desc) : '') + '<div class="section">' + rendered + '</div>'
      break
    }
    case 'list': {
      const list = s.id === 'PLAN-011' ? [['مراجعة الكسور المختزلة','Review reduced fractions','٢٥ دقيقة','25 min','◷'],
        ['مراجعة طبيعة الأعداد','Review number types','١٥ دقيقة','15 min','◷']] : listByState[s.state] ||
        (s.state==='unit' ? (bac ? [
          ['نهاية تابع عند اللانهاية','Limit of a function at infinity'],
          ['نهاية تابع عند عدد حقيقي','Limit of a function at a real number'],
          ['العمليات على النهايات','Operations on limits'],
          ['مبرهنات المقارنة','Comparison theorems'],
          ['نهاية تابع مركب','Limit of a composite function'],
          ['المقارب المائل','Oblique asymptote'],
          ['الاستمرار','Continuity'],
          ['التوابع المستمرة وحل المعادلات','Continuous functions and solving equations']
        ] : [
          ['طبيعة الأعداد','Types of numbers'],
          ['القواسم المشتركة لعددين صحيحين','Common divisors of two integers'],
          ['كسور مختزلة','Reduced fractions'],
          ['الجذر التربيعي لعدد موجب','Square root of a positive number']
        ]).map(([a,e])=>[a,e,'مرجع','Reference','▤']) : unitRows)
      content = h() + rows(list)
      break
    }
    case 'search':
      content = h() + field(t('كلمة البحث','Search term'), ar ? (s.state==='empty'?'عبارة غير موجودة':'الأعداد') :
        (s.state==='empty'?'unmatched term':'numbers')) +
        (s.state==='empty' ? '<div class="section">' + notice(title,desc,'','⌕') + '</div>' :
          section(t('نتائج البحث','Search results'),rows([['طبيعة الأعداد','Types of numbers','بحث في الجبر','Algebra topic','∑'],
            ['الأعداد والكسور','Numbers and fractions','وحدة الجبر','Algebra unit','▤']])))
      break
    case 'settings':
      content = h() + rows(s.state === 'language' ? [['العربية','Arabic','اللغة الحالية','Current language','✓'],['الإنجليزية','English','','','○']] :
        s.state === 'access' ? [['الصوت','Sound','تشغيل أو إيقاف','On or off','♪'],['الاهتزاز','Vibration','اختياري','Optional','≈'],
          ['تقليل الحركة','Reduce motion','يتبع إعداد النظام','Follows system preference','◐']] :
          s.state === 'reminders' ? [['تذكير أسبوعي','Weekly reminder','الثلاثاء، ٥ مساءً','Tuesday, 5 PM','◷'],
            ['إذن الإشعارات','Notification permission','ضبط من النظام','Managed by the system','◇']] : panels.settings)
      break
    case 'tools': {
      const entries = [...panels.tools]
      if (level > 1 && s.state !== 'teacher') entries.unshift(['آلة حاسبة','Calculator','تصوّر • حساب وكسور','Concept · Arithmetic and fractions','÷'])
      content = h() + (level === 1 ? rows(entries) : grid(entries.map(e=>tile(...e)).join('')))
      break
    }
    case 'form': {
      const plan = s.id.startsWith('PLAN-')
      const details = plan ? field(t('عنوان الهدف','Goal title'),s.state==='edit'?(ar?'مراجعة الكسور':'Review fractions'):'') +
        field(t('عدد الأنشطة','Activity count'),'2',true) + '<div class="cluster">' + chip(t('أسبوعي','Weekly'),true) + chip(t('يومي','Daily')) + '</div>' :
        s.state==='goal' ? choices([t('مراجعة الوحدة','Review a unit'),t('التحضير للامتحان','Prepare for an exam')],0,false) :
        s.state==='assignment' ? field(t('عنوان الواجب','Assignment title'),ar?'مراجعة النهايات':'Review limits') +
          field(t('عدد المحاولات','Attempt limit'),'2',true) :
        s.state==='demo-code' ? field(t('رمز الاختبار','Test code'),'',true) :
        s.state==='demo-register' ? field(t('اسم تجريبي','Demo name'),'') + field(t('التخصص في العرض','Demo subject'),'') :
        s.state==='demo-reset' ? field(t('معرّف ملف العرض','Demo profile ID'),'') + field(t('رمز محلي جديد','New local code'),'') :
        s.state==='file-sort' ? field(t('اسم الرابط','Link title'),ar?'قوانين هندسة':'Geometry notes') +
          field(t('التصنيف','Category'),ar?'الهندسة':'Geometry') :
          field(t('الاسم','Name'),s.state==='invalid'?'123':'') +
            (s.state==='invalid'?notice(desc,'','bad','!'):'')
      content = h() + box(stack(details))
      break
    }
    case 'doc': {
      const sections = s.state==='steps' ? [
        ['المعادلة','Equation','2x + 4 = 10','2x + 4 = 10','1'],
        ['اطرح ٤ من الطرفين','Subtract 4 from both sides','2x = 6','2x = 6','2'],
        ['اقسم الطرفين على ٢','Divide both sides by 2','x = 3','x = 3','3']
      ] : s.state==='source' ? [
        ['معلومات المصدر','Source details','الطبعة ومكان البحث','Edition and topic location','▤'],
        ['موضع التمارين','Exercise sections','مراجع الفهرس','Index references','◇'],
        ['حفظ المرجع','Save reference','المفضلة المحلية','Local bookmarks','+']
      ] : s.state==='privacy' ? [
        ['ملف الدراسة','Study profile','تخزين محلي','On-device storage','◇'],
        ['المستندات الخاصة','Private documents','روابط بإذن أندرويد','Links with Android permission','▤']
      ] : [['عدد الأسئلة','Question count','٦ أسئلة','6 questions','▤'],['قواعد التسليم','Submission rules','احفظ وأكد التسليم','Save and confirm submission','✓']]
      content = h() + rows(sections)
      if (s.state==='steps' && level>1) content += '<section class="section">' + math('x = 3',true) + '</section>'
      break
    }
    case 'lesson': {
      const expr = bac ? 'f(x) = x² − 1' : fraction('18','24') + ' = ' + fraction('3','4')
      content = h() + steps(s.state==='example'?3:s.state==='concept'?2:1) + math(expr,true) +
        (level > 1 ? canvas(bac?'curve':'fraction',bac?t('قطع مكافئ رأسه عند صفر، ناقص واحد','Parabola with vertex at zero, negative one'):
          t('ثلاثة أجزاء مظللة من أربعة','Three shaded quarters')) : '') +
        '<div class="section">' + notice(t('فكرة الدرس','Lesson idea'),desc) + '</div>'
      break
    }
    case 'question': {
      let expr = fraction('18','24')
      let answer = alternative ? grid(['9/12','3/4','6/8','4/3'].map(value=>choices([value])).join('')) : choices(['9/12','3/4','6/8','4/3'])
      if (s.state==='boolean'){expr='3/4 = 6/8';answer=choices([t('صح','True'),t('خطأ','False')],-1,false)}
      if (s.state==='fill'){expr='3/4 = 6/□';answer=field(t('المقام','Denominator'),'',true)}
      if (['input','hint'].includes(s.state)){expr=bac?'lim (x → 2) (x² − 1)':'2x + 3 = 13';answer=field(t('إجابتك','Your answer'),'',true)}
      if (s.state==='invalid'){expr='18/24';answer=field(t('إجابتك','Your answer'),'3/0',true)+notice(desc,'','bad','!')}
      if (s.state==='match'){expr=null;answer=grid(
        '<div><h2>'+t('الكسر','Fraction')+'</h2>'+choices(['3/4','1/4','2/3'])+'</div>'+
        '<div><h2>'+t('الكسر المكافئ','Equivalent')+'</h2>'+choices(['2/8','4/6','6/8'])+'</div>')}
      if (s.state==='order'){expr='2x + 3 = 13';answer=choices(['2x = 10','x = 5','2x + 3 = 13'],0) +
        grid(button(t('حرّك لأعلى','Move up'),'secondary')+button(t('حرّك لأسفل','Move down'),'secondary'))}
      if (s.state==='drag'){expr='3/4';answer=grid(button(t('تكافئ ٣/٤','Equivalent to 3/4'),'secondary')+
        button(t('قيمة مختلفة','Different value'),'secondary'))}
      if (['number-line','geometry','plot','proof'].includes(s.state)){
        expr=null
        const figure = { 'number-line':'number', plot:'points', proof:'parallel', geometry:'geometry' }[s.state]
        const labels = {
          'number-line':t('خط من صفر إلى واحد بفواصل أرباع','Line from zero to one with quarter intervals'),
          plot:t('شبكة إحداثيات بمحوري س وص','Coordinate grid with x and y axes'),
          proof:t('خطّان متوازيان وقاطع. الزاويتان بين الخطّين وعلى جانبي القاطع','Parallel lines with a transversal. Angles lie inside and on opposite sides'),
          geometry:t('مثلث A B C؛ زاوية A أربعون وزاوية B ستون','Triangle ABC. Angle A is 40 degrees and B is 60 degrees')
        }
        answer=canvas(figure,labels[s.state])+
          (s.state==='proof'? choices([t('الخطّان متوازيان','The lines are parallel'),t('الزاويتان متقابلتان بالرأس','The angles are vertical')],-1,false):
            field(t('الإجابة الرقمية','Numeric answer'),'',true))
      }
      if (s.state==='hint') before=notice(t('تلميح متاح','Hint available'),desc)
      content = h() + steps(2) + (expr?math(expr,true):'') + stack(answer + before)
      if (level===3 && s.state==='mcq') cancel=t('تلميح','Get a hint')
      break
    }
    case 'feedback': {
      const ok = s.state==='correct'
      const race=s.state==='game-wrong'
      const expression=bac?'lim (x → 2) (x² − 1) = 3':race?'2(3) + 3 = 9':fraction('18','24') + ' = ' + fraction('3','4')
      content = h() + steps(3) + (level===1&&!race?'':math(expression,true)) +
        notice(title,desc,(ok?'good':'bad') + ' feedback-panel',ok?'✓':'!') +
        section(t('مراجعة الحل','Review the solution'),rows([[bac?'التعويض المباشر':race?'اختبر قيمة س':'القسمة على عامل مشترك',
          bac?'Direct substitution':race?'Check the value of x':'Divide by a common factor',
          'اعرض خطوة التفسير','See reasoning','÷']]))
      break
    }
    case 'review':
      content = h() + math(bac?'lim (x → 2) f(x)':'18/24 = 3/4') + rows([
        ['الإجابة المسجّلة',s.state==='responses'?'Saved response':'Recorded answer','راجع الإجابة','Review the answer','▤'],
        ['خطوة تحتاج مراجعة','Step to review','افتح شرح السبب','See the explanation','↻'],
        ['مرجع المهارة','Skill reference','الموضوع المرتبط','Related topic','◇']
      ])
      break
    case 'game': {
      if (s.state==='instructions') {
        content=h()+canvas('race',t('مسار اللعبة','Game track'),'game')+rows([
          ['حل المعادلة','Solve the equation','جرّب قيمة تحقق تساوي الطرفين','Choose a value that keeps both sides equal','x'],
          ['انظر إلى خطوة التفسير','Read the reasoning','تتحرك السيارة بعد الإجابة الصحيحة','The car moves after a correct answer','↗'],
          ['تحكم بالإيقاف','Pause whenever needed','وضع هادئ دون عد تنازلي','Quiet mode without a countdown','◷']
        ])
        break
      }
      const figure=s.state==='fractions'?'ship':s.state==='geometry'?'geometry':'race'
      content=h()+canvas(figure,t('مشهد النشاط الرياضي','Math activity illustration'),'game')+steps(2,4)+
        math(s.state==='fractions'?'3/4':s.state==='geometry'?'40° + 60° + x = 180°':'2x + 3 = 13')+
        choices(s.state==='fractions'?['6/8','3/6','2/4']:s.state==='geometry'?['80°','70°','90°']:['x = 3','x = 5','x = 8'])
      if(level>1) cancel=t('إيقاف مؤقت','Pause')
      break
    }
    case 'exam': {
      const question = bac ? 'lim (x → 2) (x² − 1)' : '2x + 3 = 13'
      const examSteps = level===3 ? [1,2,3,4,5,6].map(i=>chip(i===3?'3':i < 3?i+' ✓':String(i),i===3)).join('') :
        [1,2,3,4,5,6].map(i=>chip(String(i),i===3)).join('')
      content=h()+box('<div class="cluster"><strong dir="ltr">08:42</strong><small>' + t('الوقت المتبقي','Time remaining') + '</small></div>')+
        '<div class="section">' + (alternative ? steps(3,6) :
          (level===3?'<p>'+t('السؤال ٣ من ٦ • أجبت عن سؤالين','Question 3 of 6 · 2 answered')+'</p>':'')+grid(examSteps,3)) + '</div>' +
        math(question)+field(t('إجابتك','Your answer'),s.state==='restored'?'3':'',true)
      if (s.state!=='student-work') cancel=t('راجع التسليم','Review submission')
      break
    }
    case 'graph': {
      const gap=s.state==='gap'
      content=h()+field(t('الدالة','Function'),gap?'f(x)=1/x':'f(x)=x²−1',true) +
        '<div class="section">' + canvas(gap?'gap':'curve',gap?t('منحنى بمقارب رأسي عند الصفر','Curve with a vertical asymptote at zero'):
          t('قطع مكافئ ورأس عند صفر، ناقص واحد','Parabola with vertex at zero, negative one'),'plot') + '</div>' +
        '<div class="section">' + grid(chip(t('تكبير','Zoom in'))+chip(t('تصغير','Zoom out'))+chip(t('إعادة ضبط','Reset')),3) + '</div>'
      if(level===2 && !alternative && !gap) content+='<div class="section">'+box('<div class="cluster"><label for="slider">'+t('تغيير المعامل','Change coefficient')+'</label><input id="slider" type="range" min="1" max="4" value="1"></div>')+'</div>'
      if(level===3 || s.state==='point' || gap) content+='<div class="section">'+(gap ?
        notice(t('مجال الدالة','Function domain'),t('الدالة غير معرّفة عند الصفر. يظهر الفرعان منفصلين.','The function is undefined at zero. The branches stay separate.')) :
        '<details class="values" '+(s.state==='point'?'open':'')+'><summary>'+t('جدول قيم الدالة','Function value table')+
        '</summary><table dir="ltr"><caption>'+t('عينات حول نقطة التقاطع','Samples near the intercept')+
        '</caption><thead><tr><th scope="col">x</th><th scope="col">f(x)</th></tr></thead>'+
        '<tbody><tr><th scope="row">−1</th><td>0</td></tr><tr><th scope="row">0</th><td>−1</td></tr><tr><th scope="row">1</th><td>0</td></tr></tbody></table></details>')+'</div>'
      break
    }
    case 'keys': {
      const value = s.state==='unsupported'?'tan(x)+ln(x)':s.state==='calculator'?'18 ÷ 24':'2x + 4 = 10'
      const keys = alternative ? ['7','8','9','4','5','6','1','2','3','0','.','⌫'] :
        ['7','8','9','÷','⌫','4','5','6','×','x','1','2','3','−','√','0','.','+','(',')','^','/','=','π','↶']
      content=h()+field(t('التعبير الرياضي','Math expression'),value,true) +
        (s.state==='unsupported'?'<div class="section">'+notice(title,desc,'bad','!')+'</div>':'')+
        '<div class="section ime-keys" aria-label="'+t('لوحة رياضية','Math keypad')+'">'+
          keys.map(k=>'<button data-key="'+k+'">'+k+'</button>').join('')+'</div>'
      if(level>1)content+='<div class="section cluster">'+chip(t('الأنواع المدعومة','Supported types'))+chip(t('السجل','History'))+'</div>'
      break
    }
    case 'plan':
      content=h()+grid(chip(t('هذا الأسبوع','This week'),true)+chip(t('السجل','History')))+
        section(t('أهداف الدراسة','Study goals'),rows([['مراجعة الأعداد','Review numbers','مرجع محفوظ في الخطة','Reference saved to plan','∑'],
          ['جلسة دراسة','Study session','مؤقت التركيز','Focus timer','◷']]))
      break
    case 'timer': {
      const setup=s.state==='setup'
      const duration=setup?'25:00':s.state==='break'?'04:36':s.state==='paused'?'18:42':'22:18'
      content=h()+'<div class="timer-face"><strong class="math">'+duration+'</strong><small>'+
        t(setup?'المدة':'الوقت المتبقي',setup?'Duration':'Time remaining')+'</small></div>'
      content+=setup?grid(chip('15')+chip('25',true)+chip('45'),3)+
        '<div class="section">'+field(t('هدف الجلسة','Session goal'),ar?'مراجعة الكسور':'Review fractions')+'</div>':
        box('<p class="center">'+desc+'</p>')
      if(setup)content+='<div class="section">'+chip(t('استراحة ٥ دقائق','5-minute break'))+'</div>'
      else if(s.state!=='break')cancel=t('إنهاء مبكر','End early')
      break
    }
    case 'result': {
      const focus=s.state==='focus'
      const energy=s.state==='energy-restored'
      const score=focus?'25':energy?'1':s.id.startsWith('BAC-')?'5 / 6':'3 / 4'
      content='<div class="hero center stack"><div class="score-mark" aria-hidden="true">'+(focus?'◷':'✓')+'</div>'+h()+'</div>'+
        '<div class="section">'+grid(stat(score,t(focus?'دقائق الدراسة':energy?'الطاقة':'النتيجة',focus?'Study minutes':energy?'Energy':'Attempt score'))+
        stat(focus?'1':energy?'0':'1',t(focus?'جلسة محفوظة':energy?'رسوم':'محاولة محفوظة',focus?'Saved session':energy?'Cost':'Saved attempt')))+'</div>'
      if(level>1 && !alternative) content+='<div class="section">'+notice(focus?t('وقت دراسة مسجّل','Focus time recorded'):
        t('الإجراء التالي','Next action'),focus?t('ستجد الجلسة في سجل التركيز.','Find this session in your focus history.'):action,'good','✓')+'</div>'
      if(level===3 && !focus && !energy) content+=section(t('مراجعة المحاولة','Review this attempt'),rows([
        [bac?'نهاية دالة عند نقطة':'سؤال تحويل الكسر',bac?'Limit at a point':'Fraction conversion','سؤال للمراجعة','Question to revisit','↻']
      ]))
      break
    }
    case 'wallet':
      content=h()+'<div class="hero stack"><h2>'+t('الرصيد المحلي','Local balance')+'</h2><strong class="math">◆ <bdi>12</bdi></strong></div>'+
        section(t('الحركات الأخيرة','Recent activity'),rows(listByState.ledger))
      break
    case 'calendar':
      content=h()+'<div class="calendar">'+Array.from({length:28},(_,i)=>'<span class="'+([2,4,9,13,16,19,21].includes(i)?'active':'')+'">'+(i+1)+'</span>').join('')+'</div>'+
        '<div class="section">'+notice(t('٧ أيام فيها محاولات','7 days with attempts'),desc,'','◷')+'</div>'
      break
    case 'stats':
      if(s.id.startsWith('TCH-')){
        content=h()+grid(stat('2',t('واجبات العرض','Demo assignments'))+stat('6',t('ردود محفوظة','Saved responses')))+
          section(t('صفوف ونتائج','Classes and results'),rows([
            ['الصفوف','Classes','عرض الطلاب','View students','▤'],
            ['الواجبات','Assignments','عرض الردود والنتائج','See responses and results','✓']
          ]))
        break
      }
      content=h()+grid(stat(s.state==='weekly'?'3':'0',t('محاولات مؤهلة','Eligible attempts'))+
        stat(s.state==='weekly'?'45':'25',t('دقيقة تركيز','Focus minutes')))+
        section(t('تفاصيل النشاط','Activity details'),rows([['تغطية الفهرس','Index coverage','اطّلع على المراجع المتاحة','See available references','▤'],
          ['سجل التعلّم','Learning history','التدريبات المحفوظة','Saved practice','✓']]))
      if(s.state==='weekly')content+='<div class="section">'+canvas('bars',t('مخطط وقت الدراسة حسب اليوم','Study time by day'))+'</div>'
      break
    case 'confirm': {
      const danger=['delete','remove-file','early-end','exit','submit'].includes(s.state)
      cancel=t('إلغاء','Cancel')
      content='<section class="dialog" aria-label="'+title+'"><div class="offline-ill" aria-hidden="true">'+(danger?'!':'◇')+'</div>'+
        h()+button(action,danger?'danger':'')+button(cancel,'secondary')+'</section>'
      action='';cancel=''
      break
    }
    case 'empty':
      content='<section class="empty"><div class="offline-ill" aria-hidden="true">'+(s.state==='error'?'!':s.state==='loading'?'◷':'◇')+'</div>'+h()+
        (s.state==='loading'?steps(2,4):'')+'</section>'
      break
    default: throw new Error('Unmapped screen family ' + s.family)
  }
  const nav = [[t('المنهج','Study'),'▤'],[t('الأدوات','Tools'),'⌗'],[t('الرئيسية','Home'),'⌂'],[t('تقدمي','Progress'),'◫'],[t('حسابي','Profile'),'○']]
  const tab = ({path:2,index:0,tools:1,plan:0,account:4,wallet:4,stats:3})[s.family]
  const navBar = '<nav class="dock glass" aria-label="'+t('التنقل الرئيسي','Primary navigation')+'">'+nav.map(([label,icon],i)=>
    '<button '+(i===tab?'class="selected" aria-current="page"':'')+'>'+g(icon)+label+'</button>').join('')+'</nav>'
  const letters = inPlayer ? '<span class="stage">'+t('نشاط الدراسة','Study activity')+'</span>' :
    '<span class="brand" dir="ltr"><span class="brand-sign" aria-hidden="true">∑</span>EN.MATH</span>'
  const right = flag ? '<span class="flag">'+flag+'</span>' : '<span class="stage">'+
    (s.id.startsWith('G9-')||bac?stage:'')+'</span>'
  document.documentElement.lang=language
  document.documentElement.dir=ar?'rtl':'ltr'
  document.documentElement.style.fontSize=profile==='large-font'?'21px':'16px'
  mount.innerHTML='<article class="screen v'+level+' '+theme+' '+(bac?'bac ':'')+(docked?'has-dock ':'')+
    (profile==='reduced'?'flat':'')+'"><div class="sys" aria-hidden="true"><span>9:41</span><span class="signals">▴▴ ◒ <i class="battery"></i></span></div>'+
    (s.family==='splash'?'':'<div class="appbar">'+(docked?letters:'<button class="icon-button" aria-label="'+t('رجوع','Back')+'">'+g(ar?'→':'←')+'</button>'+letters)+right+'</div>')+
    '<main class="main">'+content+'</main>' +
    (action?'<div class="foot glass">'+button(action)+(cancel?button(cancel,'secondary'):'')+'</div>':'')+
    (docked?navBar:'')+'<div class="gesture" aria-hidden="true"></div></article>'
  mount.querySelectorAll('canvas').forEach(drawFigure)
}

function drawFigure(canvas) {
  const { width, height } = canvas.getBoundingClientRect()
  canvas.width = width * devicePixelRatio
  canvas.height = height * devicePixelRatio
  const ctx=canvas.getContext('2d')
  const theme=getComputedStyle(canvas)
  const token=name=>theme.getPropertyValue(name).trim()
  ctx.scale(devicePixelRatio,devicePixelRatio)
  ctx.lineWidth=2
  ctx.fillStyle=token('--wash')
  ctx.fillRect(0,0,width,height)
  ctx.strokeStyle=token('--primary')
  ctx.fillStyle=token('--primary')
  const f=canvas.dataset.figure
  const path=(points,close=false)=>{ctx.beginPath();points.forEach(([x,y],i)=>i?ctx.lineTo(x,y):ctx.moveTo(x,y));if(close)ctx.closePath();ctx.stroke()}
  if(['curve','gap','points'].includes(f)){
    const cx=width/2,cy=height/2,scale=Math.min(width,height)/7
    for(let i=-12;i<=12;i++){
      ctx.strokeStyle=token(i===0?'--muted':'--line')
      ctx.lineWidth=i===0?1.5:1
      path([[cx+i*scale,8],[cx+i*scale,height-8]])
      path([[8,cy+i*scale],[width-8,cy+i*scale]])
    }
    ctx.strokeStyle=token('--primary');ctx.lineWidth=2.7
    for(const [a,b] of (f==='gap'?[[-5,-.19],[.19,5]]:f==='curve'?[[-2.15,2.15]]:[])){
      const points=[]
      for(let x=a;x<=b;x+=.03){const y=f==='gap'?1/x:x*x-1;points.push([cx+x*scale,cy-y*scale])}
      path(points)
    }
    ctx.font='12px Inter, Arial'
    ctx.fillText('x',width-18,cy-7)
    ctx.fillText('y',cx+8,15)
  } else if(f==='geometry'){
    const p=[[width*.16,height*.77],[width*.8,height*.77],[width*.55,height*.17]]
    ctx.lineWidth=3
    path(p,true)
    for (const [x,y] of p){ctx.beginPath();ctx.arc(x,y,4,0,2*Math.PI);ctx.fill()}
    ctx.font='12px Inter, Arial'
    ctx.fillText('A',p[0][0]-14,p[0][1]+15);ctx.fillText('B',p[1][0]+5,p[1][1]+15);ctx.fillText('C',p[2][0]+6,p[2][1]+2)
    if(width>140){ctx.fillText('40°',p[0][0]+27,p[0][1]-8);ctx.fillText('60°',p[1][0]-42,p[1][1]-8)}
  } else if(f==='parallel'){
    path([[width*.12,height*.26],[width*.87,height*.26]])
    path([[width*.12,height*.73],[width*.87,height*.73]])
    path([[width*.33,height*.94],[width*.67,height*.06]])
    ctx.font='13px Inter, Arial'
    ctx.fillText('∠1',width*.45,height*.39)
    ctx.fillText('∠2',width*.45,height*.65)
  } else if(f==='fraction'){
    const w=width*.18,y=height*.36
    for(let i=0;i<4;i++){const x=width*.11+w*i;ctx.strokeRect(x,y,w-5,height*.28);if(i<3)ctx.fillRect(x+4,y+4,w-13,height*.28-8)}
  } else if(f==='number'){
    ctx.font='13px Inter, Arial'
    path([[width*.1,height*.53],[width*.9,height*.53]])
    for(let i=0;i<=4;i++){const x=width*(.12+i*.19);path([[x,height*.49],[x,height*.57]]);ctx.fillText(['0','¼','½','¾','1'][i],x-5,height*.7)}
  } else if(f==='bars'||f==='calendar'){
    const values=[.28,.6,.44,.74,.58,.82,.52]
    for(let i=0;i<7;i++){const x=width*.11+width*.112*i; ctx.fillRect(x,height*(.85-values[i]*.7),width*.07,height*values[i]*.7)}
  } else if(f==='race'){
    const y=height*.65
    ctx.strokeStyle=token('--line');ctx.lineWidth=24;path([[10,y],[width-10,y]])
    ctx.strokeStyle=token('--muted');ctx.lineWidth=2;ctx.setLineDash([6,9]);path([[12,y],[width-12,y]]);ctx.setLineDash([])
    ctx.fillStyle=token('--primary');ctx.fillRect(width*.26,y-25,58,18);ctx.fillRect(width*.31,y-37,34,13)
    for(const x of [width*.29,width*.41]){ctx.beginPath();ctx.arc(x,y-5,6,0,Math.PI*2);ctx.fill()}
  } else if(f==='ship'){
    const x=width*.45,y=height*.66
    ctx.beginPath();ctx.moveTo(x-34,y);ctx.lineTo(x+45,y);ctx.lineTo(x+22,y+17);ctx.lineTo(x-25,y+17);ctx.closePath();ctx.fill()
    ctx.beginPath();ctx.moveTo(x,y-7);ctx.lineTo(x,y-57);ctx.lineTo(x+33,y-7);ctx.closePath();ctx.fill()
    ctx.lineWidth=1.5; for(let i=0;i<9;i++)path([[width*(.04+i*.11),y+23],[width*(.11+i*.11),y+23]])
  }
}

window.renderScreen=renderScreen
mount.addEventListener('click', event => {
  const key=event.target.closest('[data-key]')
  const input=mount.querySelector('.ime-keys') && mount.querySelector('input')
  if(key && input) input.value=key.dataset.key==='⌫'?input.value.slice(0,-1):input.value+key.dataset.key
  const journey=event.target.closest('[data-journey]')
  if(journey){
    const path=mount.querySelector('.journey-path')
    path.classList.toggle('linear-list',journey.dataset.journey==='list')
    for(const mode of journey.parentElement.children){
      mode.classList.toggle('active',mode===journey)
      mode.setAttribute('aria-pressed',String(mode===journey))
    }
  }
  const choice=event.target.closest('.choice')
  if(choice){
    for(const button of choice.parentElement.querySelectorAll('.choice')){
      button.classList.remove('selected')
      button.setAttribute('aria-pressed','false')
    }
    choice.classList.add('selected')
    choice.setAttribute('aria-pressed','true')
  }
  const map=event.target.closest('[data-map]')
  if(map){
    for(const part of mount.querySelectorAll('[data-unit-list]'))part.hidden=part.dataset.unitList!==map.dataset.map
    for(const mode of map.parentElement.children){
      mode.classList.toggle('active',mode===map)
      mode.setAttribute('aria-pressed',String(mode===map))
    }
  }
})
