@file:OptIn(ExperimentalStdlibApi::class)


fun main() {
    fun parseInput(text: String): Map<Int, Set<Int>> {
        val instructionManual = mutableMapOf<Int, MutableSet<Int>>()
        for (line in text.lines()) {
            val (lightText, connectedLightsText) = line.split("-")
            val l1 = lightText.toInt()
            for (l2 in connectedLightsText.toInts(separator = ",")) {
                instructionManual.getOrPut(l1, ::mutableSetOf).add(l2)
                instructionManual.getOrPut(l2, ::mutableSetOf).add(l1)
            }
        }
        return instructionManual
    }

    fun findCornerLights(instructionManual: Map<Int, Set<Int>>): Set<Int> =
        instructionManual.filter { it.value.size == 2 }.keys

    fun findMiddleLight(instructionManual: Map<Int, Set<Int>>, corners: Set<Int>): Int {
        var front = corners
        val seen = corners.toMutableSet()

        while (front.size != 1) {
            front = front
                .asSequence()
                .flatMap(instructionManual::getValue)
                .filterNotTo(mutableSetOf(), seen::contains)
            seen += front
        }

        return front.first()
    }

    fun part1(instructionManual: Map<Int, Set<Int>>): Int {
        val corners = findCornerLights(instructionManual)
        return findMiddleLight(instructionManual, corners)
    }

    // I could use a system of linear equations solver,
    // but I want to first build a more general solver for such systems
    // before applying it to simple puzzles like this one.
    fun part2(
        instructionManual: Map<Int, Set<Int>>,
        pivot1: Light, pivot2: Light, pivot3: Light,
        lightToLocateId: Int,
    ): String {
        fun calcDist(start: Int, end: Int): Int {
            var front = setOf(start)
            val seen = mutableSetOf(start)
            var dist = 0

            while (end !in front) {
                front = front
                    .asSequence()
                    .flatMap(instructionManual::getValue)
                    .filterNotTo(mutableSetOf(), seen::contains)
                seen += front
                dist++
            }

            return dist
        }


        val cornerIds = findCornerLights(instructionManual)
        val pivots = listOf(pivot1, pivot2, pivot3)
        val gridWidth = calcDist(
            start = cornerIds.first(),
            end = findMiddleLight(instructionManual, corners = cornerIds),
        )


        // |c_x - p_x| + |c_y - p_y| = d

        val cornerPivotDists = cornerIds.associateWith { cornerId ->
            pivots.map { pivot -> calcDist(start = cornerId, end = pivot.id) }
        }


        // -c_1_x + p_i_x - c_1_y + p_i_y = c_1_p_i_d

        val corner1Id = run {
            val pivotsValues = pivots.map { (_, x, y) -> x + y }
            cornerPivotDists.entries.first { (_, pivotsDists) ->
                (pivotsDists zip pivotsValues).map { (a, b) -> a - b }.allEqual()
            }.key
        }

        // -c_2_x + p_i_x + c_2_y - p_i_y = c_2_p_i_d

        val corner2Id = run {
            val pivotsValues = pivots.map { (_, x, y) -> x - y }
            cornerPivotDists.entries.first { (_, pivotsDists) ->
                (pivotsDists zip pivotsValues).map { (a, b) -> a - b }.allEqual()
            }.key
        }


        // -c_1_x + p_1_x - c_1_y + p_1_y = c_1_p_1_d
        // -c_2_x + p_1_x + c_2_y - p_1_y = c_2_p_1_d
        // c_1_x = c_2_x
        // c_2_y - c_1_y = grid_width

        // -c_1_x - c_2_x + 2 * p_1_x - c_1_y + c_2_y = c_1_p_1_d + c_2_p_1_d
        // -2 * c_1_x + 2 * p_1_x + grid_width = c_1_p_1_d + c_2_p_1_d
        // c_1_x = p_1_x + 0.5 * grid_width - 0.5 * c_1_p_1_d - 0.5 * c_2_p_1_d

        // c_1_x = p_1_x + 0.5 * (grid_width - c_1_p_1_d - c_2_p_1_d)
        // c_1_y = p_1_x + p_1_y - c_1_p_1_d - c_1_x

        val (corner1X, corner1Y) = run {
            val corner1Pivot1Dist = cornerPivotDists.getValue(corner1Id).first()
            val corner2Pivot1Dist = cornerPivotDists.getValue(corner2Id).first()

            val x = pivot1.x + (gridWidth - corner1Pivot1Dist - corner2Pivot1Dist) / 2
            val y = pivot1.x + pivot1.y - corner1Pivot1Dist - x

            x to y
        }


        // k --- light to locate

        // -c_1_x + k_x - c_1_y + k_y = c_1_k_d
        // -c_2_x + k_x + c_2_y - k_y = c_2_k_d
        // c_1_x = c_2_x
        // c_2_y - c_1_y = grid_width

        // 2 * k_x - 2 * c_1_x + grid_width = c_1_k_d + c_2_k_d

        // k_x = c_1_x + 0.5 * (c_1_k_d + c_2_k_d - grid_width)
        // k_y = c_1_x + c_1_y + c_1_k_d - k_x

        val lightToLocatePosition = run {
            val distToCorner1 = calcDist(start = corner1Id, end = lightToLocateId)
            val distToCorner2 = calcDist(start = corner2Id, end = lightToLocateId)

            val x = corner1X + (distToCorner1 + distToCorner2 - gridWidth) / 2
            val y = corner1X + corner1Y + distToCorner1 - x

            Vec(x, y)
        }


        return lightToLocatePosition.toAoCFormat()
    }


    val testInput = parseInput(
        text = """
            7-8
            6-9,8
            1-4,6
            5-7,6,2
            9-2,4
            3-1
            8-3
        """.trimIndent(),
    )
    val puzzleInput = parseInput(readInputText("day-06-input"))

    test1(expected = 6, actual = part1(testInput))
    part1(puzzleInput).println()

    test2(
        expected = "12,22",
        actual = part2(
            instructionManual = testInput,
            pivot1 = Light(id = 1, x = 11, y = 20),
            pivot2 = Light(id = 2, x = 10, y = 22),
            pivot3 = Light(id = 3, x = 12, y = 20),
            lightToLocateId = 7,
        ),
    )
    part2(
        instructionManual = puzzleInput,
        pivot1 = Light(id = 1, x = 47, y = 30),
        pivot2 = Light(id = 2, x = 29, y = 59),
        pivot3 = Light(id = 3, x = 56, y = 35),
        lightToLocateId = 2026,
    ).println()
}


private data class Light(val id: Int, val x: Int, val y: Int)
