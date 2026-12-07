data class SystemOfEquationsVec(val equations: List<Pair<List<Int>, Vec>>) {

//    override fun toString(): String {
//        val padLength = equations.maxOf { equation ->
//            equation.map(Int::toString).maxOf(String::length)
//        }
//        return equations.withIndex().joinToString("\n") { (i, equation) ->
//            val (leftBorder, rightBorder) = when (i) {
//                0 -> "/" to "\\"
//                equations.lastIndex -> "\\" to "/"
//                else -> "|" to "|"
//            }
//            val (coefficients, value) = equation
//                .map(Int::toString)
//                .map { it.padStart(padLength) }
//                .splitAt(equation.lastIndex)
//
//            val lineParts = listOf(leftBorder) + coefficients + listOf("|") + value + listOf(rightBorder)
//
//            lineParts.joinToString(" ")
//        }
//    }
}


sealed class SolutionVec {

    data class One(val values: List<Vec>) : SolutionVec()

    data class Multiple(
        val dependentVariableIndices: List<Int>,
        val freeVariableIndices: List<Int>,
        val dependentVariableEquations: Map<Int, DependentVariableEquationVec>,
    ) : SolutionVec()

    // TODO : Implement Solution.None case for future uses
    data object None : SolutionVec()
}

// x = (k_0 * v_0 + ... + k_n * v_n + v) / d, x in Nat
data class DependentVariableEquationVec(
    val coefficients: Map<Int, Int>,
    val value: Vec,
    val divisor: Int,
) {

    fun solveOrNull(values: Map<Int, Vec>): Vec? {
        val sum = coefficients.map { (i, k) -> k * values.getValue(i) }.reduce { acc, v -> acc + v } + value

        return if (sum.x % divisor == 0 && sum.y % divisor == 0) {
            sum / divisor
        } else {
            null
        }
    }
}


fun SystemOfEquationsVec.solve(): SolutionVec {
    val resultingEquations = mutableListOf<Pair<List<Int>, Vec>>()
    val depVarIndices = mutableListOf<Int>()
    val freeVarIndices = mutableListOf<Int>()

    val equations = equations.mapTo(mutableListOf(), ::simplify)

    for (varI in equations.first().first.indices) {
        val equation = run {
            val index = equations.indexOfFirstOrNull { eq -> eq.first[varI] != 0 } ?: run {
                freeVarIndices += varI
                continue
            }
            equations.removeAt(index)
        }
        resultingEquations += equation

        subtractAndSimplify(equations, equation, varIndex = varI)
        depVarIndices += varI
    }

    for ((varI, eqI) in (depVarIndices zip resultingEquations.indices).reversed()) {
        subtractAndSimplify(
            equations = resultingEquations.subList(0, eqI),
            equation = resultingEquations[eqI],
            varIndex = varI,
        )
    }

    return if (freeVarIndices.isNotEmpty()) {
        SolutionVec.Multiple(
            dependentVariableIndices = depVarIndices,
            freeVariableIndices = freeVarIndices,
            dependentVariableEquations = (depVarIndices zip resultingEquations).toMap()
                .mapValues { (varI, eq) ->
                    DependentVariableEquationVec(
                        coefficients = eq.first
                            .mapIndexed { i, k -> i to k }.toMap()
                            .filterKeys(freeVarIndices::contains),
                        value = -eq.second,
                        divisor = -eq.first[varI],
                    )
                },
        )
    } else {
        SolutionVec.One(
            values = resultingEquations.mapIndexed { i, eq -> eq.second / eq.first[i] },
        )
    }
}

private fun simplify(equation: Pair<List<Int>, Vec>): Pair<List<Int>, Vec> {
    val gcd = gcd(*(equation.first + equation.second.toPair().toList()).toIntArray())
    val ks = if (gcd != 0) equation.first.map { it / gcd } else equation.first
    val rhs = if (gcd != 0) equation.second / gcd else equation.second
    return ks to rhs
}

private fun subtractAndSimplify(
    equations: MutableList<Pair<List<Int>, Vec>>,
    equation: Pair<List<Int>, Vec>,
    varIndex: Int,
) {
    fun subtract(eqA: Pair<List<Int>, Vec>, eqB: Pair<List<Int>, Vec>, varI: Int): Pair<List<Int>, Vec> {
        val multA = eqB.first[varI]
        val multB = eqA.first[varI]
        val ks = eqA.first.zip(eqB.first) { kA, kB -> multA * kA - multB * kB }
        val rhs = multA * eqA.second - multB * eqB.second
        return ks to rhs
    }
    for ((i, eq) in equations.withIndex()) {
        equations[i] = simplify(equation = subtract(eq, equation, varIndex))
    }
}
