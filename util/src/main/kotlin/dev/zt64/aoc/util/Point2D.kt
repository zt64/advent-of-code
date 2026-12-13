package dev.zt64.aoc.util

import kotlin.math.abs

data class Point2D(
    val x: Int,
    val y: Int
) {
    constructor(point: String) : this(
        point.substringBefore(',').trim().toInt(),
        point.substringAfter(',', "").trim().toInt()
    )

    operator fun plus(other: Point2D) = Point2D(x + other.x, y + other.y)

    operator fun plus(other: Pair<Int, Int>) = Point2D(x + other.first, y + other.second)
    operator fun minus(other: Point2D) = Point2D(x - other.x, y - other.y)

    operator fun times(scalar: Int) = Point2D(x * scalar, y * scalar)

    operator fun times(other: Point2D) = Point2D(x * other.x, y * other.y)

    operator fun div(scalar: Int) = Point2D(x / scalar, y / scalar)

    operator fun rem(scalar: Int) = Point2D(x % scalar, y % scalar)

    inline val up get() = Point2D(x, y - 1)
    inline val down get() = Point2D(x, y + 1)
    inline val left get() = Point2D(x - 1, y)
    inline val right get() = Point2D(x + 1, y)

    operator fun plus(other: Direction) = this + other.offset

    override fun toString(): String = "($x, $y)"

    companion object {
        val ZERO: Point2D = Point2D(0, 0)
    }
}

val Point2D.neighbors: List<Point2D>
    get() = Directions.CARDINALS.map { Point2D(this.x + it.second, this.y + it.first) }

val Point2D.cardinalNeighbors: List<Point2D>
    get() = Directions.CARDINALS.map { Point2D(this.x + it.second, this.y + it.first) }

/**
 * Manhattan distance between two points
 */
fun Point2D.dist(other: Point2D): Int = abs(other.x - x) + abs(other.y - y)

/**
 * Get all points on a radius around [Point2D] at [radius]
 *
 * @param radius
 */
fun Point2D.manhattanRadius(radius: Int): List<Point2D> {
    if (radius < 0) return emptyList()
    if (radius == 0) return listOf(this)

    return buildList(4 * radius) {
        for (i in 0 until radius) {
            val inv = radius - i // Inverted position
            add(Point2D(x + i, y + inv))
            add(Point2D(x + inv, y - i))
            add(Point2D(x - i, y - inv))
            add(Point2D(x - inv, y + i))
        }
    }
}

/**
 * Calculate the midpoint between two points
 *
 * @param other the other point
 * @return the midpoint
 */
fun Point2D.midpoint(other: Point2D): Point2D {
    return (this + other) / 2
}