package dev.zt64.aoc

import com.github.ajalt.clikt.core.CliktError
import dev.zt64.aoc.solution.Day
import java.io.IOException
import kotlin.io.path.Path
import kotlin.io.path.readText

internal class InputLoader {
    fun example(day: Int): String? {
        return resource(day, "example.txt")
    }

    fun requiredExample(day: Int): String = example(day)
        ?: throw CliktError("Could not find example input for day $day")

    fun expectedExample(day: Int, part: Part): String? {
        return resource(day, "example-part${part.label}.txt")?.let {
            if (it.endsWith("\r\n")) it.dropLast(2) else it.removeSuffix("\n")
        }
    }

    fun real(day: Int): String = resource(day, "input.txt")
        ?: throw CliktError("Could not find input for day $day")

    fun fromFile(path: String): String = try {
        Path(path).readText()
    } catch (e: IOException) {
        throw CliktError("Could not read input file '$path': ${e.message}", e)
    }

    private fun resource(day: Int, filename: String): String? {
        val paddedDay = day.toString().padStart(2, '0')
        val resource = Day::class.java.getResource("/day/$paddedDay/$filename") ?: return null
        return try {
            resource.readText()
        } catch (e: IOException) {
            throw CliktError("Could not read $filename for day $day: ${e.message}", e)
        }
    }
}