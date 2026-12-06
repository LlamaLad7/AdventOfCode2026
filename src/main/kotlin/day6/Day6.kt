package day6

import com.microsoft.z3.IntExpr
import utils.getInput
import utils.z3.SolverScope
import utils.z3.z3Solve

fun main() {
    day6part1(getInput(6, true, 1))
    day6part1(getInput(6, false, 1))
    day6part2(getInput(6, true, 2), true)
    day6part2(getInput(6, false, 2), false)
}

private fun day6part1(lines: List<String>) {
    val graph = lines.toGraph()
    val corners = graph.filterValues { it.size == 2 }.keys
    var edges = graph.filterValues { it.size == 3 }.keys

    val seen = corners.toHashSet()
    seen.addAll(edges)

    while (edges.size > 1) {
        edges = graph
            .filterValues { connections -> connections.size == 4 && connections.all { it in edges || it !in seen } }
            .keys
        seen.addAll(edges)
    }

    println(edges.single())
}

private const val maxCoord = 110

private fun day6part2(lines: List<String>, isTest: Boolean) = z3Solve {
    val graph = lines.toGraph(bidirectional = false)
    val posVars = graph.mapValues { "x$it".z3Int to "y$it".z3Int }
    for ((x, y) in posVars.values) {
        constraints(x ge 0.z3Int, x le maxCoord.z3Int, y ge 0.z3Int, y le maxCoord.z3Int)
    }
    constraints(posVars.values.map { (x, y) -> x * 1000.z3Int + y }.allDistinct())
    if (isTest) {
        posVars.getValue(1).constrain(11, 20)
        posVars.getValue(2).constrain(10, 22)
        posVars.getValue(3).constrain(12, 20)
    } else {
        posVars.getValue(1).constrain(47, 30)
        posVars.getValue(2).constrain(29, 59)
        posVars.getValue(3).constrain(56, 35)
    }

    for ((source, dests) in graph) {
        val (x1, y1) = posVars.getValue(source)
        for (dest in dests) {
            val (x2, y2) = posVars.getValue(dest)
            constraints(
                ((x1 eq x2) and ((y1 eq y2 - 1.z3Int) or (y1 eq y2 + 1.z3Int)))
                        or
                        ((y1 eq y2) and ((x1 eq x2 - 1.z3Int) or (x1 eq x2 + 1.z3Int)))
            )
        }
    }

    check(solve())
    println(posVars.getValue(if (isTest) 7 else 2026).let { (x, y) -> "${x.solution},${y.solution}" })
}

private fun List<String>.toGraph(bidirectional: Boolean = true): Map<Int, Set<Int>> {
    val result = hashMapOf<Int, MutableSet<Int>>()
    for (line in this) {
        val (source, dests) = line.split('-')
        for (dest in dests.splitToSequence(',')) {
            result.getOrPut(source.toInt(), ::mutableSetOf).add(dest.toInt())
            result.getOrPut(dest.toInt(), ::mutableSetOf).run {
                if (bidirectional) {
                    add(source.toInt())
                }
            }
        }
    }
    return result
}

context(solver: SolverScope)
private fun Pair<IntExpr, IntExpr>.constrain(x: Int, y: Int) =
    with(solver) { constraints(first eq x.z3Int, second eq y.z3Int) }