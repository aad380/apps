import kotlin.test.Test
import kotlin.test.assertEquals

class EscapesTest {
    private fun unescape(text: String) = unescapeFromAscii(text) { true }

    @Test
    fun escapesOnlyNonAscii() {
        assertEquals("name=\\u041f\\u0440\\u0438\\u0432\\u0456\\u0442\t\\n\u007f", escapeToAscii("name=Привіт\t\\n\u007f"))
        assertEquals("\\u00e9 \\ud83d\\ude00", escapeToAscii("é 😀"))
    }

    @Test
    fun unescapes() {
        assertEquals("Привіт, 😀!", unescape("\\u041f\\u0440\\u0438\\u0432\\u0456\\u0442, \\uD83D\\uDE00!"))
    }

    @Test
    fun keepsWhatIsNotAnEscape() {
        for (text in listOf("\\", "\\u", "\\u04", "\\u04zz", "\\n", "a\\\\u0041", "C:\\temp\\")) {
            assertEquals(text, unescape(text))
        }
        assertEquals("\\nї", unescape("\\n\\u0457"))
        assertEquals("\\\\ї", unescape("\\\\\\u0457"))
    }

    @Test
    fun keepsEscapesThatCannotBeEncoded() {
        assertEquals("ї\\u4e2d\\u4e2d", unescapeFromAscii("\\u0457\\u4e2d中") { it != "中" })
        assertEquals("\\ud83d!\\ude00", unescape("\\ud83d!\\ude00"))
    }
}
