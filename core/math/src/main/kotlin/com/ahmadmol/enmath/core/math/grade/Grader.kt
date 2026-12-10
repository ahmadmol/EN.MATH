package com.ahmadmol.enmath.core.math.grade

import com.ahmadmol.enmath.core.math.ast.Node
import com.ahmadmol.enmath.core.math.ast.NumberNode
import com.ahmadmol.enmath.core.math.ast.RelOp
import com.ahmadmol.enmath.core.math.ast.RelationNode
import com.ahmadmol.enmath.core.math.ast.SystemNode
import com.ahmadmol.enmath.core.math.ast.TupleNode
import com.ahmadmol.enmath.core.math.ast.VarNode
import com.ahmadmol.enmath.core.math.equivalence.Equivalence
import com.ahmadmol.enmath.core.math.equivalence.EquivalenceResult
import com.ahmadmol.enmath.core.math.equivalence.Method
import com.ahmadmol.enmath.core.math.equivalence.VarRange
import com.ahmadmol.enmath.core.math.equivalence.Verdict
import com.ahmadmol.enmath.core.math.expr.Evaluator
import com.ahmadmol.enmath.core.math.expr.Expr
import com.ahmadmol.enmath.core.math.expr.ExprPrinter
import com.ahmadmol.enmath.core.math.expr.Simplifier
import com.ahmadmol.enmath.core.math.grade.misconception.DetectionContext
import com.ahmadmol.enmath.core.math.grade.misconception.MisconceptionId
import com.ahmadmol.enmath.core.math.grade.misconception.Misconceptions
import com.ahmadmol.enmath.core.math.i18n.Message
import com.ahmadmol.enmath.core.math.sets.RealSet
import com.ahmadmol.enmath.core.math.steps.Statement
import com.ahmadmol.enmath.core.math.steps.Step
import com.ahmadmol.enmath.core.math.steps.Transform
import com.ahmadmol.enmath.core.math.verify.StepVerifier
import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode

/**
 * Grading of one typed answer against an [AnswerSpec] (EDUCATIONAL_STRATEGY §6.3, ARCHITECTURE_PLAN §7.1).
 *
 * Order of decisions: unreadable text → value (equivalence on the domain, set comparison, tolerance) → requested form
 * (judged on the syntax tree) → common error (pluggable [Misconceptions]) → partial credit.
 *
 * Owner-approved rules (ENMATH_PROGRAM/GRADING_POLICY.md):
 * - **CLARIFY-ONLY-AMBIGUOUS**: input is "genuinely ambiguous" exactly when the parser reports an ambiguity warning
 *   ([com.ahmadmol.enmath.core.math.parse.ParseWarning]: `1/2x`, `√2x`, `e^2x`). Such an answer always gets
 *   [GradeVerdict.CLARIFY], whatever its literal reading is worth: it is never marked right or wrong. Unusual but
 *   unambiguous input (`x++1`, Arabic digits, `×`, `÷`, extra spaces) is graded normally; input that does not parse is
 *   [GradeVerdict.UNREADABLE], not CLARIFY.
 * - **FORM-EXPLICIT**: [GradeVerdict.CORRECT_BUT_FORM] only arises from a form the spec lists ([AnswerSpec] `forms`)
 *   or from a [Tolerance.DecimalPlaces] the spec declares. Without a listed form any equivalent answer is CORRECT.
 * - **UNSOLVED-ZERO**: a relation that is equivalent to the answer but not solved for the unknown (`2x > 4` for
 *   `x > 2`) earns nothing ([FormPolicy.Solved] is reported as the reason). In an answer with several components
 *   (`x = 2 or 2x = 6`, `x = 1, 2y = 4`) only the unsolved component earns nothing; the solved ones are graded as
 *   usual and the unsolved one counts as a wrong item.
 */
object Grader {
    private val MC = MathContext(50, RoundingMode.HALF_EVEN)

    fun check(spec: AnswerSpec, studentText: String): GradeResult = when (spec) {
        is AnswerSpec.Expression -> expression(spec, studentText)
        is AnswerSpec.Number -> number(spec, studentText)
        is AnswerSpec.SolutionSet -> solutionSet(spec, studentText)
        is AnswerSpec.RelationWithSolutions -> relationWithSolutions(spec, studentText)
        is AnswerSpec.EquivalentRelation -> equivalentRelation(spec, studentText)
        is AnswerSpec.Point -> point(spec, studentText)
        is AnswerSpec.Values -> values(spec, studentText)
        is AnswerSpec.Choice -> choice(spec, studentText)
    }

    /**
     * Content checks before publishing (§6.3: a question that cannot be graded automatically is not published).
     * Returns the problems found; empty when the spec is usable.
     */
    fun validate(spec: AnswerSpec): List<String> {
        val problems = ArrayList<String>()
        fun parses(label: String, text: String?): Node? {
            if (text == null) return null
            return try {
                StudentInput.trusted(text)
            } catch (e: IllegalArgumentException) {
                problems += "$label does not parse: ${e.message}"
                null
            }
        }
        when (spec) {
            is AnswerSpec.Expression -> {
                parses("problem", spec.problem)
                val n = parses("expected", spec.expected) ?: return problems
                if (StudentInput.exprOrNull(n) == null) problems += "expected is not an expression"
                Forms.firstUnmet(spec.forms, n)?.let { problems += "expected does not meet its own form $it" }
                val r = check(spec, spec.expected)
                if (r.verdict != GradeVerdict.CORRECT) problems += "expected answer grades as ${r.verdict}"
            }
            is AnswerSpec.Number -> {
                parses("problem", spec.problem)
                val n = parses("expected", spec.expected) ?: return problems
                val e = StudentInput.exprOrNull(n)
                if (e == null || e.variables().isNotEmpty()) problems += "expected is not a number"
            }
            is AnswerSpec.SolutionSet -> {
                parses("problem", spec.problem)
                val n = parses("expected", spec.expected) ?: return problems
                val s = StudentInput.set(n, spec.variable)
                if (s == null) problems += "expected is not a solution set"
                Forms.firstUnmet(spec.forms, n, FormContext(s, spec.variable))?.let {
                    problems += "expected does not meet its own form $it"
                }
                val p = spec.problem?.let { runCatching { StudentInput.trusted(it) }.getOrNull() }
                val st = p?.let(StudentInput::statement)
                if (s != null &&
                    st != null &&
                    !concludes(st, spec.variable, s)
                ) {
                    problems += "expected is not the solution set of the problem"
                }
            }
            is AnswerSpec.RelationWithSolutions -> {
                val n = parses("solution set", spec.solutionSet) ?: return problems
                if (StudentInput.set(n, spec.variable) == null) problems += "solution set is not a set"
            }
            is AnswerSpec.EquivalentRelation -> {
                val n = parses("expected", spec.expected) ?: return problems
                if (StudentInput.statement(n) == null) problems += "expected is not a relation"
            }
            is AnswerSpec.Point -> {
                val n = parses("expected", spec.expected) ?: return problems
                if (n !is TupleNode || !n.parenthesised) problems += "expected is not a point"
            }
            is AnswerSpec.Values -> spec.expected.forEach { parses("value", it) }
            is AnswerSpec.Choice -> if (spec.correct.isEmpty()) problems += "no correct choice"
        }
        return problems
    }

    // ---- shared outcomes ----

    private fun correct(method: Method?, proven: Boolean, interpretation: String? = null) =
        GradeResult(GradeVerdict.CORRECT, Message("grade.correct"), method = method, proven = proven, interpretation = interpretation)

    /** Value accepted: check the requested forms on the student's tree. */
    private fun accepted(node: Node, forms: List<FormPolicy>, ctx: FormContext, method: Method?, proven: Boolean): GradeResult {
        val unmet = Forms.firstUnmet(forms, node, ctx) ?: return correct(method, proven)
        return GradeResult(GradeVerdict.CORRECT_BUT_FORM, unmet.message(), unmetForm = unmet, method = method, proven = proven)
    }

    private fun incorrect(feedback: Message, interpretation: String? = null, method: Method? = null) = GradeResult(
        GradeVerdict.INCORRECT,
        feedback,
        method = method,
        proven = method == Method.COUNTEREXAMPLE,
        interpretation = interpretation
    )

    private fun undecided(method: Method?) = GradeResult(GradeVerdict.UNDECIDED, Message("grade.undecided"), method = method)

    /** Ambiguous input: ask for brackets instead of grading (the literal reading's verdict is kept for analytics). */
    internal fun clarifyIfWarned(r: GradeResult, warnings: List<com.ahmadmol.enmath.core.math.parse.ParseWarning>): GradeResult {
        if (warnings.isEmpty() || r.verdict == GradeVerdict.UNREADABLE) return r
        return GradeResult(
            GradeVerdict.CLARIFY,
            Message(warnings.first().key),
            warnings = warnings,
            interpreted = r.verdict,
            interpretation = r.interpretation
        )
    }

    private fun withMisconception(base: GradeResult, ctx: DetectionContext): GradeResult {
        val d = Misconceptions.detect(ctx) ?: return base
        return base.copy(misconception = d.id, feedback = d.hint)
    }

    private fun accept(eq: EquivalenceResult, policy: NumericPolicy): Boolean? = when {
        eq.verdict == Verdict.EQUIVALENT && eq.method == Method.SYMBOLIC -> true
        eq.verdict == Verdict.EQUIVALENT -> if (policy == NumericPolicy.ACCEPT_SAMPLED) true else null
        eq.verdict == Verdict.NOT_EQUIVALENT -> false
        else -> null
    }

    private fun show(e: Expr): String = runCatching { ExprPrinter.unicode(Simplifier.simplify(e)) }.getOrDefault(ExprPrinter.unicode(e))

    // ---- expressions ----

    private fun expression(spec: AnswerSpec.Expression, text: String): GradeResult {
        val read = when (val r = StudentInput.read(text)) {
            is Reading.Bad -> return r.result
            is Reading.Ok -> r
        }
        val node = read.node
        val eNode = StudentInput.trusted(spec.expected)
        val expected = StudentInput.exprOrNull(eNode) ?: throw IllegalArgumentException("Expected answer is not an expression")
        val student = StudentInput.exprOrNull(node)
            ?: return Grader.clarifyIfWarned(incorrect(Message("grade.expect.expression")), read.warnings)
        val eq = Equivalence.check(student, expected, spec.domain)
        val result = when (accept(eq, spec.numeric)) {
            true -> accepted(node, spec.forms, FormContext(), eq.method, eq.isProven)
            null -> undecided(eq.method)
            false -> {
                val extra = student.variables() - expected.variables()
                val base = if (extra.isNotEmpty()) {
                    incorrect(
                        Message("grade.incorrect.variables", mapOf("vars" to extra.sorted().joinToString(", "))),
                        show(student),
                        eq.method
                    )
                } else {
                    incorrect(Message("grade.incorrect", mapOf("answer" to show(student))), show(student), eq.method)
                }
                withMisconception(
                    base,
                    DetectionContext(
                        spec.problem?.let(StudentInput::trusted),
                        eNode,
                        expected,
                        null,
                        node,
                        student,
                        null,
                        domain = spec.domain
                    )
                )
            }
        }
        return clarifyIfWarned(result, read.warnings)
    }

    // ---- numbers ----

    private fun value(e: Expr): BigDecimal? = Evaluator.evalOrNull(e, emptyMap(), MC)

    private fun number(spec: AnswerSpec.Number, text: String): GradeResult {
        val read = when (val r = StudentInput.read(text)) {
            is Reading.Bad -> return r.result
            is Reading.Ok -> r
        }
        val node = read.node
        val eNode = StudentInput.trusted(spec.expected)
        val expected = StudentInput.exprOrNull(eNode) ?: throw IllegalArgumentException("Expected answer is not a number")
        val student = StudentInput.exprOrNull(node)
        if (student == null ||
            student.variables().isNotEmpty()
        ) {
            return clarifyIfWarned(incorrect(Message("grade.expect.number")), read.warnings)
        }
        val decimalForm = spec.forms.filterIsInstance<FormPolicy.Decimal>().firstOrNull()
        val tolerance = if (spec.tolerance == Tolerance.Exact &&
            decimalForm != null
        ) {
            Tolerance.DecimalPlaces(decimalForm.places)
        } else {
            spec.tolerance
        }
        val otherForms = spec.forms.filter { it !is FormPolicy.Decimal }
        val sv = value(student)
        val ev = value(expected) ?: throw IllegalArgumentException("Expected number is undefined")
        val ctx = DetectionContext(
            spec.problem?.let(StudentInput::trusted),
            eNode,
            expected,
            null,
            node,
            student,
            null,
            approximationAllowed = tolerance != Tolerance.Exact
        )
        val wrong = {
            withMisconception(incorrect(Message("grade.incorrect", mapOf("answer" to show(student))), show(student)), ctx)
        }
        if (sv == null) return clarifyIfWarned(wrong(), read.warnings)
        val result = when (tolerance) {
            Tolerance.Exact -> {
                val eq = Equivalence.check(student, expected)
                when (accept(eq, NumericPolicy.ACCEPT_SAMPLED)) {
                    true -> accepted(node, otherForms, FormContext(), eq.method, eq.isProven)
                    null -> undecided(eq.method)
                    false -> wrong()
                }
            }
            is Tolerance.Absolute ->
                if (sv.subtract(ev).abs() <= tolerance.epsilon) accepted(node, otherForms, FormContext(), Method.NUMERIC, true) else wrong()
            is Tolerance.DecimalPlaces -> decimalPlaces(node, student, expected, sv, ev, tolerance.places, otherForms, wrong)
        }
        return clarifyIfWarned(result, read.warnings)
    }

    private fun decimalPlaces(
        node: Node,
        student: Expr,
        expected: Expr,
        sv: BigDecimal,
        ev: BigDecimal,
        n: Int,
        otherForms: List<FormPolicy>,
        wrong: () -> GradeResult
    ): GradeResult {
        val form = FormPolicy.Decimal(n)
        val exact = Equivalence.check(student, expected).isEquivalent
        val lit = Nodes.unsign(node).second as? NumberNode
        if (lit == null) {
            return if (exact) {
                GradeResult(
                    GradeVerdict.CORRECT_BUT_FORM,
                    form.message(),
                    unmetForm = form,
                    method = Method.SYMBOLIC,
                    proven = true
                )
            } else {
                wrong()
            }
        }
        val m = Nodes.places(lit)
        val half = BigDecimal("0.5").movePointLeft(m).add(BigDecimal("1e-30"))
        val rounded = sv.subtract(ev).abs() <= half
        return when {
            exact && m <= n -> accepted(node, otherForms, FormContext(), Method.SYMBOLIC, true)
            rounded && m == n -> accepted(node, otherForms, FormContext(), Method.NUMERIC, true)
            rounded -> GradeResult(GradeVerdict.CORRECT_BUT_FORM, form.message(), unmetForm = form, method = Method.NUMERIC, proven = true)
            else -> wrong()
        }
    }

    // ---- solution sets ----

    internal fun concludes(st: Statement, v: String, set: RealSet): Boolean {
        val step = Step("grade.check", st, Statement.Solutions(v, set), Message("grade.check"), Transform.Conclude)
        return StepVerifier.verify(step) == null
    }

    private fun solutionSet(spec: AnswerSpec.SolutionSet, text: String): GradeResult {
        val readings = StudentInput.readAll(text)
        readings.filterIsInstance<Reading.Bad>().firstOrNull()?.let { return it.result }
        val oks = readings.map { it as Reading.Ok }
        val node = oks.first().node
        val warnings = oks.flatMap { it.warnings }.distinct()
        val v = spec.variable
        val eNode = StudentInput.trusted(spec.expected)
        val expected = StudentInput.set(eNode, v) ?: throw IllegalArgumentException("Expected answer is not a set")
        val student = oks.map { StudentInput.set(it.node, v) }.let { sets ->
            if (sets.any { it == null }) null else sets.filterNotNull().reduce(SetCompare::union)
        }
        if (student == null) {
            // UNSOLVED-ZERO with several components: the solved ones are graded, the unsolved ones count as wrong items.
            mixedUnsolved(oks.map { it.node }, expected, v)?.let { return clarifyIfWarned(it, warnings) }
            // A relation with the right solutions but not solved (2x > 4 for x > 2, or the problem copied): no credit,
            // but the feedback says it is equivalent and asks to isolate the unknown.
            val st = StudentInput.statement(node)
            val r = if (st != null && concludes(st, v, expected)) {
                GradeResult(GradeVerdict.INCORRECT, FormPolicy.Solved.message(), unmetForm = FormPolicy.Solved, method = Method.NUMERIC)
            } else {
                incorrect(Message("grade.expect.set"))
            }
            return clarifyIfWarned(r, warnings)
        }
        val rel = SetCompare.compare(student, expected)
        val result = if (rel == SetRelation.EQUAL) {
            accepted(node, spec.forms, FormContext(expected, v), Method.SYMBOLIC, true)
        } else {
            setMismatch(student, expected, rel, spec.problem, eNode, node, v, emptyMap())
        }
        return clarifyIfWarned(result, warnings)
    }

    private fun setMismatch(
        student: RealSet,
        expected: RealSet,
        rel: SetRelation,
        problem: String?,
        eNode: Node,
        node: Node,
        v: String,
        domain: Map<String, VarRange>
    ): GradeResult {
        val interp = student.text()
        val sv = SetCompare.finiteValues(student)
        val ev = SetCompare.finiteValues(expected)
        val hits = if (sv != null &&
            ev != null
        ) {
            ev.count { e -> sv.any { SetCompare.equal(RealSet.Finite(listOf(it)), RealSet.Finite(listOf(e))) } }
        } else {
            0
        }
        val base = when {
            rel == SetRelation.ENDPOINTS_ONLY -> GradeResult(
                GradeVerdict.PARTIAL,
                Message("grade.set.endpoints"),
                score = 0.5,
                interpretation = interp
            )
            sv != null && ev != null && hits > 0 -> {
                val key = when (rel) {
                    SetRelation.SUBSET -> "grade.set.missing"
                    SetRelation.SUPERSET -> "grade.set.extra"
                    else -> "grade.set.partial"
                }
                GradeResult(GradeVerdict.PARTIAL, Message(key), score = hits.toDouble() / maxOf(ev.size, sv.size), interpretation = interp)
            }
            else -> incorrect(Message("grade.incorrect", mapOf("answer" to interp)), interp)
        }
        val ctx = DetectionContext(
            problem?.let(StudentInput::trusted),
            eNode,
            null,
            expected,
            node,
            null,
            student,
            v,
            domain
        )
        val d = Misconceptions.detect(ctx) ?: return base
        return base.copy(misconception = d.id, feedback = d.hint)
    }

    /**
     * A relation in [vars] that is not solved for its unknown (`2x = 6`, `x² = 9`): one variable of [vars] appears, and
     * it is not alone on one side. Returns that variable, or null.
     */
    internal fun unsolvedVariable(node: Node, vars: Collection<String>): String? {
        if (node !is RelationNode || node.ops.size != 1 || node.ops[0] == RelOp.IN) return null
        val st = StudentInput.statement(node) as? Statement.Relation ?: return null
        val used = (st.lhs.variables() + st.rhs.variables()).filter { it in vars }.toSet()
        if (used.size != 1) return null
        val v = used.first()
        val (l, r) = node.operands
        fun has(n: Node) = Nodes.walk(n).any { it is VarNode && it.name == v }
        fun alone(n: Node) = (n as? VarNode)?.name == v
        if (alone(l) && !has(r) || alone(r) && !has(l)) return null
        return v
    }

    private fun unsolvedPart(score: Double, interpretation: String?) = GradeResult(
        if (score > 0) GradeVerdict.PARTIAL else GradeVerdict.INCORRECT,
        Message("grade.unsolved_part"),
        score = score,
        unmetForm = FormPolicy.Solved,
        interpretation = interpretation
    )

    /**
     * UNSOLVED-ZERO for a solution set written as several components, some solved (`x = 2`) and some not (`2x = 6`):
     * the unsolved components earn nothing and count as wrong items; the solved ones earn their share. Null when the
     * answer is not of that shape (then the single-relation rule applies).
     */
    private fun mixedUnsolved(nodes: List<Node>, expected: RealSet, v: String): GradeResult? {
        var solved: RealSet = RealSet.Empty
        var solvedCount = 0
        var unsolved = 0
        for (n in nodes) {
            val items = when (val b = Forms.setBody(n)) {
                is TupleNode -> if (b.parenthesised) return null else b.items
                is SystemNode -> b.items
                else -> listOf(b)
            }
            var u = 0
            for (item in items) {
                val s = StudentInput.set(item, v)
                when {
                    s != null -> {
                        solved = SetCompare.union(solved, s)
                        solvedCount++
                    }
                    unsolvedVariable(item, listOf(v)) != null -> u++
                    else -> return null
                }
            }
            unsolved = maxOf(unsolved, u)
        }
        if (solvedCount == 0 || unsolved == 0) return null
        val sv = SetCompare.finiteValues(solved)
        val ev = SetCompare.finiteValues(expected)
        val hits = if (sv != null && ev != null) {
            ev.count { e -> sv.any { SetCompare.equal(RealSet.Finite(listOf(it)), RealSet.Finite(listOf(e))) } }
        } else {
            0
        }
        val score = if (sv != null && ev != null && hits > 0) hits.toDouble() / maxOf(ev.size, sv.size + unsolved) else 0.0
        return unsolvedPart(score, solved.text())
    }

    private fun relationWithSolutions(spec: AnswerSpec.RelationWithSolutions, text: String): GradeResult {
        val read = when (val r = StudentInput.read(text)) {
            is Reading.Bad -> return r.result
            is Reading.Ok -> r
        }
        val expected = StudentInput.set(StudentInput.trusted(spec.solutionSet), spec.variable)
            ?: throw IllegalArgumentException("Solution set is not a set")
        val st = StudentInput.statement(read.node)
        val result = when {
            st == null || st is Statement.Relation && st.op == RelOp.IN -> incorrect(Message("grade.expect.relation"))
            concludes(st, spec.variable, expected) -> correct(Method.NUMERIC, false)
            else -> {
                val own = (st as? Statement.Relation)?.let { PolySolve.solutionSet(it, spec.variable) }
                incorrect(Message("grade.incorrect.relation", mapOf("set" to (own?.text() ?: "?"))), own?.text())
            }
        }
        return clarifyIfWarned(result, read.warnings)
    }

    private fun equivalentRelation(spec: AnswerSpec.EquivalentRelation, text: String): GradeResult {
        val read = when (val r = StudentInput.read(text)) {
            is Reading.Bad -> return r.result
            is Reading.Ok -> r
        }
        val expected =
            StudentInput.statement(StudentInput.trusted(spec.expected)) ?: throw IllegalArgumentException("Expected is not a relation")
        val student = StudentInput.statement(read.node)
        val result = when {
            student == null -> incorrect(Message("grade.expect.relation"))
            expected is Statement.Relation && student is Statement.Relation -> {
                if (StepVerifier.sameRelation(expected, student, spec.domain) == null) {
                    correct(Method.SYMBOLIC, true)
                } else {
                    val vars = (expected.lhs.variables() + expected.rhs.variables() + student.lhs.variables() + student.rhs.variables())
                    val set = if (vars.size == 1) PolySolve.solutionSet(expected, vars.first()) else null
                    if (set != null && concludes(student, vars.first(), set)) {
                        correct(Method.NUMERIC, false)
                    } else {
                        incorrect(Message("grade.incorrect.relation_plain"))
                    }
                }
            }
            expected is Statement.AllOf && student is Statement.AllOf -> {
                val step = Step("grade.check", expected, student, Message("grade.check"), Transform.Rewrite)
                if (StepVerifier.verify(step, spec.domain) ==
                    null
                ) {
                    correct(Method.SYMBOLIC, true)
                } else {
                    incorrect(Message("grade.incorrect.relation_plain"))
                }
            }
            else -> incorrect(Message("grade.expect.relation"))
        }
        return clarifyIfWarned(result, read.warnings)
    }

    // ---- points and lists ----

    internal fun sameValue(s: Expr, e: Expr, tolerance: Tolerance): Boolean = when (tolerance) {
        Tolerance.Exact -> Equivalence.check(s, e).isEquivalent
        is Tolerance.Absolute -> {
            val a = value(s)
            val b = value(e)
            a != null && b != null && a.subtract(b).abs() <= tolerance.epsilon
        }
        is Tolerance.DecimalPlaces -> {
            val a = value(s)
            val b = value(e)
            a != null && b != null && a.subtract(b).abs() <= BigDecimal("0.5").movePointLeft(tolerance.places).add(BigDecimal("1e-30"))
        }
    }

    /**
     * Coordinates of a point answer, in [vars] order: `(1, 2)` or `x = 1, y = 2`. A coordinate written as an unsolved
     * equation (`2y = 4`) is null (UNSOLVED-ZERO: that coordinate earns nothing). Null when the text is not a point.
     */
    private fun pointCoordinates(node: Node, vars: List<String>): List<Node?>? {
        val b = Forms.setBody(node)
        if (b is TupleNode && b.parenthesised) return b.items
        val items = when (b) {
            is TupleNode -> b.items
            is SystemNode -> b.items
            else -> return null
        }
        val byVar = HashMap<String, Node?>()
        for (it in items) {
            if (it !is RelationNode || it.ops != listOf(RelOp.EQ)) return null
            val name = (it.operands[0] as? VarNode)?.name
            if (name != null) {
                byVar[name] = it.operands[1]
            } else {
                val v = unsolvedVariable(it, vars) ?: return null
                if (v in byVar) return null
                byVar[v] = null
            }
        }
        val used = vars.take(byVar.size)
        if (!byVar.keys.containsAll(used)) return null
        return used.map { byVar[it] }
    }

    private fun point(spec: AnswerSpec.Point, text: String): GradeResult {
        val read = when (val r = StudentInput.read(text)) {
            is Reading.Bad -> return r.result
            is Reading.Ok -> r
        }
        val eNode = StudentInput.trusted(spec.expected) as? TupleNode ?: throw IllegalArgumentException("Expected is not a point")
        val expected = eNode.items.map { StudentInput.exprOrNull(it) ?: throw IllegalArgumentException("Bad coordinate") }
        val coords = pointCoordinates(read.node, spec.variables)
        val student = coords?.map { c -> c?.let { StudentInput.exprOrNull(it) } }
        if (coords == null ||
            student == null ||
            student.indices.any { coords[it] != null && student[it] == null } ||
            student.size != expected.size
        ) {
            return clarifyIfWarned(incorrect(Message("grade.expect.point", mapOf("n" to expected.size.toString()))), read.warnings)
        }
        if (student.any { it == null }) {
            // UNSOLVED-ZERO: an unsolved coordinate earns nothing, the solved ones earn their share.
            val ok = student.indices.map { i -> student[i]?.let { sameValue(it, expected[i], spec.tolerance) } == true }
            val items = ok.mapIndexed { i, good ->
                ItemResult(
                    i,
                    if (good) GradeVerdict.CORRECT else GradeVerdict.INCORRECT,
                    Message(
                        if (good) {
                            "grade.correct"
                        } else if (student[i] == null) {
                            "grade.form.solved"
                        } else {
                            "grade.point.coordinate"
                        }
                    )
                )
            }
            val interp = student.joinToString(", ", "(", ")") { it?.let(::show) ?: "?" }
            return clarifyIfWarned(unsolvedPart(ok.count { it }.toDouble() / ok.size, interp).copy(items = items), read.warnings)
        }
        val s = student.map { it!! }
        val ok = s.indices.map { sameValue(s[it], expected[it], spec.tolerance) }
        val items = ok.mapIndexed { i, good ->
            ItemResult(
                i,
                if (good) GradeVerdict.CORRECT else GradeVerdict.INCORRECT,
                Message(if (good) "grade.correct" else "grade.point.coordinate")
            )
        }
        val interp = s.joinToString(", ", "(", ")") { show(it) }
        val result = when {
            ok.all { it } -> {
                val unmet = coords.firstNotNullOfOrNull { c -> c?.let { Forms.firstUnmet(spec.forms, it) } }
                if (unmet == null) {
                    correct(Method.SYMBOLIC, true).copy(items = items)
                } else {
                    GradeResult(GradeVerdict.CORRECT_BUT_FORM, unmet.message(), unmetForm = unmet, items = items)
                }
            }
            s.size == 2 &&
                !sameValue(expected[0], expected[1], spec.tolerance) &&
                sameValue(s[0], expected[1], spec.tolerance) &&
                sameValue(s[1], expected[0], spec.tolerance) ->
                incorrect(
                    MisconceptionId.COORDINATE_SWAP.hint(),
                    interp
                ).copy(misconception = MisconceptionId.COORDINATE_SWAP, items = items)
            ok.any { it } -> GradeResult(
                GradeVerdict.PARTIAL,
                Message("grade.point.partial"),
                score = ok.count { it }.toDouble() / ok.size,
                interpretation = interp,
                items = items
            )
            else -> incorrect(Message("grade.incorrect", mapOf("answer" to interp)), interp).copy(items = items)
        }
        return clarifyIfWarned(result, read.warnings)
    }

    private fun values(spec: AnswerSpec.Values, text: String): GradeResult {
        val readings = StudentInput.readAll(text)
        readings.filterIsInstance<Reading.Bad>().firstOrNull()?.let { return it.result }
        val oks = readings.map { it as Reading.Ok }
        val warnings = oks.flatMap { it.warnings }.distinct()
        val nodes = oks.flatMap { StudentInput.items(it.node) }
        // UNSOLVED-ZERO: an item written as an unsolved equation (`2x = 6`) earns nothing and counts as a wrong item.
        val unsolved = nodes.map { n -> unsolvedVariable(n, Nodes.walk(n).filterIsInstance<VarNode>().map { it.name }.toSet()) != null }
        val student = nodes.mapIndexed { i, n -> if (unsolved[i]) null else StudentInput.exprOrNull(n) }
        if (unsolved.all { it } ||
            student.indices.any { i -> !unsolved[i] && (student[i] == null || student[i]!!.variables().isNotEmpty()) }
        ) {
            val r = if (unsolved.isNotEmpty() && unsolved.all { it }) unsolvedPart(0.0, null) else incorrect(Message("grade.expect.values"))
            return clarifyIfWarned(r, warnings)
        }
        val e = spec.expected.map { StudentInput.exprOrNull(StudentInput.trusted(it)) ?: throw IllegalArgumentException("Bad value $it") }
        val good = BooleanArray(student.size)
        if (spec.ordered) {
            for (i in student.indices) good[i] = i < e.size && student[i]?.let { sameValue(it, e[i], spec.tolerance) } == true
        } else {
            val used = BooleanArray(e.size)
            for (i in student.indices) {
                val si = student[i] ?: continue
                val j = e.indices.firstOrNull { !used[it] && sameValue(si, e[it], spec.tolerance) } ?: continue
                used[j] = true
                good[i] = true
            }
        }
        val hits = good.count { it }
        val items = student.indices.map { i ->
            ItemResult(
                i,
                if (good[i]) GradeVerdict.CORRECT else GradeVerdict.INCORRECT,
                Message(
                    if (good[i]) {
                        "grade.correct"
                    } else if (unsolved[i]) {
                        "grade.form.solved"
                    } else {
                        "grade.values.item"
                    }
                )
            )
        }
        val interp = student.joinToString(", ") { it?.let(::show) ?: "?" }
        if (unsolved.any { it }) {
            return clarifyIfWarned(unsolvedPart(hits.toDouble() / maxOf(e.size, student.size), interp).copy(items = items), warnings)
        }
        val s = student.map { it!! }
        val result = when {
            hits == e.size && s.size == e.size -> {
                val unmet = nodes.firstNotNullOfOrNull { Forms.firstUnmet(spec.forms, it) }
                if (unmet == null) {
                    correct(Method.SYMBOLIC, true).copy(items = items)
                } else {
                    GradeResult(GradeVerdict.CORRECT_BUT_FORM, unmet.message(), unmetForm = unmet, items = items)
                }
            }
            hits > 0 -> GradeResult(
                GradeVerdict.PARTIAL,
                Message(if (s.size < e.size) "grade.values.missing" else "grade.values.partial"),
                score = hits.toDouble() / maxOf(e.size, s.size),
                interpretation = interp,
                items = items
            )
            else -> incorrect(Message("grade.incorrect", mapOf("answer" to interp)), interp).copy(items = items)
        }
        return clarifyIfWarned(result, warnings)
    }

    // ---- choices ----

    private fun choice(spec: AnswerSpec.Choice, text: String): GradeResult {
        val chosen = text.split(Regex("[,،;؛\\s]+")).map { it.trim().lowercase() }.filter { it.isNotEmpty() }.toSet()
        val correct = spec.correct.map { it.lowercase() }.toSet()
        if (chosen.isEmpty()) return GradeResult(GradeVerdict.UNREADABLE, Message("grade.choice.none"))
        if (chosen == correct) return correct(null, true)
        val misc = (chosen - correct).firstNotNullOfOrNull { c -> spec.distractors.entries.firstOrNull { it.key.lowercase() == c }?.value }
        if (!spec.multiple && chosen.size > 1) return GradeResult(GradeVerdict.INCORRECT, Message("grade.choice.one"))
        val hits = (chosen intersect correct).size
        val wrong = (chosen - correct).size
        val score = (hits - wrong).toDouble() / correct.size
        val base = if (spec.multiple && hits > 0 && score > 0) {
            GradeResult(GradeVerdict.PARTIAL, Message("grade.choice.partial"), score = score)
        } else {
            GradeResult(GradeVerdict.INCORRECT, Message("grade.incorrect.plain"))
        }
        return if (misc != null) base.copy(misconception = misc, feedback = misc.hint()) else base
    }
}
