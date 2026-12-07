package com.zacksimpson.measure.data

// a tapped history result waiting for the calculator it came from to open and
// pick it up. history screens can't hand a value to a screen they navigate to, so
// it's parked here for that screen's view model to take once.
object PendingHistoryResult {
    private var value: String? = null

    fun set(result: String) {
        value = result
    }

    fun take(): String? = value.also { value = null }
}
