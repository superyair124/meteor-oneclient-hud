plugins {
    alias(libs.plugins.fabric.loom)
}

group = "dev.aurorahud"
version = "1.11.0"
base { archivesName = "meteor-oneclient-hud" }

repositories {
    mavenCentral()
    maven("https://repo.polyfrost.org/releases") {
        content { includeGroup("org.polyfrost") }
    }
    maven("https://maven.meteordev.org/releases")
    maven("https://maven.meteordev.org/snapshots")
    exclusiveContent {
        forRepository { maven("https://api.modrinth.com/maven") }
        filter { includeGroup("maven.modrinth") }
    }
}

val oneConfigBundle by configurations.creating

dependencies {
    minecraft(libs.minecraft)
    implementation(libs.fabric.loader)
    implementation(libs.meteor.client)
    add(oneConfigBundle.name, "maven.modrinth:AibBIVmj:y0mXP4fT")
    compileOnly(fileTree(layout.buildDirectory.dir("oneconfig-api")) { include("*.jar") })
    compileOnly("org.jetbrains.kotlin:kotlin-stdlib:2.2.21")
    compileOnly("org.polyfrost:polycompose-core:3.2.2") { isTransitive = false }
}

val extractOneConfigApi by tasks.registering(Copy::class) {
    from({ zipTree(oneConfigBundle.singleFile) })
    include("META-INF/jars/*.jar")
    eachFile { path = name }
    includeEmptyDirs = false
    into(layout.buildDirectory.dir("oneconfig-api"))
}

java { toolchain { languageVersion.set(JavaLanguageVersion.of(25)) } }

tasks.compileJava { dependsOn(extractOneConfigApi) }
tasks.processResources {
    inputs.property("version", project.version)
    filesMatching("fabric.mod.json") { expand("version" to project.version) }
}


