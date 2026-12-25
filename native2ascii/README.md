# native2ascii

A Kotlin/Native version of the `native2ascii` tool that was removed in JDK 9.
It turns non-ASCII characters into `\uXXXX` escapes, and back with `-reverse`.

    native2ascii [-reverse] [-encoding encoding] [inputfile [outputfile]]

Without file names it reads standard input and writes standard output.
The input and output may be the same file.

## Build (macOS on Apple silicon)

    ./gradlew macosArm64Test linkReleaseExecutableMacosArm64

The program is `build/bin/macosArm64/releaseExecutable/native2ascii.kexe`.
The Xcode Command Line Tools are enough.

## Differences from the JDK tool

- The default encoding is always UTF-8.
- With `-reverse`, the input is read as UTF-8, and characters missing in the target encoding become escapes, not `?`.
- `-reverse` also restores characters outside the BMP, such as emoji.
- Malformed input is an error, and the output file is left untouched.
- Line endings are kept as they are.
- Errors go to standard error.
