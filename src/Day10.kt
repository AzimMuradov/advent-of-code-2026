fun main() {
    fun parseInput(text: String): List<List<List<Char>>> = text.split("\n\n").map { regionText ->
        regionText.lines().map(String::toList)
    }

    fun findRobots(region: List<List<Char>>): Set<Vec> = buildSet {
        region.iterateMap { pos, tile -> if (tile == '@') add(pos) }
    }

    fun findShelterForRobot(region: List<List<Char>>, robot: Vec): Vec {
        var front = setOf(robot)
        val seen = mutableSetOf(robot)

        while (front.none { region[it] == 'S' }) {
            front = front
                .asSequence()
                .flatMap { robot -> Vec.MOVES_4_STRAIGHT.map { robot + it } }
                .filter { region[it] != '#' }
                .filterNotTo(mutableSetOf(), seen::contains)
            seen += front
        }

        return front.first { region[it] == 'S' }
    }

    fun calcMinNumberOfInstructions(region: List<List<Char>>, robot: Vec, shelter: Vec): Int {
        var front = setOf(robot)
        val seen = mutableSetOf(robot)
        var insCount = 0

        while (shelter !in front) {
            front = front
                .asSequence()
                .flatMap { robot -> Vec.MOVES_4_STRAIGHT.map { robot + it } }
                .filter { region[it] != '#' }
                .filterNotTo(mutableSetOf(), seen::contains)
            seen += front
            insCount++
        }

        return insCount
    }

    fun calcMinNumberOfInstructionsInBroadcastMode(
        region: List<List<Char>>,
        robotToShelterList: List<Pair<Vec, Vec>>,
    ): Int {
        val minNumberOfInsInfo = buildMap {
            region.iterateMap { pos, tile ->
                if (tile != '#') {
                    this[pos] = calcMinNumberOfInstructions(
                        region,
                        robot = pos,
                        shelter = findShelterForRobot(region, robot = pos),
                    )
                }
            }
        }

        val packer = PositionsPacker(region, robotsCount = robotToShelterList.size)

        val (robots, shelters) = robotToShelterList.unzip().toList().map(packer::pack)

        val front = sortedSetOf(
            comparator = compareBy<Pair<Long, Int>> { (robots, insCount) ->
                insCount + robots.run(packer::unpack).maxOf(minNumberOfInsInfo::getValue)
            }.thenComparingInt { (_, insCount) ->
                insCount
            }.thenComparingLong { (robots, _) ->
                robots
            },
            elements = arrayOf(robots to 0),
        )
        val seen = mutableSetOf(robots)

        while (true) {
            val (robots, insCount) = front.pollFirst()!!

            val nextRobotsList = Vec.MOVES_4_STRAIGHT
                .map { move ->
                    val nextRobots = robots
                        .run(packer::unpack)
                        .map { robot -> if (region[robot + move] != '#') robot + move else robot }
                        .run(packer::pack)
                    if (nextRobots == shelters) return insCount + 1
                    nextRobots to insCount + 1
                }
                .filter { (robots, _) -> robots !in seen }

            front += nextRobotsList
            seen += nextRobotsList.map { (robots, _) -> robots }
        }
    }

    fun part1(regions: List<List<List<Char>>>): Long = regions.map { region ->
        val robots = findRobots(region)
        val robotToShelterList = robots.map { robot -> robot to findShelterForRobot(region, robot) }

        robotToShelterList.sumOf { (robot, shelter) ->
            calcMinNumberOfInstructions(region, robot, shelter).toLong()
        }
    }.product()

    fun part2(regions: List<List<List<Char>>>): Long = regions.map { region ->
        val robots = findRobots(region)
        val robotToShelterList = robots.map { robot -> robot to findShelterForRobot(region, robot) }

        calcMinNumberOfInstructionsInBroadcastMode(region, robotToShelterList).toLong()
    }.product()


    val testInput = parseInput(
        text = """
            ###################
            #@#...#@....#@....#
            #.#.#.#.###.#.#####
            #...#.#.#.#.#.#...#
            #.#####.#.#.#.#.#.#
            #....S#...#S#...#S#
            ###################

            #########################
            #@..#.#@....#@..#.#@....#
            #.###.#.#####.#.#.#####.#
            #.....#.#...#.#.#.#.#...#
            #####.#.#.###.###.#.#.###
            #....S#....S#....S#....S#
            #########################

            #########################
            #@..#...#@....#.#@......#
            #.#.#.#.#.#####.#.#.#####
            #.#...#.#.#.....#.#.....#
            #.#######.#.###.#.#####.#
            #...#...#.#...#.#.#...#.#
            #.#.#.###.###.#.#.###.#.#
            #.#....S#.....#S#...#..S#
            #########################
        """.trimIndent(),
    )
    val puzzleInput = parseInput(readInputText("day-10-input"))

    test1(expected = 48384, actual = part1(testInput))
    part1(puzzleInput).println()

    test2(expected = 11424, actual = part2(testInput))
    part2(puzzleInput).println()
}


/**
 * Packs and unpacks robots positions from `List<Vec>` to `Long` and vice versa.
 */
private class PositionsPacker(
    private val region: List<List<Char>>,
    private val robotsCount: Int,
) {

    /** Packs [robots positions][robots] from `List<Vec>` to `Long`. */
    fun pack(robots: List<Vec>): Long = robots.mapIndexed { i, robot ->
        vecToIndexList[i].getValue(robot).toLong() shl (i * bitsN)
    }.sum()

    /** Unpacks [robots positions][robots] from `Long` to `List<Vec>`. */
    fun unpack(robots: Long): List<Vec> = (0..<robotsCount).map { i ->
        indexToVecList[i][((robots ushr (i * bitsN)) and ((1L shl bitsN) - 1)).toInt()]
    }


    /** Lists of all possible positions for each robot. */
    private val indexToVecList = run {
        val subRegionW = (region.rect().w - 1) / robotsCount

        (0..<robotsCount).map { i ->
            buildList {
                region.iterateMap { pos, tile ->
                    if (tile != '#' && pos.x in i * subRegionW..<(i + 1) * subRegionW) {
                        add(pos)
                    }
                }
            }
        }
    }

    /** Maps from all possible positions to position indices for each robot. */
    private val vecToIndexList = indexToVecList.map(List<Vec>::toInvertedMap)

    /** Number of bits necessary to store one robot position. */
    private val bitsN = Int.SIZE_BITS - indexToVecList.first().size.countLeadingZeroBits()
}
