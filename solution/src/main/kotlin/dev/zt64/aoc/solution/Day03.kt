package dev.zt64.aoc.solution

import dev.zt64.aoc.util.toGrid

class Day03(input: String) : Day(input) {
    private val grid = input.lines().toGrid()

    override fun part1(): Any {
        return grid.sumOf { c1, y, x ->
            if (c1 != '#') return@sumOf 0

            val columns = grid.row(y)
                .drop(x)
                .mapIndexedNotNull { index, value -> index.takeIf { value == '#' } }
                .toSet()

            val rows = grid.column(x)
                .drop(y)
                .mapIndexedNotNull { index, value -> index.takeIf { value == '#' } }
                .toSet()

            (columns intersect rows).filter { it != 0 }.count { d ->
                val c2 = grid[x + d, y] // top right
                val c3 = grid[x, y + d] // bottom left
                val c4 = grid[x + d, y + d] // bottom right

                c2 == '#' && c3 == '#' && c4 == '#'
            }
        }
    }

    override fun part2(): Any {
        TODO()
    }
}