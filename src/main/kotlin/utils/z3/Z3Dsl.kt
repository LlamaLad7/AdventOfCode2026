package utils.z3

import com.microsoft.z3.ArithExpr
import com.microsoft.z3.ArithSort
import com.microsoft.z3.BitVecExpr
import com.microsoft.z3.BitVecNum
import com.microsoft.z3.BitVecSort
import com.microsoft.z3.BoolExpr
import com.microsoft.z3.BoolSort
import com.microsoft.z3.Context
import com.microsoft.z3.Expr
import com.microsoft.z3.Global
import com.microsoft.z3.IntExpr
import com.microsoft.z3.IntNum
import com.microsoft.z3.IntSort
import com.microsoft.z3.Model
import com.microsoft.z3.Optimize
import com.microsoft.z3.RatNum
import com.microsoft.z3.RealExpr
import com.microsoft.z3.RealSort
import com.microsoft.z3.Solver
import com.microsoft.z3.Sort
import com.microsoft.z3.Status
import java.math.BigDecimal
import java.math.BigInteger

private val _DUMMY = run {
    Global.setParameter("parallel.enable", "true")
    Global.setParameter("parallel.threads.max", "6")
    Global.setParameter("verbose", "10")
}

abstract class Z3Scope(private val context: Context) {
    protected abstract val model: Model

    val Number.z3Int: IntExpr get() = context.mkInt(this.toLong())
    val String.z3Int: IntExpr get() = context.mkIntConst(this)
    val Number.z3Real: RealExpr get() = context.mkReal(this.toString())
    val String.z3Real: RealExpr get() = context.mkRealConst(this)
    val String.z3Bool: BoolExpr get() = context.mkBoolConst(this)
    fun Number.z3BV(bits: Int = 64): BitVecExpr = context.mkBV(this.toLong(), bits)
    fun String.z3BV(bits: Int = 64): BitVecExpr = context.mkBVConst(this, bits)
    val Expr<IntSort>.solution get() = (model.eval(this, true) as IntNum).int64
    val Expr<BitVecSort>.solution: BigInteger get() = (model.eval(this, true) as BitVecNum).bigInteger
    val Expr<RealSort>.solution: BigDecimal
        get() = (model.eval(
            this,
            true
        ) as RatNum).let { it.bigIntNumerator.toBigDecimal() / it.bigIntDenominator.toBigDecimal() }

    infix fun <T : Sort> Expr<T>.eq(other: Expr<T>): BoolExpr = context.mkEq(this, other)
    infix fun <T : ArithSort> Expr<T>.le(other: Expr<T>): BoolExpr = context.mkLe(this, other)
    infix fun <T : ArithSort> Expr<T>.ge(other: Expr<T>): BoolExpr = context.mkGe(this, other)
    operator fun <T : ArithSort> Expr<T>.plus(other: Expr<T>): ArithExpr<T> = context.mkAdd(this, other)
    operator fun <T : ArithSort> Expr<T>.minus(other: Expr<T>): ArithExpr<T> = context.mkSub(this, other)
    operator fun <T : ArithSort> Expr<T>.times(other: Expr<T>): ArithExpr<T> = context.mkMul(this, other)
    operator fun <T : ArithSort> Expr<T>.div(other: Expr<T>): ArithExpr<T> = context.mkDiv(this, other)

    infix fun BitVecExpr.and(other: BitVecExpr): BitVecExpr = context.mkBVAND(this, other)
    infix fun BitVecExpr.xor(other: BitVecExpr): BitVecExpr = context.mkBVXOR(this, other)
    infix fun BitVecExpr.ushr(other: BitVecExpr): BitVecExpr = context.mkBVLSHR(this, other)
    infix fun BitVecExpr.le(other: BitVecExpr): BoolExpr = context.mkBVULE(this, other)
    operator fun BitVecExpr.plus(other: Expr<BitVecSort>): BitVecExpr = context.mkBVAdd(this, other)
    operator fun BitVecExpr.minus(other: Expr<BitVecSort>): BitVecExpr = context.mkBVSub(this, other)
    infix fun BitVecExpr.concat(other: BitVecExpr): BitVecExpr = context.mkConcat(this, other)

    infix fun Expr<BoolSort>.and(other: Expr<BoolSort>): BoolExpr = context.mkAnd(this, other)
    infix fun Expr<BoolSort>.or(other: Expr<BoolSort>): BoolExpr = context.mkOr(this, other)

    infix fun Collection<Expr<BoolSort>>.countEq(n: Int) = context.mkPBEq(IntArray(size) { 1 }, toTypedArray(), n)

    fun Collection<Expr<*>>.allDistinct() = context.mkDistinct(*toTypedArray())
}

class OptimizeScope(private val impl: Optimize, context: Context) : Z3Scope(context) {
    override val model: Model get() = impl.model

    fun constraints(vararg conditions: Expr<BoolSort>) = impl.Assert(*conditions)

    fun <R : Sort> minimize(expr: Expr<R>) {
        impl.MkMinimize(expr)
    }

    fun solve() = impl.Check() == Status.SATISFIABLE
}

class SolverScope(private val impl: Solver, context: Context) : Z3Scope(context) {
    override val model: Model get() = impl.model

    fun constraints(vararg conditions: Expr<BoolSort>) = impl.add(*conditions)

    fun solve() = impl.check() == Status.SATISFIABLE
}

fun <T> z3Optimize(setup: OptimizeScope.() -> T): T {
    Context().use { ctx ->
        val scope = OptimizeScope(ctx.mkOptimize(), ctx)
        return scope.setup()
    }
}

fun <T> z3Solve(vararg tactics: String, setup: SolverScope.() -> T): T {
    Context().use { ctx ->
        val solver = when (tactics.size) {
            0 -> ctx.mkSolver()
            1 -> ctx.mkSolver(ctx.mkTactic(tactics.single()))
            else -> ctx.mkSolver(ctx.parOr(*tactics.map { ctx.mkTactic(it) }.toTypedArray()))
        }
        val scope = SolverScope(solver, ctx)
        return scope.setup()
    }
}