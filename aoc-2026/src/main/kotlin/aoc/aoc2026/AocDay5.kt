package aoc.aoc2026

import aoc.AocDay

class AocDay5: AocDay(5, 2026) {
    companion object { @JvmStatic fun main(args: Array<String>) { AocDay5().run() } }

    override val testinput = """
        [9] [*9] [/2] [1->9] [oct] [bksp]
    """.trimIndent().lines()

    enum class ButtonType {
        NUM,
        MULT,
        DIV,
        MAP,
        OCT,
        BKSP
    }

    class Button(label: String) {
        val type = when {
            label[1] == '*' -> ButtonType.MULT
            label[1] == '/' -> ButtonType.DIV
            label[2] == '-' -> ButtonType.MAP
            label == "[oct]" -> ButtonType.OCT
            label == "[bksp]" -> ButtonType.BKSP
            else -> ButtonType.NUM
        }
        val num1 = when {
            type == ButtonType.NUM -> label[1].digitToInt()
            type == ButtonType.MULT -> label[2].digitToInt()
            type == ButtonType.DIV -> label[2].digitToInt()
            type == ButtonType.MAP -> label[1].digitToInt()
            else -> null
        }
        val num2 = when {
            type == ButtonType.MAP -> label[4].digitToInt()
            else -> null
        }
        fun op(n: Long): Long {
            val x = when (type) {
                ButtonType.NUM -> n * 10 + num1!!
                ButtonType.MULT -> n * num1!!
                ButtonType.DIV -> n / num1!!
                ButtonType.MAP -> n.toString().replace(num1.toString(), num2.toString()).toLong()
                ButtonType.OCT -> n.toString(8).toLong()
                ButtonType.BKSP -> n / 10
            }
            return if (x > 9999) n else x
        }
    }

    override fun calc1(input: List<String>): Long {
        val buttons = input.first().split("\\s+".toRegex()).map { Button(it) }
        // results capture values with exactly n button presses
        val results = mutableListOf(mutableSetOf<Long>(0))
        for (i in 1..3) {
            for (b in buttons) {
                for (n in results.get(i-1)) {
                    results.getOrNull(i)?.add(b.op(n)) ?: results.add(mutableSetOf(b.op(n)))
                }
            }
        }
        // print the results for each number of button presses
        for (i in 0..3) {
            println("Results for $i button presses: ${results.getOrNull(i)?.sorted()}")
        }
        val collapsed = results.flatten().toSet()
        return collapsed.sum()
    }

    override fun calc2(input: List<String>): Long {
        val buttons = input.first().split("\\s+".toRegex()).map { Button(it) }
        // results capture values with exactly n button presses
        val results = mutableListOf(mutableSetOf<Long>(0))
        for (i in 1..1000) {
            for (b in buttons) {
                for (n in results.get(i-1)) {
                    results.getOrNull(i)?.add(b.op(n)) ?: results.add(mutableSetOf(b.op(n)))
                }
            }
        }
        val collapsed = results.flatten().toSet()
        return collapsed.sum()
    }
}