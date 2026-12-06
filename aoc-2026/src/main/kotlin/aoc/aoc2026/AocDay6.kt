package aoc.aoc2026

import aoc.AocDay
import aoc.util.Coord
import aoc.util.minus
import aoc.util.plus

class AocDay6: AocDay(6, 2026) {
    companion object { @JvmStatic fun main(args: Array<String>) { AocDay6().run() } }

    override val testinput = """
        7-8
        6-9,8
        1-4,6
        5-7,6,2
        9-2,4
        3-1
        8-3
    """.trimIndent().lines()

    override fun calc1(input: List<String>): String {
        val connex = mutableMapOf<String, MutableList<String>>()
        for (line in input) {
            val first = line.substringBefore('-')
            val second = line.substringAfter('-').split(",")
            connex.getOrPut(first) { mutableListOf() }.addAll(second)
            second.forEach { connex.getOrPut(it) { mutableListOf() }.add(first) }
        }
        val counts = connex.mapValues { (_, v) -> v.size }
        val corners = counts.filter { it.value == 2 }.keys
//        val edges = counts.filter { it.value == 3 }.keys
//        val rest = counts.filter { it.value == 4 }.keys
        val visited = corners.toMutableList()
        var frontier = corners.toList()
        while (frontier.isNotEmpty()) {
            val next = frontier.map { connex[it] ?: emptyList() }.flatten().distinct().filter { it !in visited }
            if (next.size == 1)
                return next.first()
            visited.addAll(next)
            frontier = next
        }
        return "ERROR"
    }
    override fun calc2(input: List<String>): String {
        val connex = mutableMapOf<String, MutableList<String>>()
        for (line in input) {
            val first = line.substringBefore('-')
            val second = line.substringAfter('-').split(",")
            connex.getOrPut(first) { mutableListOf() }.addAll(second)
            second.forEach { connex.getOrPut(it) { mutableListOf() }.add(first) }
        }
        val counts = connex.mapValues { (_, v) -> v.size }
        val firstcorner = counts.keys.first { counts[it] == 2 }
        val gridsize = Math.sqrt(counts.size.toDouble()).toInt()
        val pos = mutableMapOf(
            firstcorner to Coord(0, 0),
            connex[firstcorner]!!.first() to Coord(1, 0),
            connex[firstcorner]!!.last() to Coord(0, 1)
        )
        val visited = pos.keys.toMutableSet()
        var frontier = connex[firstcorner]!!.toList()
        while (frontier.isNotEmpty()) {
            // create list of items between elements of the frontier
            val next = (1 until frontier.size).map {
                val x = connex[frontier[it - 1]]!!.intersect(connex[frontier[it]]!!).filter { it !in visited }
                if (x.size != 1) throw Exception("Expected exactly one common neighbor between ${frontier[it - 1]} and ${frontier[it]}, but got $x")
                x.first()
            }
            val before = connex[frontier.first()]!!.filter { it !in visited && it !in next }
            val after = connex[frontier.last()]!!.filter { it !in visited && it !in next }
            // assign coordinates to the new frontier
            for (i in next.indices) {
                pos[next[i]] = pos[frontier[i]]!! + Coord(1, 0)
            }
            if (before.isNotEmpty())
                pos[before.first()] = pos[frontier.first()]!! + Coord(0, 1)
            if (after.isNotEmpty())
                pos[after.first()] = pos[frontier.last()]!! + Coord(1, 0)
            frontier = before + next + after
            visited.addAll(frontier)
        }
        val pos1 = pos["1"]!!
        val pos2 = pos["2"]!!
        val pos3 = pos["3"]!!
        val posx = pos["2026"] ?: pos["6"]!!
        val d12 = pos2 - pos1
        val d13 = pos3 - pos1
        val d1x = posx - pos1
        println("pos1=$pos1 pos2=$pos2 pos3=$pos3 posx=$posx d12=$d12 d13=$d13 d1x=$d1x")
        fun coordmap(c: Coord): Coord {
            // x stays the same, flip y
            return Coord(c.first + 19, -c.second + 65)
        }
        println("cm(pos1)=${coordmap(pos1)} cm(pos2)=${coordmap(pos2)} cm(pos3)=${coordmap(pos3)} cm(posx)=${coordmap(posx)}")
        return coordmap(pos["2026"] ?: pos["6"]!!).toString()
    }
}