import java.util.Properties

plugins {
    `java-library`
}

// The version and the library versions are those of the main mod.
val shared = Properties().apply { file("../gradle.properties").inputStream().use(::load) }

group = "dev.wayfarers.remap"
version = "${shared["mod_version"]}+mc${shared["minecraft_version"]}"

base {
    archivesName.set("WayfarersRemap")
}

repositories {
    mavenCentral()
}

dependencies {
    // At run time Fabric Loader brings these.
    compileOnly("org.ow2.asm:asm:9.9")
    compileOnly("org.ow2.asm:asm-tree:9.9")
    compileOnly("org.ow2.asm:asm-commons:9.9")

    testImplementation("org.ow2.asm:asm:9.9")
    testImplementation("org.ow2.asm:asm-tree:9.9")
    testImplementation("org.ow2.asm:asm-commons:9.9")
    testImplementation("org.junit.jupiter:junit-jupiter:5.13.4")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher:1.13.4")
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.release.set(21)
}

tasks.processResources {
    val version = project.version.toString()
    inputs.property("version", version)
    filesMatching("fabric.mod.json") { expand("version" to version) }
}

tasks.jar {
    from("../LICENSE")
    isPreserveFileTimestamps = false
    isReproducibleFileOrder = true
}

tasks.test {
    useJUnitPlatform()
}
