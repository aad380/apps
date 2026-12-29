# native2ascii

Clone of the JDK 8 `native2ascii` tool in Kotlin/Native, for macOS and Linux.
A pet project for trying the technology. Usage and build commands are in `README.md`.

## Commands

Standalone Gradle project: run from this directory, there is no root build.

Check everything on a Mac (one Gradle call, the targets build in parallel):

    ./gradlew macosArm64Test linkReleaseExecutableMacosArm64 \
      linkReleaseExecutableLinuxX64 linkReleaseExecutableLinuxArm64 \
      linkDebugTestLinuxX64 linkDebugTestLinuxArm64 --parallel

On a Mac Gradle only links the Linux tests. Run them in Docker, see `README.md`.
Do so after changes in `nativeMain`: glibc and macOS have different `iconv`s.

## Design

- `commonMain` is pure Kotlin: `Escapes.kt` (the conversion), `Options.kt`.
- `nativeMain` is POSIX code shared by all targets: `Charset.kt` (`iconv`),
  `Files.kt`, `Main.kt`. There is no per-system code; keep it so if possible.
- The whole input is converted in memory before the output is opened. This is
  what allows the same file for both, and keeps the output on bad input.

- `native2ascii.groovy` is a separate JVM version with the same behaviour, down to
  the error messages. Change both together and compare their output.

## Easy to break

- In the Groovy script never write a backslash followed by `u`, even in a comment:
  Groovy reads it as an escape before parsing.
- A backslash takes the next character with it, so `\\u0041` is not an escape.
  This matches `A2NFilter` in JDK 8. The deliberate differences from the JDK tool
  are listed in `README.md`.
- A surrogate pair must be encoded as one string: a lone surrogate never can be.
- `iconv` may replace a character with a similar one and return a positive count
  instead of an error. `Iconv.convert` treats any non-zero result as a failure.
- `iconv_open` fails with -1, not null.
- Java encoding names with `_` are retried with `-`, but only after the name as
  given: `Shift_JIS` needs its underscore.

## Build settings that look odd

- `ignoreXcodeVersionCheck`: without it linking for macOS fails unless full Xcode
  is installed, as the compiler runs `xcodebuild -version`.
- `--as-needed` for Linux: without it the program needs `libcrypt.so.1`, which
  many distributions do not install.
- Many `could not open ... .a.o` warnings when linking the macOS debug tests are
  harmless.
