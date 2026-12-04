fun main() {
    fun parseInput(text: String): List<String> = text.lines()

    fun calcMinNumberOfInstructions(barcode: String): Int = (1..barcode.length).first { n ->
        val instructions = barcode.substring(0, n).toMutableList()
        var areCorrect = true
        for ((i, color) in barcode.withIndex()) {
            when {
                color == '?' -> {}
                instructions[i % n] == '?' -> instructions[i % n] = color
                instructions[i % n] != color -> {
                    areCorrect = false
                    break
                }
            }
        }
        return@first areCorrect
    }

    fun part1(barcodes: List<String>): Int {
        return barcodes.sumOf(::calcMinNumberOfInstructions)
    }

    fun part2(splitBarcode: List<String>): Int {
        val barcode = splitBarcode.joinToString(separator = "")
        return calcMinNumberOfInstructions(barcode)
    }


    val puzzleInput = parseInput(readInputText("day-04-input"))

    test1(
        expected = 16,
        actual = part1(
            barcodes = parseInput(
                text = """
                    rgbrgbrgbr
                    ?rv
                    o??v???y
                    ??bg?v??
                    ??b?????
                    ???
                """.trimIndent()
            )
        )
    )
    part1(puzzleInput).println()

    test2(
        expected = 16,
        actual = part2(
            splitBarcode = parseInput(
                text = """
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
                """.trimIndent()
            )
        )
    )
    part2(puzzleInput).println()
}
