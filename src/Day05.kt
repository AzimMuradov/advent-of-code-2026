private sealed interface MicrowaveButton {

    operator fun invoke(number: Int): Int


    data class Append(val digit: Char) : MicrowaveButton {
        override operator fun invoke(number: Int): Int = "$number$digit".toInt()
    }

    data class Multiply(val digit: Char) : MicrowaveButton {
        override operator fun invoke(number: Int): Int = number * digit.digitToInt()
    }

    data class Divide(val digit: Char) : MicrowaveButton {
        override operator fun invoke(number: Int): Int = number / digit.digitToInt()
    }

    data class Replace(val a: Char, val b: Char) : MicrowaveButton {
        override operator fun invoke(number: Int): Int = number.toString().replace(oldChar = a, newChar = b).toInt()
    }

    data object Octal : MicrowaveButton {
        override operator fun invoke(number: Int): Int = number.toString(radix = 8).toInt()
    }

    data object Backspace : MicrowaveButton {
        override operator fun invoke(number: Int): Int {
            val s = number.toString().dropLast(1)
            return if (s.isEmpty()) 0 else s.toInt()
        }
    }
}

fun main() {
    fun parseInput(text: String): Set<MicrowaveButton> = text.split(" ").mapTo(mutableSetOf()) { buttonStr ->
        val cmd = buttonStr.removeSurrounding(length = 1)
        when {
            cmd == "oct" -> MicrowaveButton.Octal

            cmd == "bksp" -> MicrowaveButton.Backspace

            cmd.first() == '*' -> MicrowaveButton.Multiply(digit = cmd.last())

            cmd.first() == '/' -> MicrowaveButton.Divide(digit = cmd.last())

            "->" in cmd -> {
                val (a, b) = cmd.split("->").map(String::first)
                MicrowaveButton.Replace(a, b)
            }

            else -> MicrowaveButton.Append(digit = cmd.first())
        }
    }

    fun part1(buttons: Set<MicrowaveButton>): Long {
        val nums = mutableSetOf<Int>()
        for (btn1 in buttons) {
            for (btn2 in buttons) {
                for (btn3 in buttons) {
                    nums += btn3(btn2(btn1(0)))
                }
            }
        }
        return nums.sumOf(Int::toLong)
    }

    fun part2(buttons: Set<MicrowaveButton>): Long {
        val nums = mutableSetOf(0)
        var wave = setOf(0)
        while (wave.isNotEmpty()) {
            wave = wave
                .asSequence()
                .flatMap { num -> buttons.asSequence().map { btn -> btn(num) } }
                .filter { num -> "$num".length <= 4 }
                .filterNot(nums::contains)
                .toSet()
            nums += wave
        }
        return nums.sumOf(Int::toLong)
    }


    val testInput = parseInput(text = "[9] [*9] [/2] [1->9] [oct] [bksp]")
    val puzzleInput = parseInput(readInputText("day-05-input"))

    test1(expected = 4268, actual = part1(testInput))
    part1(puzzleInput).println()

    test2(expected = 35332647, actual = part2(testInput))
    part2(puzzleInput).println()
}
