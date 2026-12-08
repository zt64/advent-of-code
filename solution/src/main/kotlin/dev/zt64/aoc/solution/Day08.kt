package dev.zt64.aoc.solution

import dev.zt64.aoc.annotation.Solved

class Day08(input: String) : Day(input) {
    private val seed = input.lines()[0].substringAfter(": ")
    private val pwStart = input.lines()[1].substringAfter(": ").toInt()
    private val pwLength = input.lines()[2].substringAfter(": ").toInt()

    @Solved(
        example = """
            Seed: abcde
            Password start: 60
            Password length: 8
        """,
        result = "dceacbed"
    )
    override fun part1(example: Boolean): Any {
        val targetLength = pwStart + pwLength
        val extendedSeed = buildString(targetLength) {
            append(seed)
            var start = 0
            var chunkLength = 1

            while (length < targetLength) {
                val sliceEnd = start + chunkLength
                for (index in sliceEnd - 1 downTo start) append(this[index])
                start++
                chunkLength++
            }
        }

        return extendedSeed.substring(pwStart - 1, targetLength - 1)
    }

    override fun part2(example: Boolean): Any {
        TODO()
    }
}