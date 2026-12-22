"""Imports the Grade 9 draft question bank from `main` into kmp, as drafts.

Source: app/src/qaContent/assets/content/g9_original_draft_v1.json on `main`
        (192 questions, "DRAFT, NOT READY FOR STUDENT PUBLICATION", every question pending teacher review).
Output: ex/src/commonMain/kotlin/com/ahmadmol/enmath/l3/ex/DraftJson.kt (generated, do not edit).

Each question keeps its prompt, answer and explanation as written. Questions the app can grade on its own
(single choice, true/false, short input with a plain numeric answer) also get a player item in the shape of
EM.items (choice / input). Maths runs inside the Arabic text are kept left to right by Tx's own bidi guard.
The rest are marked for a teacher: the app shows them with their model answer only.

    git show main:app/src/qaContent/assets/content/g9_original_draft_v1.json > draft.json
    python tools/import_g9_draft.py draft.json
"""
import json
import re
import sys
from pathlib import Path

ARABIC = re.compile(r"[\u0600-\u06FF]")
NUMERIC = re.compile(r"^-?\d+(\.\d+)?(/\d+)?$")
OUT = Path(__file__).resolve().parent.parent / "ex/src/commonMain/kotlin/com/ahmadmol/enmath/l3/ex/DraftJson.kt"

KINDS = {
    "single_choice": ("اختيار من متعدد", "Multiple choice"),
    "true_false": ("صح أم خطأ", "True or false"),
    "short_input": ("إدخال رياضي", "Math input"),
    "fill_blank": ("أكمل الفراغ", "Fill the blank"),
    "error_correction": ("صحّح الخطأ", "Correct the mistake"),
    "worked_problem": ("مسألة محلولة", "Worked problem"),
}


def tex(s: str) -> str:
    """a plain-text maths answer ("√3", "x²+8x+16", "AD/AB=AE/AC") as TeX for the maths view"""
    s = s.strip()
    s = re.sub(r"√(\d+|[A-Za-z])", r"\\sqrt{\1}", s)
    s = re.sub(r"\b(sin|cos|tan)", r"\\\1 ", s)
    s = re.sub(r"([A-Za-z0-9]+)/([A-Za-z0-9]+)", r"\\frac{\1}{\2}", s)
    for a, b in (("²", "^{2}"), ("³", "^{3}"), ("θ", "\\theta "), ("°", "^{\\circ}"), ("≤", "\\le "), ("≥", "\\ge "),
                 ("×", "\\times "), ("∥", "\\parallel "), ("π", "\\pi ")):
        s = s.replace(a, b)
    return s


def ar(t: str) -> dict:
    # the bank is Arabic only: English shows the Arabic text
    return {"ar": t, "en": t}


def opt(text: str, ok: bool, why: str) -> dict:
    o = {"t": ar(text)} if ARABIC.search(text) else {"m": tex(text)}
    if ok:
        o["ok"] = True
    else:
        o["why"] = ar(why)
    return o


def item(q: dict):
    """the player item, or (None, reason) when only a teacher can grade it"""
    kind = KINDS[q["interaction"]]
    base = {"kind": {"ar": kind[0], "en": kind[1]}, "text": ar(q["prompt"]), "okWhy": ar(q["explanation"])}
    inter = q["interaction"]
    if inter == "single_choice":
        ch = q["choices"]
        if any("الخيارات" in c for c in ch) or not 0 <= q["correctOptionIndex"] < len(ch):
            return None, "malformed"
        wrong = "ليست الإجابة. " + q["explanation"]
        return {"type": "choice", **base, "opts": [opt(c, i == q["correctOptionIndex"], wrong) for i, c in enumerate(ch)]}, None
    if inter == "true_false":
        ok = q["correctBoolean"]
        wrong = q["explanation"]
        return {"type": "choice", **base, "opts": [opt("صح", ok, wrong), opt("خطأ", not ok, wrong)]}, None
    if inter == "short_input":
        a = q["answer"].replace("°", "").replace("سم³", "").replace("سم", "").strip()
        if not NUMERIC.match(a):
            return None, "teacher"
        it = {"type": "input", **base, "accept": [a], "show": tex(q["answer"].replace("سم³", "").replace("سم", "").strip()),
              "whyBad": ar(q["explanation"])}
        if "/" in a and re.search(r"مختزل|اختزل", q["prompt"]):
            it["form"] = "reduced"
            it["whyForm"] = ar("القيمة صحيحة. اختزل الكسر حتى لا يبقى قاسم مشترك بين البسط والمقام.")
        return it, None
    return None, "teacher"


def main(src: str) -> None:
    d = json.loads(Path(src).read_text(encoding="utf-8"))
    units = [{"id": u["id"], "book": "alg" if "-A-" in u["id"] else "geo", "n": int(u["id"][-2:]), "name": u.get("name") or u.get("title")}
             for u in d["units"]]
    lessons = [{"id": l["id"], "unit": l["unitId"], "n": int(l["id"][-2:]), "name": l["name"], "goal": l["goal"]} for l in d["lessons"]]
    qs = []
    for q in d["questions"]:
        it, why = item(q)
        e = {"id": q["id"], "lesson": q["lessonId"], "n": int(q["id"][-2:]), "inter": q["interaction"], "diff": q["difficulty"],
             "prompt": q["prompt"], "answer": q["answer"], "expl": q["explanation"], "diagram": q["needsDiagram"]}
        if it:
            e["item"] = it
        else:
            e["grade"] = why
        qs.append(e)
    bank = {"source": "main:app/src/qaContent/assets/content/g9_original_draft_v1.json", "status": d["editorialStatus"],
            "generated": d["generatedDate"], "units": units, "lessons": lessons, "questions": qs}
    raw = json.dumps(bank, ensure_ascii=False, separators=(",", ":"))
    # Kotlin string constants stay under 64 KB of UTF-8: split on character count, well below the limit
    parts = [raw[i:i + 18000] for i in range(0, len(raw), 18000)]
    assert '"""' not in raw
    dollar = "${'$'}"
    body = "\n".join('private const val DRAFT_%d = """%s"""' % (i, p.replace("$", dollar)) for i, p in enumerate(parts))
    joined = " + ".join(f"DRAFT_{i}" for i in range(len(parts)))
    OUT.write_text(
        "// GENERATED by kmp/tools/import_g9_draft.py from the Grade 9 draft bank on `main`. Do not edit by hand.\n"
        "// DRAFT, NOT READY FOR STUDENT PUBLICATION: every question awaits teacher review; rights pending.\n"
        "package com.ahmadmol.enmath.l3.ex\n\n" + body + f"\n\ninternal val DRAFT_JSON: String get() = {joined}\n",
        encoding="utf-8",
    )
    auto = sum(1 for q in qs if "item" in q)
    print(f"{len(units)} units, {len(lessons)} lessons, {len(qs)} questions, {auto} auto-graded, "
          f"{sum(1 for q in qs if q.get('grade') == 'malformed')} malformed -> {OUT}")


if __name__ == "__main__":
    main(sys.argv[1])
