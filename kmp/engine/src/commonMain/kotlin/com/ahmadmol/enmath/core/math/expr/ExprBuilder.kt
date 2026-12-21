package com.ahmadmol.enmath.core.math.expr

import com.ahmadmol.enmath.core.math.ast.AbsNode
import com.ahmadmol.enmath.core.math.ast.BinOp
import com.ahmadmol.enmath.core.math.ast.BinaryNode
import com.ahmadmol.enmath.core.math.ast.CallNode
import com.ahmadmol.enmath.core.math.ast.ConstNode
import com.ahmadmol.enmath.core.math.ast.DegreeNode
import com.ahmadmol.enmath.core.math.ast.FactorialNode
import com.ahmadmol.enmath.core.math.ast.Func
import com.ahmadmol.enmath.core.math.ast.GroupNode
import com.ahmadmol.enmath.core.math.ast.MathConst
import com.ahmadmol.enmath.core.math.ast.NegNode
import com.ahmadmol.enmath.core.math.ast.Node
import com.ahmadmol.enmath.core.math.ast.NumberNode
import com.ahmadmol.enmath.core.math.ast.PlusNode
import com.ahmadmol.enmath.core.math.ast.RootNode
import com.ahmadmol.enmath.core.math.ast.VarNode
import com.ahmadmol.enmath.core.math.number.Rational

/** The node is not a single algebraic expression (a relation, set, interval, point, ∞ or `f(x)`). */
class NotAnExpressionException(val node: Node) : IllegalArgumentException("Not an expression: ${node::class.simpleName}")

/** Converts a syntax tree to a raw [Expr] that keeps the input's domain. */
object ExprBuilder {
    fun build(node: Node): Expr = when (node) {
        is NumberNode -> Expr.Num(node.value)
        is VarNode -> Expr.Var(node.name)
        is ConstNode -> when (node.constant) {
            MathConst.PI -> Expr.PI
            MathConst.E -> Expr.E
            else -> throw NotAnExpressionException(node)
        }
        is NegNode -> build(node.operand).let { inner ->
            if (inner is Expr.Num) Expr.Num(-inner.value) else Raw.neg(inner)
        }
        is PlusNode -> build(node.operand)
        is GroupNode -> build(node.inner)
        is BinaryNode -> {
            val l = build(node.left)
            val r = build(node.right)
            when (node.op) {
                BinOp.ADD -> Expr.Add(listOf(l, r))
                BinOp.SUB -> Raw.sub(l, r)
                BinOp.MUL -> Expr.Mul(listOf(l, r))
                BinOp.DIV -> Raw.div(l, r)
                BinOp.POW -> Expr.Pow(l, r)
            }
        }
        is CallNode -> when (node.fn) {
            Func.EXP -> Expr.Pow(Expr.E, build(node.args[0]))
            else -> Expr.Fn(node.fn, node.args.map(::build))
        }
        is RootNode -> Expr.Pow(build(node.radicand), Expr.Num(Rational.of(1L, (node.index ?: 2).toLong())))
        is AbsNode -> Expr.Fn(Func.ABS, listOf(build(node.inner)))
        is FactorialNode -> Expr.Fn(Func.FACT, listOf(build(node.operand)))
        is DegreeNode -> Expr.Mul(listOf(build(node.operand), Expr.PI, Expr.Pow(Expr.num(180), Expr.MINUS_ONE)))
        else -> throw NotAnExpressionException(node)
    }
}
