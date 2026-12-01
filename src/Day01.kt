fun main() {
    fun parseInput(text: String): List<Long> {
        return text.toLongs(separator = "\n")
    }

    fun idsSortedByCommonality(ids: List<Long>): List<Long> {
        val counted = ids.groupingBy { it }.eachCount().entries
        return counted.sortedBy { it.value }.map { it.key }
    }

    fun part1(ids: List<Long>): Long = idsSortedByCommonality(ids).takeLast(3).product()

    fun part2(ids: List<Long>): Long = idsSortedByCommonality(ids).take(3).product()


    val testInput = parseInput(
        text = """
            57
            57
            55
            57
            76
            78
            57
            45
            43
            78
            43
            76
            43
            78
            57
            45
            57
            76
            43
            43
            76
        """.trimIndent()
    )
    val puzzleInput = parseInput(readInputText("day-01-input"))

    test1(expected = 186276, actual = part1(testInput))
    part1(puzzleInput).println()

    test2(expected = 193050, actual = part2(testInput))
    part2(puzzleInput).println()
}
