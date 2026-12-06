plugins {
    `kotlin-dsl`
}

gradlePlugin {
    plugins {
        register("network") {
            id = "whitelabel.network"
            implementationClass = "com.bernardo.whitelabel.core.network.gradle.NetworkPlugin"
        }
    }
}

dependencies {
    // Only to configure `compose.resources` in modules that own a mocks/ folder. The consuming build
    // provides the Compose plugin at runtime.
    compileOnly(libs.compose.gradle.plugin)
    testImplementation(kotlin("test"))
}

tasks.test {
    useJUnitPlatform()
}
