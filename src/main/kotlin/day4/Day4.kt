package day4

import utils.getInput

fun main() {
    day4part1(getInput(4, true, 1))
    day4part1(getInput(4, false, 1))
    day4part2(getInput(4, true, 2))
    day4part2(getInput(4, false, 2))
}

private fun day4part1(lines: List<String>) {
    println(lines.sumOf { it.shortestInstructionLength() })
}

private fun day4part2(lines: List<String>) {
    println(lines.joinToString("").shortestInstructionLength())
}

private fun String.shortestInstructionLength(): Int {
    outer@ for (instructionLength in 1..length) {
        for (instructionIndex in 0..<instructionLength) {
            val required = this.asSequence()
                .filterIndexed { i, c -> c != '?' && i % instructionLength == instructionIndex }
                .toSet()
            if (required.size > 1) {
                continue@outer
            }
        }
        return instructionLength
    }
    error("unreachable")
}