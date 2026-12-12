package com.ahmadmol.enmath.core.math.grade

import com.ahmadmol.enmath.core.math.ast.AbsNode
import com.ahmadmol.enmath.core.math.ast.BinOp
import com.ahmadmol.enmath.core.math.ast.BinaryNode
import com.ahmadmol.enmath.core.math.ast.CallNode
import com.ahmadmol.enmath.core.math.ast.ConstNode
import com.ahmadmol.enmath.core.math.ast.DegreeNode
import com.ahmadmol.enmath.core.math.ast.FactorialNode
import com.ahmadmol.enmath.core.math.ast.FunctionRefNode
import com.ahmadmol.enmath.core.math.ast.GroupNode
import com.ahmadmol.enmath.core.math.ast.IntervalNode
import com.ahmadmol.enmath.core.math.ast.NegNode
import com.ahmadmol.enmath.core.math.ast.Node
import com.ahmadmol.enmath.core.math.ast.NumberNode
import com.ahmadmol.enmath.core.math.ast.PlusNode
import com.ahmadmol.enmath.core.math.ast.RelationNode
import com.ahmadmol.enmath.core.math.ast.RootNode
import com.ahmadmol.enmath.core.math.ast.SetNode
import com.ahmadmol.enmath.core.math.ast.SetOpNode
import com.ahmadmol.enmath.core.math.ast.SystemNode
import com.ahmadmol.enmath.core.math.ast.TupleNode
import com.ahmadmol.enmath.core.math.ast.VarNode

/** Structural helpers on the faithful syntax tree (form policies judge what the student wrote, not only its value). */
internal object Nodes {
    /** Removes round brackets and a unary plus around [n]. */
    fun strip(n: Node): Node = when (n) {
        is GroupNode -> if (n.open == '(') strip(n.inner) else n
        is PlusNode -> strip(n.operand)
        else -> n
    }

    /** (true when an odd number of leading minus signs, the node without them). */
    fun unsign(n: Node): Pair<Boolean, Node> {
        var neg = false
        var c = strip(n)
        while (c is NegNode) {
            neg = !neg
            c = strip(c.operand)
        }
        return neg to c
    }

    /** Signed additive terms of a sum written with + and −; brackets are not opened. */
    fun terms(n: Node): List<Pair<Boolean, Node>> {
        val out = ArrayList<Pair<Boolean, Node>>()
        fun go(x: Node, neg: Boolean) {
            when {
                x is BinaryNode && x.op == BinOp.ADD -> {
                    go(x.left, neg)
                    go(x.right, neg)
                }
                x is BinaryNode && x.op == BinOp.SUB -> {
                    go(x.left, neg)
                    go(x.right, !neg)
                }
                x is NegNode && !isSumGroup(x.operand) -> go(x.operand, !neg)
                x is PlusNode -> go(x.operand, neg)
                else -> out += neg to x
            }
        }
        go(n, false)
        return out
    }

    /** Factors of a product written with × or juxtaposition (not through division). */
    fun factors(n: Node): List<Node> = if (n is BinaryNode && n.op == BinOp.MUL) factors(n.left) + factors(n.right) else listOf(n)

    /** True for a bracketed sum such as `(x + 1)`. */
    fun isSumGroup(n: Node): Boolean = n is GroupNode && terms(n.inner).size >= 2

    fun children(n: Node): List<Node> = when (n) {
        is NumberNode, is VarNode, is ConstNode -> emptyList()
        is NegNode -> listOf(n.operand)
        is PlusNode -> listOf(n.operand)
        is BinaryNode -> listOf(n.left, n.right)
        is CallNode -> n.args + listOfNotNull(n.power)
        is FunctionRefNode -> listOf(n.arg)
        is RootNode -> listOf(n.radicand)
        is AbsNode -> listOf(n.inner)
        is GroupNode -> listOf(n.inner)
        is FactorialNode -> listOf(n.operand)
        is DegreeNode -> listOf(n.operand)
        is RelationNode -> n.operands
        is IntervalNode -> listOf(n.low, n.high)
        is SetNode -> n.elements
        is SetOpNode -> listOf(n.left, n.right)
        is TupleNode -> n.items
        is SystemNode -> n.items
    }

    /** Every node of the tree, pre-order. */
    fun walk(n: Node): Sequence<Node> = sequence {
        yield(n)
        for (c in children(n)) yieldAll(walk(c))
    }

    fun size(n: Node): Int = walk(n).count()

    fun isIntegerLiteral(n: Node): Boolean = n is NumberNode && !n.isDecimal

    fun hasDecimal(n: Node): Boolean = walk(n).any { it is NumberNode && it.isDecimal }

    /** Digits after the decimal point of a literal. */
    fun places(n: NumberNode): Int = if (n.isDecimal) n.text.substringAfter('.').length else 0

    /**
     * Rebuilds [n] top-down: where [f] returns a replacement it is used (and not entered), otherwise the children are
     * mapped. Used to apply wrong rules to a problem.
     */
    fun map(n: Node, f: (Node) -> Node?): Node {
        f(n)?.let { return it }
        return when (n) {
            is NumberNode, is VarNode, is ConstNode -> n
            is NegNode -> n.copy(operand = map(n.operand, f))
            is PlusNode -> n.copy(operand = map(n.operand, f))
            is BinaryNode -> n.copy(left = map(n.left, f), right = map(n.right, f))
            is CallNode -> n.copy(args = n.args.map { map(it, f) }, power = n.power?.let { map(it, f) })
            is FunctionRefNode -> n.copy(arg = map(n.arg, f))
            is RootNode -> n.copy(radicand = map(n.radicand, f))
            is AbsNode -> n.copy(inner = map(n.inner, f))
            is GroupNode -> n.copy(inner = map(n.inner, f))
            is FactorialNode -> n.copy(operand = map(n.operand, f))
            is DegreeNode -> n.copy(operand = map(n.operand, f))
            is RelationNode -> n.copy(operands = n.operands.map { map(it, f) })
            is IntervalNode -> n.copy(low = map(n.low, f), high = map(n.high, f))
            is SetNode -> n.copy(elements = n.elements.map { map(it, f) })
            is SetOpNode -> n.copy(left = map(n.left, f), right = map(n.right, f))
            is TupleNode -> n.copy(items = n.items.map { map(it, f) })
            is SystemNode -> n.copy(items = n.items.map { map(it, f) })
        }
    }

    /**
     * Variants of [n] where the wrong rule [f] is applied to every matching node at once, and to each matching node
     * alone (a student often makes the error in one place only). At most [limit] variants.
     */
    fun variants(n: Node, limit: Int = 8, f: (Node) -> List<Node>): List<Node> {
        val sites = walk(n).filter { f(it).isNotEmpty() }.toList()
        if (sites.isEmpty()) return emptyList()
        val out = LinkedHashSet<Node>()
        // All sites, each with its first replacement.
        out += map(n) { x -> if (x in sites) f(x).first() else null }
        for (s in sites) {
            for (r in f(s)) {
                if (out.size >= limit) return out.toList()
                out += map(n) { x -> if (x === s) r else null }
            }
        }
        return out.toList()
    }
}
