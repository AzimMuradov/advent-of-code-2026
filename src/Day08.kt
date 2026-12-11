import kotlin.math.ceil
import kotlin.math.sqrt


fun main() {
    fun parseInput(text: String): PasswordGeneratorConfig {
        val (seed, passwordStartText, passwordLengthText) = text.lines().map { line ->
            line.split(": ").last()
        }
        return PasswordGeneratorConfig(seed, passwordStartText.toInt(), passwordLengthText.toInt())
    }

    fun part1(config: PasswordGeneratorConfig): String {
        val (seed, _, passwordLength) = config
        val passwordStart = config.passwordStart - 1

        val generated = buildString {
            append(seed)
            var step = 1
            while (length < passwordStart + passwordLength) {
                append(substring(step - 1, (step - 1) + step).reversed())
                step++
            }
        }

        return generated.substring(
            startIndex = passwordStart,
            endIndex = passwordStart + passwordLength,
        )
    }

    fun part2(config: PasswordGeneratorConfig): String {
        val (seed, _, passwordLength) = config
        val passwordStart = config.passwordStart - 1 + 100000000000000

        // seed.length + lastStep * (lastStep + 1) / 2 >= passwordStart + passwordLength
        // lastStep * (lastStep + 1) / 2 >= passwordStart + passwordLength - seed.length
        // x * (x + 1) / 2 >= n
        // x^2 + x - 2 * n >= 0
        // x >= (-1 + sqrt(1 + 8 * n)) / 2
        // min x = ceil((-1 + sqrt(1 + 8 * n)) / 2)
        val lastStep = ((-1 + sqrt((1 + 8 * (passwordStart + passwordLength - seed.length)).toDouble())) / 2)
            .run(::ceil).toLong()

        val generatedHeadPart = buildString {
            append(seed)
            var step = 1
            while (length < (lastStep - 1) + lastStep) {
                append(substring(step - 1, (step - 1) + step).reversed())
                step++
            }
        }

        val generatedTailPart = generatedHeadPart.substring(
            startIndex = (lastStep - 1).toInt(),
            endIndex = ((lastStep - 1) + lastStep).toInt(),
        ).reversed()
        val tailPartPasswordStart = passwordStart - (seed.length + ((lastStep - 1) * ((lastStep - 1) + 1) / 2))

        return generatedTailPart.substring(
            startIndex = tailPartPasswordStart.toInt(),
            endIndex = tailPartPasswordStart.toInt() + passwordLength,
        )
    }


    val testInput = parseInput(
        text = """
            Seed: abcde
            Password start: 60
            Password length: 8
        """.trimIndent(),
    )
    val puzzleInput = parseInput(readInputText("day-08-input"))

    test1(expected = "dceacbed", actual = part1(testInput))
    part1(puzzleInput).println()

    test2(expected = "edebcaac", actual = part2(testInput))
    part2(puzzleInput).println()
}


private data class PasswordGeneratorConfig(
    val seed: String,
    val passwordStart: Int,
    val passwordLength: Int,
)
