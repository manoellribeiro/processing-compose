package manoellribeiro.dev.processing

import kotlin.time.Clock
import kotlin.time.ExperimentalTime
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.number
import kotlinx.datetime.toLocalDateTime

// Processing's clock functions, in the device's time zone. For time since the sketch started,
// use Sketch.millis().

/** 0 to 59. */
fun second(): Int = now().second
/** 0 to 59. */
fun minute(): Int = now().minute
/** 0 to 23. */
fun hour(): Int = now().hour
/** Day of the month, 1 to 31. */
fun day(): Int = now().day
/** 1 to 12. */
fun month(): Int = now().month.number
fun year(): Int = now().year

@OptIn(ExperimentalTime::class)
private fun now(): LocalDateTime = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
