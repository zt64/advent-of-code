package dev.zt64.aoc.solution

import dev.zt64.aoc.annotation.Solved
import dev.zt64.aoc.util.*

typealias Node = Pair<Int, Set<Int>>

class Day06(input: String) : Day(input) {
    private val instructions = input.lines().map { line ->
        line.split("-").let { [id, lights] ->
            id.toInt() to lights.split(",").map(String::toInt)
        }
    }

    private fun buildGraph(): Graph<Int> {
        val graph = Graph<Int>()
        val nodes = mutableMapOf<Int, GraphNode<Int>>()

        fun nodeFor(id: Int): GraphNode<Int> {
            return nodes.getOrPut(id) { graph.addNode(id) }
        }

        instructions.forEach { [light, connectedLights] ->
            val from = nodeFor(light)

            connectedLights.forEach { other ->
                val to = nodeFor(other)
                graph.addEdge(from, to)
                graph.addEdge(to, from)
            }
        }

        return graph
    }

    @Solved(
        example = """
            7-8
            6-9,8
            1-4,6
            5-7,6,2
            9-2,4
            3-1
            8-3
        """,
        result = "6"
    )
    override fun part1(example: Boolean): Any {
        val graph = buildGraph()
        val depths = HashMap<Int, ArrayList<Int>>()

        graph.filter { it.edges.size == 2 }.forEach { corner ->
            graph.bfsWithDistance(corner).forEach { (node, distance) ->
                depths.getOrPut(node.value, ::ArrayList).add(distance)
            }
        }

        return depths.entries.first { (_, distances) ->
            distances.size == 4 && distances.distinct().size == 1
        }.key
    }

    @Solved(
        example = """
            7-8
            6-9,8
            1-4,6
            5-7,6,2
            9-2,4
            3-1
            8-3
        """,
        result = "12,22"
    )
    override fun part2(example: Boolean): Any {
        val graph = buildGraph()
        val nodesById = graph.associateBy { it.value }
        val targetId = if (example) 7 else 2026

        val coordinates = if (example) {
            mapOf(
                1 to Point2D(11, 20),
                2 to Point2D(10, 22),
                3 to Point2D(12, 20)
            )
        } else {
            mapOf(
                1 to Point2D(47, 30),
                2 to Point2D(29, 59),
                3 to Point2D(56, 35)
            )
        }

        val knownPoints = coordinates.entries.associateTo(HashMap()) { (id, point) ->
            nodesById.getValue(id) to point
        }

        val target = nodesById.getValue(targetId)

        repeat(4) {
            knownPoints.keys.toList().forEach { node ->
                node.edges.forEach { goal ->
                    if (goal !in knownPoints) {
                        graph.triangulate(knownPoints, goal)?.let { knownPoints[goal] = it }
                    }
                }
            }
        }

        val point = knownPoints[target] ?: graph.triangulate(knownPoints, target)
        return point?.let { (x, y) -> "$x,$y" } ?: "No point found"
    }
}