"""EN.MATH design QA + gallery data.

  python -I UI_UX_DESIGNER/studio/qa.py [--level level_01_current_ui_refinement] [--no-audit]

1. Token contrast (WCAG 2.2) for every scheme in tokens.json.
2. DOM audit of every screen/state (Arabic and English, light, at 100% and 200%) through headless Chrome:
   text < 12px, touch targets < 48px, math not LTR, text pushed outside the 393px phone.
3. Writes <level>/QA_REPORT.md, <level>/qa.json and gallery/data.js (levels + before/after pairs + checks).
"""
import argparse, concurrent.futures as cf, csv, html, json, os, re, subprocess, sys, tempfile
from pathlib import Path

STUDIO = Path(__file__).resolve().parent
ROOT = STUDIO.parent                      # UI_UX_DESIGNER
REPO = ROOT.parent
CHROME = next((p for p in [r"C:\Program Files\Google\Chrome\Application\chrome.exe",
                           r"C:\Program Files (x86)\Microsoft\Edge\Application\msedge.exe"] if os.path.exists(p)), None)
LEVELS = [("level_01_current_ui_refinement", "المستوى 1 · تحسين"),
          ("level_02_research_driven_redesign", "المستوى 2 · إعادة تصميم"),
          ("level_03_premium_educational_experience", "المستوى 3 · تجربة متميزة")]

# ---------- 1. contrast ----------
def lum(hexc):
    h = hexc.lstrip("#")
    r, g, b = (int(h[i:i + 2], 16) / 255 for i in (0, 2, 4))
    f = lambda c: c / 12.92 if c <= 0.04045 else ((c + 0.055) / 1.055) ** 2.4
    return 0.2126 * f(r) + 0.7152 * f(g) + 0.0722 * f(b)

def ratio(a, b):
    la, lb = sorted((lum(a), lum(b)), reverse=True)
    return (la + 0.05) / (lb + 0.05)

PAIRS = [  # fg, bg, minimum, use
    ("onSurface", "surface", 4.5, "body text"), ("onSurfaceVariant", "surface", 4.5, "secondary text"),
    ("onSurfaceVariant", "surfaceContainer", 4.5, "secondary text on cards"),
    ("onPrimary", "primary", 4.5, "primary button label"), ("onPrimaryContainer", "primaryContainer", 4.5, "hero card text"),
    ("onSecondaryContainer", "secondaryContainer", 4.5, "current-station icon"), ("primary", "surface", 4.5, "links, kicker text"),
    ("secondary", "surface", 4.5, "review-due text"), ("mathInk", "surface", 4.5, "math"),
    ("correct", "correctContainer", 4.5, "correct feedback title"), ("incorrect", "incorrectContainer", 4.5, "wrong feedback title"),
    ("hint", "hintContainer", 4.5, "hint feedback title"), ("onSurface", "hintContainer", 4.5, "feedback body"),
    ("gem", "surfaceContainer", 3.0, "gem count (bold, large)"), ("streak", "surfaceContainer", 3.0, "streak count (bold, large)"),
    ("outline", "surface", 3.0, "control borders (non-text)"), ("primary", "surfaceContainerHigh", 3.0, "progress fill (non-text)"),
]

def contrast_checks():
    tok = json.loads((STUDIO / "tokens.json").read_text(encoding="utf-8"))
    rows, fails = [], 0
    for scheme, roles in tok["color"].items():
        for fg, bg, need, use in PAIRS:
            if fg not in roles or bg not in roles:
                continue
            r = ratio(roles[fg], roles[bg])
            ok = r >= need
            fails += not ok
            rows.append([scheme, f"{fg} / {bg}", use, f"{r:.2f}", f"{need}", "PASS" if ok else "FAIL"])
    return {"title": "تباين الألوان (WCAG 2.2) من tokens.json", "summary": f"{len(rows)} pairs · {fails} failing",
            "cols": ["scheme", "pair", "use", "ratio", "min", "result"], "mono": [0, 1, 3, 4], "rows": rows}, fails

# ---------- 2. DOM audit ----------
def chrome_dump(url, prof):
    with tempfile.TemporaryFile() as out:
        try:
            subprocess.run([CHROME, "--headless=new", "--disable-gpu", "--no-first-run", f"--user-data-dir={prof}",
                            "--window-size=600,1000", "--virtual-time-budget=4000", "--dump-dom", url],
                           stdout=out, stderr=subprocess.DEVNULL, timeout=90)
        except subprocess.TimeoutExpired:
            return ""  # treated like a dropped dump: run() retries once, a second miss is a FAIL
        out.seek(0)
        return out.read().decode("utf-8", "replace")

def catalog(base, prof):
    dom = chrome_dump(base + "?catalog=1", prof)
    m = re.search(r'<pre id="catalog">(.*?)</pre>', dom, re.S)
    return json.loads(html.unescape(m.group(1))) if m else []

def audit(level, workers=6, only=None):
    base = (STUDIO / "app.html").as_uri()
    tmp = Path(tempfile.gettempdir())
    cat = catalog(base, str(tmp / f"enmath-qa-{os.getpid()}-cat"))
    if only: cat = [c for c in cat if re.search(only, c['id'])]
    jobs = [(c, fs, lang) for c in cat for fs in (1, 2) for lang in ('ar', 'en')]
    def run(i_job):
        i, (c, fs, lang) = i_job
        url = f"{base}?s={c['id']}&st={c['state']}&lang={lang}&theme=light&fs={fs}&font=readex&audit=1"
        m = None
        for attempt in range(3):  # headless Chrome occasionally drops a dump under load; a third miss stays a FAIL
            dom = chrome_dump(url, str(tmp / f"enmath-qa-{os.getpid()}-{i % workers}"))
            m = re.search(r'<pre id="audit">(.*?)</pre>', dom, re.S)
            if m: break
        return c, fs, lang, (json.loads(html.unescape(m.group(1))) if m else None)
    with cf.ThreadPoolExecutor(workers) as ex:
        results = list(ex.map(run, enumerate(jobs)))
    rows, fails, warns = [], 0, 0
    for c, fs, lang, a in results:
        if a is None:
            rows.append([c["id"], c["state"], lang, f"{fs * 100}%", "—", "—", "—", "—", "FAIL"]); fails += 1; continue
        hard = (a["smallText"] and fs == 1) or a["overflowX"] or a["rtlMath"] or a.get("clipped")
        soft = bool(a["smallTargets"])
        res = "FAIL" if hard else ("WARN" if soft else "PASS")
        fails += res == "FAIL"; warns += res == "WARN"
        rows.append([c["id"], c["state"], lang, f"{fs * 100}%", f"{a['minFont']:.1f}" + (" (" + "; ".join(a["smallText"][:2]) + ")" if a["smallText"] and fs == 1 else ""),
                     "; ".join(a["smallTargets"][:3]) or "—", "; ".join((a["overflowX"] + a.get("clipped", []))[:3]) or "—",
                     str(a["rtlMath"]), res])
    rows.sort(key=lambda r: ({"FAIL": 0, "WARN": 1, "PASS": 2}[r[-1]], r[0], r[1], r[2], r[3]))
    return {"title": "فحص الشاشات المرسومة (DOM)", "level": level,
            "summary": f"{len(rows)} renders · {fails} FAIL · {warns} WARN — text ≥12px at 100%, targets ≥48px, math LTR, no clipped button, nothing outside the 393px phone · Arabic and English",
            "cols": ["screen", "state", "lang", "scale", "min font px", "small targets", "overflow", "RTL math", "result"],
            "mono": [0, 1, 2, 3, 4, 5, 6], "rows": rows}, fails, warns

# ---------- 3. gallery data ----------
BASELINE = [  # before (current app) -> L1 target
    ("G9 · الرئيسية والمسار", "SCR-HOME-01", "light", ["_archive/round0_2026-12-07/comparisons/baseline/G9-HOME-001.png"]),
    ("Bac · الرئيسية (داكن)", "SCR-HOME-02", "dark", ["../ENMATH_PROGRAM/evidence/S00/screens/before/bac-dark_home-path.png"]),
    ("G9 · المنهج", "SCR-CUR-01", "light", ["_archive/round0_2026-12-07/comparisons/baseline/G9-CUR-001.png"]),
    ("Bac · المنهج (داكن)", "SCR-CUR-02", "dark", ["../ENMATH_PROGRAM/evidence/S00/screens/before/bac-dark_curriculum.png"]),
    ("الاختبار", "SCR-ASM-01", "light", ["_archive/round0_2026-12-07/comparisons/baseline/EXAM-001.png"]),
    ("الألعاب", "SCR-GAM-00", "light", ["_archive/round0_2026-12-07/comparisons/baseline/GAME-002.png"]),
    ("الأدوات", "SCR-TOL-01", "light", ["_archive/round0_2026-12-07/comparisons/baseline/TOOLS-001.png"]),
    ("Bac · الأدوات (داكن)", "SCR-TOL-01", "dark", ["../ENMATH_PROGRAM/evidence/S00/screens/before/bac-dark_tools.png"]),
    ("التقدم", "SCR-PRG-01", "light", ["_archive/round0_2026-12-07/comparisons/baseline/PROG-001.png"]),
    ("Bac · التقدم (داكن)", "SCR-PRG-01", "dark", ["../ENMATH_PROGRAM/evidence/S00/screens/before/bac-dark_progress.png"]),
    ("الخطة", "SCR-PLN-01", "light", ["_archive/round0_2026-12-07/comparisons/baseline/PLAN-001.png"]),
    ("Bac · الملف (داكن)", "SCR-PRF-01", "dark", ["../ENMATH_PROGRAM/evidence/S00/screens/before/bac-dark_profile.png"]),
]

def gallery(checks):
    levels = []
    for key, label in LEVELS:
        man = ROOT / key / "MANIFEST.csv"
        if not man.exists():
            continue
        with man.open(encoding="utf-8-sig") as f:
            rows = [{k: r[k] for k in ("id", "state", "stage", "group", "title", "lang", "theme", "fs", "font", "file")} for r in csv.DictReader(f)]
        levels.append({"key": key, "label": label, "dir": f"../{key}/screens", "rows": rows})
    base = [{"label": l, "target": t, "theme": th, "files": ["../" + f for f in fs if (ROOT / f).exists()]} for l, t, th, fs in BASELINE]
    base = [b for b in base if b["files"]]
    data = {"levels": levels, "baseline": base, "checks": checks}
    out = ROOT / "gallery" / "data.js"
    out.write_text("/* GENERATED by studio/qa.py */\nwindow.GALLERY = " + json.dumps(data, ensure_ascii=False) + ";\n", encoding="utf-8")
    return out

def main():
    sys.stdout.reconfigure(encoding="utf-8", errors="replace")
    ap = argparse.ArgumentParser()
    ap.add_argument("--level", default=LEVELS[0][0])
    ap.add_argument("--no-audit", action="store_true")
    ap.add_argument("--only", help="regex on screen ids: a quick audit of just those screens; reports are not rewritten")
    a = ap.parse_args()
    checks, report = [], [f"# QA report · {a.level}", ""]
    con, cfails = contrast_checks()
    checks.append(con)
    report += [f"## Contrast: {con['summary']}", ""] + [f"- FAIL {r[0]} {r[1]} ({r[2]}): {r[3]} < {r[4]}" for r in con["rows"] if r[-1] == "FAIL"] + [""]
    if not a.no_audit:
        dom, f, w = audit(a.level, only=a.only)
        checks.append(dom)
        report += [f"## DOM audit: {dom['summary']}", ""] + [f"- {r[-1]} {r[0]} {r[1]} {r[2]} {r[3]}: minFont={r[4]} targets={r[5]} overflow={r[6]} rtlMath={r[7]}" for r in dom["rows"] if r[-1] != "PASS"] + [""]
    if a.only:  # targeted check during development: print only, keep the full reports intact
        print(chr(10).join(report)); return
    lv = ROOT / a.level
    lv.mkdir(exist_ok=True)
    (lv / "qa.json").write_text(json.dumps(checks, ensure_ascii=False, indent=1), encoding="utf-8")
    (lv / "QA_REPORT.md").write_text("\n".join(report) + "\n", encoding="utf-8")
    print("\n".join(report[:60]))
    print("gallery data:", gallery(checks))

if __name__ == "__main__":
    main()
