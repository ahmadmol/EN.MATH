"""Render offline design mockups and create their evidence manifests."""
import argparse
import csv
import hashlib
import json
import shutil
from pathlib import Path

from playwright.sync_api import sync_playwright


ROOT = Path(__file__).resolve().parents[1]
REPO = ROOT.parent
LEVELS = [
    "level_01_current_ui_refinement",
    "level_02_research_driven_redesign",
    "level_03_premium_educational_experience",
]
FIELDS = ("id", "family", "state", "scope", "routes", "ar", "en", "descAr", "descEn", "actionAr", "actionEn")
RISK_FAMILIES = {"path", "station", "question", "exam", "keys", "graph", "timer", "confirm", "empty"}
PROFILES = {
    "G9-HOME-001": ["small", "large-font", "reduced"],
    "BAC-HOME-001": ["small", "wide"],
    "PRA-013": ["large-font"],
    "BAC-EXAM-003": ["small", "large-font"],
    "TOOLS-002": ["small"],
    "TOOLS-006": ["wide", "landscape"],
    "PLAN-008": ["large-font"],
    "ENTRY-009": ["small"],
}
VIEWPORTS = {"phone": (393, 852), "small": (320, 640), "large-font": (360, 780), "wide": (816, 900),
             "landscape": (780, 390), "reduced": (393, 852)}
HISTORICAL = {
    "ENTRY-001": "FOCUS_SESSION_1_1_1/captures/01_launch.png",
    "G9-HOME-001": "G9_4H_INSPECTION/device/08-home.png",
    "G9-HOME-002": "G9_VISUAL_ACCEPTANCE/SCREENSHOTS/after/10c_sections_sheet.png",
    "G9-HOME-004": "G9_4H_INSPECTION/device/09-geometry-sheet.png",
    "G9-CUR-001": "G9_4H_INSPECTION/device/10-curriculum.png",
    "G9-CUR-002": "G9_VISUAL_ACCEPTANCE/SCREENSHOTS/after/05_algebra_book.png",
    "GAME-002": "G9_4H_INSPECTION/device/04-algebra-race.png",
    "GAME-003": "G9_VISUAL_ACCEPTANCE/SCREENSHOTS/after/13_fraction_ship.png",
    "EXAM-001": "G9_4H_INSPECTION/device/11-exam-review.png",
    "TOOLS-001": "G9_4H_INSPECTION/device/03-tools.png",
    "TOOLS-011": "G9_4H_INSPECTION/device/12-camera-after-copy.png",
    "PLAN-001": "G9_VISUAL_ACCEPTANCE/SCREENSHOTS/after/06_study_plan.png",
    "PLAN-006": "G9_VISUAL_ACCEPTANCE/SCREENSHOTS/after/03_focus.png",
    "PROG-001": "G9_VISUAL_ACCEPTANCE/SCREENSHOTS/after/08_progress.png",
    "PROG-003": "G9_4H_INSPECTION/device/02-top.png",
    "ACC-001": "G9_VISUAL_ACCEPTANCE/SCREENSHOTS/after/09_profile.png",
}
ALTERNATIVES = {
    "G9-HOME-001": "Tile board; lower scanning distance but unclear station sequence",
    "BAC-HOME-001": "Unit tiles; easier skipping but weaker continuity from book to next station",
    "G9-HOME-003": "Single summary; lacks a way to see unit and source context",
    "PRA-003": "Two-column answers; less room for translated options and large type",
    "BAC-EXAM-003": "Linear pager; cannot jump back to an unanswered question",
    "TOOLS-009": "Numeric-only entry; insufficient for fractions, powers and roots",
    "TOOLS-002": "Numeric-only entry; insufficient for editing equations",
    "TOOLS-006": "Graph without coefficient control; lower density but limited exploration",
    "BAC-EXAM-005": "Score-only summary; weaker direction for review",
}


def screens():
    rows = []
    for line in (ROOT / "prototype/screens.tsv").read_text(encoding="utf-8").splitlines():
        if not line or line.startswith("#"):
            continue
        screen = dict(zip(FIELDS, line.split("|"), strict=True))
        screen["stage"] = ("G9" if screen["id"].startswith("G9-") else "BAC" if screen["id"].startswith("BAC-")
                           else "TEACHER" if screen["id"].startswith("TCH-") else "SHARED")
        rows.append(screen)
    if len({s["id"] for s in rows}) != len(rows):
        raise ValueError("Duplicate screen ID")
    return rows


def write_csv(path, rows):
    with path.open("w", encoding="utf-8-sig", newline="") as output:
        writer = csv.DictWriter(output, fieldnames=list(rows[0]))
        writer.writeheader()
        writer.writerows(rows)


def copy_assets():
    dest = ROOT / "prototype/assets"
    dest.mkdir(exist_ok=True)
    for name in ("ibm_plex_arabic.ttf", "inter.ttf"):
        shutil.copyfile(REPO / "app/src/main/res/font" / name, dest / name)
    for name in ("Inter-OFL.txt", "IBM-Plex-OFL.txt"):
        shutil.copyfile(REPO / "docs/licenses" / name, dest / name)


def variants(level, screen):
    yield "ar", "light", "phone"
    if level == 3:
        yield from [("ar", "dark", "phone"), ("en", "light", "phone"), ("en", "dark", "phone")]
        for profile in PROFILES.get(screen["id"], ()):
            yield "ar", "dark" if profile == "large-font" else "light", profile
    elif screen["family"] in RISK_FAMILIES or screen["id"] in {"ENTRY-001", "TOOLS-001", "G9-CUR-001", "BAC-CUR-001"}:
        yield "ar", "dark", "phone"


AUDIT_JS = """() => {
  const screen = document.querySelector('.screen'), main = screen.querySelector('.main');
  const controls = [...screen.querySelectorAll('button, input:not([type=range])')];
  const smallTargets = controls.filter(node => node.getClientRects().length && node.getBoundingClientRect().height < 47.9)
    .map(node => node.textContent.trim() || node.getAttribute('aria-label') || 'input');
  const direction = [...screen.querySelectorAll('.math')].every(node => getComputedStyle(node).direction === 'ltr');
  return {horizontalOverflow: screen.scrollWidth > screen.clientWidth || main.scrollWidth > main.clientWidth,
    verticalScroll: main.scrollHeight > main.clientHeight, smallTargets, mathLTR: direction,
    visibleViewport: main.clientHeight, text: main.innerText.trim().length,
    locale: document.documentElement.lang, direction: document.documentElement.dir};
}"""


def render(level, browser_path, limit=None, checks_only=False):
    copy_assets()
    directory = ROOT / LEVELS[level - 1]
    (directory / "screens").mkdir(parents=True, exist_ok=True)
    (directory / "design-system").mkdir(exist_ok=True)
    eligible = [s for s in screens() if level != 1 or s["scope"] not in {"proposed", "content"}]
    if limit:
        eligible = [s for s in eligible if s["id"] in limit]
    rows = []
    all_checks = []
    errors = []
    with sync_playwright() as p:
        browser = p.chromium.launch(executable_path=browser_path, headless=True,
                                    args=["--disable-background-networking", "--no-first-run"])
        page = browser.new_page(viewport={"width": 393, "height": 852}, device_scale_factor=1)
        page.on("pageerror", lambda error: errors.append(str(error)))
        page.goto((ROOT / "prototype/index.html").as_uri(), wait_until="load")
        page.evaluate("document.fonts.load('16px Plex'); document.fonts.load('16px Inter');")
        for screen in eligible:
            for language, theme, profile in variants(level, screen):
                width, height = VIEWPORTS[profile]
                page.set_viewport_size({"width":width, "height":height})
                page.emulate_media(reduced_motion="reduce" if profile == "reduced" else "no-preference")
                config = {"level":level, "language":language, "theme":theme, "profile":profile}
                page.evaluate("([s,c]) => window.renderScreen(s,c)", [screen,config])
                page.evaluate("document.fonts.ready")
                suffix = "" if profile == "phone" else "__" + profile
                name = f"{screen['id']}__{language}__{theme}__{screen['state']}{suffix}.png"
                output = directory / "screens" / name
                if not checks_only:
                    page.screenshot(path=output, animations="disabled")
                result = page.evaluate(AUDIT_JS)
                result.update(image=name)
                all_checks.append(result)
                rows.append(dict(screen_id=screen["id"], stage=screen["stage"], scope=screen["scope"],
                    language=language, theme=theme, state=screen["state"], viewport=profile, width=width, height=height,
                    image=output.relative_to(directory).as_posix(), version=f"V{level}", source="Original local HTML/CSS/Canvas mockup",
                    flow=screen["family"], routes=screen["routes"], title=screen[language], sha256=hashlib.sha256(output.read_bytes()).hexdigest()))
        browser.close()
    if not limit:
        write_csv(directory / "MANIFEST.csv", rows)
        (ROOT / "qa" / f"level-0{level}-render.json").write_text(json.dumps(
            {"screens":len(eligible),"images":len(rows),"errors":errors,"checks":all_checks},ensure_ascii=False,indent=2),encoding="utf-8")
    print(f"Level {level}: {len(eligible)} screen IDs, {len(rows)} PNGs, {len(errors)} browser errors",
          f"overflow={sum(c['horizontalOverflow'] for c in all_checks)}",
          f"small-target-frames={sum(bool(c['smallTargets']) for c in all_checks)}")
    if errors:
        raise SystemExit(1)


def render_alternatives(browser_path):
    dest = ROOT / "comparisons/alternatives"
    dest.mkdir(exist_ok=True)
    rows = []
    chosen = {s["id"]:s for s in screens() if s["id"] in ALTERNATIVES}
    with sync_playwright() as p:
        browser = p.chromium.launch(executable_path=browser_path, headless=True)
        page = browser.new_page(viewport={"width":393,"height":852})
        page.goto((ROOT/"prototype/index.html").as_uri(), wait_until="load")
        for screen_id, concept in ALTERNATIVES.items():
            config = {"level":2,"language":"ar","theme":"light","alternative":True}
            page.evaluate("([s,c]) => window.renderScreen(s,c)",[chosen[screen_id],config])
            page.evaluate("document.fonts.ready")
            filename = screen_id+"__alternative.png"
            page.screenshot(path=dest/filename,animations="disabled")
            row = next(variants(2, chosen[screen_id]))
            selected = f"{screen_id}__{row[0]}__{row[1]}__{chosen[screen_id]['state']}.png"
            rows.append({"screen_id":screen_id, "alternative":filename,"reason":concept,
                         "selected":f"../../{LEVELS[1]}/screens/{selected}"})
        browser.close()
    write_csv(dest/"MANIFEST.csv",rows)


if __name__=="__main__":
    cli=argparse.ArgumentParser(description=__doc__)
    cli.add_argument("level",type=int,choices=(1,2,3))
    cli.add_argument("--browser",default=r"C:\Program Files\Google\Chrome\Application\chrome.exe")
    cli.add_argument("--only",nargs="+",help="Render a few screens without overwriting the full manifest")
    cli.add_argument("--alternatives",action="store_true",help="Render the V2 options separately")
    cli.add_argument("--checks-only",action="store_true",help="Re-run layout checks against the rendered variants")
    args=cli.parse_args()
    if args.alternatives:
        render_alternatives(args.browser)
    else:
        render(args.level,args.browser,args.only,args.checks_only)
