package aoc.aoc2026

import aoc.AocDay
import kotlin.math.sqrt

class AocDay8: AocDay(8, 2026) {
    companion object { @JvmStatic fun main(args: Array<String>) { AocDay8().run() } }

    override val testinput = """
        Seed: abcde
        Password start: 60
        Password length: 8
    """.trimIndent().lines()

    override fun calc1(input: List<String>): String {
        val seed = input[0].substringAfter("Seed: ")
        val start = input[1].substringAfter("Password start: ").toInt()
        val length = input[2].substringAfter("Password length: ").toInt()
        var extended = seed
        var i = 1
        while (extended.length < start + length) {
            extended += extended.drop(i-1).take(i).reversed()
            i++
        }
        return extended.substring(start - 1, start + length - 1)
    }

    override fun calc2(input: List<String>): String {
        val seed = input[0].substringAfter("Seed: ")
        val start = input[1].substringAfter("Password start: ").toInt()
        val length = input[2].substringAfter("Password length: ").toInt()
        return findRecursive(seed, 100000000000000L + start, length)
    }

    private fun findRecursive(seed: String, start: Long, length: Int) =
        (0 until length).map { findRecursiveChar(seed, start + it) }.joinToString("")

    // find a single character using a recursive formula
    private fun findRecursiveChar(seed: String, i: Long): Char {
        if (i <= seed.length) return seed[i.toInt() - 1]
        val gen = gen(seed, i)
        val genIndex = i - seed.length - 1 - (gen * (gen - 1) / 2)
        val revGenIndex = gen - genIndex
        return findRecursiveChar(seed, gen + revGenIndex - 1)
    }

    private fun gen(seed: String, i: Long) =
        (sqrt((1 + 8 * (i - 1 - seed.length)).toDouble()) + 1).toLong() / 2

}