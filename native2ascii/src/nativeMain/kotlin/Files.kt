@file:OptIn(ExperimentalForeignApi::class)

import kotlinx.cinterop.*
import platform.posix.*

class FileException(message: String) : Exception(message)

/** Reads the whole file, or standard input if [path] is null. */
fun readBytes(path: String?): ByteArray {
    val file = if (path == null) stdin else fopen(path, "rb")
    file ?: throw FileException("$path could not be read: ${lastError()}")
    try {
        var data = ByteArray(64 * 1024)
        var size = 0
        while (true) {
            if (size == data.size) data = data.copyOf(size * 2)
            val count = data.usePinned { fread(it.addressOf(size), 1u, (data.size - size).convert(), file) }
            if (count == 0.convert<size_t>()) break
            size += count.toInt()
        }
        if (ferror(file) != 0) throw FileException("${path ?: "Standard input"} could not be read: ${lastError()}")
        return data.copyOf(size)
    } finally {
        if (path != null) fclose(file)
    }
}

/** Writes the whole file, or standard output if [path] is null. */
fun writeBytes(path: String?, data: ByteArray) {
    val file = if (path == null) stdout else fopen(path, "wb")
    file ?: throw FileException("$path could not be written: ${lastError()}")
    val written = if (data.isEmpty()) 0 else data.usePinned { fwrite(it.addressOf(0), 1u, data.size.convert(), file).toInt() }
    // Buffered data may only fail to reach the disk here.
    val flushed = if (path == null) fflush(file) else fclose(file)
    if (written != data.size || flushed != 0) {
        throw FileException("${path ?: "Standard output"} could not be written: ${lastError()}")
    }
}

fun printError(message: String) {
    fputs("$message\n", stderr)
}

private fun lastError(): String = strerror(errno)?.toKString() ?: "unknown error"
