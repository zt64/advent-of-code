package dev.zt64.aoc.util

import java.util.PriorityQueue
import kotlin.collections.ArrayDeque

data class GraphNode<T>(val value: T) {
    val edges: Set<GraphNode<T>>
        field: MutableSet<GraphNode<T>> = mutableSetOf()

    internal fun connectTo(node: GraphNode<T>) {
        edges.add(node)
    }
}

class Graph<T> : Collection<GraphNode<T>> {
    val nodes: Set<GraphNode<T>>
        field: MutableSet<GraphNode<T>> = mutableSetOf()

    override val size: Int
        get() = nodes.size

    fun addNode(node: GraphNode<T>) {
        nodes.add(node)
    }

    fun addNode(value: T): GraphNode<T> = GraphNode(value).also(::addNode)

    fun addEdge(from: GraphNode<T>, to: GraphNode<T>) {
        require(from in nodes) { "Source node is not in this graph" }
        require(to in nodes) { "Destination node is not in this graph" }
        from.connectTo(to)
    }

    operator fun plusAssign(node: GraphNode<T>) = addNode(node)

    override fun isEmpty(): Boolean = nodes.isEmpty()

    override fun contains(element: GraphNode<T>): Boolean = element in nodes

    override fun iterator(): Iterator<GraphNode<T>> = nodes.iterator()

    override fun containsAll(elements: Collection<GraphNode<T>>): Boolean =
        nodes.containsAll(elements)

    override fun toString(): String {
        return nodes.joinToString("\n", prefix = "\n", postfix = "\n") { node ->
            "${node.value} -> ${node.edges.joinToString(", ")}"
        }
    }
}

/** Returns the nodes reachable from [start] in breadth-first order, including [start]. */
fun <T> Graph<T>.bfs(start: GraphNode<T>): Sequence<GraphNode<T>> {
    require(start in nodes) { "Start node is not in this graph" }
    return sequence {
        val visited = mutableSetOf(start)
        val queue = ArrayDeque<GraphNode<T>>()
        queue.addLast(start)

        while (queue.isNotEmpty()) {
            val node = queue.removeFirst()
            yield(node)
            for (neighbor in node.edges) {
                if (visited.add(neighbor)) queue.addLast(neighbor)
            }
        }
    }
}

fun <T> Graph<T>.bfsWithDistance(start: GraphNode<T>): Sequence<Pair<GraphNode<T>, Int>> {
    require(start in this) { "Start node is not in this graph" }

    return sequence {
        val visited = HashSet<GraphNode<T>>()
        val queue = ArrayDeque<Pair<GraphNode<T>, Int>>()
        visited.add(start)
        queue.addLast(start to 0)

        while (queue.isNotEmpty()) {
            val [node, distance] = queue.removeFirst()
            yield(node to distance)

            for (neighbor in node.edges) {
                if (visited.add(neighbor)) {
                    queue.addLast(neighbor to distance + 1)
                }
            }
        }
    }
}

data class Entry<S>(val state: S, val moves: Int, val priority: Int)

fun <S> astar(
    start: S,
    isGoal: (S) -> Boolean,
    neighbors: (S) -> Iterable<S>,
    heuristic: (S) -> Int
): Int? {
    val queue = PriorityQueue<Entry<S>>(compareBy { it.priority })
    val bestMoves = mutableMapOf(start to 0)

    fun enqueue(state: S, moves: Int) {
        queue += Entry(state, moves, moves + heuristic(state))
    }

    enqueue(start, 0)

    while (queue.isNotEmpty()) {
        val [state, moves] = queue.remove()
        if (moves > bestMoves.getValue(state)) continue
        if (isGoal(state)) return moves

        for (neighbor in neighbors(state)) {
            val nextMoves = moves + 1
            if (nextMoves < (bestMoves[neighbor] ?: Int.MAX_VALUE)) {
                bestMoves[neighbor] = nextMoves
                enqueue(neighbor, nextMoves)
            }
        }
    }

    return null
}

/**
 * @return Map of destination nodes to their distances from the [start] node
 */
fun <T> Graph<T>.dijkstra(start: GraphNode<T>): Map<GraphNode<T>, Int> {
    val distances = mutableMapOf<GraphNode<T>, Int>().withDefault { Int.MAX_VALUE }
    val priorityQueue = PriorityQueue<Pair<GraphNode<T>, Int>>(compareBy { it.second })
    val visited = mutableSetOf<Pair<GraphNode<T>, Int>>()

    priorityQueue.add(start to 0)
    distances[start] = 0

    while (priorityQueue.isNotEmpty()) {
        val [node, currentDist] = priorityQueue.poll()
        if (visited.add(node to currentDist)) {
            node.edges.forEach { adjacent ->
                val totalDist = currentDist + 1
                if (totalDist < distances.getValue(adjacent)) {
                    distances[adjacent] = totalDist
                    priorityQueue.add(adjacent to totalDist)
                }
            }
        }
    }
    return distances
}

data class DistanceFromPoint(val coordinate: Point2D, val distance: Int)

/**
 * Find the coordinates of the provided [goal] given a list of known [points]
 *
 * @param T
 * @param points
 * @param goal
 * @return the point if found
 */
fun <T> Graph<T>.triangulate(points: Map<GraphNode<T>, Point2D>, goal: GraphNode<T>): Point2D? {
    if (points.isEmpty()) return null

    val distances = bfsWithDistance(goal).toMap()
    val constraints = points.map { [node, coordinate] ->
        DistanceFromPoint(coordinate, distances.getValue(node))
    }.sortedBy { it.distance }

    (val coordinate1 = coordinate, val distance1 = distance) = constraints.first()
    var candidates = coordinate1.manhattanRadius(distance1).toSet()

    for ((coordinate, distance) in constraints.drop(1)) {
        candidates = candidates.filterTo(mutableSetOf()) { candidate ->
            coordinate.dist(candidate) == distance
        }
        if (candidates.isEmpty()) return null
    }

    return candidates.singleOrNull()
}