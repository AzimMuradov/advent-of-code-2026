import LocationInstruction.*


fun main() {
    fun parseInput(text: String): List<LocationInstruction> = text.lines().map { line ->
        when {
            " is at " in line -> {
                val (x, posText) = line.split(" is at ")
                At(x, pos = posText.toInts(separator = ",").toPair().toVec())
            }

            " from " in line -> {
                val (y, vecAndXText) = line.split(" is ")
                val (vecText, x) = vecAndXText.split(" from ")
                From(y, x, vec = vecText.toInts(separator = ",").toPair().toVec())
            }

            else -> {
                val (z, xAndYText) = line.split(" is between ")
                val (x, y) = xAndYText.split(" and ")
                Between(z, x, y)
            }
        }
    }

    fun findAllPossibleLocations(locationInstructions: List<LocationInstruction>): Map<String, Vec> {
        val idsToLocs = locationInstructions.flatMapTo(mutableSetOf()) { ins ->
            when (ins) {
                is At -> listOf(ins.x)
                is Between -> listOf(ins.x, ins.y, ins.z)
                is From -> listOf(ins.x, ins.y)
            }
        }.toList()
        val locsToIds = idsToLocs.toInvertedMap()

        val equations = locationInstructions.map { ins ->
            val eq = MutableList(idsToLocs.size) { 0 }
            when (ins) {
                is At -> eq.apply {
                    set(locsToIds.getValue(ins.x), 1)
                } to ins.pos

                is Between -> eq.apply {
                    set(locsToIds.getValue(ins.z), 2)
                    set(locsToIds.getValue(ins.x), -1)
                    set(locsToIds.getValue(ins.y), -1)
                } to Vec.ZERO

                is From -> eq.apply {
                    set(locsToIds.getValue(ins.y), 1)
                    set(locsToIds.getValue(ins.x), -1)
                } to ins.vec
            }
        }

        return when (val solution = SystemOfEquationsVec(equations).solve()) {
            is SolutionVec.One -> solution.values.toPlainMap()

            is SolutionVec.Multiple -> solution.dependentVariableEquations
                .filterValues { (coefficients, _, _) -> coefficients.all { it.value == 0 } }
                .mapValues { (_, depVarEq) -> depVarEq.value / depVarEq.divisor }

            SolutionVec.None -> error("unreachable")
        }.mapKeys { (id, _) -> idsToLocs[id] }
    }

    fun part1(locationCoordinates: Map<String, Vec>): String =
        locationCoordinates.getValue("SHOVEL").toAoCFormat()

    fun part2(locationCoordinates: Map<String, Vec>): String =
        locationCoordinates.getValue("X").toAoCFormat()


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
            """.trimIndent(),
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
