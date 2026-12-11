fun main() {
    fun parseInput(text: String): List<List<Char>> = text.lines().map(String::toList)


    val accessibleTilesForDirection = mapOf(
        Vec.MOVE_UP to setOf('7', 'F', '|', '.'),
        Vec.MOVE_DOWN to setOf('L', 'J', '|', '.'),
        Vec.MOVE_RIGHT to setOf('7', 'J', '-', '.'),
        Vec.MOVE_LEFT to setOf('L', 'F', '-', '.'),
    )

    fun findAccessibleAndMustConnectDirections(mainboard: List<List<Char>>, pos: Vec): Pair<Set<Vec>, Set<Vec>> {
        val accessible = Vec.MOVES_4_STRAIGHT
            .asSequence()
            .filter { dir -> (pos + dir) in mainboard.rect() }
            .filterTo(mutableSetOf()) { dir ->
                mainboard[pos + dir] in accessibleTilesForDirection.getValue(dir)
            }

        val mustConnect = accessible.filterTo(mutableSetOf()) { dir ->
            mainboard[pos + dir] != '.'
        }

        return accessible to mustConnect
    }


    fun deduceMainboardPartially(mainboard: List<MutableList<Char>>) {
        val connectsToTraces: Map<Set<Vec>, Connection> = Connection.entries.associateBy(Connection::connects)

        do {
            var isProgressing = false
            mainboard.iterateMap { pos, tile ->
                if (tile == '.') {
                    val (accessible, mustConnect) = findAccessibleAndMustConnectDirections(mainboard, pos)

                    val dirsToConnect = when {
                        mustConnect.size == 2 -> mustConnect
                        accessible.size == 2 -> accessible
                        else -> null
                    }

                    if (dirsToConnect != null) {
                        mainboard[pos] = connectsToTraces.getValue(dirsToConnect).char
                        isProgressing = true
                    }
                }
            }
        } while (isProgressing)
    }


    // In microseconds, apparently...
    fun calcTimeToPrintMainboard(mainboard: List<List<Char>>): Long {
        var totalTime = 0L

        mainboard.iterateMap { (x, y), tile ->
            val basePrintTime = when (tile) {
                '|' -> 2L
                '-' -> 3L
                'F' -> 5L
                '7' -> 7L
                'L' -> 11L
                'J' -> 13L
                else -> 0L
            }
            val posFactor = 1L + y + 1000L * x

            totalTime += basePrintTime * posFactor
        }

        return totalTime
    }


    fun part1(mainboard: List<MutableList<Char>>): Long {
        deduceMainboardPartially(mainboard)
        return calcTimeToPrintMainboard(mainboard)
    }


    fun part2(mainboard: List<MutableList<Char>>): Long {
        deduceMainboardPartially(mainboard)

        do {
            var isProgressing = false
            mainboard.iterateMap { pos, tile ->
                if (tile == '.') {
                    val (accessible, mustConnect) = findAccessibleAndMustConnectDirections(mainboard, pos)

                    if (accessible.size == 3 && mustConnect.size == 1) {
                        when (accessible) {
                            setOf(Vec.MOVE_RIGHT, Vec.MOVE_LEFT, Vec.MOVE_UP) -> {
                                if (mainboard[pos + Vec.MOVE_RIGHT] == 'J' && mainboard[pos + Vec.MOVE_UP_RIGHT] == '7') {
                                    mainboard[pos] = '-'
                                } else if (mainboard[pos + Vec.MOVE_LEFT] == 'L' && mainboard[pos + Vec.MOVE_UP_LEFT] == 'F') {
                                    mainboard[pos] = '-'
                                }
                            }

                            setOf(Vec.MOVE_RIGHT, Vec.MOVE_LEFT, Vec.MOVE_DOWN) -> {
                                if (mainboard[pos + Vec.MOVE_RIGHT] == '7' && mainboard[pos + Vec.MOVE_DOWN_RIGHT] == 'J') {
                                    mainboard[pos] = '-'
                                } else if (mainboard[pos + Vec.MOVE_LEFT] == 'F' && mainboard[pos + Vec.MOVE_DOWN_LEFT] == 'L') {
                                    mainboard[pos] = '-'
                                }
                            }

                            setOf(Vec.MOVE_UP, Vec.MOVE_DOWN, Vec.MOVE_LEFT) -> {
                                if (mainboard[pos + Vec.MOVE_UP] == '7' && mainboard[pos + Vec.MOVE_UP_LEFT] == 'F') {
                                    mainboard[pos] = '|'
                                } else if (mainboard[pos + Vec.MOVE_DOWN] == 'J' && mainboard[pos + Vec.MOVE_DOWN_LEFT] == 'L') {
                                    mainboard[pos] = '|'
                                }
                            }

                            setOf(Vec.MOVE_UP, Vec.MOVE_DOWN, Vec.MOVE_RIGHT) -> {
                                if (mainboard[pos + Vec.MOVE_UP] == 'F' && mainboard[pos + Vec.MOVE_UP_RIGHT] == '7') {
                                    mainboard[pos] = '|'
                                } else if (mainboard[pos + Vec.MOVE_DOWN] == 'L' && mainboard[pos + Vec.MOVE_DOWN_RIGHT] == 'J') {
                                    mainboard[pos] = '|'
                                }
                            }
                        }
                    }
                    if (mainboard[pos] != '.') {
                        deduceMainboardPartially(mainboard)
                        isProgressing = true
                    }
                }
            }
        } while (isProgressing)


        fun isNotMalformed(mainboard: List<List<Char>>): Boolean {
            var repaired = true
            var loopCnt = 0

            val seen = mutableSetOf<Vec>()
            mainboard.iterateMap { pos, tile ->
                if (tile == '.') repaired = false
                if (pos in seen) return@iterateMap
                seen += pos
                if (tile in Connection.chars) {
                    fun hasLoopOnOneEnd(prev: Vec, curr: Vec): Boolean {
                        var prev = prev
                        var curr = curr
                        while (true) {
                            seen += curr
                            val next = (Connection.fromOrNull(mainboard[curr])?.connects ?: return false)
                                .map { curr + it }
                                .first { it != prev }
                            if (mainboard[next] in Connection.chars && next in seen) {
                                return true
                            }
                            prev = curr
                            curr = next
                        }
                    }

                    val foundLoop = Connection.from(tile)
                        .connects
                        .map { hasLoopOnOneEnd(prev = pos, curr = pos + it) }
                        .any { it }

                    if (foundLoop) loopCnt++
                }
            }

            return !repaired && loopCnt == 0 || repaired && loopCnt == 1
        }

        do {
            var isProgressing = false
            mainboard.iterateMap { pos, tile ->
                if (tile == '.') {
                    val (accessible, mustConnect) = findAccessibleAndMustConnectDirections(mainboard, pos)

                    val acceptableTraces = Connection.entries.filter { c ->
                        if (c.notConnects.none { it in mustConnect } && c.connects.all { it in accessible }) {
                            val mainboardCopy = mainboard.map { it.toMutableList() }.apply { this[pos] = c.char }

                            deduceMainboardPartially(mainboardCopy)
                            isNotMalformed(mainboardCopy)
                        } else {
                            false
                        }
                    }.map(Connection::char)

                    if (acceptableTraces.size == 1) {
                        mainboard[pos] = acceptableTraces.first()
                        deduceMainboardPartially(mainboard)
                        isProgressing = true
                    }
                }
            }
        } while (isProgressing)


        return calcTimeToPrintMainboard(mainboard)
    }


    val testInput1 = parseInput(
        text = """
            ...#..
            ......
            F...F.
            L..7..
            ......
            ...#..
        """.trimIndent(),
    )
    val testInput2 = parseInput(
        text = """
            ..........
            .|.F..|...
            ..|....-..
            ...L.F-..J
            L...#...-.
            .....-...|
            ..7#L..|..
            |.........
            ..||..-.-.
            ..........
        """.trimIndent(),
    )
    val puzzleInput = parseInput(readInputText("day-09-input"))

    test1(expected = 290521L, actual = part1(testInput1.map(List<Char>::toMutableList)))
    test1(expected = 1853455L, actual = part1(testInput2.map(List<Char>::toMutableList)))
    part1(puzzleInput.map(List<Char>::toMutableList)).println()

    test2(expected = 662985L, actual = part2(testInput1.map(List<Char>::toMutableList)))
    test2(expected = 2663193L, actual = part2(testInput2.map(List<Char>::toMutableList)))
    part2(puzzleInput.map(List<Char>::toMutableList)).println()
}
