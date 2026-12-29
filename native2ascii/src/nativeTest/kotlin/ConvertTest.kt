import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class ConvertTest {
    private val cp1251 = Options(encoding = "CP1251")
    private val hello = byteArrayOf(0xcf.toByte(), 0xf0.toByte(), 0xe8.toByte(), 0xe2.toByte(), 0xb3.toByte(), 0xf2.toByte())
    private val escaped = "\\u041f\\u0440\\u0438\\u0432\\u0456\\u0442"

    @Test
    fun convertsCp1251BothWays() {
        assertEquals(escaped, convert(hello, cp1251).decodeToString())
        assertContentEquals(hello, convert(escaped.encodeToByteArray(), cp1251.copy(reverse = true)))
    }

    @Test
    fun keepsEscapesMissingInTheEncoding() {
        val text = "\\u4e2d \\ud83d\\ude00"
        assertEquals(text, convert(text.encodeToByteArray(), cp1251.copy(reverse = true)).decodeToString())
    }

    @Test
    fun roundTripsLargeUtf8() {
        val text = "Їжак 😀 中\r\n".repeat(50_000).encodeToByteArray()
        assertContentEquals(text, convert(convert(text, Options()), Options(reverse = true)))
    }

    @Test
    fun acceptsJavaEncodingNames() {
        for (name in listOf("Cp1251", "windows-1251", "UTF8", "ISO8859_1", "KOI8_U", "Shift_JIS")) {
            assertEquals("A", convert(byteArrayOf(0x41), Options(encoding = name)).decodeToString())
        }
    }

    @Test
    fun handlesEmptyInput() {
        assertEquals(0, convert(byteArrayOf(), Options()).size)
    }

    @Test
    fun rejectsBadInput() {
        assertFailsWith<CharsetException> { convert(hello, Options()) }
        assertFailsWith<CharsetException> { convert(hello, Options(encoding = "no-such")) }
    }
}
