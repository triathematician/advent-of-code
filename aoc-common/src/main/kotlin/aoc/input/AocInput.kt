package aoc.input

import aoc.report.AocSite
import java.io.File

/** The root folder, parent for all year AOC projects. */
const val ROOT_FOLDER = "advent-of-code"

/** The cookie session id, copied from web browser into `cookie.txt` in the root folder. Read on first use. */
val SESSION_ID: String by lazy {
    val file = File(AocSite.rootFolder(), "cookie.txt")
    check(file.exists()) {
        "Missing ${file.absolutePath}: copy the 'session' cookie value from adventofcode.com into it."
    }
    file.readText().trim().removePrefix("session=")
}

/** Get input for given day and year of AOC, copy into a local directory. */
fun getDayInput(day: Int, year: Int): List<String> {
    val input = AocSite.download(year, "day/$day/input", "site/input/aoc$day.txt", Int.MAX_VALUE)
    return input.trim().lines()
}
