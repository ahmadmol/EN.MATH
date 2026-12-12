package com.ahmadmol.enmath.core.data

import com.ahmadmol.enmath.core.math.grade.AnswerSpec
import com.ahmadmol.enmath.core.math.grade.FormPolicy
import com.ahmadmol.enmath.core.model.Copy
import com.ahmadmol.enmath.core.model.StudyStage
import kotlin.random.Random

/** The two practice games. Rounds are generated arithmetic only (no curriculum text) and graded by the engine. */
enum class MathGame(val id: String) {
    ALGEBRA_RACE("algebra-race"),
    FRACTION_SHIP("fraction-ship");

    companion object {
        fun of(id: String): MathGame? = entries.find { it.id == id }
    }
}

/** One generated round. [gates] are tappable candidate answers; typing is always possible too. */
data class GameRound(
    val id: String,
    val prompt: Copy,
    val display: String,
    val spec: AnswerSpec,
    val answer: String,
    val gates: List<String>,
    val hint: Copy
)

object MathGames {
    const val ROUNDS = 10

    /**
     * QA builds only for now: the generators carry no curriculum text, but the games have not been through the
     * content review, so release keeps them out (same gate as the other internal student activities).
     */
    fun available(state: LearningState): Boolean {
        val scope = StudentCatalog.scope(state) ?: return false
        return StudentContentManifest.allowsInternal(state, scope.stage)
    }

    fun rounds(game: MathGame, seed: Long): List<GameRound> = when (game) {
        MathGame.ALGEBRA_RACE -> algebra(seed)
        MathGame.FRACTION_SHIP -> fractions(seed)
    }

    /** Only the engine decides. A bare value is read as the solution of the round's equation. */
    fun check(round: GameRound, input: String): EngineCheck = EngineGrading.grade(round.spec, input, StudyStage.G9)

    fun best(games: List<GameResult>, game: MathGame): Int? =
        games.filter { it.game == game.id }.maxOfOrNull { it.firstTry.size }

    // ---- Algebra race: x + b = c, then ax + b = c, then a(x + b) = c, all with integer solutions.

    private fun signed(b: Int) = if (b < 0) " - ${-b}" else " + $b"

    private fun algebra(seed: Long): List<GameRound> {
        val random = Random(seed)
        val seen = mutableSetOf<String>()
        return (0 until ROUNDS).map { index ->
            var round: GameRound
            do { round = algebraRound(index, random) } while (!seen.add(round.display))
            round
        }
    }

    private fun nonZero(random: Random, range: IntRange): Int {
        while (true) random.nextInt(range.first, range.last + 1).let { if (it != 0) return it }
    }

    private fun algebraRound(index: Int, random: Random): GameRound {
        val level = when (index) { in 0..2 -> 1; in 3..5 -> 2; else -> 3 }
        val x = when (level) { 1 -> random.nextInt(1, 13); 2 -> random.nextInt(1, 11); else -> nonZero(random, -9..9) }
        val equation: String
        val hint: Copy
        val wrong: List<Int>
        when (level) {
            1 -> {
                val b = nonZero(random, -12..15)
                val c = x + b
                equation = "x${signed(b)} = $c"
                hint = if (b > 0) Copy("Subtract $b from both sides.", "اطرح $b من الطرفين.")
                    else Copy("Add ${-b} to both sides.", "أضف ${-b} إلى الطرفين.")
                wrong = listOf(c + b, c - x + 1, x + 2, -x)
            }
            2 -> {
                val a = random.nextInt(2, 7)
                val b = nonZero(random, -10..12)
                val c = a * x + b
                equation = "${a}x${signed(b)} = $c"
                hint = Copy("Move $b first, then divide both sides by $a.", "انقل $b أولًا ثم اقسم الطرفين على $a.")
                wrong = listOf(c - b, x + 1, x - 1, (c + b) / a)
            }
            else -> {
                val a = random.nextInt(2, 6)
                val b = nonZero(random, -7..8)
                val c = a * (x + b)
                equation = "$a(x${signed(b)}) = $c"
                hint = Copy("Divide both sides by $a, then move $b.", "اقسم الطرفين على $a ثم انقل $b.")
                wrong = listOf(c / a + b, x + b, -x, x + 1)
            }
        }
        val gates = (listOf(x) + wrong.filter { it != x }.distinct()).take(4).let { values ->
            (values + (1..20).map { x + it }.filter { it !in values }).take(4)
        }.shuffled(random).map { "x = $it" }
        return GameRound(
            id = "r${index + 1}:${equation.replace(" ", "")}",
            prompt = Copy("Find x", "أوجد قيمة x"),
            display = equation,
            spec = AnswerSpec.SolutionSet("{$x}", problem = equation),
            answer = "x = $x",
            gates = gates,
            hint = hint
        )
    }

    // ---- Fraction ship: reduce, build an equivalent fraction, compare two fractions.

    private tailrec fun gcd(a: Int, b: Int): Int = if (b == 0) kotlin.math.abs(a) else gcd(b, a % b)

    private fun proper(random: Random, maxDen: Int): Pair<Int, Int> {
        while (true) {
            val q = random.nextInt(2, maxDen + 1)
            val p = random.nextInt(1, q)
            if (gcd(p, q) == 1) return p to q
        }
    }

    private fun fractions(seed: Long): List<GameRound> {
        val random = Random(seed)
        val seen = mutableSetOf<String>()
        return (0 until ROUNDS).map { index ->
            var round: GameRound
            do { round = fractionRound(index, random) } while (!seen.add(round.display))
            round
        }
    }

    private fun fractionRound(index: Int, random: Random): GameRound {
        val maxDen = if (index < 4) 6 else 10
        val k = random.nextInt(2, if (index < 4) 4 else 7)
        val id = "f${index + 1}"
        return when (index % 3) {
            0 -> {
                val (p, q) = proper(random, maxDen)
                val source = "${p * k}/${q * k}"
                val gates = listOf("$p/$q", "${p * k}/$q", "$q/$p", "${p + 1}/$q", "$p/${q + 1}")
                    .distinct().filter { it != source }.let { listOf(it.first()) + it.drop(1).take(3) }.shuffled(random)
                GameRound("$id:reduce:$source", Copy("Reduce to lowest terms", "اختزل الكسر إلى أبسط صورة"), source,
                    AnswerSpec.Number("$p/$q", forms = listOf(FormPolicy.ReducedFraction), problem = source), "$p/$q", gates,
                    Copy("Divide the numerator and the denominator by $k.", "اقسم البسط والمقام على $k."))
            }
            1 -> {
                val (p, q) = proper(random, maxDen)
                val target = q * k
                val answer = p * k
                val gates = listOf(answer, p + k, answer + 1, target - answer).filter { it > 0 }.distinct()
                    .let { (it + (1..20).map { d -> answer + d }.filter { v -> v !in it }).take(4) }.shuffled(random).map(Int::toString)
                GameRound("$id:equivalent:$p/$q:$target", Copy("Complete the equal fraction", "أكمل الكسر المساوي"),
                    "$p/$q = ?/$target", AnswerSpec.Number("$answer"), "$answer", gates,
                    Copy("$q × $k = $target, so multiply $p by $k as well.", "$q × $k = $target، فاضرب $p أيضًا في $k."))
            }
            else -> {
                var a: Pair<Int, Int>; var b: Pair<Int, Int>
                do { a = proper(random, maxDen); b = proper(random, maxDen) } while (a.first * b.second == b.first * a.second)
                val first = "${a.first}/${a.second}"
                val second = "${b.first}/${b.second}"
                val larger = if (a.first * b.second > b.first * a.second) first else second
                val common = a.second * b.second / gcd(a.second, b.second)
                GameRound("$id:compare:$first:$second", Copy("Write the larger fraction", "اكتب الكسر الأكبر"),
                    "$first  ،  $second", AnswerSpec.Number(larger), larger, listOf(first, second),
                    Copy("Write both with denominator $common, then compare the numerators.",
                        "اكتب الكسرين بالمقام $common ثم قارن البسطين."))
            }
        }
    }
}
