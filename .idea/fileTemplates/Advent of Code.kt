fun main() {
    fun parse(textInput: String): TODO {
        return TODO()
    }

    fun part1(input: List<String>): Long {
        return TODO()
    }

    fun part2(input: List<String>): Long {
        return TODO()
    }

    fun checkOnTestInput(textInput: String, part1ExpectedAnswer: Long, part2ExpectedAnswer: Long) {
        val input = parse(textInput)

        val part1ActualAnswer = part1(input)
        check(part1ActualAnswer == part1ExpectedAnswer) {
            """ |
                |Expected: \$part1ExpectedAnswer
                |Actual  : \$part1ActualAnswer
            """.trimMargin()
        }

        val part2ActualAnswer = part2(input)
        check(part2ActualAnswer == part2ExpectedAnswer) {
            """ |
                |Expected: \$part2ExpectedAnswer
                |Actual  : \$part2ActualAnswer
            """.trimMargin()
        }
    }


    // Test

    checkOnTestInput(
        textInput = """""",
        part1ExpectedAnswer = TODO(),
        part2ExpectedAnswer = TODO(),
    )


    // Puzzle

    val input = readInputLines("day-${AOC_DAY}-input")

    part1(input).println()
    part2(input).println()
}
