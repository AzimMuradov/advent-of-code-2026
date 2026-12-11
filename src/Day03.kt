fun main() {
    fun parseInput(text: String): List<String> = text.lines()

    /*
     * Top-right side - AB
     *
     * .A...
     * ....B
     * .....
     * D....
     * ...C.
     */
    fun countSquares(map: List<String>, topRightSide: Vec): Int {
        val (w, h) = map.rect()
        val (vx, vy) = topRightSide

        var cnt = 0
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
        val (w, _) = map.rect()

        var cnt = 0L
        for (x in 1..w) {
            cnt += countSquares(map, topRightSide = Vec(x, y = 0))
        }
        return cnt
    }

    fun part2(map: List<String>): Long {
        val (w, h) = map.rect()

        var cnt = 0L
        for (vx in 1..w) {
            for (vy in 0..h) {
                cnt += countSquares(map, topRightSide = Vec(vx, vy))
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
                """.trimIndent(),
            ),
        ),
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
                """.trimIndent(),
            ),
        ),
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
                """.trimIndent(),
            ),
        ),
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
                """.trimIndent(),
            ),
        ),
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
                """.trimIndent(),
            ),
        ),
    )
    part2(puzzleInput).println()
}
