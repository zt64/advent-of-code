package dev.zt64.aoc

import com.github.ajalt.clikt.core.CliktCommand
import com.github.ajalt.clikt.core.UsageError
import com.github.ajalt.clikt.core.main
import com.github.ajalt.clikt.parameters.arguments.argument
import com.github.ajalt.clikt.parameters.arguments.check
import com.github.ajalt.clikt.parameters.arguments.optional
import com.github.ajalt.clikt.parameters.options.flag
import com.github.ajalt.clikt.parameters.options.option
import com.github.ajalt.clikt.parameters.types.choice
import com.github.ajalt.clikt.parameters.types.int
import dev.zt64.aoc.solution.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.Month
import kotlin.time.Duration
import kotlin.time.DurationUnit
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

internal enum class Part(val label: String) {
    ONE("1"),
    TWO("2")
}

internal class Loader : CliktCommand() {
    private val dayIndex by argument("day")
        .int()
        .optional()
        .check("must be one of: ${days.keys.sorted().joinToString()}") { it in days }
    private val part by option("--part", help = "Run only part 1 or 2.").choice(
        "1" to Part.ONE,
        "2" to Part.TWO
    )
    private val example by option("--example", help = "Run only the bundled example input.").flag()
    private val input by option("--input", help = "Run only the input from this file.")

    override fun run() = runBlocking {
        val inputPath = input
        if (example && inputPath != null) {
            throw UsageError("--example and --input cannot be used together")
        }
        val day = resolveDay(dayIndex, LocalDate.now(), days.keys)
        val dayConstructor = days.getValue(day)
        val parts = part?.let(::listOf) ?: Part.entries
        val inputLoader = InputLoader()

        println("\n🎄 AOC $YEAR Day ${day.toString().padStart(2, '0')} 🎄")
        println("═".repeat(30))
        println()

        withContext(Dispatchers.IO) {
            when {
                inputPath != null -> {
                    println("Input:")
                    runDay(inputLoader.fromFile(inputPath), dayConstructor, parts, ::runPart)
                }
                example -> {
                    println("Example Input:")
                    runDay(inputLoader.requiredExample(day), dayConstructor, parts, ::runPart)
                }
                else -> {
                    inputLoader.example(day)?.let { exampleInput ->
                        println("Example Input:")
                        runDay(exampleInput, dayConstructor, parts, ::runPart)
                        println()
                    }
                    println("Real Input:")
                    runDay(inputLoader.real(day), dayConstructor, parts, ::runPart)
                }
            }
        }
    }

    private fun runPart(part: Part, day: Day) {
        val (result, duration) = try {
            measureTimedValue {
                when (part) {
                    Part.ONE -> day.part1()
                    Part.TWO -> day.part2()
                }
            }
        } catch (_: NotImplementedError) {
            println("* Part ${part.label}: not implemented")
            return
        }
        val formattedDuration = duration.formatNicely()

        println("* Part ${part.label} (${formattedDuration.padStart(6)}): $result")
    }

    private fun Duration.formatNicely(): String = when {
        inWholeSeconds > 0 -> toString(DurationUnit.SECONDS, 2)
        inWholeMilliseconds > 0 -> toString(DurationUnit.MILLISECONDS, 2)
        inWholeMicroseconds > 0 -> toString(DurationUnit.MICROSECONDS, 2)
        else -> toString(DurationUnit.NANOSECONDS, 0)
    }
}

internal fun runDay(
    input: String,
    constructor: (String) -> Day,
    parts: List<Part>,
    runPart: (Part, Day) -> Unit
) {
    parts.forEach { part -> runPart(part, constructor(input)) }
}

internal fun resolveDay(day: Int?, today: LocalDate, registeredDays: Set<Int>): Int {
    if (day != null) return day
    if (today.month == Month.DECEMBER && today.dayOfMonth in registeredDays) return today.dayOfMonth
    throw UsageError("Specify a day; today's date does not match an available December day")
}

fun main(args: Array<String>) = Loader().main(args)