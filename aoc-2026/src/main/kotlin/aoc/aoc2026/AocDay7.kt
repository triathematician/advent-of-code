package aoc.aoc2026

import aoc.AocDay
import aoc.util.ANSI_BLUE
import aoc.util.ANSI_GRAY_BLUE
import aoc.util.ANSI_LIGHT_BLUE
import aoc.util.ANSI_LIGHT_YELLOW
import aoc.util.ANSI_PINK
import aoc.util.ANSI_RESET
import aoc.util.Coord
import aoc.util.div
import aoc.util.minus
import aoc.util.pairwise
import aoc.util.plus
import aoc.util.second
import aoc.util.str
import aoc.util.times
import aoc.util.x
import aoc.util.y
import java.io.BufferedWriter
import java.io.FileWriter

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
                parts[1] == "is" && parts.size == 3 -> {
                    type = InstructionType.FROM
                    pos = Coord(0, 0)
                    other1 = parts[2]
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

        override fun toString() = when(type) {
            InstructionType.AT -> "[$ANSI_PINK$node$ANSI_RESET] = ${pos!!.str}"
            InstructionType.FROM ->
                if (pos!!.x == 0 && pos.y == 0)
                    "[$ANSI_GRAY_BLUE$node$ANSI_RESET] = [$ANSI_GRAY_BLUE$other1$ANSI_RESET]"
                else
                    "[$ANSI_GRAY_BLUE$node$ANSI_RESET] = [$ANSI_GRAY_BLUE$other1$ANSI_RESET] + ${pos.str}"
            InstructionType.BETWEEN -> "[$ANSI_GRAY_BLUE$node$ANSI_RESET] = between [$ANSI_GRAY_BLUE$other1$ANSI_RESET] and [$ANSI_GRAY_BLUE$other2$ANSI_RESET]"
        }

        operator fun contains(x: String) = x == node || x == other1 || x == other2
        fun nodes() = setOfNotNull(node, other1, other2)
        fun others() = setOfNotNull(other1, other2)
        fun adj(x: String) = when (x) {
            node -> listOfNotNull(other1, other2)
            other1 -> listOfNotNull(node, other2)
            other2 -> listOfNotNull(node, other1)
            else -> emptyList()
        }
        fun pair(x: Instruction) =
            x != this && type == InstructionType.BETWEEN && x.type == InstructionType.BETWEEN &&
                    setOf(other1, other2) == setOf(x.other1, x.other2)
    }

    override fun calc1(input: List<String>): String {
        val instrux = input.map { Instruction(it) }
        val positions = mutableMapOf<String, Coord>()
        instrux.filter { it.type == InstructionType.AT }.forEach { positions[it.node] = it.pos!! }
        val res = find("SHOVEL", instrux, positions).toString()
//        println("Found SHOVEL, now validating...")
//        input.forEach { validate(Instruction(it), positions) }
        return res
    }

    private fun computable(ins: Instruction, instrux: List<Instruction>, positions: Map<String, Coord>): Boolean {
        val first = when (ins.type) {
            InstructionType.AT -> false
            InstructionType.FROM -> ins.other1 in positions || ins.node in positions
            InstructionType.BETWEEN -> ins.nodes().intersect(positions.keys).size == 2
        }
        if (first)
            return true
        if (ins.type == InstructionType.BETWEEN && instrux.filter { it != ins && it.type == InstructionType.BETWEEN }
                .any { setOf(it.other1, it.other2) == setOf(ins.other1, ins.other2) && it.node in positions })
            return true
        return false
    }

    private fun find(node: String, instrux: List<Instruction>, positions: MutableMap<String, Coord>): Coord {
        var size = positions.size
        while (node !in positions) {
            instrux
                .filter { !positions.keys.containsAll(it.nodes()) }
                .filter { computable(it, instrux, positions) }
                .forEach {
                    if (it.type == InstructionType.FROM) {
                        if (it.node in positions)
                            positions[it.other1!!] = positions[it.node]!! - it.pos!!
                        else
                            positions[it.node] = positions[it.other1!!]!! + it.pos!!
                    } else if (it.type == InstructionType.BETWEEN && it.nodes().intersect(positions.keys).size == 2) {
                        if (it.node !in positions)
                            positions[it.node] = (positions[it.other1!!]!! + positions[it.other2!!]!!) / 2
                        else if (it.other1!! !in positions)
                            positions[it.other1] = (positions[it.node]!! * 2) - positions[it.other2!!]!!
                        else
                            positions[it.other2!!] = (positions[it.node]!! * 2) - positions[it.other1]!!
                    } else if (it.type == InstructionType.BETWEEN) {
                        val pair = instrux.first { x -> x.pair(it) }
                        positions[it.node] = positions[pair.node] ?: throw IllegalStateException("Unexpected pair for $node")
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
                    .filter { it.type == InstructionType.BETWEEN }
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
                instrux
                    .filter { !positions.keys.containsAll(it.nodes()) }
                    .filter { it.type != InstructionType.BETWEEN }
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
                        println()
                    }

                val adj = instrux.filter { !positions.keys.containsAll(it.nodes()) }.flatMap {
                    it.nodes().toList().pairwise()
                }.toSet()
                BufferedWriter(FileWriter("aoc7-adj3.txt")).use { w ->
                    adj.forEach {
                        w.write("${it.first()}-${it.second()}")
                        w.newLine()
                    }
                }

                throw IllegalStateException("Could not compute position for $node")
            }
            size = positions.size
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

        val instrux = input.map { Instruction(it) }.toMutableList()
        val adj = instrux.flatMap {
            it.nodes().toList().pairwise()
        }.toSet()
        BufferedWriter(FileWriter("aoc7-adj.txt")).use { w ->
            adj.forEach {
                w.write("${it.first()}-${it.second()}")
                w.newLine()
            }
        }

        while (true) {
            for (p in instrux.pairwise()) {
                val z = reduce1(p.first(), p.second())
                if (z != null) {
                    println("Reduced (${p.first()}) && (${p.second()})\n   ---> $z")
                    instrux.remove(p.first())
                    instrux.remove(p.second())
                    instrux.add(z)
                    continue
                }
                val z2 = reduce2(p.first(), p.second(), instrux)
                if (z2 != null) {
                    println("   ---> ${z2.first}")
                    instrux.removeAll(z2.second)
                    instrux.add(z2.first)
                    continue
                }
            }
            println("No additional reductions possible")
            break
        }

        val adj2 = instrux.flatMap {
            it.nodes().toList().pairwise()
        }.toSet()
        BufferedWriter(FileWriter("aoc7-adj2.txt")).use { w ->
            adj2.forEach {
                w.write("${it.first()}-${it.second()}")
                w.newLine()
            }
        }

        val positions = mutableMapOf<String, Coord>()
        instrux.filter { it.type == InstructionType.AT }.forEach { positions[it.node] = it.pos!! }
        val res = find("X", instrux, positions).toString()

        println("Found X, now validating...")
        input.forEach { validate(Instruction(it), positions) }

        return res
    }

    private fun validate(x: Instruction, pos: Map<String, Coord>) {
        when (x.type) {
            InstructionType.AT ->
                require(pos[x.node] == x.pos) { " - Invalid: $x, ${x.nodes().map { pos[it] }}" }
            InstructionType.BETWEEN ->
                if (pos.keys.containsAll(x.nodes()))
                    require(pos[x.other1]!! + pos[x.other2]!! == 2 * pos[x.node]!!) { " - Invalid: $x, ${x.nodes().map { pos[it] }}" }
//                else
//                    println(" - Unsupported instruction: $x")
            InstructionType.FROM ->if (pos.keys.containsAll(x.nodes()))
                require(pos[x.node]!! == pos[x.other1]!! + x.pos!!) { " - Invalid: $x, ${x.nodes().map { pos[it] }}" }
//            else
//                println(" - Unsupported instruction: $x")
        }
    }

    private fun reduce1(x: Instruction, y: Instruction): Instruction? {
        if (!(x.type == InstructionType.BETWEEN && y.type == InstructionType.BETWEEN))
            return null
        if (x.others() == y.others())
            return Instruction("${x.node} is ${y.node}")
        if (x.node == y.node && x.others().intersect(y.others()).size == 1) {
            val n1 = (x.others() - y.others()).first()
            val n2 = (y.others() - x.others()).first()
            return Instruction("$n1 is $n2")
        }

        return null
    }

    private fun reduce2(x: Instruction, y: Instruction, instrux: List<Instruction>): Pair<Instruction, List<Instruction>>? {
        if (x.type == InstructionType.BETWEEN && y.type == InstructionType.BETWEEN) {
            val sx = setOf(x.other1!!, x.other2!!)
            val sy = setOf(y.other1!!, y.other2!!)
            // grow chain from sx with just "FROM", if it eventually includes sy then we've found it
            val chain1 = fromChain(x.other1, instrux)
            val chain2 = fromChain(x.other2, instrux)
            if (chain1.last() intersects sy && chain2.last() intersects sy) {
                println("Reducing ($x) && ($y) through $chain1 and $chain2")
                if (chain1.size > 2 || chain2.size > 2)
                    println("  Longer than expected: ${chain1.size} ${chain2.size}")
                val intermediate = instrux.filter { it.type == InstructionType.FROM && sx.union(sy).containsAll(it.nodes()) }
                println("  using $intermediate")
                if (intermediate.size != 2)
                    throw IllegalStateException("  More than expected!")
                val diffs = intermediate.map {
                    if (it.node == x.other1 || it.node == x.other2)
                        it.pos!!
                    else
                        -1 * it.pos!!
                }.distinct()
                if (diffs.size != 1)
                    throw IllegalStateException("  Expected equal diffs but was $diffs")
                return Instruction("${x.node} is ${diffs.first().first},${diffs.first().second} from ${y.node}") to
                        listOf(x, y, intermediate.first(), intermediate.second())
            }
        }
        return null
    }

    private fun fromChain(x: String, instrux: List<Instruction>): List<Set<String>> {
        val res = mutableListOf(setOf(x))
        val usedInstrux = mutableListOf<Instruction>()
        while (true) {
            val nxt = (instrux - usedInstrux).filter { it.type == InstructionType.FROM && res.last() intersects it.nodes() }
            if (nxt.isEmpty())
                return res
            usedInstrux.addAll(nxt)
            res.add((nxt.flatMap { it.nodes() } - res.last()).toSet())
        }
    }

    infix fun <X> Collection<X>.intersects(b: Collection<X>) = intersect(b).isNotEmpty()

}