import kotlin.system.exitProcess

fun main(args: Array<String>) {
    try {
        val options = parseOptions(args)
        // All input is converted before the output is opened, so both may be the same file.
        writeBytes(options.outputFile, convert(readBytes(options.inputFile), options))
    } catch (e: UsageException) {
        printError("${e.message}\n$USAGE")
        exitProcess(1)
    } catch (e: CharsetException) {
        printError("native2ascii: ${e.message}")
        exitProcess(1)
    } catch (e: FileException) {
        printError("native2ascii: ${e.message}")
        exitProcess(1)
    }
}

fun convert(input: ByteArray, options: Options): ByteArray = Charset(options.encoding).use { charset ->
    if (options.reverse) {
        val text = Charset("UTF-8").use { it.decode(input) } // normally plain ASCII
        charset.encode(unescapeFromAscii(text, charset::canEncode))
    } else {
        escapeToAscii(charset.decode(input)).encodeToByteArray()
    }
}
