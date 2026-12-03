package aoc.aoc2026

import aoc.AocDay
import aoc.util.second

class AocDay2: AocDay(2, 2026) {
    companion object { @JvmStatic fun main(args: Array<String>) { AocDay2().run() } }

    override val testinput = """
        obbvb
        rybryb
    """.trimIndent().lines()

    override fun calc1(input: List<String>): Int {
        val seq = "roygbvroygbv"
        val program = input.first()
        var last = 'r'
        var count = 0
        for (c in program) {
            val p0 = seq.indexOf(last)
            val p1 = seq.indexOf(c, p0 + 1)
            count += p1 - p0
            last = c
        }
        return count
    }

    override fun calc2(input: List<String>): Int {
        val program = if (input.size == 2) input.second() else input.first()
        val rr = program.count { it == 'r' }
        val vv = program.count { it == 'v' }
        val bb = program.count { it == 'b' }
        val gg = program.count { it == 'g' }
        val yy = program.count { it == 'y' }
        val oo = program.count { it == 'o' }
        val sub = listOf(rr, vv, bb, gg, yy, oo).indexOfLast { it > 0 }
        return (rr + vv + bb + yy + gg + oo) * 6 - sub
    }
}