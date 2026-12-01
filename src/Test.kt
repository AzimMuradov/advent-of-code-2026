fun <T> test1(expected: T, actual: T) {
    test(partNumber = 1, expected, actual)
}

fun <T> test2(expected: T, actual: T) {
    test(partNumber = 2, expected, actual)
}


private fun <T> test(partNumber: Int, expected: T, actual: T) {
    check(actual == expected) {
        """ |
            |Test of part $partNumber failed:
            |Expected: $expected
            |Actual  : $actual
        """.trimMargin()
    }
}
