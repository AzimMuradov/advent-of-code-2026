fun main() {
    fun parseInput(text: String): List<Long> {
        val abcToDigit = ("oygbvr".toList() zip 1L..6L).toMap()
        return text.map(abcToDigit::getValue)
    }

    fun part1(instructions: List<Long>): Long {
        var distance = 0L
        var currWaypoint = 6L

        for (instruction in instructions) {
            distance += if (instruction == currWaypoint) 6 else (instruction - currWaypoint + 6) % 6
            currWaypoint = instruction
        }

        return distance
    }

    fun part2(instructions: List<Long>): Long {
        val countedInstructions = instructions.groupingBy { it }.eachCount()

        val repeatedInstructionsCount = countedInstructions.values.sumOf { it - 1L }
        val changingInstructions = (6L downTo 1L).filter(countedInstructions::containsKey)

        return 6 * repeatedInstructionsCount + part1(changingInstructions)
    }


    val puzzleInput = parseInput(readInputText("day-02-input"))

    test1(expected = 16, actual = part1(parseInput("obbvb")))
    test1(expected = 11, actual = part1(parseInput("roygbv")))
    test1(expected = 30, actual = part1(parseInput("vbgyor")))
    test1(expected = 35, actual = part1(parseInput("vvvvvv")))
    part1(puzzleInput).println()

    test2(expected = 32, actual = part2(parseInput("rybryb")))
    test2(expected = 33, actual = part2(parseInput("rvvvbg")))
    test2(expected = 55, actual = part2(parseInput("groovyyoyo")))
    test2(expected = 103, actual = part2(parseInput("roygbvroygbvroygbv")))
    part2(puzzleInput).println()
}
