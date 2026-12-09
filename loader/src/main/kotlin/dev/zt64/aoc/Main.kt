package dev.zt64.aoc

import com.github.ajalt.clikt.core.*
import com.github.ajalt.clikt.parameters.arguments.argument
import com.github.ajalt.clikt.parameters.arguments.check
import com.github.ajalt.clikt.parameters.arguments.optional
import com.github.ajalt.clikt.parameters.options.*
import com.github.ajalt.clikt.parameters.types.choice
import com.github.ajalt.clikt.parameters.types.int
import com.github.ajalt.mordant.rendering.TextColors.*
import com.github.ajalt.mordant.rendering.TextStyles.bold
import com.github.ajalt.mordant.rendering.TextStyles.dim
import dev.zt64.aoc.annotation.Solved
import dev.zt64.aoc.solution.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.Month
import kotlin.reflect.full.declaredMemberFunctions
import kotlin.reflect.full.findAnnotations
import kotlin.time.Duration
import kotlin.time.DurationUnit
import kotlin.time.TimedValue
import kotlin.time.measureTimedValue

private const val YEAR = 2026
private const val WARMED_SAMPLE_COUNT = 11

internal data class DayRegistration(val type: Class<out Day>, val constructor: (String) -> Day)

private val days = mapOf(
    1 to DayRegistration(Day01::class.java, ::Day01),
    2 to DayRegistration(Day02::class.java, ::Day02),
    3 to DayRegistration(Day03::class.java, ::Day03),
    4 to DayRegistration(Day04::class.java, ::Day04),
    5 to DayRegistration(Day05::class.java, ::Day05),
    6 to DayRegistration(Day06::class.java, ::Day06),
    7 to DayRegistration(Day07::class.java, ::Day07),
    8 to DayRegistration(Day08::class.java, ::Day08),
    9 to DayRegistration(Day09::class.java, ::Day09),
    10 to DayRegistration(Day10::class.java, ::Day10),
    11 to DayRegistration(Day11::class.java, ::Day11),
    12 to DayRegistration(Day12::class.java, ::Day12)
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
    private val example by option("--example", help = "Run only annotated examples.").flag()
    private val input by option("--input", help = "Run only the input from this file.")
    private val warmup by option(
        "--warmup",
        help = "Warm up each part before timing it (defaults to 10 iterations when specified)."
    )
        .optionalValue("10")
        .int()
        .default(0)
        .check("must be non-negative") { it >= 0 }
    private val samples by option(
        "--samples",
        help = "Number of timed runs per part (defaults to 11 with warmup, otherwise 1)."
    )
        .int()
        .check("must be positive") { it > 0 }
    private val sampleCount: Int
        get() = samples ?: if (warmup > 0) WARMED_SAMPLE_COUNT else 1

    override fun run() = runBlocking {
        val inputPath = input
        if (example && input != null) {
            throw UsageError("--example and --input cannot be used together")
        }

        val dayNum = resolveDay(dayIndex, LocalDate.now(), days.keys)
        val registration = days.getValue(dayNum)
        val parts = part?.let(::listOf) ?: Part.entries
        val title = bold(green("Advent of Code $YEAR"))
        val dayLabel = bold(yellow("Day $dayNum"))
        terminal.println("$title  ${dim("·")}  $dayLabel  🎄")
        terminal.println()

        if (warmup > 0) {
            terminal.println(dim("Warmup: $warmup iterations per part"))
        }
        if (sampleCount > 1) {
            terminal.println(dim("Timing: median of $sampleCount runs per part"))
        }

        withContext(Dispatchers.IO) {
            when {
                inputPath != null -> {
                    printHeading("Input")
                    runDay(
                        InputLoader.fromFile(inputPath),
                        registration.constructor,
                        parts
                    ) { part, newDay ->
                        runPart(part, newDay, prefix = partTreePrefix(part, parts))
                    }
                }

                example -> {
                    if (parts.none { registration.example(it).isNotEmpty() }) {
                        throw CliktError(
                            "No annotated example found for the selected part(s) of day $dayNum"
                        )
                    }
                    printHeading("Example Input")
                    runExamples(registration, parts)
                }

                else -> {
                    if (parts.any { registration.example(it).isNotEmpty() }) {
                        printHeading("Example Input")
                        runExamples(registration, parts)
                        terminal.println()
                    }
                    printHeading("Real Input")
                    runDay(
                        InputLoader.real(dayNum),
                        registration.constructor,
                        parts
                    ) { part, newDay ->
                        runPart(part, newDay, prefix = partTreePrefix(part, parts))
                    }
                }
            }
        }
    }

    private fun partTreePrefix(part: Part, parts: List<Part>): String {
        return if (parts.last() == part) "└─ " else "├─ "
    }

    private fun printHeading(label: String) {
        terminal.println("${cyan("◆")} ${bold(label)}")
    }

    private fun runExamples(registration: DayRegistration, parts: List<Part>) {
        parts.forEachIndexed { partIndex, part ->
            val annotations = registration.example(part)
            val isLastPart = partIndex == parts.lastIndex
            terminal.println("${if (isLastPart) "└─" else "├─"} ${bold("Part ${part.label}")}")
            val exampleIndent = if (isLastPart) "   " else "│  "
            if (annotations.isEmpty()) {
                terminal.println("$exampleIndent└─ ${dim("no annotated examples")}")
            } else {
                annotations.forEachIndexed { index, annotation ->
                    val input = annotation.example.trimIndent()
                    val isLastExample = index == annotations.lastIndex
                    runPart(
                        part,
                        { registration.constructor(input) },
                        annotation.result,
                        "Example ${index + 1}",
                        "$exampleIndent${if (isLastExample) "└─" else "├─"} "
                    )
                }
            }
        }
    }

    private fun runPart(
        part: Part,
        newDay: () -> Day,
        expected: String? = null,
        label: String = "Part ${part.label}",
        prefix: String = "  "
    ) {
        val (value, duration) = try {
            measureWithWarmup(warmup, sampleCount, newDay) { day ->
                when (part) {
                    Part.ONE -> day.part1(expected != null)
                    Part.TWO -> day.part2(expected != null)
                }
            }
        } catch (_: NotImplementedError) {
            terminal.println("$prefix${bold(label)}  ${dim("not implemented")}")
            return
        }
        val formattedDuration = duration.formatNicely()

        terminal.print(
            "$prefix${bold(label)}  ${dim(formattedDuration.padStart(6))}" +
                    "  ${dim("→")}  ${blue(value.toString())}"
        )

        if (expected != null) {
            if (value.toString() == expected) {
                terminal.println("  ${green("✓")}")
            } else {
                terminal.println("  ${red("✗")} ${red("Expected: $expected")}")
            }
        } else {
            terminal.println()
        }
    }

    private fun Duration.formatNicely(): String = when {
        inWholeSeconds > 0 -> toString(DurationUnit.SECONDS, 2)
        inWholeMilliseconds > 0 -> toString(DurationUnit.MILLISECONDS, 2)
        inWholeMicroseconds > 0 -> toString(DurationUnit.MICROSECONDS, 2)
        else -> toString(DurationUnit.NANOSECONDS, 0)
    }
}

internal fun DayRegistration.example(part: Part): List<Solved> {
    return type.kotlin.declaredMemberFunctions.single { it.name == "part${part.label}" }
        .findAnnotations<Solved>()
}

internal fun runDay(
    input: String,
    constructor: (String) -> Day,
    parts: List<Part>,
    runPart: (Part, () -> Day) -> Unit
) {
    parts.forEach { part -> runPart(part) { constructor(input) } }
}

internal fun <T, R> measureWithWarmup(
    iterations: Int,
    samples: Int,
    newInstance: () -> T,
    run: (T) -> R
): TimedValue<R> {
    require(iterations >= 0)
    require(samples > 0)
    repeat(iterations) {
        val instance = newInstance()
        val _ = measureTimedValue { run(instance) }
    }

    val measurements = List(samples) {
        val instance = newInstance()
        measureTimedValue { run(instance) }
    }

    return TimedValue(measurements.first().value, medianDuration(measurements.map { it.duration }))
}

internal fun medianDuration(durations: List<Duration>): Duration {
    require(durations.isNotEmpty())
    val sorted = durations.sorted()
    val middle = sorted.size / 2
    return if (sorted.size % 2 == 0) {
        sorted[middle - 1] + (sorted[middle] - sorted[middle - 1]) / 2
    } else {
        sorted[middle]
    }
}

internal fun resolveDay(day: Int?, today: LocalDate, registeredDays: Set<Int>): Int {
    if (day != null) return day
    if (today.month == Month.DECEMBER && today.dayOfMonth in registeredDays) return today.dayOfMonth
    throw UsageError("Specify a day; today's date does not match an available December day")
}

fun main(args: Array<String>) = Loader().main(args)