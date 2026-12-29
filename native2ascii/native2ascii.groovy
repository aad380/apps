#!/usr/bin/env groovy
// Clone of the native2ascii tool that was removed in JDK 9. Behaves like the Kotlin/Native version here.
// Don't write a backslash followed by "u" in this file, even in comments: Groovy reads it as an escape.
import groovy.transform.CompileStatic
import groovy.transform.Field

import java.nio.ByteBuffer
import java.nio.charset.CharacterCodingException
import java.nio.charset.Charset
import java.nio.charset.CharsetEncoder
import java.nio.file.Files
import java.nio.file.NoSuchFileException
import java.nio.file.Path
import java.util.regex.Pattern

import static java.nio.charset.StandardCharsets.US_ASCII
import static java.nio.charset.StandardCharsets.UTF_8

@Field static final String USAGE = 'Usage: native2ascii [-reverse] [-encoding encoding] [inputfile [outputfile]]'

// An escape, or a backslash with the next character, which is therefore not the start of an escape.
@Field static final Pattern BACKSLASH = Pattern.compile('\\\\(?:u([0-9a-fA-F]{4})|[\\x00-\\x7f])')

boolean reverse = false
String encoding = 'UTF-8'
List<String> files = []

def options = args.iterator()
while (options.hasNext()) {
    String arg = options.next()
    if (arg == '-reverse') {
        reverse = true
    } else if (arg == '-encoding') {
        if (!options.hasNext()) fail("-encoding requires argument\n$USAGE")
        encoding = options.next()
    } else if (arg.startsWith('-')) {
        fail("Unknown option: $arg\n$USAGE")
    } else {
        files << arg
    }
}
if (files.size() > 2) fail("Too many files\n$USAGE")
def (String inputFile, String outputFile) = [files[0], files[1]]

Charset charset = null
try {
    charset = Charset.forName(encoding)
} catch (IllegalArgumentException ignored) {
    fail("native2ascii: Unsupported encoding: $encoding")
}

byte[] input = null
try {
    input = inputFile ? Files.readAllBytes(Path.of(inputFile)) : System.in.readAllBytes()
} catch (IOException e) {
    fail("native2ascii: ${inputFile ?: 'Standard input'} could not be read: ${reason(e)}")
}

// All input is converted before the output is opened, so both may be the same file.
byte[] output = null
Charset inputCharset = reverse ? UTF_8 : charset // escaped text is normally plain ASCII
try {
    String text = inputCharset.newDecoder().decode(ByteBuffer.wrap(input)) // unlike new String(), fails on bad input
    output = reverse ? unescape(text, charset.newEncoder()).getBytes(charset) : escape(text, null).getBytes(US_ASCII)
} catch (CharacterCodingException ignored) {
    fail("native2ascii: Input is not valid ${reverse ? 'UTF-8' : encoding} text")
} catch (UnsupportedOperationException ignored) {
    fail("native2ascii: Text cannot be written in $encoding")
}

try {
    if (outputFile) {
        Files.write(Path.of(outputFile), output)
    } else {
        System.out.write(output)
        System.out.flush()
    }
} catch (IOException e) {
    fail("native2ascii: ${outputFile ?: 'Standard output'} could not be written: ${reason(e)}")
}

/** Escapes the non-ASCII characters that the encoder lacks, or all of them if there is no encoder. */
@CompileStatic
static String escape(String text, CharsetEncoder encoder) {
    def result = new StringBuilder(text.length())
    int i = 0
    while (i < text.length()) {
        // Characters outside the BMP are two chars, and can only be encoded together.
        int end = text.offsetByCodePoints(i, 1)
        if (text.charAt(i) < 128 || encoder?.canEncode(text.subSequence(i, end))) {
            result.append(text, i, end)
        } else {
            for (int j = i; j < end; j++) {
                result.append('\\').append('u').append(HexFormat.of().toHexDigits(text.charAt(j)))
            }
        }
        i = end
    }
    return result
}

/** Replaces escapes with characters, except for those that the encoder lacks. */
@CompileStatic
static String unescape(String text, CharsetEncoder encoder) {
    String unescaped = BACKSLASH.matcher(text).replaceAll { java.util.regex.MatchResult match ->
        String hex = match.group(1)
        java.util.regex.Matcher.quoteReplacement(hex ? String.valueOf((char) Integer.parseInt(hex, 16)) : match.group())
    }
    return escape(unescaped, encoder)
}

static String reason(IOException e) {
    e instanceof NoSuchFileException ? 'No such file or directory' : e.message
}

static void fail(String message) {
    System.err.println(message)
    System.exit(1)
}
