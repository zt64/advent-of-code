package dev.zt64.aoc.util

typealias Grid<T> = Array<Array<T>>

class Grid2D<T : Any> constructor(
    val width: Int,
    val height: Int,
    private val initCell: (x: Int, y: Int) -> T
) : Iterable<T> {
    @PublishedApi
    internal val data: MutableList<T> =
        MutableList(width * height) { idx ->
            val x = idx % width
            val y = idx / width
            initCell(x, y)
        }

    constructor(width: Int, height: Int, init: () -> T) : this(width, height, { _, _ -> init() })

    private fun idx(x: Int, y: Int): Int = y * width + x

    operator fun get(x: Int, y: Int): T = data[idx(x, y)]

    operator fun get(point: Point2D): T = get(point.x, point.y)

    operator fun set(x: Int, y: Int, value: T) {
        data[idx(x, y)] = value
    }

    operator fun set(point: Point2D, value: T) = set(point.x, point.y, value)

    fun contains(x: Int, y: Int): Boolean = x in 0 until width && y in 0 until height

    fun getOrNull(x: Int, y: Int): T? = if (contains(x, y)) data[idx(x, y)] else null

    fun getOrNull(point: Point2D): T? = getOrNull(point.x, point.y)

    fun getOrNull(x: Int, y: Int, direction: Direction): T? {
        val (dy, dx) = direction
        return getOrNull(x + dx, y + dy)
    }

    operator fun contains(point: Point2D): Boolean = contains(point.x, point.y)

    operator fun contains(pair: Pair<Int, Int>): Boolean = contains(pair.first, pair.second)

    fun row(y: Int): List<T> {
        require(y in 0 until height) { "Row index out of bounds: $y" }
        val start = y * width
        return data.subList(start, start + width)
    }

    fun column(x: Int): List<T> {
        require(x in 0 until width) { "Column index out of bounds: $x" }
        return List(height) { y -> data[y * width + x] }
    }

    val rows: Sequence<List<T>>
        get() =
            sequence {
                for (y in 0 until height) {
                    val start = y * width
                    yield(data.subList(start, start + width))
                }
            }

    val columns: Sequence<List<T>>
        get() =
            sequence {
                for (x in 0 until width) {
                    yield(List(height) { y -> data[y * width + x] })
                }
            }

    override fun iterator(): Iterator<T> = data.iterator()

    inline fun forEach(action: (value: T, row: Int, col: Int) -> Unit) {
        for (y in 0 until height) {
            val base = y * width
            for (x in 0 until width) action(data[base + x], y, x)
        }
    }

    inline fun sumOf(selector: (value: T, row: Int, col: Int) -> Int): Int {
        var sum = 0
        for (y in 0 until height) {
            val base = y * width
            for (x in 0 until width) sum += selector(data[base + x], y, x)
        }
        return sum
    }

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

    fun <R : Any> map2D(transform: (value: T, row: Int, col: Int) -> R): Grid2D<R> =
        Grid2D(width, height) { x, y -> transform(get(x, y), y, x) }

    fun copyOf(): Grid2D<T> = Grid2D(width, height, ::get)

    override fun toString(): String = buildString {
        for (y in 0 until height) {
            val base = y * width
            for (x in 0 until width) append(data[base + x].toString())
            if (y < height - 1) appendLine()
        }
    }
}

fun List<String>.toGrid(): Grid2D<Char> {
    if (isEmpty()) return Grid2D(0, 0) { _, _ -> '\u0000' }
    val height = size
    val width = first().length
    require(all { it.length == width }) { "All lines must have the same length (expected $width)" }
    return Grid2D(width, height) { x, y -> this[y][x] }
}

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