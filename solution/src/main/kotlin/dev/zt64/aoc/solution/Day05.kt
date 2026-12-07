package dev.zt64.aoc.solution

import dev.zt64.aoc.annotation.Solved

class Day05(input: String) : Day(input) {
    private val buttons = input.split(" ").map {
        val action = it.removeSurrounding("[", "]")
        when {
            action == "oct" -> Button.Octal
            action == "bksp" -> Button.Divide(10)
            action.length == 1 -> Button.Append(action[0].digitToInt())
            action.startsWith("*") -> Button.Multiply(action[1].digitToInt())
            action.startsWith("/") -> Button.Divide(action[1].digitToInt())
            "->" in action -> Button.Replace(action[0].digitToInt(), action[3].digitToInt())
            else -> throw NoWhenBranchMatchedException(it)
        }
    }

    private sealed interface Button {
        data class Append(val a: Int) : Button
        data class Multiply(val a: Int) : Button
        data class Divide(val a: Int) : Button
        data class Replace(val a: Int, val b: Int) : Button
        data object Octal : Button
    }

    private fun replaceDigit(n: Long, from: Int, to: Int): Long {
        if (n == 0L) return if (from == 0) to.toLong() else 0L

        val delta = (to - from).toLong()
        var rem = n
        var place = 1L
        var result = n

        while (rem > 0) {
            if (rem % 10 == from.toLong()) result += delta * place
            rem /= 10
            place *= 10
        }

        return result
    }

    private fun checkFrontier(frontier: List<Long>, visit: (result: Long) -> Boolean): List<Long> {
            val next: MutableList<Long> = []

        frontier.forEach { state ->
            buttons.forEach { b ->
                val result = when (b) {
                    is Button.Append -> state * 10L + b.a
                    is Button.Divide -> state / b.a
                    is Button.Multiply -> state * b.a
                    is Button.Replace -> replaceDigit(state, b.a, b.b)
                    Button.Octal -> state.toString(8).toLong()
                }
                if (visit(result)) next += result
            }
        }

        return next
    }

    @Solved(
        example = "[9] [*9] [/2] [1->9] [oct] [bksp]",
        result = "4268"
    )
    override fun part1(example: Boolean): Any {
        val seen: MutableSet<Long> = [0L]
        var frontier: List<Long> = [0L]

        // Only 3 buttons
        repeat(3) {
            frontier = checkFrontier(frontier, seen::add)
        }

        return seen.sum()
    }

    @Solved(
        example = "[9] [*9] [/2] [1->9] [oct] [bksp]",
        result = "35332647"
    )
    override fun part2(example: Boolean): Any {
        val seen: MutableSet<Long> = [0L]
        var frontier: List<Long> = [0L]

        while (frontier.isNotEmpty()) {
            frontier = checkFrontier(frontier) { result -> result <= 9999 && seen.add(result) }
        }

        return seen.sum()
    }
}