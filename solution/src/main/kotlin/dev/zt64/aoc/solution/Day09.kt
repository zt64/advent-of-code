package dev.zt64.aoc.solution

import dev.zt64.aoc.annotation.Solved
import dev.zt64.aoc.util.Directions
import dev.zt64.aoc.util.grid.toGrid

class Day09(input: String) : Day(input) {
    private sealed interface Tile {
        data object Obstruction : Tile
        data object Damaged : Tile

        enum class Trace(val printTime: Int) : Tile {
            Vertical(2),
            Horizontal(3),
            BottomRight(5),
            BottomLeft(7),
            TopRight(11),
            TopLeft(13)
        }
    }

    private val g = input.lines().toGrid<Tile> {
        when (it) {
            '#' -> Obstruction
            '.' -> Damaged
            '|' -> Tile.Trace.Vertical
            '-' -> Tile.Trace.Horizontal
            'F' -> Tile.Trace.BottomRight
            '7' -> Tile.Trace.BottomLeft
            'L' -> Tile.Trace.TopRight
            'J' -> Tile.Trace.TopLeft
            else -> error("Invalid character '$it'")
        }
    }

    //    @Solved(
//        example = """
//            ...#..
//            ......
//            F...F.
//            L..7..
//            ......
//            ...#..
//        """,
//        result = "1853455"
//    )
    @Solved(
        example = """
            F-7
            |#|
            L-J
        """,
        result = "50104"
    )
    override fun part1(example: Boolean): Any {
        g.forEach { value, row, col ->
            if (value !is Tile.Trace) return@forEach

            when (value) {
                Vertical -> {
                    listOf(Directions.North, Directions.South).forEach { [x, y] ->
                        if (g[x, y] !is Tile.Damaged) return@forEach
                    }
                }
                Horizontal -> TODO()
                BottomRight -> TODO()
                BottomLeft -> TODO()
                TopRight -> TODO()
                TopLeft -> TODO()
            }
        }

        return g.sumOf { value, y, x ->
            if (value !is Tile.Trace) return@sumOf 0

            value.printTime * 1 + y + x * 1000
        }
    }

    override fun part2(example: Boolean): Any {
        TODO()
    }
}