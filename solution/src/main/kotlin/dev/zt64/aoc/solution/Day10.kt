package dev.zt64.aoc.solution

import dev.zt64.aoc.annotation.Solved
import dev.zt64.aoc.util.toGrid

class Day10(input: String) : Day(input) {
    private enum class Tile {
        Path,
        Crystal,
        Robot,
        Shelter
    }

    private val regions = input.split("\n\n").map { region ->
        region.lines().toGrid {
            when (it) {
                '.' -> Tile.Path
                '#' -> Tile.Crystal
                '@' -> Tile.Robot
                'S' -> Tile.Shelter
                else -> error("Invalid tile: $it")
            }
        }
    }

    @Solved(
        example = """
            ###################
            #@#...#@....#@....#
            #.#.#.#.###.#.#####
            #...#.#.#.#.#.#...#
            #.#####.#.#.#.#.#.#
            #....S#...#S#...#S#
            ###################
            
            #########################
            #@..#.#@....#@..#.#@....#
            #.###.#.#####.#.#.#####.#
            #.....#.#...#.#.#.#.#...#
            #####.#.#.###.###.#.#.###
            #....S#....S#....S#....S#
            #########################
            
            #########################
            #@..#...#@....#.#@......#
            #.#.#.#.#.#####.#.#.#####
            #.#...#.#.#.....#.#.....#
            #.#######.#.###.#.#####.#
            #...#...#.#...#.#.#...#.#
            #.#.#.###.###.#.#.###.#.#
            #.#....S#.....#S#...#..S#
            #########################
        """,
        result = "48384"
    )
    override fun part1(example: Boolean): Any {
        return regions.fold(1) { acc, grid ->
            acc * 1
        }
    }

    override fun part2(example: Boolean): Any {
        TODO()
    }
}