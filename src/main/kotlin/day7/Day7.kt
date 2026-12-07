package day7

import utils.getInput
import utils.z3.SolverScope
import utils.z3.z3Solve

fun main() {
    day7part1(getInput(7, true, 1))
    day7part1(getInput(7, false, 1))
//    day7part2(getInput(7, true, 2))
    day7part2(getInput(7, false, 2))
}

private fun day7part1(lines: List<String>) {
    solve(lines) {
        println("SHOVEL.x".z3Real.solution.toString() + ',' + "SHOVEL.y".z3Real.solution)
    }
}

private fun day7part2(lines: List<String>) {
    solve(lines) {
        println("X.x".z3Real.solution.toString() + ',' + "X.y".z3Real.solution)
    }
}

private fun <T> solve(lines: List<String>, result: SolverScope.() -> T) = z3Solve {
    for (line in lines) {
        val parts = line.split(' ')
        when {
            parts.getOrNull(2) == "at" -> {
                constraints(
                    (parts[0] + ".x").z3Real eq (parts[3].substringBefore(',').toLong().z3Real),
                    (parts[0] + ".y").z3Real eq (parts[3].substringAfterLast(',').toLong().z3Real),
                )
            }
            parts.getOrNull(3) == "from" -> {
                constraints(
                    (parts[0] + ".x").z3Real eq (parts[4] + ".x").z3Real + parts[2].substringBefore(',').toLong().z3Real,
                    (parts[0] + ".y").z3Real eq (parts[4] + ".y").z3Real + parts[2].substringAfterLast(',').toLong().z3Real,
                )
            }
            parts.getOrNull(2) == "between" -> {
                constraints(
                    2.z3Real * (parts[0] + ".x").z3Real eq ((parts[3] + ".x").z3Real + (parts[5] + ".x").z3Real),
                    2.z3Real * (parts[0] + ".y").z3Real eq ((parts[3] + ".y").z3Real + (parts[5] + ".y").z3Real),
                )
            }
            else -> error("Unknown line: $line")
        }
    }
    check(solve())
    result()
}