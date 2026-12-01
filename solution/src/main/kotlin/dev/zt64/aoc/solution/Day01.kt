package dev.zt64.aoc.solution

class Day01(input: String) : Day(input) {
    private val values = input.lines().map { line -> line.toInt() }

    override fun part1(): Any {
        return values.groupingBy { it }.eachCount().entries
            .sortedByDescending { it.value }
            .take(3)
            .fold(1) { acc, entry -> acc * entry.key }
    }

    override fun part2(): Any {
        return values.groupingBy { it }.eachCount().entries
            .sortedBy { it.value }
            .take(3)
            .fold(1) { acc, entry -> acc * entry.key }
    }
}