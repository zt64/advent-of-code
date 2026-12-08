package dev.zt64.aoc.annotation

/** Example input and expected result for a puzzle part */
@Repeatable
@Retention(AnnotationRetention.RUNTIME)
@Target(AnnotationTarget.FUNCTION)
annotation class Solved(
    val example: String,
    val result: String
)