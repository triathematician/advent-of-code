package aoc.aoc2026

import aoc.AocDay
import aoc.util.CharGrid

class AocDay3 : AocDay(3, 2026) {
    companion object {
        @JvmStatic
        fun main(args: Array<String>) {
            AocDay3().run()
        }
    }

    override val testinput = """
#######
#######
#######
#######
#######
#######
#######
    """.trimIndent().lines()

    override fun calc1(input: List<String>): Int {
        val grid = CharGrid(input)
        var count = 0
        for ((x, y) in grid.allIndices())
            if (grid.get(x, y) == '#')
                for (x2 in x+1..grid.xsize)
                    if (grid.get(x2, y) == '#') {
                        val y2 = y + (x2 - x)
                        if (y2 <= grid.ysize && grid.get(x2, y2) == '#' && grid.get(x, y2) == '#') {
//                            println("Found square: ($x,$y) ($x2,$y) ($x2,$y2) ($x,$y2)")
                            count++
                        }
                    }
        return count
    }

    override fun calc2(input: List<String>): Int {
        val grid = CharGrid(input)
        var count = 0
        for ((x, y) in grid.allIndices())
            if (grid.get(x, y) == '#') {
                for (dx in 1..grid.xsize-x)
                    for (dy in 0..grid.ysize-y) {
                        val (x2, y2) = x + dx to y + dy
                        val (x3, y3) = x - dy to y + dx
                        val (x4, y4) = x2 - dy to y2 + dx
                        if (grid.getOrNull(x2, y2) == '#' && grid.getOrNull(x3, y3) == '#' && grid.getOrNull(x4, y4) == '#') {
//                            println("Found square: ($x,$y) ($x2,$y2) ($x3,$y3) ($x4,$y4), dx=$dx, dy=$dy")
                            count++
                        }
                    }
            }
        return count
    }
}