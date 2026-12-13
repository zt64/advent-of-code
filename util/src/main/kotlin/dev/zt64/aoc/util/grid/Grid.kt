package dev.zt64.aoc.util.grid

import dev.zt64.aoc.util.Direction
import dev.zt64.aoc.util.Point2D
import dev.zt64.aoc.util.neighbors

data class GridCell<T : Any>(
    val position: Point2D,
    val value: T
)

/**
 * A fixed-size, two-dimensional grid stored in row-major order.
 *
 * Grid coordinates use `(x, y)`, where `x` is the column and `y` is the row.
 *
 * @param T The type of value stored in each cell.
 * @param width The number of columns.
 * @param height The number of rows.
 * @param initCell Creates the initial value for each cell.
 */
class Grid2D<T : Any>(
    val width: Int,
    val height: Int,
    private val initCell: (x: Int, y: Int) -> T
) : Iterable<T> {
    @PublishedApi
    internal val data: MutableList<T> = MutableList(width * height) { idx ->
        val x = idx % width
        val y = idx / width
        initCell(x, y)
    }

    /**
     * Creates a grid whose every cell is initialized with [init].
     */
    constructor(width: Int, height: Int, init: () -> T) : this(width, height, { _, _ -> init() })

    private fun idx(x: Int, y: Int): Int = y * width + x

    /** Returns the value at ([x], [y]). */
    operator fun get(x: Int, y: Int): T = data[idx(x, y)]

    /** Returns the value at [point]. */
    operator fun get(point: Point2D): T = get(point.x, point.y)

    /** Sets the value at ([x], [y]). */
    operator fun set(x: Int, y: Int, value: T) {
        data[idx(x, y)] = value
    }

    /** Sets the value at [point]. */
    operator fun set(point: Point2D, value: T) = set(point.x, point.y, value)

    /** Returns `true` when ([x], [y]) is inside the grid. */
    fun contains(x: Int, y: Int): Boolean = x in 0 ..<width && y in 0..<height

    /** Returns the value at ([x], [y]), or `null` when the position is outside the grid. */
    fun getOrNull(x: Int, y: Int): T? = if (contains(x, y)) data[idx(x, y)] else null

    /** Returns the value at [point], or `null` when the position is outside the grid. */
    fun getOrNull(point: Point2D): T? = getOrNull(point.x, point.y)

    /**
     * Returns the value one step from ([x], [y]) in [direction], or `null` if it is outside
     * the grid.
     */
    fun getOrNull(x: Int, y: Int, direction: Direction): T? {
        val [dy, dx] = direction
        return getOrNull(x + dx, y + dy)
    }

    fun neighbors(point: Point2D): Set<Pair<Point2D, T>> {
        return point.neighbors.mapNotNull { neighbor ->
            val value = getOrNull(neighbor) ?: return@mapNotNull null
            neighbor to value
        }.toSet()
    }

    /** Returns the values along the outer boundary of the grid. */
    val edges: Set<T>
        get() = if (width == 0 || height == 0) {
            emptySet()
        } else {
            buildSet {
                addAll(row(0))
                addAll(row(height - 1))
                addAll(column(0))
                addAll(column(width - 1))
            }
        }
    /**
     * Returns `true` when [point] is inside the grid.
     */
    operator fun contains(point: Point2D): Boolean = contains(point.x, point.y)

    /** Returns `true` when [pair] contains an in-bounds `(x, y)` coordinate. */
    operator fun contains(pair: Pair<Int, Int>): Boolean = contains(pair.first, pair.second)

    /**
     * Returns the row at [y].
     *
     * @throws IllegalArgumentException if [y] is outside the grid.
     */
    fun row(y: Int): List<T> {
        require(y in 0 until height) { "Row index out of bounds: $y" }
        val start = y * width
        return data.subList(start, start + width)
    }

    /**
     * Returns the column at [x].
     *
     * @throws IllegalArgumentException if [x] is outside the grid.
     */
    fun column(x: Int): List<T> {
        require(x in 0 until width) { "Column index out of bounds: $x" }
        return List(height) { y -> data[y * width + x] }
    }

    /** Iterates over the rows from top to bottom. */
    val rows: Sequence<List<T>>
        get() = sequence {
            for (y in 0 until height) {
                val start = y * width
                yield(data.subList(start, start + width))
            }
        }

    /** Iterates over the columns from left to right. */
    val columns: Sequence<List<T>>
        get() = sequence {
            for (x in 0 until width) {
                yield(List(height) { y -> data[y * width + x] })
            }
        }

    val cells: Sequence<GridCell<T>>
        get() = points.map { position ->
            GridCell(position, this[position])
        }

    val points: Sequence<Point2D>
        get() = sequence {
            for (y in 0 until height) {
                for (x in 0 until width) {
                    yield(Point2D(x, y))
                }
            }
        }

    /** Iterates over values from left to right, top to bottom. */
    override fun iterator(): Iterator<T> = data.iterator()

    /**
     * Performs [action] for every value, row index, and column index.
     */
    inline fun forEach(action: (value: T, row: Int, col: Int) -> Unit) {
        for (y in 0 until height) {
            val base = y * width
            for (x in 0 until width) action(data[base + x], y, x)
        }
    }

    /** Sums the integer selected by [selector] for every grid cell. */
    inline fun sumOf(selector: (value: T, row: Int, col: Int) -> Int): Int {
        var sum = 0
        for (y in 0 until height) {
            val base = y * width
            for (x in 0 until width) sum += selector(data[base + x], y, x)
        }
        return sum
    }

    fun filter(filter: (value: T) -> Boolean): List<GridCell<T>> {
        return buildList {
            for (y in 0 until height) {
                for (x in 0 until width) {
                    val p = Point2D(x, y)
                    if (filter(get(p))) add(GridCell(p, get(p)))
                }
            }
        }
    }

    /** Counts cells for which [selector] returns `true`. */
    inline fun count(selector: (value: T, row: Int, col: Int) -> Boolean): Int {
        var count = 0
        for (y in 0 until height) {
            val base = y * width
            for (x in 0 until width) {
                if (selector(data[base + x], y, x)) count++
            }
        }
        return count
    }

    /** Returns a new grid containing the values produced by [transform]. */
    fun <R : Any> map2D(transform: (value: T, row: Int, col: Int) -> R): Grid2D<R> =
        Grid2D(width, height) { x, y -> transform(get(x, y), y, x) }

    /** Returns an independent copy of this grid. */
    fun copyOf(): Grid2D<T> = Grid2D(width, height, ::get)

    /** Returns a newline-separated string representation of the grid. */
    override fun toString(): String = buildString {
        for (y in 0 until height) {
            val base = y * width
            for (x in 0 until width) append(data[base + x].toString())
            if (y < height - 1) appendLine()
        }
    }
}

/**
 * Converts this list of equal-width strings into a character grid.
 *
 * An empty list produces a `0 x 0` grid.
 *
 * @throws IllegalArgumentException if the strings have different lengths.
 */
fun List<String>.toGrid(): Grid2D<Char> {
    if (isEmpty()) return Grid2D(0, 0) { _, _ -> '\u0000' }
    val height = size
    val width = first().length
    require(all { it.length == width }) { "All lines must have the same length (expected $width)" }
    return Grid2D(width, height) { x, y -> this[y][x] }
}

/**
 * Converts this string into a grid using [splitter] to transform each character.
 *
 * @throws IllegalArgumentException if the string is empty or its lines have different lengths.
 */
inline fun <reified T : Any> String.toGrid(
    crossinline splitter: (Char) -> T = {
        it as T
    }
): Grid2D<T> {
    val rows = lines()
    require(rows.isNotEmpty()) { "Input string must not be empty" }
    val height = rows.size
    val width = rows.first().length
    require(
        rows.all {
            it.length == width
        }
    ) { "All rows must have the same length (expected $width)" }
    return Grid2D(width, height) { x, y -> splitter(rows[y][x]) }
}

/**
 * Converts this list of equal-width strings into a grid using [splitter] to transform each
 * character.
 *
 * @throws IllegalArgumentException if the list is empty or its strings have different lengths.
 */
inline fun <reified T : Any> List<String>.toGrid(
    crossinline splitter: (Char) -> T = {
        it as T
    }
): Grid2D<T> {
    require(isNotEmpty()) { "Input list must not be empty" }
    val height = size
    val width = first().length
    require(all { it.length == width }) { "All lines must have the same length (expected $width)" }
    return Grid2D(width, height) { x, y -> splitter(this[y][x]) }
}