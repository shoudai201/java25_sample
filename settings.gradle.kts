plugins {
    // Gradle が必要な JDK を自動ダウンロードする Foojay Toolchain Resolver
    id("org.gradle.toolchains.foojay-resolver-convention") version "0.9.0"
}

rootProject.name = "java-version-comparison"
include("java24", "java25")
