import AssemblyInsCondition.IfAccGreaterThan
import AssemblyInsCondition.IfAccLessThan
import AssemblyInsOperation.Add
import AssemblyInsOperation.Subtract


fun main() {
    fun parseInput(text: String): List<AssemblyInstruction> = text.lines().map { line ->
        val insSplitText = line.drop(n = 6).split(" if ")
        val opText = insSplitText.first()
        val cText = insSplitText.last()

        val operator = when {
            " + " in opText -> Add(value = opText.split(" + ").last().toLong())
            else -> Subtract(value = opText.split(" - ").first().toLong())
        }
        val condition = when {
            " > " in cText -> IfAccGreaterThan(value = cText.split(" > ").last().toLong())
            " < " in cText -> IfAccLessThan(value = cText.split(" < ").last().toLong())
            else -> null
        }

        AssemblyInstruction(operator, condition)
    }

    fun part1(instructions: List<AssemblyInstruction>): Long = instructions.fold(initial = 2026) { acc, (op, c) ->
        val newAcc = when (op) {
            is Add -> acc + op.value
            is Subtract -> op.value - acc
        }
        when (c) {
            is IfAccGreaterThan -> if (acc > c.value) newAcc else acc
            is IfAccLessThan -> if (acc < c.value) newAcc else acc
            else -> newAcc
        }
    }

    fun part2(instructions: List<AssemblyInstruction>): Long {
        fun optimize(ranges: List<Pair<Long, Long>>) = buildList {
            val sortedRanges = ranges.sortedBy(Pair<Long, Long>::first)
            var (start, end) = sortedRanges.first()
            for ((s, e) in sortedRanges) {
                if (end < s - 1) {
                    add(start to end)
                    start = s
                }
                end = e
            }
            add(start to end)
        }

        return instructions.asReversed().fold(initial = listOf(2026L to 2026L)) { accs, (op, c) ->
            accs
                .asSequence()
                .flatMap { (start, end) ->
                    val (newStart, newEnd) = when (op) {
                        is Add -> (start - op.value) to (end - op.value)
                        is Subtract -> (op.value - end) to (op.value - start)
                    }
                    buildList {
                        when (c) {
                            is IfAccGreaterThan -> {
                                add(maxOf(c.value + 1, newStart) to newEnd)
                                add(start to minOf(c.value, end))
                            }

                            is IfAccLessThan -> {
                                add(newStart to minOf(c.value - 1, newEnd))
                                add(maxOf(c.value, start) to end)
                            }

                            null -> add(newStart to newEnd)
                        }
                    }
                }
                .filterTo(mutableListOf()) { (s, e) -> s <= e }
                .run(::optimize)
        }.sumOf { (s, e) -> e - s + 1 }
    }


    val testInput = parseInput(
        text = """
            acc = acc + 48 if acc < 460
            acc = 1538 - acc
            acc = 2109 - acc if acc > 1055
            acc = acc + 513
            acc = acc + -8 if acc > 1554
            acc = 3937 - acc
            acc = 4773 - acc if acc > 2385
            acc = acc + 1 if acc > 2380
            acc = 4765 - acc if acc < 2382
            acc = acc + -1 if acc < 2384
            acc = 4769 - acc if acc < 2385
            acc = acc + -359
        """.trimIndent(),
    )
    val puzzleInput = parseInput(readInputText("day-11-input"))

    test1(expected = 3545, actual = part1(testInput))
    part1(puzzleInput).println()

    test2(expected = 40, actual = part2(testInput))
    part2(puzzleInput).println()
}


private data class AssemblyInstruction(
    val operator: AssemblyInsOperation,
    val condition: AssemblyInsCondition?,
)

private sealed interface AssemblyInsOperation {

    data class Add(val value: Long) : AssemblyInsOperation

    data class Subtract(val value: Long) : AssemblyInsOperation
}

private sealed interface AssemblyInsCondition {

    data class IfAccGreaterThan(val value: Long) : AssemblyInsCondition

    data class IfAccLessThan(val value: Long) : AssemblyInsCondition
}
