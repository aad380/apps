const val USAGE = "Usage: native2ascii [-reverse] [-encoding encoding] [inputfile [outputfile]]"

class UsageException(message: String) : Exception(message)

data class Options(
    val reverse: Boolean = false,
    val encoding: String = "UTF-8",
    val inputFile: String? = null,
    val outputFile: String? = null,
)

fun parseOptions(args: Array<String>): Options {
    var reverse = false
    var encoding = "UTF-8"
    val files = mutableListOf<String>()

    var i = 0
    while (i < args.size) {
        val arg = args[i++]
        when {
            arg == "-reverse" -> reverse = true
            arg == "-encoding" -> {
                if (i == args.size) throw UsageException("-encoding requires argument")
                encoding = args[i++]
            }
            arg.startsWith("-") -> throw UsageException("Unknown option: $arg")
            else -> files += arg
        }
    }
    if (files.size > 2) throw UsageException("Too many files")
    return Options(reverse, encoding, files.getOrNull(0), files.getOrNull(1))
}
