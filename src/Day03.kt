fun main() {
    fun parseInput(text: String): List<String> = text.lines()

    /*
     * side - AB
     *
     * .A...
     * ....B
     * .....
     * D....
     * ...C.
     */
    fun countSquares(map: List<String>, side: Vec): Int {
        var cnt = 0
        val (w, h) = map.rect()
        val (vx, vy) = side

        for (x in vy..<w - vx) {
            for (y in 0..<h - (vx + vy)) {
                if (
                    map[x][y] == '#' &&
                    map[x + vx][y + vy] == '#' &&
                    map[x + vx - vy][y + vy + vx] == '#' &&
                    map[x - vy][y + vx] == '#'
                ) {
                    cnt++
                }
            }
        }
        return cnt
    }

    fun part1(map: List<String>): Long {
        var cnt = 0L
        val (w, _) = map.rect()
        for (n in 1..w) {
            cnt += countSquares(map, Vec(n, 0))
        }
        return cnt
    }

    fun part2(map: List<String>): Long {
        var cnt = 0L
        val (w, h) = map.rect()
        for (vx in 1..w) {
            for (vy in 0..h) {
                cnt += countSquares(map, Vec(vx, vy))
            }
        }
        return cnt
    }


    val puzzleInput = parseInput(readInputText("day-03-input"))

    test1(
        expected = 1,
        actual = part1(
            map = parseInput(
                text = """
                    #.###
                    .##.#
                    ##.##
                    .#.#.
                    .##.#
                """.trimIndent()
            )
        )
    )
    test1(
        expected = 2,
        actual = part1(
            map = parseInput(
                text = """
                    .##..
                    .##.#
                    .....
                    #.##.
                    ..##.
                """.trimIndent()
            )
        )
    )
    test1(
        expected = 30,
        actual = part1(
            map = parseInput(
                text = """
                    #####
                    #####
                    #####
                    #####
                    #####
                """.trimIndent()
            )
        )
    )
    part1(puzzleInput).println()

    test2(
        expected = 5,
        actual = part2(
            map = parseInput(
                text = """
                    #.###
                    .##.#
                    ##.##
                    .#.#.
                    .##.#
                """.trimIndent()
            )
        )
    )
    test2(
        expected = 196,
        actual = part2(
            map = parseInput(
                text = """
                    #######
                    #######
                    #######
                    #######
                    #######
                    #######
                    #######
                """.trimIndent()
            )
        )
    )
    part2(puzzleInput).println()
}
