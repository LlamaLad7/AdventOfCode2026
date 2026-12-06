package day3

import utils.getInput

fun main() {
    day3part1(getInput(3, true, 1))
    day3part1(getInput(3, false, 1))
    day3part2(getInput(3, true, 2))
    day3part2(getInput(3, false, 2))
}

private fun day3part1(lines: List<String>) {
    val points = lines.points()
    var squares = 0
    for (topLeft in points) {
        for (bottomRight in points) {
            if (topLeft.x >= bottomRight.x || topLeft.y >= bottomRight.y || bottomRight.x - topLeft.x != bottomRight.y - topLeft.y) {
                continue
            }
            if (Point(topLeft.x, bottomRight.y) in points && Point(bottomRight.x, topLeft.y) in points) {
                squares++
            }
        }
    }
    println(squares)
}

private fun day3part2(lines: List<String>) {
    val points = lines.points()
    var squares = 0
    for (topLeft in points) {
        for (topRight in points) {
            if (topRight.x <= topLeft.x || topRight.y < topLeft.y) {
                continue
            }
            val (dx, dy) = topRight - topLeft
            if (topRight + Point(-dy, dx) in points && topLeft + Point(-dy, dx) in points) {
                squares++
            }
        }
    }
    println(squares)
}

private fun List<String>.points() = asSequence().flatMapIndexed { y, line ->
    line.asSequence().mapIndexedNotNull { x, c -> Point(x, y).takeIf { c == '#' } }
}.toSet()

private data class Point(val x: Int, val y: Int) {
    operator fun plus(other: Point) = Point(x + other.x, y + other.y)

    operator fun minus(other: Point) = Point(x - other.x, y - other.y)
}