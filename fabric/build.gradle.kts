plugins {
    id("fabric-loom") version "1.20-SNAPSHOT"
    id("maven-publish")
}

// The same Minecraft version of common, its code and resources are compiled into this loader's jar
val common = sc.node.sibling("common")!!.project
evaluationDependsOn(common.path)
val commonMain = common.extensions.getByType<SourceSetContainer>()["main"]

tasks.compileJava { source(commonMain.java) }
tasks.named<Jar>("sourcesJar") { from(commonMain.allSource) }
tasks.javadoc { source(commonMain.java) }

dependencies {
    minecraft("com.mojang:minecraft:${sc.current.version}")
    mappings(loom.officialMojangMappings())
    modImplementation("net.fabricmc:fabric-loader:${sc.properties["deps.fabric_loader"]}")
    modImplementation("net.fabricmc.fabric-api:fabric-api:${sc.properties["deps.fabric_api"]}")
    implementation("com.google.code.findbugs:jsr305:3.0.1")
    compileOnly(common)
}

loom {
    runs {
        named("client") { configName = "Fabric Client" }
        named("server") { configName = "Fabric Server" }
        configureEach {
            ideConfigGenerated(true)
            runDir("../../run") // fabric/run, shared between all versions
        }
    }
}

tasks.processResources {
    from(commonMain.resources)

    val props = mapOf(
        "version" to sc.properties["mod.version"],
        "minecraft" to sc.properties["mod.mc_compat"],
        "java" to java.toolchain.languageVersion.get().toString(),
        "mod_name" to sc.properties["mod.name"],
    )
    inputs.properties(props)
    filesMatching(listOf("fabric.mod.json", "pack.mcmeta")) { expand(props) }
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
