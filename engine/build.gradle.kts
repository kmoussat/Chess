plugins {
    id("org.jetbrains.kotlin.jvm")
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }
}

dependencies {
    testImplementation(kotlin("test"))
}

tasks.test {
    useJUnit()
    maxHeapSize = "1g"
}

tasks.register<JavaExec>("generatePuzzles") {
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("chess.engine.PuzzleGeneratorKt")
    workingDir = projectDir
}

tasks.register<JavaExec>("generatePawnEndings") {
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("chess.engine.PawnEndingGeneratorKt")
    workingDir = projectDir
}
