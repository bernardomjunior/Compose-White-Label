plugins {
    `kotlin-dsl`
}

gradlePlugin {
    plugins {
        register("buildSrc") {
            id = "whitelabel.build-src"
            implementationClass = "com.bernardo.whitelabel.buildsrc.BuildSrcPlugin"
        }
    }
}

dependencies {
    // Only to compile the extensions against the Kotlin and Android DSLs. The consuming build provides
    // both plugins at runtime (the root build.gradle.kts declares them).
    compileOnly(libs.kotlin.gradle.plugin)
    compileOnly(libs.android.gradle.plugin)
}
