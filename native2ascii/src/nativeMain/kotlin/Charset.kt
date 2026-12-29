@file:OptIn(ExperimentalForeignApi::class)

import kotlinx.cinterop.*
import platform.iconv.iconv
import platform.iconv.iconv_close
import platform.iconv.iconv_open
import platform.iconv.iconv_t
import platform.posix.E2BIG
import platform.posix.errno
import platform.posix.size_tVar

class CharsetException(message: String) : Exception(message)

/** Converts between bytes in the given encoding and Kotlin strings, using the system iconv. */
class Charset(private val name: String) : AutoCloseable {
    private val decoder = Iconv(from = name, to = UTF_16)
    private val encoder = try {
        Iconv(from = UTF_16, to = name)
    } catch (e: CharsetException) {
        decoder.close()
        throw e
    }
    private val encodable = HashMap<String, Boolean>()

    fun decode(bytes: ByteArray): String {
        val utf16 = decoder.convert(bytes) ?: throw CharsetException("Input is not valid $name text")
        return CharArray(utf16.size / 2) { i ->
            ((utf16[2 * i].toInt() and 0xff) or ((utf16[2 * i + 1].toInt() and 0xff) shl 8)).toChar()
        }.concatToString()
    }

    fun encode(text: String): ByteArray =
        encoder.convert(text.toUtf16()) ?: throw CharsetException("Text cannot be written in $name")

    fun canEncode(character: String): Boolean =
        encodable.getOrPut(character) { encoder.convert(character.toUtf16()) != null }

    override fun close() {
        decoder.close()
        encoder.close()
    }

    private fun String.toUtf16() = ByteArray(length * 2) { i ->
        (this[i / 2].code shr (8 * (i % 2))).toByte()
    }

    private companion object {
        const val UTF_16 = "UTF-16LE"
    }
}

private class Iconv(from: String, to: String) : AutoCloseable {
    private val handle: iconv_t? = open(from, to)
        // Java also has names like KOI8_U and ISO8859_1, which iconv spells with a hyphen.
        ?: open(from.replace('_', '-'), to.replace('_', '-'))
        ?: throw CharsetException("Unsupported encoding: ${if (to == "UTF-16LE") from else to}")

    // iconv_open reports failure as (iconv_t) -1.
    private fun open(from: String, to: String): iconv_t? = iconv_open(to, from).takeIf { it.toLong() != -1L }

    /** Returns null if the input is malformed or has characters the target encoding lacks. */
    fun convert(input: ByteArray): ByteArray? {
        if (input.isEmpty()) return input
        iconv(handle, null, null, null, null) // back to the initial state

        var output = ByteArray(input.size * 2 + 16)
        var written = 0
        input.usePinned { source ->
            memScoped {
                val inPointer = alloc<CPointerVar<ByteVar>> { value = source.addressOf(0) }
                val inLeft = alloc<size_tVar> { value = input.size.convert() }
                var flushing = false
                while (true) {
                    val result = output.usePinned { target ->
                        val outPointer = alloc<CPointerVar<ByteVar>> { value = target.addressOf(written) }
                        val outLeft = alloc<size_tVar> { value = (output.size - written).convert() }
                        val count = if (flushing) {
                            iconv(handle, null, null, outPointer.ptr, outLeft.ptr)
                        } else {
                            iconv(handle, inPointer.ptr, inLeft.ptr, outPointer.ptr, outLeft.ptr)
                        }
                        val error = errno
                        written = output.size - outLeft.value.toInt()
                        when {
                            count == 0.convert<platform.posix.size_t>() -> Result.DONE
                            count == platform.posix.size_t.MAX_VALUE && error == E2BIG -> Result.OUTPUT_FULL
                            // Either an error, or characters replaced with something similar.
                            else -> Result.FAILED
                        }
                    }
                    when (result) {
                        Result.FAILED -> return null
                        // Always leaves free space, so that addressOf(written) stays in bounds.
                        Result.OUTPUT_FULL -> output = output.copyOf(output.size * 2)
                        Result.DONE -> {
                            if (flushing) break
                            flushing = true
                            if (written == output.size) output = output.copyOf(output.size + 16)
                        }
                    }
                }
            }
        }
        return output.copyOf(written)
    }

    override fun close() {
        iconv_close(handle)
    }

    private enum class Result { DONE, OUTPUT_FULL, FAILED }
}
