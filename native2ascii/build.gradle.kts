plugins {
    alias(libs.plugins.kotlin.multiplatform)
}

kotlin {
    macosArm64 {
        binaries.executable {
            entryPoint = "main"
        }
        // Lets the program link with the Command Line Tools alone: only full Xcode has the xcodebuild
        // that the compiler asks for a version.
        binaries.all {
            freeCompilerArgs += "-Xoverride-konan-properties=ignoreXcodeVersionCheck=true"
        }
    }

    sourceSets {
        commonTest.dependencies {
            implementation(kotlin("test"))
        }
    }
}
