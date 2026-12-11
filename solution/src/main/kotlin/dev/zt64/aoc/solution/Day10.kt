package dev.zt64.aoc.solution

import dev.zt64.aoc.annotation.Solved
import dev.zt64.aoc.util.*
import dev.zt64.aoc.util.grid.Grid2D
import dev.zt64.aoc.util.grid.toGrid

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

    private fun Grid2D<Tile>.toGraph(): Pair<Graph<Point2D>, Map<Point2D, GraphNode<Point2D>>> {
        val graph = Graph<Point2D>()
        val nodes = points
            .filter { this[it] != Tile.Crystal }
            .associateWith(graph::addNode)

        nodes.forEach { [position, node] ->
            neighbors(position).forEach { [neighbor] ->
                nodes[neighbor]?.let { graph.addEdge(node, it) }
            }
        }

        return graph to nodes
    }

    private val directions = listOf(
        Point2D(0, -1), Point2D(-1, 0), Point2D(0, 1), Point2D(1, 0)
    )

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
    override fun part1(example: Boolean): Any = regions.fold(1L) { product, grid ->
        val [graph] = grid.toGraph()
        val regionMoves = graph
            .filter { grid[it.value] == Tile.Robot }
            .sumOf { robot ->
                graph.bfsWithDistance(robot)
                    .first { [node] -> grid[node.value] == Tile.Shelter }
                    .second.toLong()
            }

        product * regionMoves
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
        result = "11424"
    )
    override fun part2(example: Boolean): Any {
        return regions.fold(1L) { acc, grid -> acc * solveRegion(grid) }
    }

    private fun solveRegion(grid: Grid2D<Tile>): Int {
        val [graph, nodes] = grid.toGraph()

        val robotStarts = graph.filter { grid[it.value] == Tile.Robot }.map { it.value }

        val distances = robotStarts.map { robot ->
            val shelter = graph.bfs(nodes.getValue(robot))
                .single { grid[it.value] == Shelter }

            graph.bfsWithDistance(shelter)
                .associate { [node, distance] -> node.value to distance }
        }

        return astar(
            start = robotStarts,
            isGoal = { robotPositions -> robotPositions.all { grid[it] == Tile.Shelter } },
            neighbors = { robotPositions ->
                directions.map { dir ->
                    robotPositions.map { robotPos ->
                        val next = robotPos + dir
                        val tile = grid.getOrNull(next)
                        if (tile != null && tile != Tile.Crystal) next else robotPos
                    }
                }
            },
            heuristic = { robots ->
                robots.indices.maxOfOrNull { i ->
                    distances[i].getValue(robots[i])
                } ?: 0
            }
        ) ?: error("No solution")
    }
}