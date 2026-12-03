package aoc.aoc2026

import aoc.report.AocSite
import aoc.report.AocStats
import aoc.report.printLeaderboard

object AocLeaderboard2026 {
    @JvmStatic
    fun main(args: Array<String>) {
        printLeaderboard(2026)
        // read personal times from text
        val personalTimesText = AocSite.resourceFile(2026, "site/stats/personaltimes.txt").readText()
            .substringAfter("Part 2").substringAfter("\n").trim()
        AocStats.printStats(2026, personalTimesText, printRanks = false)
    }
}