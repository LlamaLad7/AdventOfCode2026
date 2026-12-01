package day1

import utils.getInput

fun main() {
    day1part1(getInput(1, true, 1))
    day1part1(getInput(1, false, 1))
    day1part2(getInput(1, true, 2))
    day1part2(getInput(1, false, 2))
}

private fun day1part1(lines: List<String>) {
    println(
        lines.groupingBy { it.toInt() }
            .eachCount()
            .asSequence()
            .sortedByDescending { it.value }
            .take(3)
            .map { it.key }
            .reduce(Int::times)
    )
}

private fun day1part2(lines: List<String>) {
    println(
        lines.groupingBy { it.toInt() }
            .eachCount()
            .asSequence()
            .sortedBy { it.value }
            .take(3)
            .map { it.key }
            .reduce(Int::times)
    )
}