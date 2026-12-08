package manoellribeiro.dev.processing

import kotlin.test.Test
import kotlin.test.assertEquals

/** Expected values come from Processing's NumberFormat in Locale.US on a JVM. */
class NumberFormattingTest {
    @Test
    fun integers() {
        assertEquals("0042", nf(42, 4))
        assertEquals("-0005", nf(-5, 4))
        assertEquals("1,234,567", nfc(1234567))
        assertEquals(" 0042", nfs(42, 4))
        assertEquals("+0042", nfp(42, 4))
        assertEquals(listOf("01", "12"), nf(intArrayOf(1, 12), 2).toList())
    }

    @Test
    fun floats() {
        assertEquals("003.14", nf(3.14159f, 3, 2))
        assertEquals("-000.00", nf(-0.001f, 3, 2))
        assertEquals("002.50", nf(2.5f, 3, 2))
        assertEquals("000.12", nf(0.125f, 3, 2))
        assertEquals("1.235", nf(1.23456f, 0, 0))
        assertEquals("2.5", nf(2.5f, 0, 0))
        assertEquals("0.001", nf(0.0005f, 0, 0))
        assertEquals("1,234.50", nfc(1234.5f, 2))
        assertEquals("-1,234,567.25", nfc(-1234567.25f, 2))
        assertEquals("-1.50", nfp(-1.5f, 0, 2))
    }

    @Test
    fun hexAndBinary() {
        assertEquals("FFFFFFFF", hex(-1))
        assertEquals("FF", hex((-1).toByte()))
        assertEquals("0041", hex('A'))
        assertEquals("00FF", hex(255, 4))
        assertEquals(-1, unhex("FFFFFFFF"))
        assertEquals("00000101", binary(5.toByte()))
        assertEquals("101", binary(5, 3))
        assertEquals(5, unbinary("101"))
    }
}
