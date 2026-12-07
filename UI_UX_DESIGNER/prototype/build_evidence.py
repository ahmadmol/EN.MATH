"""Build the portable comparison gallery, inventories and traceability evidence."""
import csv
import json
import os
import re
from pathlib import Path

from PIL import Image
from render import HISTORICAL, LEVELS, REPO, ROOT, screens, write_csv


APP = REPO / "app/src/main/java/com/ahmadmol/enmath"
SAFE_HISTORY = {"G9-HOME-001", "G9-HOME-002", "G9-HOME-004", "G9-CUR-001", "G9-CUR-002",
                "GAME-002", "EXAM-001", "TOOLS-001", "PLAN-001", "PLAN-006", "PROG-001"}
FEEDBACK = {
    "splash": ("انتقال الإطلاق ظاهر في المصدر", "شعار وعنوان في إطار واحد", "فتح الملف بعد تهيئة الحالة دون إضافة زمن انتظار"),
    "path": ("القارئ يجمع الموقع وحالة المصدر أثناء التمرير", "عنوان وحدة وعقد مرتبة مع حالة كل محطة", "المسار والقائمة يفتحان المحطة نفسها ويستعيدان الموضع"),
    "station": ("تفاصيل المحطة تحتاج تفسيرًا مختلفًا حسب الإتاحة", "السبب بجوار الإجراء", "بانتظار الاعتماد يفتح المرجع، والمتطلب السابق يفتح النشاط المؤهل"),
    "question": ("تعرض أنواع سؤال متعددة بإجراءات وقيود متفاوتة", "سؤال واحد وإجابة واضحة الاتجاه", "قيمة صالحة أو خطأ صيغة أو مراجعة بشرية وفق عقد السؤال"),
    "feedback": ("التغذية الراجعة مرتبطة بحالة المحاولة", "التفسير والإجراء يبقيان ظاهرين", "يعرض سبب النتيجة مع حفظ محاولة واحدة"),
    "result": ("عرض النتيجة يرتبط بأكثر من نوع دليل", "اسم المقياس وما يُحفظ واضحان", "تطابق النتيجة مصدرها مع فصل وقت التركيز عن المهارة"),
    "exam": ("تدفقات تقييم أو تسليم تجريبي", "موعد وعدد أسئلة وحفظ وتأكيد", "تسليم واحد، واستعادة الموعد، ونتيجة محفوظة للملف"),
    "keys": ("الإدخال والأمثلة وحدود الدعم", "لوحة أدوات واضحة واتجاه التعبير LTR", "يحافظ خطأ التحليل أو عدم الدعم على المدخل ويشرح الإجراء التالي"),
    "graph": ("الرسم والإدخال والقياس في مساحة ضيقة", "شبكة واضحة وأفعال بحجم لمس مناسب", "إبقاء المقياس والاتجاه والبديل النصي والتحكم الرقمي"),
    "timer": ("للمؤقت إعداد وانتقالات تختلف حسب الزمن", "وقت ومرحلة وإجراء واحد في كل حالة", "استعيدت المرحلة والمالك دون منح إتقان أو نقاط"),
    "confirm": ("للأثر على البيانات أو الجلسة حالات متميزة", "الإجراء والعودة قبل التثبيت", "الإلغاء يحتفظ بالحالة الأصلية، والتأكيد عملية واحدة"),
    "game": ("مهمة رياضية داخل نشاط بصري", "الإجراء التعليمي ظاهر بمعزل عن مسار المركبة", "حركة مبنية على جواب صحيح، وخيار هادئ واستعادة وهوية"),
    "empty": ("خطأ أو غياب يحد من الإجراء", "نص محدد يصف حالة البيانات", "سبب واضح ومخرج قابل للوصول دون تغييرات في البيانات"),
    "avatar": ("اختيار مرتبط بملف طالب", "تمييز اختيارات الرفيق وترتيبها", "يُستعاد الاختيار بالمعرف السابق حتى بعد الترقية"),
    "wallet": ("دفتر محلي له حركات ومصدر", "الرصيد منفصل وسجل حركة واضح", "يدقق الرصيد من المعاملات ويمنع منحًا ثانيًا"),
}
DEFAULT_FEEDBACK = ("مسار ومكوّن في شجرة Compose", "ترتيب العنوان ثم الحالة ثم الإجراء",
                    "وجهة صحيحة للملف والمرحلة، وحالة فارغة أو مرفوضة لها مخرج")
REQ = {
    "ENTRY": "REQ-01", "HOME": "REQ-02", "CUR": "REQ-03", "LES": "REQ-04", "PRA": "REQ-05",
    "GAME": "REQ-06", "EXAM": "REQ-07", "TOOLS": "REQ-08", "PLAN": "REQ-09", "MOT": "REQ-10",
    "PROG": "REQ-11", "ACC": "REQ-12", "SYS": "REQ-13", "TCH": "REQ-14",
}
TEST = {"REQ-01":"QA-001", "REQ-02":"QA-004", "REQ-03":"QA-003", "REQ-04":"QA-004",
        "REQ-05":"QA-005", "REQ-06":"QA-009", "REQ-07":"QA-006", "REQ-08":"QA-007;QA-008",
        "REQ-09":"QA-002;QA-011", "REQ-10":"QA-010", "REQ-11":"QA-010", "REQ-12":"QA-011",
        "REQ-13":"QA-002;QA-012", "REQ-14":"QA-003"}
SOURCE_HINT = {
    "ENTRY": "features/auth/LocalIdentityScreen.kt", "HOME": "features/student/ModernJourneyHome.kt",
    "CUR": "features/courses/SourceCurriculumScreens.kt", "LES": "features/student/G9LearningPlayer.kt",
    "PRA": "core/data/G9AnswerPolicy.kt", "GAME": "features/student/AlgebraRaceGame.kt",
    "EXAM": "features/practice/PracticeScreens.kt", "TOOLS": "features/solver/WorkspaceScreens.kt",
    "PLAN": "features/planner/PlannerScreen.kt", "MOT": "core/localgems/LocalGemsCoordinator.kt",
    "PROG": "core/data/StudentLearningProgress.kt", "ACC": "features/student/ModernStudentScreens.kt",
    "SYS": "core/navigation/ENMathApp.kt", "TCH": "core/navigation/ProductGraphs.kt",
}


def category(s):
    parts = s["id"].split("-")
    return parts[1] if parts[0] in {"G9", "BAC"} else parts[0]


def read_manifests():
    result = []
    for level, name in enumerate(LEVELS, start=1):
        path = ROOT / name / "MANIFEST.csv"
        if path.exists():
            with path.open(encoding="utf-8-sig", newline="") as inp:
                for row in csv.DictReader(inp):
                    result.append(dict(row, level=level, file=name + "/" + row["image"]))
    return result


def baseline_images():
    copied = {}
    dest = ROOT / "comparisons/baseline"
    dest.mkdir(exist_ok=True)
    for key in sorted(SAFE_HISTORY):
        source = HISTORICAL[key]
        original = REPO / "docs" / source
        if not original.is_file():
            continue
        with Image.open(original) as photo:
            # Retain only the application surface. The earliest status strip can display system information.
            crop = photo.crop((0, round(photo.height * .033), photo.width, photo.height))
            crop.thumbnail((580, 940))
            saved = dest / (key + ".png")
            crop.save(saved, optimize=True)
        copied[key] = {"file":saved.relative_to(ROOT).as_posix(), "source":"docs/" + source,
                       "type":"Historical device excerpt" if "/device/" in source else "Historical QA excerpt"}
    return copied


def source_inventories(specs):
    route_files = [APP / "core/navigation" / f for f in ("ENMathApp.kt", "ProductGraphs.kt")]
    maps = {}
    for file, prefix in [(APP/"core/navigation/Routes.kt","Routes."), (APP/"features/teacher/TeacherReferenceNavigation.kt","TeacherReferenceRoutes."),
                         (APP/"core/data/NaturePracticeGrader.kt","NaturePracticeGrader.")]:
        maps.update({prefix+m[0]:m[1] for m in re.findall(r'const val (\w+) = "([^"]+)"', file.read_text(encoding="utf-8"))})
    routes = []
    controls = []
    for file in route_files:
        for line_no, line in enumerate(file.read_text(encoding="utf-8").splitlines(), 1):
            if m := re.search(r'\bcomposable\((?:"([^"]+)"|([A-Za-z][\w.]*))', line):
                code = m[1] or m[2]
                route = maps.get(code, code)
                matched = [s["id"] for s in specs if route in s["routes"].split(";")]
                aliases = {"legacy": "TCH-015–019; Release redirect", "page": "SYS-005;ACC-006;ACC-007",
                           "destination": "G9-CUR-001;PRA-001;G9-CUR-004;ACC-007"}
                if route.startswith("practice/{id}/result?"):
                    matched = ["PRA-017"]
                routes.append({"route":route,"source":file.relative_to(REPO).as_posix(),"line":line_no,
                               "registration":code,"screen_ids":";".join(matched) or aliases.get(route,""),
                               "resolution":"direct or same shared surface" if matched else "route loop/redirect" if route in aliases else "manual review"})
    for file in sorted(APP.rglob("*.kt")):
        if "/features/" not in file.as_posix() and "/core/navigation/" not in file.as_posix() and "/core/design/" not in file.as_posix():
            continue
        current = ""
        for line_no, line in enumerate(file.read_text(encoding="utf-8").splitlines(), 1):
            if m := re.search(r'\bfun\s+(\w+)\s*\(', line):
                current = m[1]
            if m := re.search(r'\b((?:\w*Button|StudyAction|\w*Sheet|\w*Dialog|\w*DropdownMenu|\w*Chip))\s*\(', line):
                if "fun " not in line:
                    controls.append({"component":m[1],"function":current,"source":file.relative_to(REPO).as_posix(),
                                     "line":line_no,"signature":line.strip()[:160],"evidence":"Static candidate; reachability follows caller and guards"})
    write_csv(ROOT/"audit/ROUTE_REGISTRATIONS.csv", routes)
    write_csv(ROOT/"audit/CONTROL_CALLS.csv", controls)
    uncovered = [{"route":r["route"],"source":r["source"],"line":r["line"]} for r in routes if not r["screen_ids"]]
    (ROOT/"qa/route-coverage.json").write_text(json.dumps({"registrations":len(routes),"controls":len(controls),
                                                          "uncovered":uncovered},indent=2),encoding="utf-8")
    print(f"Source inventory: {len(routes)} registrations, {len(controls)} control call sites, {len(uncovered)} unmapped registrations")


def matrices(specs, baseline, evidence):
    inventory, trace, before_after = [], [], []
    for s in specs:
        group = category(s)
        req = REQ[group]
        files = {r["level"]:r["file"] for r in evidence
                 if r["screen_id"] == s["id"] and (r["language"],r["theme"],r["viewport"]) == ("ar","light","phone")}
        issue, change, acceptance = FEEDBACK.get(s["family"], DEFAULT_FEEDBACK)
        src = "app/src/main/java/com/ahmadmol/enmath/" + SOURCE_HINT[group] if s["routes"] != "none" else "Master prompt §5–6"
        if s["id"].startswith("BAC-LES"):
            src = "app/src/main/java/com/ahmadmol/enmath/core/navigation/ProductGraphs.kt"
        history = baseline.get(s["id"])
        inventory.append({"screen_id":s["id"],"stage":s["stage"],"scope":s["scope"],"status":
            "current" if s["scope"]=="release" else "internal" if s["scope"] in {"internal","debug"} else "proposed",
            "group":group,"route_or_source":s["routes"],"screen_ar":s["ar"],"screen_en":s["en"],"state":s["state"],
            "source":src,"baseline":history["source"] if history else "Code evidence / proposed scope",
            "scope_note":"Aliases and common states share a screen when behavior is equivalent" if ";" in s["routes"] else s["descEn"]})
        trace.append({"requirement_id":req,"screen_id":s["id"],"screen_state":s["state"],"design_v1":files.get(1,""),
                      "design_v2":files.get(2,""),"design_v3":files.get(3,""),"reference_code":src,
                      "planned_code_owner":SOURCE_HINT[group],"test":TEST[req],"acceptance":acceptance,
                      "evidence":"comparisons/index.html#" + s["id"],"status":"Design rendered" if 3 in files else "In design"})
        if 1 in files:
            before_after.append({"screen_id":s["id"],"title":s["ar"],"baseline_provenance":history["type"] if history else "Static source reading only",
                                 "baseline":history["file"] if history else src,"baseline_observation":issue,"level_01_change":change,
                                 "level_01_png":files[1],"level_02_png":files.get(2,""),"level_03_png":files.get(3,"")})
    write_csv(ROOT/"SCREEN_INVENTORY.csv",inventory)
    write_csv(ROOT/"TRACEABILITY_MATRIX.csv",trace)
    write_csv(ROOT/"comparisons/BEFORE_AFTER.csv",before_after)


def gallery(location, results, baseline, level=0):
    location.parent.mkdir(parents=True, exist_ok=True)
    files = []
    for result in results:
        if level and result["level"] != level:
            continue
        files.append(dict(result, href=os.path.relpath(ROOT/result["file"], location.parent).replace("\\","/")))
    histories = {key:dict(value,href=os.path.relpath(ROOT/value["file"],location.parent).replace("\\","/")) for key,value in baseline.items()}
    data = json.dumps({"images":files,"baseline":histories,"level":level},ensure_ascii=False).replace("</","<\\/")
    assets = os.path.relpath(ROOT / "prototype", location.parent).replace("\\", "/")
    title = "معرض EN.MATH" if not level else "معرض EN.MATH · V" + str(level)
    home = "" if not level else '<a href="../../comparisons/index.html">المعرض والمقارنة</a>'
    location.write_text(f"""<!DOCTYPE html><html lang="ar" dir="rtl"><head><meta charset="utf-8">
<meta name="viewport" content="width=device-width,initial-scale=1"><title>{title}</title>
<link rel="stylesheet" href="{assets}/gallery.css"></head><body><header><div><h1>{title}</h1>
<p>ابحث عن شاشة واختر المرحلة واللغة والثيم. اضغط صورة لفتحها بالحجم الكامل.</p>{home}</div></header>
<main><section class="filters" aria-label="مرشحات الصور"><label>البحث<input id="query" placeholder="مثال: الكسور أو G9-HOME"></label>
<label>المستوى<select id="level"></select></label><label>المرحلة<select id="stage"></select></label>
<label>اللغة<select id="language"></select></label><label>الثيم<select id="theme"></select></label>
<label>الحالة<select id="state"></select></label><label>المقاس<select id="viewport"></select></label></section>
<p id="total" aria-live="polite"></p><div id="results"></div></main>
<script id="dataset" type="application/json" data-prototype="{assets}/index.html">{data}</script>
<script src="{assets}/gallery.js"></script></body></html>""",encoding="utf-8")


def alternatives_gallery():
    directory = ROOT / "comparisons/alternatives"
    manifest = directory / "MANIFEST.csv"
    if not manifest.is_file():
        return
    from html import escape
    with manifest.open(encoding="utf-8-sig", newline="") as inp:
        rows = list(csv.DictReader(inp))
    cards = []
    for row in rows:
        cards.append('<article><h2>' + escape(row["screen_id"]) + '</h2><div class="shots">' +
                     '<figure><a href="'+escape(row["alternative"])+'"><img loading="lazy" src="'+escape(row["alternative"])+
                     '" alt="البديل"></a><figcaption dir="ltr">'+escape(row["reason"])+'</figcaption></figure>'+
                     '<figure><a href="'+escape(row["selected"])+'"><img loading="lazy" src="'+escape(row["selected"])+
                     '" alt="الخيار المختار"></a><figcaption>الخيار المختار في V2</figcaption></figure></div></article>')
    (directory/"index.html").write_text(
        '<!DOCTYPE html><html lang="ar" dir="rtl"><meta charset="UTF-8"><meta name="viewport" content="width=device-width">'
        '<link rel="stylesheet" href="../../prototype/gallery.css"><title>بدائل التصميم V2</title>'
        '<header><h1>بدائل التصميم V2</h1><a href="../index.html">المعرض المقارن</a></header><main>'+
        ''.join(cards)+'</main></html>',encoding="utf-8")


def main():
    specs = screens()
    (ROOT/"prototype/scenes.js").write_text("window.ENMATH_SCENES = "+
                                            json.dumps(specs,ensure_ascii=False,indent=2)+";\n",encoding="utf-8")
    source_inventories(specs)
    baseline = baseline_images()
    frames = read_manifests()
    matrices(specs, baseline, frames)
    gallery(ROOT/"comparisons/index.html",frames,baseline)
    for level,name in enumerate(LEVELS,1):
        if any(row["level"]==level for row in frames):
            gallery(ROOT/name/"gallery/index.html",frames,baseline,level)
    alternatives_gallery()
    print(f"{len(specs)} design screen IDs, {len(frames)} manifest images, {len(baseline)} historical excerpts")


if __name__=="__main__":
    main()
