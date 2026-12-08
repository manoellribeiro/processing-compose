package manoellribeiro.dev.processing

import kotlin.math.abs
import kotlin.math.pow
import kotlin.math.round

// Processing's nf, nfc, nfs, nfp, hex, binary, unhex and unbinary. Processing formats with the
// device's locale; these always use "." for decimals and "," for thousands, so a sketch prints
// the same everywhere. Rounding is half-to-even, like Processing's NumberFormat.

/** [num] with at least [digits] integer digits, padded with zeros: `nf(42, 4)` is "0042". */
fun nf(num: Int, digits: Int): String = formatInt(num, digits, grouping = false)

/**
 * [num] with at least [left] integer digits and exactly [right] decimals; 0 for either keeps
 * Processing's defaults (one integer digit, up to three decimals).
 */
fun nf(num: Float, left: Int, right: Int): String = formatFloat(num, left, right, grouping = false)

/** [num] with commas between thousands: `nfc(1234567)` is "1,234,567". */
fun nfc(num: Int): String = formatInt(num, 0, grouping = true)

/** [num] with commas between thousands and exactly [right] decimals. */
fun nfc(num: Float, right: Int): String = formatFloat(num, 0, right, grouping = true)

/** Like [nf], with a space in front of positive numbers so columns of numbers line up. */
fun nfs(num: Int, digits: Int): String = if (num < 0) nf(num, digits) else " " + nf(num, digits)
fun nfs(num: Float, left: Int, right: Int): String = if (num < 0) nf(num, left, right) else " " + nf(num, left, right)

/** Like [nf], with a "+" in front of positive numbers. */
fun nfp(num: Int, digits: Int): String = if (num < 0) nf(num, digits) else "+" + nf(num, digits)
fun nfp(num: Float, left: Int, right: Int): String = if (num < 0) nf(num, left, right) else "+" + nf(num, left, right)

fun nf(num: IntArray, digits: Int): Array<String> = Array(num.size) { nf(num[it], digits) }
fun nf(num: FloatArray, left: Int, right: Int): Array<String> = Array(num.size) { nf(num[it], left, right) }
fun nfc(num: IntArray): Array<String> = Array(num.size) { nfc(num[it]) }
fun nfc(num: FloatArray, right: Int): Array<String> = Array(num.size) { nfc(num[it], right) }
fun nfs(num: IntArray, digits: Int): Array<String> = Array(num.size) { nfs(num[it], digits) }
fun nfs(num: FloatArray, left: Int, right: Int): Array<String> = Array(num.size) { nfs(num[it], left, right) }
fun nfp(num: IntArray, digits: Int): Array<String> = Array(num.size) { nfp(num[it], digits) }
fun nfp(num: FloatArray, left: Int, right: Int): Array<String> = Array(num.size) { nfp(num[it], left, right) }

/** [value] in hexadecimal, upper case, as 2 digits. */
fun hex(value: Byte): String = hex(value.toInt(), 2)
/** [value]'s code in hexadecimal, upper case, as 4 digits. */
fun hex(value: Char): String = hex(value.code, 4)
/** [value] in hexadecimal, upper case, as 8 digits; negative numbers in two's complement. */
fun hex(value: Int): String = hex(value, 8)
/** The last [digits] (at most 8) hexadecimal digits of [value], padded with zeros. */
fun hex(value: Int, digits: Int): String = fit(value.toUInt().toString(16).uppercase(), minOf(digits, 8))

/** Parses hexadecimal text; values above 0x7FFFFFFF wrap to negative, as in Processing. */
fun unhex(text: String): Int = text.toLong(16).toInt()

fun binary(value: Byte): String = binary(value.toInt(), 8)
fun binary(value: Char): String = binary(value.code, 16)
fun binary(value: Int): String = binary(value, 32)
/** The last [digits] (at most 32) binary digits of [value], padded with zeros. */
fun binary(value: Int, digits: Int): String = fit(value.toUInt().toString(2), minOf(digits, 32))

fun unbinary(text: String): Int = text.toInt(2)

private fun fit(text: String, digits: Int): String =
    if (text.length > digits) text.takeLast(digits) else text.padStart(digits, '0')

private fun formatInt(num: Int, minIntegerDigits: Int, grouping: Boolean): String {
    val digits = abs(num.toLong()).toString().padStart(minIntegerDigits, '0')
    return (if (num < 0) "-" else "") + if (grouping) group(digits) else digits
}

private fun formatFloat(num: Float, left: Int, right: Int, grouping: Boolean): String {
    if (num.isNaN()) return "NaN"
    if (num.isInfinite()) return if (num > 0) "∞" else "-∞"
    val minIntegerDigits = if (left != 0) left else 1
    val maxFractionDigits = if (right != 0) right else 3
    val minFractionDigits = if (right != 0) right else 0

    val scale = 10.0.pow(maxFractionDigits)
    val scaled = round(abs(num.toDouble()) * scale)
    // Too large for a Long: a Float has no decimals left at this size anyway.
    if (scaled >= Long.MAX_VALUE.toDouble()) return num.toString()
    val total = scaled.toLong()
    val unit = scale.toLong()

    val integerDigits = (total / unit).toString().padStart(minIntegerDigits, '0')
    val fractionDigits = (total % unit).toString().padStart(maxFractionDigits, '0')
        .trimEnd('0').padEnd(minFractionDigits, '0')
    val negative = num < 0f || (num == 0f && 1f / num < 0f)

    return buildString {
        if (negative) append('-')
        append(if (grouping) group(integerDigits) else integerDigits)
        if (fractionDigits.isNotEmpty()) append('.').append(fractionDigits)
    }
}

private fun group(digits: String): String =
    digits.reversed().chunked(3).joinToString(",").reversed()
