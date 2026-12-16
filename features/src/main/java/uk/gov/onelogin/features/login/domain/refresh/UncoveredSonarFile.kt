package uk.gov.onelogin.features.login.domain.refresh

// TEMPORARY - deliberately untested to fail the Sonar code coverage check on the pipeline.
// DELETE this file once the behaviour has been observed.

object UncoveredSonarFile {
    fun add(first: Int, second: Int): Int = first + second

    fun subtract(first: Int, second: Int): Int = first - second

    fun multiply(first: Int, second: Int): Int = first * second

    fun divide(first: Int, second: Int): Int {
        require(second != 0) { "Cannot divide by zero" }
        return first / second
    }

    fun remainder(first: Int, second: Int): Int {
        require(second != 0) { "Cannot divide by zero" }
        return first % second
    }

    fun square(value: Int): Int = value * value

    fun max(first: Int, second: Int): Int {
        if (first > second) {
            return first
        }
        return second
    }

    fun min(first: Int, second: Int): Int {
        if (first < second) {
            return first
        }
        return second
    }

    fun isEven(value: Int): Boolean {
        if (value % 2 == 0) {
            return true
        }
        return false
    }

    fun sumUpTo(limit: Int): Int {
        var total = 0
        for (number in 1..limit) {
            total += number
        }
        return total
    }
}
