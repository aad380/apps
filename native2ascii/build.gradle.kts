import org.jetbrains.kotlin.gradle.plugin.mpp.KotlinNativeTarget

plugins {
    alias(libs.plugins.kotlin.multiplatform)
}

kotlin {
    macosArm64()
    linuxX64()
    linuxArm64()

    targets.withType<KotlinNativeTarget>().configureEach {
        binaries.executable {
            entryPoint = "main"
        }
    }

    macosArm64().binaries.all {
        // Lets the program link with the Command Line Tools alone: only full Xcode has the xcodebuild
        // that the compiler asks for a version.
        freeCompilerArgs += "-Xoverride-konan-properties=ignoreXcodeVersionCheck=true"
    }

    listOf(linuxX64(), linuxArm64()).forEach { target ->
        target.binaries.all {
            // Drops unused libraries such as libcrypt.so.1, which many distributions no longer install.
            linkerOpts("--as-needed")
        }
    }

    sourceSets {
        commonTest.dependencies {
            implementation(kotlin("test"))
        }
    }
}
