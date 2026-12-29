# native2ascii

A Kotlin/Native version of the `native2ascii` tool that was removed in JDK 9.
It turns non-ASCII characters into `\uXXXX` escapes, and back with `-reverse`.

    native2ascii [-reverse] [-encoding encoding] [inputfile [outputfile]]

Without file names it reads standard input and writes standard output.
The input and output may be the same file.
The default encoding is UTF-8. Java names such as `Cp1251`, `KOI8_U` and `ISO8859_1` work too.

## Examples

    $ echo 'title=Привіт 😀' | native2ascii
    title=\u041f\u0440\u0438\u0432\u0456\u0442 \ud83d\ude00

Convert a Windows-1251 file to ASCII, and back:

    native2ascii -encoding Cp1251 messages.txt messages.properties
    native2ascii -reverse -encoding Cp1251 messages.properties messages.txt

Convert a file in place:

    native2ascii messages.properties messages.properties

## Build

| System | Build | Test |
|---|---|---|
| macOS, Apple silicon | `./gradlew linkReleaseExecutableMacosArm64` | `./gradlew macosArm64Test` |
| Linux, x86-64 | `./gradlew linkReleaseExecutableLinuxX64` | `./gradlew linuxX64Test` |
| Linux, ARM64 | `./gradlew linkReleaseExecutableLinuxArm64` | see below |

The program is `build/bin/<target>/releaseExecutable/native2ascii.kexe`, where `<target>` is `macosArm64`,
`linuxX64` or `linuxArm64`. It is a single file that does not need Java. To install it as `native2ascii`:

    sudo install -m 755 build/bin/macosArm64/releaseExecutable/native2ascii.kexe /usr/local/bin/native2ascii

The Linux programs need glibc, so they are not expected to run on Alpine.

macOS builds the Linux programs too, and the Xcode Command Line Tools are enough for it.
The Kotlin/Native compiler does not run on ARM64 Linux, so build that program on another system.

To run the Linux tests with Docker (for x86-64, use `linuxX64`, `LinuxX64` and `linux/amd64`):

    ./gradlew linkDebugTestLinuxArm64
    docker run --rm --platform linux/arm64 -v "$PWD/build/bin/linuxArm64:/app:ro" debian:stable-slim /app/debugTest/test.kexe

## Groovy script

`native2ascii.groovy` does the same on the JVM, with the same options. It needs Groovy and Java 17 or later,
but no build:

    groovy native2ascii.groovy -encoding Cp1251 messages.txt messages.properties

## Source code

- `src/commonMain`: the `\uXXXX` conversion and the command line options, in plain Kotlin.
- `src/nativeMain`: files, encodings (the system `iconv`) and `main`, shared by macOS and Linux.

## Differences from the JDK tool

- The default encoding is always UTF-8.
- With `-reverse`, the input is read as UTF-8, and characters missing in the target encoding become escapes, not `?`.
- `-reverse` also restores characters outside the BMP, such as emoji.
- Malformed input is an error, and the output file is left untouched.
- Line endings are kept as they are.
- Errors go to standard error.
