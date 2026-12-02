package day2

import utils.getInput

fun main() {
    day2part1(getInput(2, true, 1))
    day2part1(getInput(2, false, 1))
    day2part2(getInput(2, true, 2))
    day2part2(getInput(2, false, 2))
}

private fun day2part1(lines: List<String>) {
    val program = lines.single()
    var pos = 0
    for (move in program) {
        val targetPos = "roygbv".indexOf(move)
        if (targetPos <= pos % 6) {
            pos += 6 - pos % 6
        }
        pos += targetPos - pos % 6
    }
    println(pos)
}

private fun day2part2(lines: List<String>) {
    val program = lines.single().groupingBy { it }.eachCountTo(mutableMapOf())
    var pos = 0
    while (true) {
        val targetPos = (0..5).sortedByDescending { targetPos ->
            if (targetPos <= pos % 6) {
                6 - pos % 6 + targetPos
            } else {
                targetPos - pos % 6
            }
        }.firstOrNull { (program["roygbv"[it]] ?: 0) > 0 } ?: break
        program["roygbv"[targetPos]] = program.getValue("roygbv"[targetPos]) - 1
        if (targetPos <= pos % 6) {
            pos += 6 - pos % 6
        }
        pos += targetPos - pos % 6
    }
    println(pos)
}