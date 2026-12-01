package dev.zt64.aoc

import com.github.ajalt.clikt.core.CliktCommand
import com.github.ajalt.clikt.core.main
import com.github.ajalt.clikt.parameters.arguments.argument
import com.github.ajalt.clikt.parameters.arguments.check
import com.github.ajalt.clikt.parameters.arguments.transformAll
import com.github.ajalt.clikt.parameters.options.option
import com.github.ajalt.clikt.parameters.types.int
import dev.zt64.aoc.solution.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import java.time.LocalDate
import kotlin.io.path.Path
import kotlin.io.path.readText
import kotlin.time.Duration
import kotlin.time.measureTimedValue

private const val YEAR = 2026

private val days: Map<Int, (String) -> Day> = mapOf(
    1 to ::Day01,
    2 to ::Day02,
    3 to ::Day03,
    4 to ::Day04,
    5 to ::Day05,
    6 to ::Day06,
    7 to ::Day07,
    8 to ::Day08,
    9 to ::Day09,
    10 to ::Day10,
    11 to ::Day11,
    12 to ::Day12
)

private enum class Part(val label: String) {
    ONE("1"),
    TWO("2")
}

private class Loader : CliktCommand() {
    private val dayIndex by argument("day")
        .int()
        .transformAll(required = false) { values ->
            values.firstOrNull() ?: LocalDate.now().dayOfMonth
        }.check("must be one of: ${days.keys.sorted().joinToString()}") { it in days }
    private val input by option()

    override fun run() = runBlocking {
        val dayConstructor = days.getValue(dayIndex)
        val paddedDay = dayIndex.toString().padStart(2, '0')

        println("\n🎄 AOC $YEAR Day ${dayIndex.toString().padStart(2, '0')} 🎄")
        println("═".repeat(30))
        println()

        withContext(Dispatchers.IO) {
            loadInput(paddedDay, "example.txt")?.let { exampleInput ->
                println("Example Input:")
                runDay(dayConstructor(exampleInput))
                println()
            }

            println("Real Input:")
            val realInput =
                input?.let { Path(it).readText() }
                    ?: loadInput(paddedDay, "input.txt")
                    ?: error("Could not find input file for day $paddedDay")

            runDay(dayConstructor(realInput))
        }
    }

    private fun loadInput(paddedDay: String, filename: String): String? {
        return Day::class.java.getResource("/day/$paddedDay/$filename")?.readText()
    }

    private fun runDay(day: Day) {
        runPart(Part.ONE, day::part1)
        runPart(Part.TWO, day::part2)
    }

    private fun runPart(part: Part, solve: () -> Any) {
        val (result, duration) = measureTimedValue(solve)
        val formattedDuration = duration.formatNicely()
        println("* Part ${part.label} (${formattedDuration.padStart(6)}): $result")
    }

    private fun Duration.formatNicely(): String = when {
        inWholeSeconds > 0 -> "%.2fs".format(inWholeMilliseconds / 1000.0)
        else -> "%.2fms".format(inWholeNanoseconds / 1_000_000.0)
    }
}

fun main(args: Array<String>) = Loader().main(args)