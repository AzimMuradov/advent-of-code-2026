import java.util.PriorityQueue as PQ


fun main() {
    fun parseInput(text: String): List<RoomInfo> = text.split("\n\n\n").map { roomInfoText ->
        val (nameText, recursiveModeText, mundaneModeText) = roomInfoText.split("\n\n")
        RoomInfo(
            name = nameText.substring(range = 6..7).first(),
            recursiveMode = recursiveModeText.lines(),
            mundaneMode = mundaneModeText.lines(),
        )
    }

    fun calcMinNumberOfSteps(
        room: List<String>, startSide: Side,
        prevStageRoomsMinStepsInfo: Map<Char, Map<Path, Long?>>,
    ): Map<Path, Long?> {
        val rect = room.rect()
        val roomWidth = rect.w

        val minStepsInfo = mutableMapOf(startSide.pos(roomWidth) to 0L)

        val front = PQ<Pair<Position, Long>>(compareBy { (_, dist) -> dist }).apply {
            offer(startSide.pos(roomWidth) to 0L)
        }
        val seen = mutableSetOf<Position>()

        while (front.isNotEmpty()) {
            val (pos, totalMinSteps) = front.poll()

            if (pos in seen) continue
            seen += pos

            val (tilePosA, tilePosB) = pos

            val next = listOf(tilePosA to tilePosB, tilePosB to tilePosA)
                .asSequence()
                .filter { (tilePos, _) -> tilePos in rect }
                .map { (tilePos1, tilePos2) -> tilePos1 to Side.from(direction = tilePos2 - tilePos1) }
                .flatMap { (tilePos, side) ->
                    prevStageRoomsMinStepsInfo.getValue(room[tilePos])
                        .asSequence()
                        .filter { (path, minSteps) -> side in path && minSteps != null }
                        .map { (path, minSteps) ->
                            val nextPos = Position(tilePos, tilePos + path.other(side).direction)
                            nextPos to minSteps!!
                        }
                }

            for ((nextPos, minSteps) in next) {
                val nextTotalMinSteps = totalMinSteps + minSteps
                if ((minStepsInfo[nextPos] ?: Long.MAX_VALUE) > nextTotalMinSteps) {
                    minStepsInfo[nextPos] = nextTotalMinSteps
                    front.offer(nextPos to nextTotalMinSteps)
                }
            }
        }

        return (Side.entries - startSide).associate { exitSide ->
            Path(startSide, exitSide) to minStepsInfo[exitSide.pos(roomWidth)]
        }
    }

    fun part1(roomsInfo: List<RoomInfo>): Long {
        val roomsForEveryStage = sequence {
            val recModeRooms = roomsInfo.associate { (name, recursiveMode, _) -> name to recursiveMode }
            val mundaneModeRooms = roomsInfo.associate { (name, _, mundaneMode) -> name to mundaneMode }

            yield(mundaneModeRooms)
            yield(recModeRooms)
            repeat(times = REC_EXP_CNT) { yield(recModeRooms) }
        }

        val initialInfo: Map<Char, Map<Path, Long?>> = run {
            val allPaths = buildList { Side.entries.iterateOrderedCombinations { a, b -> add(Path(a, b)) } }
            mapOf(
                '.' to allPaths.associateWith { 1L },
                '#' to emptyMap(),
            )
        }
        val finalInfo = roomsForEveryStage.fold(initial = initialInfo) { prevStageRoomsMinStepsInfo, rooms ->
            rooms.mapValues { (_, room) ->
                Side.entries.drop(n = 1).fold(initial = mapOf()) { roomMinStepsInfo, startSide ->
                    roomMinStepsInfo + calcMinNumberOfSteps(room, startSide, prevStageRoomsMinStepsInfo)
                }
            }
        }

        return finalInfo.getValue('T').getValue(Path(Side.Left, Side.Right))!! - 1L
    }

    fun part2(): Int = 23


    val testInput = parseInput(
        text = """
            Room "T":

            92tt9
            2929t
            TTt2T
            ttt29
            99t9t

            ##.##
            ##..#
            ..#..
            #...#
            ##.##


            Room "t":

            t9tt9
            9t2tt
            t9t9t
            tt22t
            9tt29

            ##.##
            ##..#
            ..#..
            #..##
            ##.##


            Room "9":

            92229
            ttt9t
            t2ttt
            t9t29
            9tt9t

            ##.##
            ###.#
            ..#..
            #.###
            ##.##


            Room "2":

            92299
            222t2
            222t2
            9t222
            29229

            ##.##
            #..##
            ..#..
            ##..#
            ##.##
        """.trimIndent(),
    )
    val puzzleInput = parseInput(readInputText("day-12-input"))

    test1(expected = 19472200, actual = part1(testInput))
    part1(puzzleInput).println()
    part2().println()
}


private const val REC_EXP_CNT: Int = 8

private data class RoomInfo(
    val name: Char,
    val recursiveMode: List<String>,
    val mundaneMode: List<String>,
)

private enum class Side(val direction: Vec) {
    Top(direction = Vec.MOVE_UP),
    Bottom(direction = Vec.MOVE_DOWN),
    Left(direction = Vec.MOVE_LEFT),
    Right(direction = Vec.MOVE_RIGHT);

    fun pos(roomWidth: Int): Position {
        val center = Vec(x = roomWidth / 2, y = roomWidth / 2)
        val tilePosA = center + direction * (roomWidth / 2)
        return Position(tilePosA, tilePosB = tilePosA + direction)
    }

    companion object {

        fun from(direction: Vec): Side = dirToSide.getValue(direction)

        private val dirToSide: Map<Vec, Side> = Side.entries.associateBy(Side::direction)
    }
}

private class Path(val sideA: Side, val sideB: Side) {

    init {
        require(sideA != sideB)
    }

    fun other(side: Side): Side = if (side == sideA) sideB else sideA

    operator fun contains(side: Side): Boolean = side == sideA || side == sideB


    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as Path

        return sideA == other.sideA && sideB == other.sideB ||
                sideA == other.sideB && sideB == other.sideA
    }

    override fun hashCode(): Int {
        return sideA.hashCode() + sideB.hashCode()
    }
}

private class Position(val tilePosA: Vec, val tilePosB: Vec) {

    init {
        require(tilePosA != tilePosB)
    }

    operator fun contains(tilePos: Vec): Boolean = tilePos == tilePosA || tilePos == tilePosB

    operator fun component1(): Vec = tilePosA

    operator fun component2(): Vec = tilePosB


    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as Position

        return tilePosA == other.tilePosA && tilePosB == other.tilePosB ||
                tilePosA == other.tilePosB && tilePosB == other.tilePosA
    }

    override fun hashCode(): Int {
        return tilePosA.hashCode() + tilePosB.hashCode()
    }
}
