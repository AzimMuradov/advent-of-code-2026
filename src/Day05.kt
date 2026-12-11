import FancyMicrowaveButton.*


fun main() {
    fun parseInput(text: String): Set<FancyMicrowaveButton> = text.split(" ").mapTo(mutableSetOf()) { buttonText ->
        val cmdText = buttonText.removeSurrounding(length = 1)
        when {
            cmdText == "oct" -> Octal

            cmdText == "bksp" -> Backspace

            cmdText.first() == '*' -> Multiply(a = cmdText.drop(n = 1).toInt())

            cmdText.first() == '/' -> Divide(a = cmdText.drop(n = 1).toInt())

            "->" in cmdText -> {
                val (a, b) = cmdText.split("->")
                Replace(a, b)
            }

            else -> Append(a = cmdText.toInt())
        }
    }

    fun part1(buttons: Set<FancyMicrowaveButton>): Long {
        val reachableNumbers = mutableSetOf<Int>()

        val initiallyDisplayedValue = 0.also(reachableNumbers::add)
        for (btn1 in buttons) {
            val displayedValue1 = btn1(initiallyDisplayedValue).also(reachableNumbers::add)
            for (btn2 in buttons) {
                val displayedValue2 = btn2(displayedValue1).also(reachableNumbers::add)
                for (btn3 in buttons) {
                    reachableNumbers += btn3(displayedValue2)
                }
            }
        }

        return reachableNumbers.sumOf(Int::toLong)
    }

    fun part2(buttons: Set<FancyMicrowaveButton>): Long {
        val reachableNumbers = mutableSetOf<Int>()

        var front = setOf(0)
        while (front.isNotEmpty()) {
            reachableNumbers += front
            front = front
                .asSequence()
                .flatMap { displayedValue -> buttons.asSequence().map { btn -> btn(displayedValue) } }
                .filter { displayedValue -> "$displayedValue".length <= 4 }
                .filterNot(reachableNumbers::contains)
                .toSet()
        }

        return reachableNumbers.sumOf(Int::toLong)
    }


    val testInput = parseInput(text = "[9] [*9] [/2] [1->9] [oct] [bksp]")
    val puzzleInput = parseInput(readInputText("day-05-input"))

    test1(expected = 4268, actual = part1(testInput))
    part1(puzzleInput).println()

    test2(expected = 35332647, actual = part2(testInput))
    part2(puzzleInput).println()
}


private sealed interface FancyMicrowaveButton {

    operator fun invoke(displayedValue: Int): Int


    data class Append(val a: Int) : FancyMicrowaveButton {
        override operator fun invoke(displayedValue: Int): Int = "$displayedValue$a".toInt()
    }

    data class Multiply(val a: Int) : FancyMicrowaveButton {
        override operator fun invoke(displayedValue: Int): Int = displayedValue * a
    }

    data class Divide(val a: Int) : FancyMicrowaveButton {
        override operator fun invoke(displayedValue: Int): Int = displayedValue / a
    }

    data class Replace(val a: String, val b: String) : FancyMicrowaveButton {
        override operator fun invoke(displayedValue: Int): Int = "$displayedValue".replace(a, b).toInt()
    }

    data object Octal : FancyMicrowaveButton {
        override operator fun invoke(displayedValue: Int): Int = displayedValue.toString(radix = 8).toInt()
    }

    data object Backspace : FancyMicrowaveButton {
        override operator fun invoke(displayedValue: Int): Int = displayedValue / 10
    }
}
