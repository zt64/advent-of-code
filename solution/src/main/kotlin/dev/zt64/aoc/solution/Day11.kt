package dev.zt64.aoc.solution

import dev.zt64.aoc.annotation.Solved

private const val ITEM = 2026L

class Day11(input: String) : Day(input) {
    private data class Equation(
        val op: Char,
        val number: Long,
        val accOnLeft: Boolean,
        val cmp: Char?,
        val limit: Long,
    ) {
        operator fun invoke(acc: Long): Long {
            val passes = when (cmp) {
                '<' -> acc < limit
                '>' -> acc > limit
                else -> true
            }
            if (!passes) return acc

            return when (op) {
                '+' -> acc + number
                '-' -> if (accOnLeft) acc - number else number - acc
                else -> error("Unsupported operator: $op")
            }
        }

        fun preimage(output: LongRange, destination: MutableList<LongRange>) {
            destination.apply {
                val candidate = when (op) {
                    '+' -> (output.first - number)..(output.last - number)
                    '-' if accOnLeft -> (output.first + number)..(output.last + number)
                    '-' -> (number - output.last)..(number - output.first)
                    else -> error("Unsupported equation")
                }

                if (cmp == null) {
                    add(candidate)
                    return@apply
                }

                when (cmp) {
                    '<' -> {
                        val unchanged = maxOf(output.first, limit)..output.last
                        if (!unchanged.isEmpty()) add(unchanged)

                        if (limit != Long.MIN_VALUE) {
                            val applied = candidate.first..minOf(candidate.last, limit - 1)
                            if (!applied.isEmpty()) add(applied)
                        }
                    }
                    '>' -> {
                        val unchanged = output.first..minOf(output.last, limit)
                        if (!unchanged.isEmpty()) add(unchanged)

                        if (limit != Long.MAX_VALUE) {
                            val applied = maxOf(candidate.first, limit + 1)..candidate.last
                            if (!applied.isEmpty()) add(applied)
                        }
                    }
                }
            }
        }

        companion object {
            private val REGEX = Regex("""acc = (acc|-?\d+) ([+-]) (acc|-?\d+)(?: if acc ([<>]) (-?\d+))?""")

            fun parse(line: String): Equation {
                val [a, op, b, cmp, limit] = REGEX.matchEntire(line)?.destructured
                    ?: error("Invalid equation: $line")

                val accOnLeft = a == "acc"

                val number = if (accOnLeft) b.toLong() else a.toLong()

                return Equation(op.single(), number, accOnLeft, cmp.firstOrNull(), limit.toLongOrNull() ?: 0)
            }
        }
    }

    private fun List<LongRange>.merge(): List<LongRange> {
        if (isEmpty()) return emptyList()

        val sorted = sortedBy { it.first }

        return buildList(sorted.size) {
            add(sorted.first())

            for (i in 1 until sorted.size) {
                val current = sorted[i]
                val last = last()

                if (last.last != Long.MAX_VALUE && current.first <= last.last + 1) {
                    this[lastIndex] = last.first..maxOf(current.last, last.last)
                } else {
                    add(current)
                }
            }
        }
    }

    @Solved(
        example = """
            acc = acc + 48 if acc < 460
            acc = 1538 - acc
            acc = 2109 - acc if acc > 1055
            acc = acc + 513
            acc = acc + -8 if acc > 1554
            acc = 3937 - acc
            acc = 4773 - acc if acc > 2385
            acc = acc + 1 if acc > 2380
            acc = 4765 - acc if acc < 2382
            acc = acc + -1 if acc < 2384
            acc = 4769 - acc if acc < 2385
            acc = acc + -359
        """,
        result = "3545"
    )
    override fun part1(example: Boolean): Any {
        return input.lines().map { Equation.parse(it) }.fold(ITEM) { acc, equation ->
            equation(acc)
        }
    }

    @Solved(
        example = """
            acc = acc + 48 if acc < 460
            acc = 1538 - acc
            acc = 2109 - acc if acc > 1055
            acc = acc + 513
            acc = acc + -8 if acc > 1554
            acc = 3937 - acc
            acc = 4773 - acc if acc > 2385
            acc = acc + 1 if acc > 2380
            acc = 4765 - acc if acc < 2382
            acc = acc + -1 if acc < 2384
            acc = 4769 - acc if acc < 2385
            acc = acc + -359
        """,
        result = "40"
    )
    override fun part2(example: Boolean): Any {
        val equations = input.lines().map { Equation.parse(it) }

        return equations.reversed().fold(listOf(ITEM..ITEM)) { acc, eq ->
            val m = mutableListOf<LongRange>()
            acc.forEach { eq.preimage(it, m) }
            m.merge()
        }.sumOf { it.last - it.first + 1 }
    }
}