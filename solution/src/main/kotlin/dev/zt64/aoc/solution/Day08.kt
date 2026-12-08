package dev.zt64.aoc.solution

import dev.zt64.aoc.annotation.Solved

class Day08(input: String) : Day(input) {
    private val seed = input.lines()[0].substringAfter(": ")
    private val pwStart = input.lines()[1].substringAfter(": ").toInt()
    private val pwLength = input.lines()[2].substringAfter(": ").toInt()

    private fun getPassword(start: Long, length: Int): String = buildString(pwLength) {
        repeat(length) { offset ->
            var i = start + offset - 1
            while (i >= seed.length) {
                val dist = i - seed.length
                val root = (kotlin.math.sqrt(1 + 8 * dist.toDouble()).toLong() - 1) / 2
                val start = root * (root + 1) / 2
                i = 2 * root - (dist - start)
            }

            append(seed[i.toInt()])
        }
    }

    @Solved(
        example = """
            Seed: abcde
            Password start: 60
            Password length: 8
        """,
        result = "dceacbed"
    )
    override fun part1(example: Boolean): Any {
        return getPassword(pwStart.toLong(), pwLength)
    }

    @Solved(
        example = """
            Seed: abcde
            Password start: 60
            Password length: 8
        """,
        result = "edebcaac"
    )
    override fun part2(example: Boolean): Any {
        return getPassword(pwStart + 100000000000000, pwLength)
    }
}