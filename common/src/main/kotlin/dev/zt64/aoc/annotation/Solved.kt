package dev.zt64.aoc.annotation

/** Example input and expected result for a puzzle part */
@Target(AnnotationTarget.FUNCTION)
@Retention(AnnotationRetention.RUNTIME)
@Repeatable
annotation class Solved(
    val example: String,
    val result: String
)
