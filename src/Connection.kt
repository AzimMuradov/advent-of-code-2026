enum class Connection(
    val char: Char,
    val connects: Set<Vec>,
    val notConnects: Set<Vec>,
) {
    TopBottom(
        char = '|',
        connects = setOf(Vec.MOVE_UP, Vec.MOVE_DOWN),
        notConnects = setOf(Vec.MOVE_LEFT, Vec.MOVE_RIGHT),
    ),
    LeftRight(
        char = '-',
        connects = setOf(Vec.MOVE_LEFT, Vec.MOVE_RIGHT),
        notConnects = setOf(Vec.MOVE_UP, Vec.MOVE_DOWN),
    ),
    TopLeft(
        char = 'J',
        connects = setOf(Vec.MOVE_UP, Vec.MOVE_LEFT),
        notConnects = setOf(Vec.MOVE_DOWN, Vec.MOVE_RIGHT),
    ),
    TopRight(
        char = 'L',
        connects = setOf(Vec.MOVE_UP, Vec.MOVE_RIGHT),
        notConnects = setOf(Vec.MOVE_DOWN, Vec.MOVE_LEFT),
    ),
    BottomLeft(
        char = '7',
        connects = setOf(Vec.MOVE_DOWN, Vec.MOVE_LEFT),
        notConnects = setOf(Vec.MOVE_UP, Vec.MOVE_RIGHT),
    ),
    BottomRight(
        char = 'F',
        connects = setOf(Vec.MOVE_DOWN, Vec.MOVE_RIGHT),
        notConnects = setOf(Vec.MOVE_UP, Vec.MOVE_LEFT),
    );


    companion object {

        val chars: Set<Char> = Connection.entries.mapTo(mutableSetOf(), Connection::char)

        fun from(char: Char): Connection = charToConnection.getValue(char)

        fun fromOrNull(char: Char): Connection? = charToConnection[char]


        private val charToConnection: Map<Char, Connection> = Connection.entries.associateBy(Connection::char)
    }
}
