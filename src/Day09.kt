fun main() {
    fun parseInput(text: String): List<MutableList<Char>> = text.lines().map(String::toMutableList)

    fun findDamagedWires(motherboard: List<List<Char>>): MutableSet<Vec> = mutableSetOf<Vec>().apply {
        motherboard.iterateMap { pos, c ->
            if (c == '.') add(pos)
        }
    }

    fun findAccessibleAndMustConnectMoves(motherboard: List<List<Char>>, pos: Vec): Pair<Set<Vec>, Set<Vec>> {
        val accessible = Vec.MOVES_4_STRAIGHT
            .map { (pos + it) to it }
            .filter { (pos, _) -> pos in motherboard.rect() }
            .filter { (pos, _) -> motherboard[pos] != '#' }
            .filter { (pos, move) ->
                motherboard[pos] == '.' || when (move) {
                    Vec.MOVE_UP -> motherboard[pos] in setOf('7', 'F', '|')
                    Vec.MOVE_DOWN -> motherboard[pos] in setOf('L', 'J', '|')
                    Vec.MOVE_RIGHT -> motherboard[pos] in setOf('7', 'J', '-')
                    Vec.MOVE_LEFT -> motherboard[pos] in setOf('L', 'F', '-')
                    else -> error("unreachable")
                }
            }
            .mapTo(mutableSetOf()) { it.second }

        val mustConnect = accessible.filterTo(mutableSetOf()) { motherboard[pos + it] != '.' }

        return accessible to mustConnect
    }

    fun repairMotherboardSimple(motherboard: List<MutableList<Char>>, damagedWires: MutableSet<Vec>) {
        do {
            val toRemove = mutableSetOf<Vec>()
            for (pos in damagedWires) {
                val (accessible, mustConnect) = findAccessibleAndMustConnectMoves(motherboard, pos)

                val toCheck = when {
                    mustConnect.size == 2 -> mustConnect
                    accessible.size == 2 -> accessible
                    else -> null
                }

                if (toCheck != null) {
                    val wire = when (toCheck) {
                        setOf(Vec.MOVE_DOWN, Vec.MOVE_UP) -> '|'
                        setOf(Vec.MOVE_DOWN, Vec.MOVE_RIGHT) -> 'F'
                        setOf(Vec.MOVE_DOWN, Vec.MOVE_LEFT) -> '7'
                        setOf(Vec.MOVE_UP, Vec.MOVE_RIGHT) -> 'L'
                        setOf(Vec.MOVE_UP, Vec.MOVE_LEFT) -> 'J'
                        setOf(Vec.MOVE_RIGHT, Vec.MOVE_LEFT) -> '-'
                        else -> error("unreachable")
                    }
                    motherboard[pos] = wire
                    toRemove += pos
                }
            }
            damagedWires -= toRemove
        } while (toRemove.isNotEmpty())
    }

    fun evaluateMotherboard(motherboard: List<List<Char>>): Long {
        var sum = 0L
        motherboard.iterateMap { (x, y), c ->
            val posFactor = 1L + y + 1000L * x
            sum += posFactor * when (c) {
                '|' -> 2L
                '-' -> 3L
                'F' -> 5L
                '7' -> 7L
                'L' -> 11L
                'J' -> 13L
                else -> 0L
            }
        }
        return sum
    }

    fun countLoops(motherboard: List<List<Char>>): Int {
        val seen = mutableSetOf<Vec>()
        var loopCnt = 0
        motherboard.iterateMap { pos, c ->
            if (pos !in seen) {
                seen += pos
                if (c != '.' && c != '#') {
                    fun checkOneEnd(prev: Vec, curr: Vec): Boolean {
                        var prev = prev
                        var curr = curr
                        while (true) {
                            seen += curr
                            val next = when (motherboard[curr]) {
                                '|' -> listOf(Vec.MOVE_UP, Vec.MOVE_DOWN)
                                '-' -> listOf(Vec.MOVE_RIGHT, Vec.MOVE_LEFT)
                                'F' -> listOf(Vec.MOVE_RIGHT, Vec.MOVE_DOWN)
                                'L' -> listOf(Vec.MOVE_RIGHT, Vec.MOVE_UP)
                                '7' -> listOf(Vec.MOVE_LEFT, Vec.MOVE_DOWN)
                                'J' -> listOf(Vec.MOVE_LEFT, Vec.MOVE_UP)
                                else -> return false
                            }.map { curr + it }.first { it != prev }
                            if (motherboard[next] !in setOf('.', '#') && next in seen) {
                                return true
                            }
                            prev = curr
                            curr = next
                        }
                    }

                    val result = when (c) {
                        '|' -> listOf(Vec.MOVE_UP, Vec.MOVE_DOWN)
                        '-' -> listOf(Vec.MOVE_RIGHT, Vec.MOVE_LEFT)
                        'F' -> listOf(Vec.MOVE_RIGHT, Vec.MOVE_DOWN)
                        'L' -> listOf(Vec.MOVE_RIGHT, Vec.MOVE_UP)
                        '7' -> listOf(Vec.MOVE_LEFT, Vec.MOVE_DOWN)
                        'J' -> listOf(Vec.MOVE_LEFT, Vec.MOVE_UP)
                        else -> error("unreachable")
                    }.map { checkOneEnd(prev = pos, curr = pos + it) }.all { !it }

                    if (!result) {
                        loopCnt++
                    }
                }
            }
        }
        return loopCnt
    }

    fun part1(motherboard: List<MutableList<Char>>): Long {
        repairMotherboardSimple(motherboard, damagedWires = findDamagedWires(motherboard))
        return evaluateMotherboard(motherboard)
    }

    fun part2(motherboard: List<MutableList<Char>>): Long {
        val damagedWires = findDamagedWires(motherboard)

        repairMotherboardSimple(motherboard, damagedWires)

        do {
            val toRemove = mutableSetOf<Vec>()
            for (pos in damagedWires) {
                val (accessible, mustConnect) = findAccessibleAndMustConnectMoves(motherboard, pos)

                if (accessible.size == 3 && mustConnect.size == 1) {
                    when (accessible) {
                        setOf(Vec.MOVE_RIGHT, Vec.MOVE_LEFT, Vec.MOVE_UP) -> {
                            if (motherboard[pos + Vec.MOVE_RIGHT] == 'J' && motherboard[pos + Vec.MOVE_UP_RIGHT] == '7') {
                                motherboard[pos] = '-'
                            } else if (motherboard[pos + Vec.MOVE_LEFT] == 'L' && motherboard[pos + Vec.MOVE_UP_LEFT] == 'F') {
                                motherboard[pos] = '-'
                            }
                        }

                        setOf(Vec.MOVE_RIGHT, Vec.MOVE_LEFT, Vec.MOVE_DOWN) -> {
                            if (motherboard[pos + Vec.MOVE_RIGHT] == '7' && motherboard[pos + Vec.MOVE_DOWN_RIGHT] == 'J') {
                                motherboard[pos] = '-'
                            } else if (motherboard[pos + Vec.MOVE_LEFT] == 'F' && motherboard[pos + Vec.MOVE_DOWN_LEFT] == 'L') {
                                motherboard[pos] = '-'
                            }
                        }

                        setOf(Vec.MOVE_UP, Vec.MOVE_DOWN, Vec.MOVE_LEFT) -> {
                            if (motherboard[pos + Vec.MOVE_UP] == '7' && motherboard[pos + Vec.MOVE_UP_LEFT] == 'F') {
                                motherboard[pos] = '|'
                            } else if (motherboard[pos + Vec.MOVE_DOWN] == 'J' && motherboard[pos + Vec.MOVE_DOWN_LEFT] == 'L') {
                                motherboard[pos] = '|'
                            }
                        }

                        setOf(Vec.MOVE_UP, Vec.MOVE_DOWN, Vec.MOVE_RIGHT) -> {
                            if (motherboard[pos + Vec.MOVE_UP] == 'F' && motherboard[pos + Vec.MOVE_UP_RIGHT] == '7') {
                                motherboard[pos] = '|'
                            } else if (motherboard[pos + Vec.MOVE_DOWN] == 'L' && motherboard[pos + Vec.MOVE_DOWN_RIGHT] == 'J') {
                                motherboard[pos] = '|'
                            }
                        }
                    }
                }
                if (motherboard[pos] != '.') {
                    toRemove += pos
                }
            }
            damagedWires -= toRemove
            repairMotherboardSimple(motherboard, damagedWires)
        } while (toRemove.isNotEmpty())

        while (damagedWires.isNotEmpty()) {
            val toRemove = mutableSetOf<Vec>()
            for (pos in damagedWires) {
                val (accessible, mustConnect) = findAccessibleAndMustConnectMoves(motherboard, pos)

                val result = listOf('-', '|', 'J', 'F', 'L', '7').filter { c ->
                    val (a, b) = when (c) {
                        '-' -> listOf(Vec.MOVE_UP, Vec.MOVE_DOWN) to listOf(Vec.MOVE_LEFT, Vec.MOVE_RIGHT)
                        '|' -> listOf(Vec.MOVE_LEFT, Vec.MOVE_RIGHT) to listOf(Vec.MOVE_UP, Vec.MOVE_DOWN)
                        'J' -> listOf(Vec.MOVE_DOWN, Vec.MOVE_RIGHT) to listOf(Vec.MOVE_UP, Vec.MOVE_LEFT)
                        'F' -> listOf(Vec.MOVE_UP, Vec.MOVE_LEFT) to listOf(Vec.MOVE_DOWN, Vec.MOVE_RIGHT)
                        'L' -> listOf(Vec.MOVE_DOWN, Vec.MOVE_LEFT) to listOf(Vec.MOVE_UP, Vec.MOVE_RIGHT)
                        '7' -> listOf(Vec.MOVE_UP, Vec.MOVE_RIGHT) to listOf(Vec.MOVE_LEFT, Vec.MOVE_DOWN)
                        else -> error("unreachable")
                    }

                    if (a.none { it in mustConnect } && b.all { it in accessible }) {
                        val mbCopy = motherboard.map { it.toMutableList() }
                        val dwCopy = (damagedWires - toRemove).toMutableSet()
                        mbCopy[pos] = c
                        dwCopy -= pos
                        repairMotherboardSimple(mbCopy, dwCopy)
                        dwCopy.isEmpty() && countLoops(mbCopy) == 1 ||
                                dwCopy.isNotEmpty() && countLoops(mbCopy) == 0
                    } else {
                        false
                    }
                }

                if (result.size == 1) {
                    motherboard[pos] = result.first()
                    toRemove += pos
                }
            }
            damagedWires -= toRemove
            repairMotherboardSimple(motherboard, damagedWires)
        }

        return evaluateMotherboard(motherboard)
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
