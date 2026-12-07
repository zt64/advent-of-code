package dev.zt64.aoc.solution

sealed class Day(
    protected val input: String
) {
    abstract fun part1(example: Boolean): Any

    /**
     * Part2
     *
     * @param example
     * @return the any
     */
    abstract fun part2(example: Boolean): Any
}