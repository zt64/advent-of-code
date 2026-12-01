package dev.zt64.aoc.solution

sealed class Day(
    protected val input: String
) {
    abstract fun part1(): Any

    abstract fun part2(): Any
}