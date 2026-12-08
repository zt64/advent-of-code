package dev.zt64.aoc.solution

import dev.zt64.aoc.annotation.Solved
import kotlin.math.sqrt

class Day08(input: String) : Day(input) {
    private val seed = input.lines()[0].substringAfter(": ")
    private val pwStart = input.lines()[1].substringAfter(": ").toInt()
    private val pwLength = input.lines()[2].substringAfter(": ").toInt()

    // https://en.wikipedia.org/wiki/Triangular_number
    private fun getPassword(start: Long, length: Int): String = CharArray(length) { offset ->
        var index = start + offset - 1
        while (index >= seed.length) {
            val distance = index - seed.length
            val chunk = (sqrt(1 + 8 * distance.toDouble()).toLong() - 1) / 2
            val chunkStart = chunk * (chunk + 1) / 2 // Triangular number
            index = 2 * chunk - (distance - chunkStart)
        }

        seed[index.toInt()]
    }.concatToString()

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