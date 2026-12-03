package dev.zt64.aoc.solution

class Day02(input: String) : Day(input) {
    private val program = input.toCharArray()
    private val waypoints = "roygbv"
    private val idealOrder = "rvbgyo"

    private fun CharArray.calcDist(): Int {
        var i = 0
        val size = waypoints.length

        return sumOf { c ->
            val index = waypoints.indexOf(c)
            val dist = (index - i - 1 + size) % size + 1
            i = index
            dist
        }
    }

    override fun part1() = program.calcDist()

    override fun part2(): Any {
        return program
            .sortedBy { idealOrder.indexOf(it) }
            .toCharArray()
            .calcDist()
    }
}