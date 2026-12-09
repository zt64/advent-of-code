package dev.zt64.aoc

import dev.zt64.aoc.annotation.Solved
import dev.zt64.aoc.solution.Day
import org.junit.jupiter.api.DynamicTest
import org.junit.jupiter.api.TestFactory
import kotlin.reflect.full.declaredMemberFunctions
import kotlin.reflect.full.findAnnotations
import kotlin.reflect.full.primaryConstructor
import kotlin.test.assertEquals

class TestDays {
    @TestFactory
    fun allDayExamples(): List<DynamicTest> {
        return Day::class.sealedSubclasses
            .sortedBy { it.simpleName }
            .flatMap { dayClass ->
                val constructor = requireNotNull(dayClass.primaryConstructor) {
                    "${dayClass.simpleName} needs a primary constructor"
                }

                (1..2).flatMap { part ->
                    val function = dayClass.declaredMemberFunctions
                        .single { it.name == "part$part" }
                    val examples = function.findAnnotations<Solved>()

                    examples.mapIndexed { index, solved ->
                        DynamicTest.dynamicTest(
                            "${dayClass.simpleName} part $part example ${index + 1}"
                        ) {
                            val day = constructor.call(solved.example.trimIndent())
                            val actual = function.call(day, true)
                            assertEquals(solved.result, actual.toString())
                        }
                    }
                }
            }
    }
}