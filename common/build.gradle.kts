plugins {
    id("java")
    id("org.spongepowered.gradle.vanilla") version "0.2.1-SNAPSHOT"
    id("maven-publish")
}

repositories {
    mavenCentral()
    maven("https://repo.spongepowered.org/repository/maven-public/") { name = "Sponge" }
}

minecraft {
    version(sc.current.version)
}

dependencies {
    compileOnly("org.spongepowered:mixin:0.8.5")
    implementation("com.google.code.findbugs:jsr305:3.0.1")
}

tasks.processResources {
    val props = mapOf("mod_name" to sc.properties["mod.name"])
    inputs.properties(props)
    filesMatching("pack.mcmeta") { expand(props) }
}

publishing {
    publications.register<MavenPublication>("mavenJava") {
        groupId = sc.properties["mod.group"]
        artifactId = base.archivesName.get()
        from(components["java"])
    }
    repositories {
        System.getenv("local_maven")?.let { maven("file://$it") }
    }
}
