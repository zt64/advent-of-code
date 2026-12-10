package dev.zt64.aoc.solution

import dev.zt64.aoc.annotation.Solved
import dev.zt64.aoc.util.Point2D
import dev.zt64.aoc.util.gcd
import dev.zt64.aoc.util.words

// https://nickymeuleman.netlify.app/blog/aoc2026-day07 helped
class Day07(input: String) : Day(input) {
    private sealed interface Position {
        val a: String

        data class Absolute(override val a: String, val x: Int, val y: Int) : Position
        data class Relative(override val a: String, val b: String, val x: Int, val y: Int) : Position
        data class Between(override val a: String, val b: String, val c: String) : Position

        fun toEquation() = when (this) {
            is Absolute -> Equation(mutableMapOf(a to 1), Point2D(x, y))
            is Relative -> Equation(mutableMapOf(a to 1, b to -1), Point2D(x, y))
            is Between -> Equation(mutableMapOf(a to 2, b to -1, c to -1), Point2D.ZERO)
        }
    }

    private data class Equation(val terms: MutableMap<String, Int>, var rhs: Point2D) {
        fun eliminate(a: String, other: Equation) {
            val mine = terms[a] ?: return
            val theirs = other.terms.getValue(a)

            terms.replaceAll { _, c -> c * theirs }
            other.terms.forEach { [name, coeff] ->
                terms.merge(name, -mine * coeff, Int::plus)
            }
            rhs = rhs * theirs - other.rhs * mine

            terms.values.removeAll { it == 0 }
            normalize()
        }

        private fun normalize() {
            val g = terms.values.fold(gcd(rhs.x, rhs.y), ::gcd)
            if (g > 1) {
                terms.replaceAll { _, c -> c / g }
                rhs = Point2D(rhs.x / g, rhs.y / g)
            }
        }
    }

    private val positions = input.lineSequence().map(::parseLine).toList()

    private fun parseLine(line: String): Position {
        val words = line.words()
        val target = words.first()
        return when (words.size) {
            4 -> words[3].toCoords().let { [x, y] -> Position.Absolute(target, x, y) }
            5 -> words[2].toCoords().let { [x, y] -> Position.Relative(target, words[4], x, y) }
            6 -> Position.Between(target, words[3], words[5])
            else -> error("unexpected instruction format: $line")
        }
    }

    private fun String.toCoords() = split(",").map(String::toInt).let { [x, y] -> Point2D(x, y) }

    private fun solve(target: String): String {
        val solved = HashMap<String, Equation>()

        for (position in positions) {
            val eq = position.toEquation()

            for (name in eq.terms.keys.toList()) {
                solved[name]?.let { eq.eliminate(name, it) }
            }
            val pivot = eq.terms.keys.firstOrNull() ?: continue
            for (known in solved.values) known.eliminate(pivot, eq)
            solved[pivot] = eq

            if (solved[target]?.terms?.size == 1) break
        }

        (val terms, val rhs) = solved[target]
            ?.takeIf { it.terms.size == 1 } ?: error("$target not found")
        val scale = terms.getValue(target)
        return "${rhs.x / scale},${rhs.y / scale}"
    }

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
    override fun part1(example: Boolean) = solve("SHOVEL")

    override fun part2(example: Boolean) = solve("X")
}