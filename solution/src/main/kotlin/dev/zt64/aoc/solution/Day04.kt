package dev.zt64.aoc.solution

import dev.zt64.aoc.annotation.Solved

class Day04(input: String) : Day(input) {
    private fun calcMin(barcode: String): Int {
        for (j in 1..barcode.length + 1) {
            val chunks = barcode.chunked(j)

            if (
                (0..<j).all { index ->
                    chunks.mapNotNull { it.getOrNull(index).takeIf { it != '?' } }
                        .distinct()
                        .size <= 1
                }
            ) {
                return j
            }
        }

        error("Failed to find minimum")
    }

    @Solved(
        example = """
            rgbrgbrgbr
            ?rv
            o??v???y
            ??bg?v??
            ??b?????
            ???
        """,
        result = "16"
    )
    override fun part1(): Any {
        return input.lines().sumOf(::calcMin)
    }

    @Solved(
        example = """
            rro??
            ?g
            ?g???
            ??r?????
            ??g?
            ??
            yy?v?o
            ???v
            b?g??
            ?y??v?or
            ????r?o
            ??
            ?????
            ?r??v?r
        """,
        result = "16"
    )
    override fun part2(): Any {
        return calcMin(input.replace("\n", ""))
    }
}