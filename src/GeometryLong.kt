data class VecLong(val x: Long, val y: Long) {

    override fun toString(): String = "(x=$x, y=$y)"


    companion object {

        val ZERO: VecLong = VecLong(x = 0, y = 0)

        val MOVE_UP: VecLong = VecLong(x = 0, y = -1)
        val MOVE_DOWN: VecLong = VecLong(x = 0, y = 1)
        val MOVE_RIGHT: VecLong = VecLong(x = 1, y = 0)
        val MOVE_LEFT: VecLong = VecLong(x = -1, y = 0)

        val MOVES: List<VecLong> = listOf(MOVE_UP, MOVE_DOWN, MOVE_RIGHT, MOVE_LEFT)
    }
}


// Operators

// VecLong

operator fun VecLong.unaryPlus() = VecLong(x, y)

operator fun VecLong.unaryMinus() = VecLong(-x, -y)

operator fun Long.times(vec: VecLong) = VecLong(this * vec.x, this * vec.y)

operator fun VecLong.times(k: Long) = VecLong(x * k, y * k)

operator fun VecLong.div(k: Long) = VecLong(x / k, y / k)

operator fun VecLong.plus(other: VecLong) = VecLong(x + other.x, y + other.y)

operator fun VecLong.minus(other: VecLong) = VecLong(x - other.x, y - other.y)


// Pair interop

fun VecLong.toPair(): Pair<Long, Long> = x to y

fun Pair<Long, Long>.toVecLong(): VecLong = VecLong(first, second)


// Other

fun positionsList(a: VecLong, b: VecLong): List<VecLong> {
    val (fromX, toX) = if (a.x < b.x) a.x to b.x else b.x to a.x
    val (fromY, toY) = if (a.y < b.y) a.y to b.y else b.y to a.y

    return (fromX..toX).flatMap { x -> (fromY..toY).map { y -> VecLong(x, y) } }
}

fun positionsSeq(a: VecLong, b: VecLong): Sequence<VecLong> = sequence {
    val (fromX, toX) = if (a.x < b.x) a.x to b.x else b.x to a.x
    val (fromY, toY) = if (a.y < b.y) a.y to b.y else b.y to a.y

    for (x in fromX..toX) {
        for (y in fromY..toY) {
            yield(VecLong(x, y))
        }
    }
}
