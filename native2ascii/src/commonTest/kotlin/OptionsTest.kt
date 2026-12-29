import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class OptionsTest {
    @Test
    fun parses() {
        assertEquals(Options(), parseOptions(arrayOf()))
        assertEquals(
            Options(reverse = true, encoding = "CP1251", inputFile = "in", outputFile = "out"),
            parseOptions(arrayOf("-reverse", "in", "-encoding", "CP1251", "out")),
        )
    }

    @Test
    fun rejectsBadArguments() {
        for (args in listOf(arrayOf("-encoding"), arrayOf("-foo"), arrayOf("a", "b", "c"))) {
            assertFailsWith<UsageException> { parseOptions(args) }
        }
    }
}
