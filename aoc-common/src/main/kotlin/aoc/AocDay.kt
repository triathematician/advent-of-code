package aoc

import aoc.input.getDayInput
import aoc.report.AocSite.getLeaderboards
import aoc.report.alternateRedGreen
import aoc.report.printChristmasTree
import aoc.util.*
import java.lang.String.format

abstract class AocDay(val day: Int, val year: Int = 2015) {

    abstract val testinput: List<String>
    open val testinput2: List<String>? = null

    val input: List<String> by lazy { getDayInput(day, year) }
    open val info: String = ""

    abstract fun calc1(input: List<String>): Any?
    abstract fun calc2(input: List<String>): Any?

    fun test1() = calc1(testinput)
    open fun test2() = calc2(testinput2 ?: testinput)
    fun part1() = calc1(input)
    fun part2() = calc2(input)

    fun run() {
        val testResult = test1()

        println("•".repeat(23).alternateRedGreen())
        println(ANSI_BOLD + " ADVENT OF CODE DAY ${format("%02d", day)}".alternateRedGreen())
        printChristmasTree()

        if (info.isNotEmpty()) {
            println("•".repeat(23).alternateRedGreen())
            info.forEach { println("${ANSI_WHITE}$it$ANSI_RESET") }
        }

        println("•".repeat(23).alternateRedGreen())
        println("${ANSI_WHITE}Test Answers: $testResult, ${test2()}$ANSI_RESET")

        println("•".repeat(23).alternateRedGreen())
        println("${ANSI_GREEN}Part 1 ${ANSI_RED}Answer: $ANSI_LIGHT_YELLOW${part1()}$ANSI_RESET")
        println("${ANSI_GREEN}Part 2 ${ANSI_RED}Answer: $ANSI_LIGHT_YELLOW${part2()}$ANSI_RESET")

        println("•".repeat(23).alternateRedGreen())

        getLeaderboards(year)
    }
}