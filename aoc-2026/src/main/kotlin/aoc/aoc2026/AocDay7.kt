package aoc.aoc2026

import aoc.AocDay
import aoc.util.ANSI_BLUE
import aoc.util.ANSI_RESET
import aoc.util.Coord
import aoc.util.div
import aoc.util.minus
import aoc.util.plus
import aoc.util.times
import aoc.util.x
import aoc.util.y

class AocDay7: AocDay(7, 2026) {
    companion object { @JvmStatic fun main(args: Array<String>) { AocDay7().run() } }

    override val testinput = """
        A is at 10606,13707
        B is +17,-161 from A
        C is -91,+60 from D
        E is at 10379,13888
        G is +0,-0 from H
        SHOVEL is between F and C
        F is at 9960,13817
        D is between E and B
    """.trimIndent().lines()

    enum class InstructionType { AT, FROM, BETWEEN }
    class Instruction(note: String) {
        val node: String
        val type: InstructionType
        val pos: Coord?
        val other1: String?
        val other2: String?

        init {
            val parts = note.split(" ")
            node = parts[0]
            when {
                parts[2] == "at" -> {
                    type = InstructionType.AT
                    pos = Coord(parts[3].substringBefore(',').toInt(), parts[3].substringAfter(',').toInt())
                    other1 = null
                    other2 = null
                }
                parts[3] == "from" -> {
                    type = InstructionType.FROM
                    pos = Coord(parts[2].substringBefore(',').toInt(), parts[2].substringAfter(',').toInt())
                    other1 = parts[4]
                    other2 = null
                }
                parts[2] == "between" -> {
                    type = InstructionType.BETWEEN
                    pos = null
                    other1 = parts[3]
                    other2 = parts[5]
                }
                else -> throw IllegalArgumentException("Unknown instruction: $note")}
            }

        operator fun contains(x: String) = x == node || x == other1 || x == other2
        fun nodes() = listOfNotNull(node, other1, other2)
        fun adj(x: String) = when (x) {
            node -> listOfNotNull(other1, other2)
            other1 -> listOfNotNull(node, other2)
            other2 -> listOfNotNull(node, other1)
            else -> emptyList()
        }
        fun pair(other: Instruction) =
            type == InstructionType.BETWEEN && other.type == InstructionType.BETWEEN &&
                    nodes().intersect(other.nodes().toSet()).size == 2
    }

    override fun calc1(input: List<String>): String {
        val instrux = input.map { Instruction(it) }
        val positions = mutableMapOf<String, Coord>()
        instrux.filter { it.type == InstructionType.AT }.forEach { positions[it.node] = it.pos!! }
        return find("SHOVEL", instrux, positions).toString()
    }

    private fun computable(ins: Instruction, instrux: List<Instruction>, positions: Map<String, Coord>): Boolean {
        if (instrux.any { positions.keys.intersect(it.nodes().toSet()).size == 2 && it.pair(ins) })
            return true
        return when (ins.type) {
            InstructionType.AT -> false
            InstructionType.FROM -> ins.other1 in positions || ins.node in positions
            InstructionType.BETWEEN -> listOf(ins.node, ins.other1!!, ins.other2!!).intersect(positions.keys).size == 2
        }
    }

    private fun find(node: String, instrux: List<Instruction>, positions: MutableMap<String, Coord>): Coord {
        var size = positions.size
        while (node !in positions) {
            instrux
                .filter { computable(it, instrux, positions) }
                .forEach {
                    if (it.type == InstructionType.FROM) {
                        if (it.node in positions)
                            positions[it.other1!!] = positions[it.node]!! + it.pos!!
                        else
                            positions[it.node] = positions[it.other1!!]!! - it.pos!!
                    } else if (it.type == InstructionType.BETWEEN && positions.keys.intersect(it.nodes().toSet()).size == 2) {
                        if (it.node !in positions)
                            positions[it.node] = (positions[it.other1!!]!! + positions[it.other2!!]!!) / 2
                        else if (it.other1!! !in positions)
                            positions[it.other1] = (positions[it.node]!! * 2) - positions[it.other2!!]!!
                        else
                            positions[it.other2!!] = (positions[it.node]!! * 2) - positions[it.other1]!!
                    } else if (it.type == InstructionType.BETWEEN) {
                        val pair = instrux.first { it.pair(it) }
                        if (setOf(it.other1, it.other2) == setOf(pair.other1, pair.other2)) {
                            positions[it.node] = positions[pair.node] ?: throw IllegalStateException("Unexpected pair for $node")
                        } else if (setOf(it.node, it.other2) == setOf(pair.node, pair.other2)) {
                            positions[it.other1!!] = positions[pair.other1!!] ?: throw IllegalStateException("Unexpected pair for $node")
                        } else if (setOf(it.node, it.other1) == setOf(pair.node, pair.other1)) {
                            positions[it.other2!!] = positions[pair.other2!!] ?: throw IllegalStateException("Unexpected pair for $node")
                        } else {
                            throw IllegalStateException("Unexpected pair for $node")
                        }
                    } else {
                        throw IllegalArgumentException("Unexpected instruction type ${it.type} for node ${it.node}")
                    }
                }
            if (positions.size == size) {
                val remaining = instrux.filter { it.node !in positions }
                println("Could not compute position for $node, ${remaining.size} remaining nodes: ${remaining.map { it.node }}")
                println("Types: " + remaining.groupingBy { it.type }.eachCount())
                println("Examples:")
                instrux
                    .filter { !positions.keys.containsAll(it.nodes()) }
                    .forEach {
                        if (it.node in positions)
                            print("[$ANSI_BLUE${it.node}$ANSI_RESET] : ")
                        else
                            print("[${it.node}] : ")
                        print(it.type)
                        if (it.other1 in positions)
                            print(" [$ANSI_BLUE${it.other1}$ANSI_RESET]")
                        else
                            print(" [${it.other1}]")
                        if (it.other2 in positions)
                            print(" and [$ANSI_BLUE${it.other2}$ANSI_RESET]")
                        else if (it.other2 != null)
                            print(" and [${it.other2}]")
                        println()
                    }
                throw IllegalStateException("Could not compute position for $node")
            }
            size = positions.size
            println(size)
        }
        return positions[node]!!
    }

    private fun printTreeFrom(node: String, instrux: List<Instruction>, visited: Set<String> = setOf(node)) {
        val children = instrux.filter { node in it }.flatMap { it.adj(node) }.toSet()
        println("$node -> ${children.joinToString(", ")}")
        val newVisited = visited + children
        (children - visited).forEach { printTreeFrom(it, instrux, newVisited) }
    }

    override fun calc2(input: List<String>): String {
        if (input.size < 50) return "0,0"

        val instrux = input.map { Instruction(it) }
//        printTreeFrom("X", instrux)

        val positions = mutableMapOf<String, Coord>()
        instrux.filter { it.type == InstructionType.AT }.forEach { positions[it.node] = it.pos!! }
        return find("X", instrux, positions).toString()
    }
}