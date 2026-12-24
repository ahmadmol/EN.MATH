package com.ahmadmol.enmath.l3

import com.ahmadmol.enmath.l3.core.EM
import com.ahmadmol.enmath.l3.core.P
import com.ahmadmol.enmath.l3.core.Session
import com.ahmadmol.enmath.l3.core.Try
import com.ahmadmol.enmath.l3.ex.Drafts
import com.ahmadmol.enmath.l3.ui.L3Render
import kotlin.test.Test

/**
 * The screens with a student's own log instead of the demo numbers (specs/progress-persistence.md): a new student, and one after
 * three days. Checked by eye: build/renders/live/<id>__<stage>__<new|some>.png
 */
class RenderLive {
    private val day = 20809L  // Tuesday 2026-12-22

    @Test fun render() {
        registerAll(); EM.drafts = true
        val clock = EM.today; EM.today = { day }
        val dir = L3Render.out.resolve("live").also { it.mkdirs() }
        val key = Drafts.root["lessons"].list.firstNotNullOf { Drafts.playable(it["id"].str).firstOrNull() }
        fun ok(n: Int) = List(n) { Try("q$it", "ok", first = true, lesson = "alg-1-1") }
        fun log(stage: String, a: String, b: String) = listOf(
            Session(stage, day - 2, "station", a, 6, 35, 10, ok(4)),
            Session(stage, day - 1, "station", b, 8, 25, 10, ok(3) + Try("choice", "bad", mine = "opt:1", lesson = if (stage == "g9") "alg-1-1" else null)),
            Session(stage, day, "station", null, 4, 15, 10, listOf(Try("input", "bad", mine = "tex:12"), Try("tf", "bad", mine = "opt:0"), Try("table", "bad"))),
        )
        val some = log("g9", "g1", "g2") + log("bac", "b1", "b2") + Session("g9", day, "draft", null, 3, 10, 0, listOf(Try(key, "bad", mine = "opt:0", lesson = "alg-1-1"))) + listOf(
            Session("g9", day - 1, "buy", gems = -60, item = "shield"), Session("g9", day, "game", minutes = 3, gems = 5, item = "g1", score = 40),
            Session("bac", day - 1, "exam", minutes = 170, item = "full", score = 118), Session("bac", day, "exam", minutes = 160, item = "full", score = 131, tries = listOf(Try("exam:1:0", "ok"), Try("exam:1:1", "bad"))),
        )
        val ids = listOf("home", "me", "stats", "streak", "mistakes", "mistake", "fix-round", "skillmap", "mastery", "cur", "units", "unit", "path-list", "station", "skill", "readiness-info", "profile", "tasks", "gems", "achievements", "report", "plan", "smart-review", "review-method", "goal-edit", "focus", "games", "energy", "exams", "exam-history", "exam-report", "shop", "edit-exam-date", "switch-profile")
        val fails = mutableListOf<String>()
        fun shot(id: String, stage: String, name: String, p: P = emptyMap(), as_: String = id) {
            if (id !in EM.screens) { println("RenderLive: no screen $id"); return }
            try { L3Render.render(id, stage, p = p, file = dir.resolve("${as_}__${stage}__$name.png")) } catch (e: Throwable) { fails += "$id/$stage/$name: $e"; e.printStackTrace() }
        }
        try {
            for ((name, log) in listOf("new" to emptyList(), "some" to some)) {
                EM.startProgress(log)
                for (stage in listOf("g9", "bac")) {
                    ids.forEach { shot(it, stage, name) }
                    if (name == "some") {
                        shot("station-summary", stage, name, mapOf("fix" to 1, "correct" to 1, "total" to 1, "first" to 1, "xp" to 20, "gems" to 0, "sid" to null), "summary-fix")
                        shot("smart-review", stage, name, mapOf("done" to 1, "ok" to 1, "total" to 2, "ls" to if (stage == "g9") "alg-1-1" else "p1-2-1"), "review-done")
                        EM.st.extra["meSeg"] = "plan"; shot("me", stage, name, as_ = "me-plan"); EM.st.extra["meSeg"] = "ach"; shot("me", stage, name, as_ = "me-ach"); EM.st.extra["meSeg"] = "progress"
                        EM.st.extra["homeView"] = "plan"; shot("home", stage, name, as_ = "home-plan"); EM.st.extra.remove("homeView")
                        shot("quiz-result", stage, name); shot("game-result", stage, name)
                        for (g in if (stage == "g9") listOf("g1", "g2", "g3", "g5", "g6", "g10") else listOf("g7", "g9")) shot("game-intro", stage, name, mapOf("g" to g), "game-intro-$g")
                        shot("fix-round", stage, name, mapOf("go" to 1), "fix-go")
                        shot("mistake", stage, name, mapOf("id" to "choice"), "mistake-choice")
                        shot("mistake", stage, name, mapOf("id" to "input"), "mistake-input")
                        shot("station-summary", stage, name, mapOf("correct" to 3, "total" to 4, "first" to 3, "xp" to 25, "sid" to (if (stage == "g9") "g1" else "b1"), "gems" to 10, "l0" to 1, "l1" to 2, "r0" to 0, "r1" to 0))
                    }
                }
            }
            // skills that are due, and a station left half way
            EM.startProgress(listOf(
                Session("g9", day - 5, "station", "g1", 6, 35, 10, ok(4)), Session("g9", day - 4, "station", "g4", 6, 35, 10, listOf(Try("choice", "ok", first = true, lesson = "alg-1-2"))),
                Session("g9", day - 3, "station", "g7", 6, 35, 10, listOf(Try("input", "ok", first = true, lesson = "alg-1-3"))), Session("g9", day, "left", "g2", 3, 5, 0, listOf(Try("choice", "ok", first = true, lesson = "alg-1-1"), Try("input", "bad", mine = "tex:12", lesson = "alg-1-1"))),
            ))
            listOf("smart-review", "home", "mistakes", "plan", "streak", "lesson", "review-method").forEach { shot(it, "g9", "due") }
            shot("smart-review", "g9", "due", mapOf("go" to 1), "review-go")
            // reminders, birthday, backup
            EM.st.name = "ليان"; EM.birth = 12 to 22
            listOf("settings", "privacy", "birth", "birthday", "sys-notify", "sys-denied", "profile-new", "legacy-import").forEach { shot(it, "g9", "p1", if (it == "sys-denied") mapOf("kind" to "notify") else emptyMap()) }
            EM.st.name = null; EM.birth = null
            // a quiz and an exam left half way
            EM.st.prefs["run:g9:quiz:g3"] = "s\n2\n0\n"; EM.st.prefs["run:bac:exam:"] = "s\n1\n9615\n"
            shot("quiz-start", "g9", "open", mapOf("sid" to "g3")); shot("exams", "bac", "open"); shot("exam-intro", "bac", "open"); EM.st.prefs.clear()
            // the path's stars, a quiz under its pass mark, and the results of the tests
            fun marks(right: Int, of: Int) = List(of) { Try("m$it", if (it < right) "ok" else "bad", first = it < right, lesson = "alg-1-1") }
            EM.startProgress(listOf(Session("g9", day, "station", "g1", 6, 30, 10, marks(4, 4)), Session("g9", day, "station", "g2", 6, 25, 10, marks(3, 4)), Session("g9", day, "quiz", "g3", 6, 3, 0, marks(1, 8))))
            shot("home", "g9", "stars"); shot("station", "g9", "stars", mapOf("id" to "g3")); shot("station", "g9", "stars", mapOf("id" to "g1"), "station-g1"); shot("station", "g9", "stars", mapOf("id" to "g4"), "station-g4")
            shot("quiz-start", "g9", "stars", mapOf("sid" to "g3")); shot("unit-test", "g9", "stars", mapOf("sid" to "g13"))
            shot("station-summary", "g9", "stars", mapOf("correct" to 3, "total" to 4, "first" to 3, "xp" to 25, "sid" to "g2", "gems" to 10, "stars" to 2))
            shot("unit-result", "g9", "stars", mapOf("kind" to "unit", "score" to 9, "total" to 12, "gems" to 15, "sid" to "g13"))
        } finally { EM.startProgress(null); EM.today = clock; EM.drafts = false }
        if (fails.isNotEmpty()) error("render failures:\n" + fails.joinToString("\n"))
    }
}
