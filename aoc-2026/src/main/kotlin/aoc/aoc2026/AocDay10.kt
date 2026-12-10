package aoc.aoc2026

import aoc.AocDay
import aoc.util.AstarSearch
import aoc.util.CharGrid
import aoc.util.Coord
import aoc.util.DIRS4
import aoc.util.DOWN
import aoc.util.LEFT
import aoc.util.Pathfinder
import aoc.util.RIGHT
import aoc.util.UP
import aoc.util.minus
import aoc.util.plus
import aoc.util.x
import aoc.util.y

class AocDay10: AocDay(10, 2026) {
    companion object { @JvmStatic fun main(args: Array<String>) { AocDay10().run() } }

    override val testinput = """
        ###################
        #@#...#@....#@....#
        #.#.#.#.###.#.#####
        #...#.#.#.#.#.#...#
        #.#####.#.#.#.#.#.#
        #....S#...#S#...#S#
        ###################

        #########################
        #@..#.#@....#@..#.#@....#
        #.###.#.#####.#.#.#####.#
        #.....#.#...#.#.#.#.#...#
        #####.#.#.###.###.#.#.###
        #....S#....S#....S#....S#
        #########################

        #########################
        #@..#...#@....#.#@......#
        #.#.#.#.#.#####.#.#.#####
        #.#...#.#.#.....#.#.....#
        #.#######.#.###.#.#####.#
        #...#...#.#...#.#.#...#.#
        #.#.#.###.###.#.#.###.#.#
        #.#....S#.....#S#...#..S#
        #########################
    """.trimIndent().lines()

    override fun calc1(input: List<String>): Long {
        val mazeRows = input.joinToString("\n").split("\n\n")
        return mazeRows.map { solveRow(it) }.reduce { a, b -> a*b }
    }
    fun solveRow(input: String): Long {
        val lines = input.split("\n")
        val divs = lines[0].indices.filter { col -> lines.all { it[col] == '#' }}
        val mazes = (1 until divs.size).map { i ->
            lines.map { it.substring(divs[i-1], divs[i] + 1) }
        }
        return mazes.sumOf { solveMaze(CharGrid(it)) }
    }
    fun solveMaze(input: CharGrid): Long {
        val bot = input.find('@')
        val goal = input.find('S')
        val path = Pathfinder.shortestPath(
            bot, goal,
            { x: Coord ->
                DIRS4.map { x + it }.filter { input.getOrNull(it) in setOf('.','S') }
            }
        )
        return path.size.toLong() - 1
    }

    override fun calc2(input: List<String>): Long {
        val mazeRows = input.joinToString("\n").split("\n\n")
        return mazeRows.map { solveRow2(it) }.reduce { a, b -> a*b }
    }
    fun solveRow2(input: String): Long {
        val lines = input.split("\n")
        val divs = lines[0].indices.filter { col -> lines.all { it[col] == '#' }}
        val mazes = (1 until divs.size).map { i ->
            lines.map { it.substring(divs[i-1], divs[i] + 1) }
        }.map { CharGrid(it) }
        val start = MultiMazeState(mazes.map { MazeState(it, it.find('@' )) })
        val target = MultiMazeState(mazes.map { MazeState(it, it.find('S')) })
        fun adj(mms: MultiMazeState) = DIRS4.mapNotNull {
            val moved = MultiMazeState(mms.move(it))
            if (moved == mms) null else moved
        }.toSet()
        fun heuristic(mms: MultiMazeState) = mms.mazes.maxOf {
            it.target.x - it.loc.x + it.target.y - it.loc.y
        }
        val path = AstarSearch.toFinish(start, target, ::adj, ::heuristic)
            .minimizeCost().first
        println("Solved maze row in ${path.size - 1} moves")
        println("  ${reconstructPath(path)}")
        return path.size.toLong() - 1
    }

    fun reconstructPath(path: List<MultiMazeState>) =
        (1 until path.size).map { i ->
            val coord = diff(path[i-1], path[i])
            when (coord) {
                DOWN -> 'D'
                UP -> 'U'
                LEFT -> 'L'
                RIGHT -> 'R'
                else -> throw IllegalStateException()
            }
        }.joinToString("")

    fun diff(p1: MultiMazeState, p2: MultiMazeState): Coord {
        p1.mazes.indices.forEach { i ->
            if (p1.mazes[i].loc != p2.mazes[i].loc)
                return p2.mazes[i].loc - p1.mazes[i].loc
        }
        throw IllegalStateException()
    }

    class MazeState(val grid: CharGrid, val loc: Coord) {
        val start = grid.find('@')
        val target = grid.find('S')
        fun open(c: Coord) = grid.getOrNull(c) in setOf('@','.','S')
        fun move(dir: Coord) = if(open(loc + dir)) MazeState(grid, loc + dir) else this
    }

    class MultiMazeState(val mazes: List<MazeState>) {
        fun move(dir: Coord) = mazes.map { it.move(dir) }
        override fun toString() = mazes.map { it.loc }.joinToString("_")
        override fun equals(other: Any?): Boolean =
            other is MultiMazeState && mazes.map { it.loc } == other.mazes.map { it.loc }
        override fun hashCode() = mazes.map { it.loc }.hashCode()
    }

}