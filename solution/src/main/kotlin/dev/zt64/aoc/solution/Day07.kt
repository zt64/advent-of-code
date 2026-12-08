package dev.zt64.aoc.solution

import dev.zt64.aoc.annotation.Solved
import dev.zt64.aoc.util.Point2D
import dev.zt64.aoc.util.midpoint

class Day07(input: String) : Day(input) {
    private val regex = Regex(
        """
        ^(\w+) (is at|is between|is)(?: ([+-]?\d+),([+-]?\d+)| ([\w+-]+) and ([\w+-]+))?(?: from (\w+))?$
    """.trimIndent(), RegexOption.DOT_MATCHES_ALL
    )

    @Solved(
        example = """
            A is at 10606,13707
            B is +17,-161 from A
            C is -91,+60 from D
            E is at 10379,13888
            G is +0,-0 from H
            SHOVEL is between F and C
            F is at 9960,13817
            D is between E and B
        """,
        result = "10185,13797"
    )
    override fun part1(example: Boolean): Any {
        val coords = hashMapOf<String, Point2D>()
        val lines = input.lineSequence().associateBy { it.substringBefore(' ') }

        fun resolve(node: String): Point2D = coords.getOrPut(node) {
            val line = lines[node] ?: error("No definition for '$node'")

            val (_, relation, x, y, e, f, from) =
                regex.matchEntire(line)?.destructured ?: error("Can't parse line: $line")

            when (relation) {
                "is" -> resolve(from) + Point2D(x.toInt(), y.toInt())
                "is at" -> Point2D(x.toInt(), y.toInt())
                "is between" -> resolve(e).midpoint(resolve(f))
                else -> error("Can't parse line: $line")
            }
        }

        return resolve("SHOVEL").let { "${it.x},${it.y}" }
    }

    // Find the coords of "X"
    override fun part2(example: Boolean): Any {
        TODO()
    }
}