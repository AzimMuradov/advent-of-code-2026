import LocationInstruction.*


fun main() {
    fun parseInput(text: String): List<LocationInstruction> = text.lines().map { line ->
        when {
            " is at " in line -> {
                val (x, posStr) = line.split(" is at ")
                At(x, pos = posStr.toInts(separator = ",").toPair().toVec())
            }

            " from " in line -> {
                val (y, vecAndX) = line.split(" is ")
                val (vecStr, x) = vecAndX.split(" from ")
                From(y, x, vecStr.toInts(separator = ",").toPair().toVec())
            }

            else -> {
                val (z, xAndY) = line.split(" is between ")
                val (x, y) = xAndY.split(" and ")
                Between(z, x, y)
            }
        }
    }

    fun findAllPossibleLocations(instructions: List<LocationInstruction>): Map<String, Vec> {
        val locs = instructions.flatMapTo(mutableSetOf()) {
            when (it) {
                is At -> listOf(it.x)
                is Between -> listOf(it.x, it.y, it.z)
                is From -> listOf(it.x, it.y)
            }
        }.toList()
        val locsToIds = locs.toInvertedMap()

        val equations = instructions.map {
            val eq = MutableList(locsToIds.size) { 0 }
            when (it) {
                is At -> eq.apply {
                    set(locsToIds.getValue(it.x), 1)
                } to it.pos

                is Between -> eq.apply {
                    set(locsToIds.getValue(it.z), 2)
                    set(locsToIds.getValue(it.x), -1)
                    set(locsToIds.getValue(it.y), -1)
                } to Vec.ZERO

                is From -> eq.apply {
                    set(locsToIds.getValue(it.y), 1)
                    set(locsToIds.getValue(it.x), -1)
                } to it.vec
            }
        }

        return when (val solution = SystemOfEquationsVec(equations).solve()) {
            is SolutionVec.Multiple -> solution.dependentVariableEquations
                .filterValues { (coefficients, _, _) -> coefficients.all { it.value == 0 } }
                .mapValues { (_, depVarEq) -> depVarEq.value / depVarEq.divisor }

            is SolutionVec.One -> solution.values.toPlainMap()

            SolutionVec.None -> error("unreachable")
        }.mapKeys { (i, _) -> locs[i] }
    }

    fun part1(locationCoordinates: Map<String, Vec>): String {
        return locationCoordinates.getValue("SHOVEL").toAoCFormat()
    }

    fun part2(locationCoordinates: Map<String, Vec>): String {
        return locationCoordinates.getValue("X").toAoCFormat()
    }


    run {
        val testInput = parseInput(
            text = """
                A is at 10606,13707
                B is +17,-161 from A
                C is -91,+60 from D
                E is at 10379,13888
                G is +0,-0 from H
                SHOVEL is between F and C
                F is at 9960,13817
                D is between E and B
            """.trimIndent()
        )
        val locationCoordinates = findAllPossibleLocations(testInput)
        test1(expected = "10185,13797", actual = part1(locationCoordinates))
    }

    run {
        val puzzleInput = parseInput(readInputText("day-07-input"))
        val locationCoordinates = findAllPossibleLocations(puzzleInput)
        part1(locationCoordinates).println()
        part2(locationCoordinates).println()
    }
}


private sealed interface LocationInstruction {

    data class At(val x: String, val pos: Vec) : LocationInstruction

    data class From(val y: String, val x: String, val vec: Vec) : LocationInstruction

    data class Between(val z: String, val x: String, val y: String) : LocationInstruction
}
