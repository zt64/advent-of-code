package dev.zt64.aoc.solution

import dev.zt64.aoc.annotation.Solved
import dev.zt64.aoc.util.Point2D
import dev.zt64.aoc.util.associateLines
import dev.zt64.aoc.util.grid.Grid2D
import dev.zt64.aoc.util.grid.toGrid
import dev.zt64.aoc.util.substringBetween
import java.util.*


class Day12(input: String) : Day(input) {
    private fun Point2D.toPos() = Pos(x.toLong(), y.toLong())

    private data class Pos(val x: Long, val y: Long) {
        operator fun plus(other: Pos) = Pos(x + other.x, y + other.y)
        val right get() = Pos(x + 1, y)
        val down get() = Pos(x, y + 1)
    }

    private data class RoomSummary(
        val width: Long,
        val height: Long,
        val openings: Set<Pos>,
        val paths: List<Path>
    )

    private data class Path(
        val start: Pos,
        val end: Pos,
        val distance: Long
    )

    private data class Room(
        val recursiveGrid: Grid2D<Char>,
        val mundaneGrid: Grid2D<Char>
    )

    @Solved(
        example = """
            Room "T":

            92tt9
            2929t
            TTt2T
            ttt29
            99t9t
            
            ##.##
            ##..#
            ..#..
            #...#
            ##.##
            
            
            Room "t":
            
            t9tt9
            9t2tt
            t9t9t
            tt22t
            9tt29
            
            ##.##
            ##..#
            ..#..
            #..##
            ##.##
            
            
            Room "9":
            
            92229
            ttt9t
            t2ttt
            t9t29
            9tt9t
            
            ##.##
            ###.#
            ..#..
            #.###
            ##.##
            
            
            Room "2":
            
            92299
            222t2
            222t2
            9t222
            29229
            
            ##.##
            #..##
            ..#..
            ##..#
            ##.##
        """,
        result = "19472200"
    )
    override fun part1(example: Boolean): Any {
        val rooms = input.split("\n\n\n").associateLines { lines ->
            val id = lines[0].substringBetween("\"", "\"").single()

            val separatorLine = lines.indexOfLast(String::isEmpty)
            val recursiveGrid = lines.subList(2, separatorLine).toGrid()
            val mundaneGrid = lines.subList(separatorLine + 1, lines.lastIndex + 1).toGrid()

            id to Room(recursiveGrid, mundaneGrid)
        }

        val cache = mutableMapOf<Pair<Char, Int>, RoomSummary>()

        fun buildAdjacency(children: Grid2D<RoomSummary>): Map<Pos, MutableList<Pair<Pos, Long>>> {
            val child = children[0, 0]
            val adjacency = mutableMapOf<Pos, MutableList<Pair<Pos, Long>>>()

            children.forEach { summary, row, col ->
                val offset = Pos(col * summary.width, row * summary.height)

                summary.openings.forEach { opening ->
                    adjacency[opening + offset] = mutableListOf()
                }

                summary.paths.forEach { path ->
                    val start = path.start + offset
                    val end = path.end + offset

                    adjacency.getValue(start).add(end to path.distance)
                    adjacency.getValue(end).add(start to path.distance)
                }
            }

            adjacency.keys.forEach { point ->
                for (neighbor in listOf(point.right, point.down)) {
                    if (neighbor !in adjacency) continue

                    val differentChild = point.x / child.width != neighbor.x / child.width ||
                            point.y / child.height != neighbor.y / child.height

                    if (!differentChild) continue

                    adjacency.getValue(point).add(neighbor to 1L)
                    adjacency.getValue(neighbor).add(point to 1L)
                }
            }

            return adjacency
        }

        fun summarizeGraph(
            adjacency: Map<Pos, List<Pair<Pos, Long>>>,
            width: Long,
            height: Long
        ): RoomSummary {
            val openings = adjacency.keys.filter { [x, y] ->
                x == 0L || x == width - 1 || y == 0L || y == height - 1
            }.toSet()

            val paths = mutableListOf<Path>()
            val processed = mutableSetOf<Pos>()

            for (start in openings) {
                val distances = mutableMapOf<Pos, Long>()
                val queue = PriorityQueue<Pair<Pos, Long>>(compareBy { it.second })

                distances[start] = 0L
                queue += start to 0L

                while (queue.isNotEmpty()) {
                    val [point, distance] = queue.remove()

                    if (distance != distances[point]) continue

                    for ([neighbor, weight] in adjacency.getValue(point)) {
                        val d = distance + weight
                        val best = distances[neighbor]

                        if (best == null || d < best) {
                            distances[neighbor] = d
                            queue += neighbor to d
                        }
                    }
                }

                processed += start

                for ([end, d] in distances) {
                    if (end in openings && end !in processed) paths += Path(start, end, d)
                }
            }

            return RoomSummary(
                width = width,
                height = height,
                openings = paths.flatMapTo(mutableSetOf()) { listOf(it.start, it.end) },
                paths = paths
            )
        }

        fun summarize(roomId: Char, depth: Int): RoomSummary {
            return cache.getOrPut(roomId to depth) {
                val room = rooms.getValue(roomId)

                if (depth == 0) {
                    val grid = room.mundaneGrid

                    val cells = grid.filter { it == '.' }.map { it.position.toPos() }

                    val adjacency = buildMap<Pos, MutableList<Pair<Pos, Long>>>(cells.size) {
                        for (cell in cells) this[cell] = mutableListOf()
                    }

                    cells.forEach { cell ->
                        for (neighbor in listOf(cell.right, cell.down)) {
                            adjacency[neighbor]?.let {
                                adjacency.getValue(cell).add(neighbor to 1L)
                                it.add(cell to 1L)
                            }
                        }
                    }

                    summarizeGraph(adjacency, grid.width.toLong(), grid.height.toLong())
                } else {
                    val children = room.recursiveGrid.map2D { childId, _, _ ->
                        summarize(childId, depth - 1)
                    }
                    val child = children[0, 0]
                    val width = children.width * child.width
                    val height = children.height * child.height
                    val adjacency = buildAdjacency(children)

                    summarizeGraph(adjacency, width, height)
                }
            }
        }

        return summarize('T', 9).paths.minOfOrNull { it.distance } ?: "No path found"
    }

    override fun part2(example: Boolean): Any = "There is no part 2 thank god"
}