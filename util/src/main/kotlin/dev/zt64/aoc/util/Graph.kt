package dev.zt64.aoc.util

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
        val visited = mutableSetOf(start)
        val queue = ArrayDeque<Pair<GraphNode<T>, Int>>()
        queue.addLast(start to 0)

        while (queue.isNotEmpty()) {
            val (node, distance) = queue.removeFirst()
            yield(node to distance)

            for (neighbor in node.edges) {
                if (visited.add(neighbor)) {
                    queue.addLast(neighbor to distance + 1)
                }
            }
        }
    }
}


data class DistanceFromPoint(val coordinate: Point2D, val distance: Int)

fun <T> Graph<T>.triangulate(
    points: Map<GraphNode<T>, Point2D>,
    goal: GraphNode<T>,
): Point2D? {
    val sets = Array(points.size) { HashSet<Point2D>() }

    val distances = points.map { (start, coordinate) ->
        val (_, distance) = bfsWithDistance(start).first { (node) -> node === goal }
        DistanceFromPoint(coordinate, distance)
    }

    distances.zip(sets).forEach { (point, candidates) ->
        for (candidate in point.coordinate.manhattanRadius(point.distance)) {
            candidates += candidate
        }
    }

    return sets.reduceOrNull(Set<Point2D>::intersect)?.singleOrNull()
}
