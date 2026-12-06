package aoc.aoc2026

import aoc.AocDay

class AocDay4: AocDay(4, 2026) {
    companion object { @JvmStatic fun main(args: Array<String>) { AocDay4().run() } }

    override val testinput = """
        rgbrgbrgbr
        ?rv
        o??v???y
        ??bg?v??
        ??b?????
        ???
    """.trimIndent().lines()

    override val testinput2 = """
        rro??
        ?g
        ?g???
        ??r?????
        ??g?
        ??
        yy?v?o
        ???v
        b?g??
        ?y??v?or
        ????r?o
        ??
        ?????
        ?r??v?r
    """.trimIndent().lines()

    override fun calc1(input: List<String>) =
        input.sumOf { calc1(it) }

    fun calc1(line: String): Int {
        val regex = line.replace("?", "[a-z]").toRegex()
        val alpha = "roygbv"
        var len = 1
        var optionsAtLength = listOf("")
        while (true) {
            val nextChar = line.get(len - 1)
            // construct all possible matches of the given length for the first n characters
            optionsAtLength = if (nextChar == '?')
                optionsAtLength.flatMap { o -> alpha.map { a -> o + a } }
            else
                optionsAtLength.map { o -> o + nextChar }
            // search through matches to find a valid option
            optionsAtLength.forEach {
                val full = it.repeat(line.length / len) + it.take(line.length % len)
                if (full.matches(regex)) {
//                    println("Found match for $line: $it (full: $full)")
                    return len
                }
            }
            len++
        }
    }

    override fun calc2(input: List<String>) =
        calc2(input.joinToString(""))

    fun calc2(line: String): Int {
        for (len in 1..line.length) {
            if (calc2Match(line, len))
                return len
        }
        return -1
    }

    fun calc2Match(line: String, len: Int): Boolean {
        // reduce search space by looking at repeated characters
        val chunks = line.chunked(len)
        val reduced = (1..len).map {
            chunks.mapNotNull { chunk -> chunk.getOrNull(it - 1) }
                .distinct().filter { it != '?' }
        }
        return reduced.all { it.size <= 1 }
    }

}