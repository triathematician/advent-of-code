package aoc.aoc2026

import aoc.AocDay
import aoc.util.CharGrid
import aoc.util.Coord
import aoc.util.plus
import aoc.util.second
import aoc.util.x
import aoc.util.y

fun <X> MutableSet<X>.removeAll(vararg xx: X) = removeAll(setOf(*xx))

class AocDay9: AocDay(9, 2026) {
    companion object { @JvmStatic fun main(args: Array<String>) { AocDay9().run() } }

    val testinputa = """
        ...#..
        ......
        F...F.
        L..7..
        ......
        ...#..
    """.trimIndent().lines()

    val testinputb = """
        F-7
        |#|
        L-J
    """.trimIndent().lines()

    override val testinput = """
        ..........
        .|.F..|...
        ..|....-..
        ...L.F-..J
        L...#...-.
        .....-...|
        ..7#L..|..
        |.........
        ..||..-.-.
        ..........
    """.trimIndent().lines()

    class PosInGrid(val grid: CharGrid, val pos: Coord) {
        fun at() = grid.at(pos)
        fun above() = Coord(pos.x, pos.y-1)
        fun atabove() = grid.getOrNull(pos.x, pos.y-1)
        fun below() = Coord(pos.x, pos.y+1)
        fun atbelow() = grid.getOrNull(pos.x, pos.y+1)
        fun left() = Coord(pos.x-1, pos.y)
        fun atleft() = grid.getOrNull(pos.x-1, pos.y)
        fun right() = Coord(pos.x+1, pos.y)
        fun atright() = grid.getOrNull(pos.x+1, pos.y)
        fun deduce(): Char? {
            val opt = deduceOptions()
            return if (opt.size == 1) opt.first() else null
        }
        fun neighbors() = when (at()) {
            'F' -> setOf(right(), below())
            '7' -> setOf(left(), below())
            'L' -> setOf(right(), above())
            'J' -> setOf(left(), above())
            '-' -> setOf(left(), right())
            '|' -> setOf(above(), below())
            else -> null
        }
        fun deduceOptions(): Set<Char> {
            val options = "FLJ7|-".toList().toMutableSet()
            if (atabove() in setOf('F','7','|'))
                options.removeAll('F','7','-')
            else if (atabove() in setOf(null, '#', '-', 'L', 'J'))
                options.removeAll('L','J','|')
            if (atbelow() in setOf('L','J','|'))
                options.removeAll('L','J','-')
            else if (atbelow() in setOf(null, 'F','7','-','#'))
                options.removeAll('F','7','|')
            if (atleft() in setOf('F','L','-'))
                options.removeAll('F','L','|')
            else if (atleft() in setOf(null, '7','J','|','#'))
                options.removeAll('7','J','-')
            if (atright() in setOf('7','J','-'))
                options.removeAll('7','J','|')
            else if (atright() in setOf(null, 'F','L','|','#'))
                options.removeAll('F','L','-')
            return options
        }
    }

    fun CharGrid.count() = allIndices().count {
        at(it) != '.'
    }

    fun CharGrid.printTime(): Long = allIndices().sumOf { printTime(PosInGrid(this, it)) }
    fun printTime(p: PosInGrid): Long {
        val baseTime = when (p.at()) {
            '|' -> 2
            '-' -> 3
            'F' -> 5
            '7' -> 7
            'L' -> 11
            'J' -> 13
            else -> 0
        }
        val posFactor = 1 + p.pos.y + 1000L * p.pos.x
        return baseTime * posFactor
    }

    fun CharGrid.findDoubles() {
        var count = 0
        var newCount = count()
        while (count != newCount) {
            val unknown = allIndices()
                .filter { at(it) == '.' }.toList()
            unknown.forEach {
                val char = PosInGrid(this, it).deduce()
                if (char != null)
                    put(it, char)
            }
            count = newCount
            newCount = count()
        }
    }

    /** Check if there's a smaller illegal loop from given starting location. */
    fun CharGrid.illegalLoop(start: Coord): Boolean {
        val loop = mutableSetOf(start)
        var pos = PosInGrid(this, start)
        while (!loop.containsAll(pos.neighbors()!!)) {
            val next = pos.neighbors()!!.first { it !in loop }
            if (at(next) == '.')
                return false
            loop.add(next)
            pos = PosInGrid(this, next)
        }
        return loop.size < xsize * ysize - allIndices().count { at(it) == '#' }
    }

    fun CharGrid.augmentSingleLoop() {
        val unknown = allIndices()
            .filter { at(it) == '.' }.toList()
        unknown.forEach {
            val pos = PosInGrid(this, it)
            val opt = pos.deduceOptions()
            if (opt.size == 2) {
                // try a single character, if that forces a small loop then stop
                val grid1 = copy()
                grid1.put(it, opt.first())
                grid1.findDoubles()
                if (grid1.illegalLoop(it))
                    put(it, opt.second())

                val grid2 = copy()
                grid2.put(it, opt.second())
                grid2.findDoubles()
                if (grid2.illegalLoop(it))
                    put(it, opt.first())
            }
        }
    }

    override fun calc1(input: List<String>): Long {
//        println(CharGrid(testinputb).printTime())
        val grid = CharGrid(input)
        grid.findDoubles()
//        grid.print()
        return grid.printTime()
    }
    override fun calc2(input: List<String>): Long {
        println("---")
//        println(CharGrid(testinputb).printTime())
        val grid = CharGrid(input)
        var count = 0
        var newcount = grid.count()
        while (grid.ch.any { '.' in it } && count != newcount) {
            grid.findDoubles()
            grid.augmentSingleLoop()
            count = newcount
            newcount = grid.count()
        }
        val rem = grid.allIndices().count { grid.at(it) == '.' }
        println("Final Count: $newcount, Remaining: $rem")
//        grid.print()
        return grid.printTime()
    }
}