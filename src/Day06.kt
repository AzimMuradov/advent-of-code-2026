@OptIn(ExperimentalStdlibApi::class)
fun main() {
    fun parseInput(text: String): Map<Int, Set<Int>> {
        val adjacencyMap: MutableMap<Int, MutableSet<Int>> = mutableMapOf()
        text.lines().forEach { line ->
            val (vStr, usStr) = line.split("-")
            val v = vStr.toInt()
            usStr.toInts(",").forEach { u ->
                adjacencyMap.getOrPut(v, ::mutableSetOf).add(u)
                adjacencyMap.getOrPut(u, ::mutableSetOf).add(v)
            }
        }
        return adjacencyMap
    }

    fun calcDist(adjacencyMap: Map<Int, Set<Int>>, start: Int, end: Int): Int {
        val nums = mutableSetOf(start)
        var wave = setOf(start)
        var dist = 0
        if (end in wave) return 0
        while (wave.isNotEmpty()) {
            dist++
            wave = wave
                .asSequence()
                .flatMap { num -> adjacencyMap[num]!! }
                .filterNot(nums::contains)
                .toSet()
            nums += wave
            if (end in wave) break
        }
        return dist
    }

    data class Light(val id: Int, val x: Int, val y: Int)

    fun part1(adjacencyMap: Map<Int, Set<Int>>): Int {
        val corners = adjacencyMap.filter { it.value.size == 2 }.keys

        val nums = corners.toMutableSet()
        var wave = corners
        while (wave.size != 1) {
            wave = wave
                .asSequence()
                .flatMap { num -> adjacencyMap[num]!! }
                .filterNot(nums::contains)
                .toSet()
            nums += wave
        }
        return wave.first()
    }

    fun part2(adjacencyMap: Map<Int, Set<Int>>, a: Light, b: Light, c: Light, k: Int): String {
        val corners = adjacencyMap.filter { it.value.size == 2 }.keys

        val squareSide = corners.sumOf { a -> calcDist(adjacencyMap, a, corners.first()) } / 4

        val pivots = listOf(a, b, c)

        // |c_x - p_x| + |c_y - p_y| = d
        val dists = corners.associateWith { corner ->
            pivots.map { pivot -> calcDist(adjacencyMap, corner, pivot.id) }
        }

        // - c_0_x + p_i_x - c_0_y + p_i_y = p_i_c_0_d
        val minMinCorner = run {
            val pp = pivots.map { (_, x, y) -> x + y }
            dists.entries.first { (_, ds) ->
                (ds zip pp).map { (a, b) -> a - b }.allEqual()
            }.key
        }

        // - c_1_x + p_i_x + c_1_y - p_i_y = p_i_c_1_d
        val minMaxCorner = run {
            val pm = pivots.map { (_, x, y) -> x - y }
            dists.entries.first { (_, ds) ->
                (ds zip pm).map { (a, b) -> a - b }.allEqual()
            }.key
        }

        // - c_0_x + p_0_x - c_0_y + p_0_y = p_0_c_0_d
        // - c_1_x + p_0_x + c_1_y - p_0_y = p_0_c_1_d
        // c_1_y - c_0_y = square_side

        // - c_0_x - c_1_x + 2 * p_0_x - c_0_y + c_1_y = p_0_c_0_d + p_0_c_1_d
        // - 2 * c_0_x + 2 * p_0_x + square_side = p_0_c_0_d + p_0_c_1_d
        // c_0_x = p_0_x + 0.5 * square_side - 0.5 * p_0_c_0_d - 0.5 * p_0_c_1_d

        // c_0_x = p_0_x + 0.5 * (square_side - p_0_c_0_d - p_0_c_1_d)
        // c_0_y = - c_0_x + p_0_x + p_0_y - p_0_c_0_d

        val minMinCornerX = a.x + (squareSide - dists[minMinCorner]!!.first() - dists[minMaxCorner]!!.first()) / 2
        val minMinCornerY = -minMinCornerX + a.x + a.y - dists[minMinCorner]!!.first()

        // - c_0_x + k_x - c_0_y + k_y = k_c_0_d
        // - c_1_x + k_x + c_1_y - k_y = k_c_1_d
        // 2 * k_x - 2 * c_0_x + square_side = k_c_0_d + k_c_1_d

        // k_x = 0.5 * (k_c_0_d + k_c_1_d - square_side) + c_0_x
        // k_y = k_c_0_d + c_0_x + c_0_y - k_x
        val distToMinMin = calcDist(adjacencyMap, minMinCorner, k)
        val distToMinMax = calcDist(adjacencyMap, minMaxCorner, k)
        val kX = minMinCornerX + (distToMinMin + distToMinMax - squareSide) / 2
        val kY = distToMinMin + minMinCornerX + minMinCornerY - kX
        return "$kX,$kY"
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
        """.trimIndent()
    )
    val puzzleInput = parseInput(readInputText("day-06-input"))

    test1(expected = 6, actual = part1(testInput))
    part1(puzzleInput).println()

    test2(
        expected = "12,22",
        actual = part2(
            adjacencyMap = testInput,
            a = Light(id = 1, x = 11, y = 20),
            b = Light(id = 2, x = 10, y = 22),
            c = Light(id = 3, x = 12, y = 20),
            k = 7,
        )
    )
    part2(
        adjacencyMap = puzzleInput,
        a = Light(id = 1, x = 47, y = 30),
        b = Light(id = 2, x = 29, y = 59),
        c = Light(id = 3, x = 56, y = 35),
        k = 2026,
    ).println()
}
