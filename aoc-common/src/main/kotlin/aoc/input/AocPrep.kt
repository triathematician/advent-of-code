package aoc.input

import aoc.report.AocSite
import aoc.report.AocSiteException
import java.io.File
import java.time.Duration
import java.time.ZoneId
import java.time.ZonedDateTime

/**
 * Sets up a new AOC day: creates `AocDayN.kt` from the year's `AocDay0.kt` template, fills in the puzzle's example as
 * test input, and downloads the puzzle input. Steps that need the puzzle are skipped until it unlocks, so it can be run
 * the evening before and again once the puzzle is out.
 */
object AocPrep {

    /** Puzzles unlock at midnight US Eastern time. */
    private val UNLOCK_ZONE = ZoneId.of("America/New_York")

    /** Number of puzzles in a year: 25 through 2024, 12 from 2025 on. */
    fun daysIn(year: Int) = if (year >= 2025) 12 else 25

    /** Time the puzzle for the given day unlocks. */
    fun unlockTime(year: Int, day: Int): ZonedDateTime = ZonedDateTime.of(year, 12, day, 0, 0, 0, 0, UNLOCK_ZONE)

    /**
     * Set up a day from command-line arguments: `[year] [day]`. Year defaults to the given [defaultYear], day to
     * [nextDay].
     */
    fun newDay(defaultYear: Int, args: Array<String>) {
        val year = args.getOrNull(0)?.toInt() ?: defaultYear
        val day = args.getOrNull(1)?.toInt() ?: nextDay(year)
        newDay(year, day)
    }

    @JvmStatic
    fun main(args: Array<String>) = newDay(ZonedDateTime.now(UNLOCK_ZONE).year, args)

    /** The first day whose code file or input file is missing. */
    fun nextDay(year: Int): Int {
        val missing = (1..daysIn(year)).firstOrNull { !codeFile(year, it).exists() || !inputFile(year, it).exists() }
        return missing ?: error("All ${daysIn(year)} days of $year are already set up.")
    }

    /** Set up the given day: code file, then (once unlocked) its test input and puzzle input. */
    fun newDay(year: Int, day: Int) {
        require(day in 1..daysIn(year)) { "$year has days 1 to ${daysIn(year)}, not $day." }
        val wait = Duration.between(ZonedDateTime.now(UNLOCK_ZONE), unlockTime(year, day))
        val unlocked = wait.isNegative || wait.isZero
        println("Setting up $year day $day")

        val code = codeFile(year, day)
        if (code.exists()) {
            println("  ${code.name} already exists")
        } else {
            val example = if (unlocked) exampleInput(year, day) else null
            code.writeText(codeFromTemplate(year, day, example))
            println("  Created ${code.name}" + when {
                example != null -> " with the puzzle's first example as test input (check it!)"
                unlocked -> " (no example found on the puzzle page)"
                else -> ""
            })
        }

        if (!unlocked) {
            println("  Puzzle unlocks in ${wait.toHours()}h ${wait.toMinutesPart()}m: run again then to get the input")
        } else if (inputFile(year, day).exists()) {
            println("  Input already downloaded")
        } else {
            try {
                getDayInput(day, year)
            } catch (x: AocSiteException) {
                println("  Could not get input: ${x.message}")
            }
        }
    }

    //region files

    private fun codeDir(year: Int) = File(AocSite.rootDir(year), "src/main/kotlin/aoc/aoc$year")
    private fun codeFile(year: Int, day: Int) = File(codeDir(year), "AocDay$day.kt")
    private fun inputFile(year: Int, day: Int) = AocSite.resourceFile(year, "site/input/aoc$day.txt")

    /** Code for the day, from the year's `AocDay0.kt` with day 0 replaced, and the example (if any) as test input. */
    private fun codeFromTemplate(year: Int, day: Int, example: String?): String {
        val template = File(codeDir(year), "AocDay0.kt")
        check(template.exists()) { "Missing template ${template.absolutePath}" }
        var code = template.readText()
            .replace("AocDay0", "AocDay$day")
            .replace("AocDay(0, ", "AocDay($day, ")
        if (example != null) {
            code = TEST_INPUT_BLOCK.replace(code) { m ->
                val (start, blankIndent, end) = m.destructured
                val closingIndent = end.takeWhile { it == ' ' || it == '\t' }
                val indent = blankIndent.ifEmpty { "$closingIndent    " }
                val lines = example.lines().joinToString("\n") { if (it.isBlank()) "" else indent + it.kotlinRawEscaped() }
                start + lines + "\n" + end
            }
        }
        return code
    }

    /** The blank line between `testinput = """` and the closing `"""` of the template. */
    private val TEST_INPUT_BLOCK = Regex("(testinput = \"\"\"\\R)([ \\t]*)\\R([ \\t]*\"\"\")")

    /** Escape text for a Kotlin raw string, where only `$` needs it. */
    private fun String.kotlinRawEscaped() = replace("$", "\${'$'}")

    //endregion

    //region puzzle page

    /** The first `<pre><code>` block on the puzzle page, usually the example input, or null if none can be read. */
    fun exampleInput(year: Int, day: Int): String? {
        val html = try {
            AocSite.readAocText(year, "day/$day")
        } catch (x: AocSiteException) {
            println("  Could not get puzzle page: ${x.message}")
            return null
        }
        return parseExample(html)
    }

    /** The text of the first `<pre><code>` block in the HTML, without markup. */
    fun parseExample(html: String): String? {
        val block = Regex("<pre><code>(.*?)</code></pre>", RegexOption.DOT_MATCHES_ALL).find(html)?.groupValues?.get(1)
            ?: return null
        return block.replace(Regex("<[^>]+>"), "")
            .replace("&lt;", "<").replace("&gt;", ">").replace("&quot;", "\"").replace("&#39;", "'")
            .replace("&amp;", "&")
            .trimEnd()
            .ifBlank { null }
    }

    //endregion
}
