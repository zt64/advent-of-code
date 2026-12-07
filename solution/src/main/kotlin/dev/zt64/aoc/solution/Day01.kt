package dev.zt64.aoc.solution

import dev.zt64.aoc.annotation.Solved

private const val EXAMPLE = """
    57
    57
    55
    57
    76
    78
    57
    45
    43
    78
    43
    76
    43
    78
    57
    45
    57
    76
    43
    43
    76
"""

class Day01(input: String) : Day(input) {
    private val values = input.lines().map(String::toInt)

    @Solved(example = EXAMPLE, result = "186276")
    override fun part1(example: Boolean): Any {
        return values.groupingBy { it }.eachCount().entries
            .sortedByDescending { it.value }
            .take(3)
            .fold(1) { acc, entry -> acc * entry.key }
    }

    @Solved(example = EXAMPLE, result = "193050")
    override fun part2(example: Boolean): Any {
        return values.groupingBy { it }.eachCount().entries
            .sortedBy { it.value }
            .take(3)
            .fold(1) { acc, entry -> acc * entry.key }
    }
}