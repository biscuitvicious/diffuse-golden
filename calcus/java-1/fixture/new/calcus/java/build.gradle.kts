plugins {
    java
    application
}

group = "calcus"
version = "1.0.0"

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(25))
    }
}

application {
    mainClass.set("calcus.Main")
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.compilerArgs.addAll(listOf("-Xlint:all", "-Werror"))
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
