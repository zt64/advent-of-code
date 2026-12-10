package dev.zt64.aoc.util

operator fun Pair<Int, Int>.plus(other: Pair<Int, Int>): Pair<Int, Int> =
    first + other.first to second + other.second

operator fun Pair<Int, Int>.minus(other: Pair<Int, Int>): Pair<Int, Int> =
    first - other.first to second - other.second

operator fun Pair<Int, Int>.times(other: Pair<Int, Int>): Pair<Int, Int> =
    first * other.first to second * other.second

operator fun Pair<Int, Int>.div(other: Pair<Int, Int>): Pair<Int, Int> =
    first / other.first to second / other.second

@JvmName("plusFloatPairs")
operator fun Pair<Float, Float>.plus(other: Pair<Float, Float>): Pair<Float, Float> =
    first + other.first to second + other.second

@JvmName("minusFloatPairs")
operator fun Pair<Float, Float>.minus(other: Pair<Float, Float>): Pair<Float, Float> =
    first - other.first to second - other.second

@JvmName("timesFloatPairs")
operator fun Pair<Float, Float>.times(other: Pair<Float, Float>): Pair<Float, Float> =
    first * other.first to second * other.second

@JvmName("divFloatPairs")
operator fun Pair<Float, Float>.div(other: Pair<Float, Float>): Pair<Float, Float> =
    first / other.first to second / other.second

operator fun Pair<Float, Float>.div(scalar: Float): Pair<Float, Float> =
    first / scalar to second / scalar

@JvmName("plusDoublePairs")
operator fun Pair<Double, Double>.plus(other: Pair<Double, Double>): Pair<Double, Double> =
    first + other.first to second + other.second

operator fun Pair<Double, Double>.div(scalar: Double): Pair<Double, Double> =
    first / scalar to second / scalar