package dev.zt64.aoc.solution

import dev.zt64.aoc.annotation.Solved
import dev.zt64.aoc.util.Point2D
import dev.zt64.aoc.util.dist
import dev.zt64.aoc.util.toGrid
import kotlin.math.abs

class Day03(input: String) : Day(input) {
    private val grid = input.lines().toGrid()

    @Solved(
        example = """
            #####
            #####
            #####
            #####
            #####
        """,
        result = "30"
    )
    @Solved(
        example = """
            #.#.#
            .....
            #.#.#
            .....
            #.#.#
        """,
        result = "5"
    )
    override fun part1(example: Boolean): Any {
        return grid.sumOf { cell, y, x ->
            if (cell != '#') return@sumOf 0

            val maxDistance = minOf(grid.width - x - 1, grid.height - y - 1)

            (1..maxDistance).count { d ->
                grid[x + d, y + d] == '#' &&
                        grid[x + d, y] == '#' &&
                        grid[x, y + d] == '#'
            }
        }
    }

    @Solved(
        example = """
            #######
            #######
            #######
            #######
            #######
            #######
            #######
        """,
        result = "196"
    )
    override fun part2(example: Boolean): Any {
        val treePoints = grid.cells.filter { it.value == '#' }.toList()

        return treePoints.sumOf { (tl) ->
            treePoints.count { (tr) ->
                if (tl == tr || tr.x <= tl.x) return@count false

                val dx = abs(tl.x - tr.x)
                val dy = abs(tl.y - tr.y)

                val bottomLeft = Point2D(tl.x - dy, tl.y - dx)
                val bottomRight = Point2D(tr.x - dy, tr.y - dx)

                if (bottomLeft !in grid || bottomRight !in grid) return@count false

                tl.dist(bottomRight) == tr.dist(bottomLeft) &&
                        grid[bottomLeft] == '#' &&
                        grid[bottomRight] == '#'
            }
        }
    }
}