package aoc.aoc2026

import aoc.AocDay
import aoc.util.eachCount

class AocDay1 : AocDay(1, 2026) {
    companion object {
        @JvmStatic
        fun main(args: Array<String>) {
            AocDay1().run()
        }
    }

    override val testinput = """
        57
        57
        55
        57
        76
        78
        57
        45
        43
        78
        43
        76
        43
        78
        57
        45
        57
        76
        43
        43
        76
    """.trimIndent().lines()

    override fun calc1(input: List<String>) =
        input.map { it.toInt() }.eachCount().entries
            .sortedByDescending { it.value }.take(3)
            .map { it.key }
            .also { println("Top 3: $it") }
            .reduce { a, b -> a * b }

    override fun calc2(input: List<String>) =
        input.map { it.toInt() }.eachCount().entries
            .sortedBy { it.value }.take(3)
            .map { it.key }
            .also { println("Bottom 3: $it") }
            .reduce { a, b -> a * b }
}