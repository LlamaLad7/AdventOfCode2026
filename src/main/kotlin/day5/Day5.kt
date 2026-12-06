package day5

import utils.getInput

fun main() {
    day5part1(getInput(5, true, 1))
    day5part1(getInput(5, false, 1))
    day5part2(getInput(5, true, 2))
    day5part2(getInput(5, false, 2))
}

private fun day5part1(lines: List<String>) {
    val buttons = lines.parse()
    val nums = hashSetOf(0)

    repeat(3) {
        nums += buttons.asSequence().flatMap { button -> nums.asSequence().map { button.apply(it) } }.toHashSet()
    }

    println(nums.sum())
}

private fun day5part2(lines: List<String>) {
    val buttons = lines.parse()
    val nums = hashSetOf(0)

    while (nums.addAll(buttons.asSequence().flatMap { button -> nums.asSequence().map { button.applyPart2(it) } }
            .toHashSet())) {
    }

    println(nums.sum())
}

private fun List<String>.parse() =
    single().splitToSequence(' ').map { it.removeSurrounding("[", "]").parseInner() }.toList()

private fun String.parseInner() = when {
    startsWith('*') -> Button.Multiply(drop(1).toInt())
    startsWith('/') -> Button.Divide(drop(1).toInt())
    contains("->") -> split("->").let { (a, b) -> Button.Replace(a.toInt(), b.toInt()) }
    equals("oct") -> Button.Octal
    equals("bksp") -> Button.Backspace
    else -> Button.Append(toInt())
}

private sealed interface Button {
    fun apply(num: Int): Int

    fun applyPart2(num: Int) = apply(num).takeIf { it <= 9999 } ?: num

    data class Append(val digit: Int) : Button {
        override fun apply(num: Int) = num * 10 + digit
    }

    data class Multiply(val by: Int) : Button {
        override fun apply(num: Int) = num * by
    }

    data class Divide(val by: Int) : Button {
        override fun apply(num: Int) = num / by
    }

    data class Replace(val source: Int, val target: Int) : Button {
        override fun apply(num: Int) = num.toString().replace(source.digitToChar(), target.digitToChar()).toInt()
    }

    data object Octal : Button {
        override fun apply(num: Int) = num.toString(8).toInt()
    }

    data object Backspace : Button {
        override fun apply(num: Int) = num / 10
    }
}
