package dev.zt64.aoc.annotation

/**
 * Solved
 *
 * @property example
 * @property result
 */
@Target(AnnotationTarget.FUNCTION)
annotation class Solved(
    val example: String,
    val result: String
)
