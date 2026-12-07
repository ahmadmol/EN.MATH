"""Verify diagram PNGs, evidence links and selected offline prototype interactions."""
import argparse
import csv
import hashlib
import json
from collections import Counter
from html.parser import HTMLParser
from pathlib import Path
from urllib.parse import unquote, urlsplit

from PIL import Image
from playwright.sync_api import sync_playwright
from render import LEVELS, ROOT, screens, variants


class LinkParser(HTMLParser):
    def __init__(self):
        super().__init__()
        self.links = []

    def handle_starttag(self, tag, attrs):
        self.links.extend(value for key, value in attrs if key in {"href","src"} and value)


def verify_manifest(level, name, specs):
    scope = [s for s in specs if level != 1 or s["scope"] not in {"content","proposed"}]
    expected = {(s["id"],language,theme,profile) for s in scope for language,theme,profile in variants(level,s)}
    directory = ROOT/name
    with (directory/"MANIFEST.csv").open(encoding="utf-8-sig",newline="") as inp:
        frames = list(csv.DictReader(inp))
    actual = {(r["screen_id"],r["language"],r["theme"],r["viewport"]) for r in frames}
    assert expected == actual and len(actual) == len(frames), (name,expected-actual,actual-expected)
    entries = {r["image"] for r in frames}
    assert len(entries) == len(frames)
    assert entries == {p.relative_to(directory).as_posix() for p in (directory/"screens").glob("*.png")}
    for row in frames:
        path=directory/row["image"]
        assert hashlib.sha256(path.read_bytes()).hexdigest()==row["sha256"],path
        with Image.open(path) as image:
            assert image.format=="PNG" and image.size==(int(row["width"]),int(row["height"])),path
            image.verify()
    sample=(ROOT/"qa"/f"level-0{level}-render.json")
    checks=json.loads(sample.read_text(encoding="utf-8"))
    assert len(checks["checks"]) == len(frames)
    assert not checks["errors"]
    assert all(not c["horizontalOverflow"] and not c["smallTargets"] and c["mathLTR"] and
               c["text"]>0 and c["visibleViewport"]>100 for c in checks["checks"]),name
    duplicate = Counter(r["sha256"] for r in frames)
    return {"screens":len(scope),"images":len(frames),"duplicate_hashes":sum(n-1 for n in duplicate.values()),
            "scrolling_frames":sum(c["verticalScroll"] for c in checks["checks"])}


def static_links():
    checked=0
    for gallery in ROOT.rglob("*.html"):
        parser = LinkParser()
        contents = gallery.read_text(encoding="utf-8")
        parser.feed(contents)
        if '<script id="dataset"' in contents:
            data = json.loads(contents.split('data-prototype=',1)[1].split(">",1)[1].split("</script>",1)[0])
            parser.links.extend(item["href"] for item in data["images"])
            parser.links.extend(item["href"] for item in data["baseline"].values())
        for link in parser.links:
            url=urlsplit(link)
            if url.scheme or not url.path:
                continue
            path=(gallery.parent/unquote(url.path)).resolve()
            assert path.is_relative_to(ROOT) and path.is_file(),(gallery,link)
            checked+=1
    return checked


def luminance(val):
    if len(val) == 4:
        val = "#" + "".join(component * 2 for component in val[1:])
    levels=[int(val[i:i+2],16)/255 for i in (1,3,5)]
    rgb=[c/12.92 if c<=.04045 else ((c+.055)/1.055)**2.4 for c in levels]
    return sum(c*w for c,w in zip(rgb,[.2126,.7152,.0722],strict=True))


def browser_checks(browser_path):
    cases=[]
    specs={s["id"]:s for s in screens()}
    with sync_playwright() as p:
        browser=p.chromium.launch(executable_path=browser_path,headless=True)
        page=browser.new_page(viewport={"width":1280,"height":930})
        errors=[]
        page.on("pageerror",lambda error:errors.append(str(error)))
        page.goto((ROOT/"comparisons/index.html").as_uri(),wait_until="load")
        page.locator("#query").fill("G9-HOME-001")
        card=page.locator("article")
        assert card.count()==1
        assert card.locator("img").count()==4
        assert card.locator("img").evaluate_all("items => items.every(item => item.complete && item.naturalWidth > 0)")
        page.locator("#level").select_option("3")
        page.locator("#language").select_option("en")
        page.locator("#theme").select_option("dark")
        page.locator("#stage").select_option("G9")
        page.locator("#state").select_option("default")
        assert card.count()==1 and card.locator("img").count()==1
        assert "__en__dark__" in card.locator("img").get_attribute("src")
        page.locator("#query").fill("no-such-element")
        assert card.count()==0 and page.locator(".missing").count()==1
        cases.append("Gallery comparison, level/stage/language/theme/state and empty results")

        page.goto((ROOT/"prototype/index.html").as_uri()+"?screen=G9-HOME-001",wait_until="load")
        page.get_by_role("button",name="عرض قائمة",exact=True).click()
        assert page.locator(".journey-path").evaluate("element => element.classList.contains('linear-list')")
        page.get_by_role("button",name="المسار",exact=True).click()
        assert not page.locator(".journey-path").evaluate("element => element.classList.contains('linear-list')")
        cases.append("Journey list selection and return")
        page.goto((ROOT/"prototype/index.html").as_uri()+"?screen=G9-HOME-002",wait_until="load")
        page.get_by_role("button",name="الهندسة",exact=True).click()
        assert page.locator('[data-unit-list="1"] .row').count()==4
        assert page.locator('[data-unit-list="1"]').is_visible()
        assert not page.locator('[data-unit-list="0"]').is_visible()
        cases.append("Grade 9 switches between six algebra and four geometry units")
        page.goto((ROOT/"prototype/index.html").as_uri()+"?screen=TOOLS-002&language=en",wait_until="load")
        entry=page.get_by_role("textbox",name="Math expression")
        original=entry.input_value()
        page.locator('[data-key="7"]').click()
        assert entry.input_value()==original+"7"
        page.locator('[data-key="⌫"]').click()
        assert entry.input_value()==original
        cases.append("Local math keypad edits and deletes")
        page.goto((ROOT/"prototype/index.html").as_uri()+"?screen=PRA-003&language=en",wait_until="load")
        first=page.locator(".choice").first
        assert first.get_attribute("aria-pressed")=="false"
        first.click()
        assert first.get_attribute("aria-pressed")=="true"
        cases.append("Answer initially blank and selection announced")
        page.goto((ROOT/"prototype/index.html").as_uri()+"?screen=TOOLS-006&language=en",wait_until="load")
        page.get_by_text("Function value table",exact=True).click()
        assert page.locator("details").get_attribute("open") is not None
        assert page.get_by_role("table").is_visible()
        cases.append("Graph value table has keyboard-accessible disclosure")

        pairs=[("ink","paper"),("ink","surface"),("muted","paper"),("muted","surface"),("primary","wash"),
               ("primary","on"),("path-ink","hero"),("path-muted","hero"),("good","good-bg"),("bad","bad-bg")]
        scores=[]
        for level in (1,2,3):
            for theme in ("light","dark"):
                for key in ("G9-HOME-001","BAC-HOME-001"):
                    page.evaluate("([s,c]) => renderScreen(s,c)",[specs[key],{"level":level,"language":"ar","theme":theme}])
                    for a,b in pairs:
                        colors=page.locator(".screen").evaluate(
                            "(el,keys) => keys.map(key=>getComputedStyle(el).getPropertyValue('--'+key).trim())",[a,b])
                        hi,lo=sorted(map(luminance,colors),reverse=True)
                        ratio=(hi+.05)/(lo+.05)
                        scores.append({"level":level,"theme":theme,"stage":key.split("-")[0],"pair":a+"/"+b,"ratio":round(ratio,3)})
                        assert ratio>=4.5,scores[-1]
        assert not errors,errors
        browser.close()
    return {"cases":cases,"contrast":scores,"contrast_min":min(row["ratio"] for row in scores)}


def main():
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--browser",default=r"C:\Program Files\Google\Chrome\Application\chrome.exe")
    args=parser.parse_args()
    specs=screens()
    report={"levels":{name:verify_manifest(i,name,specs) for i,name in enumerate(LEVELS,1)},
            "local_links_checked":static_links(),"browser":browser_checks(args.browser)}
    (ROOT/"qa/visual-verification.json").write_text(json.dumps(report,ensure_ascii=False,indent=2),encoding="utf-8")
    print({**report,"browser":{"cases":report["browser"]["cases"],"contrast_min":report["browser"]["contrast_min"]}})


if __name__=="__main__":
    main()
