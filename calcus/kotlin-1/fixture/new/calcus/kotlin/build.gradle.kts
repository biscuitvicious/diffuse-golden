plugins {
    kotlin("jvm") version "2.4.21"
    application
}

group = "calcus"
version = "1.0.0"

repositories {
    mavenCentral()
}

kotlin {
    jvmToolchain(25)
    compilerOptions {
        allWarningsAsErrors.set(true)
    }
}

application {
    mainClass.set("calcus.Main")
}

val unitTest = tasks.register<JavaExec>("unitTest") {
    group = "verification"
    description = "Runs the zero-dependency calcus unit test suite."
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("calcus.CalcusTest")
}

tasks.named("check") {
    dependsOn(unitTest)
}
