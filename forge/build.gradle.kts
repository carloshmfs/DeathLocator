import dev.kikugie.stonecutter.controller.task.StonecutterTaskMutexService

plugins {
    id("net.neoforged.moddev.legacyforge") version "2.0.151"
    id("maven-publish")
}

val modId = sc.properties["mod.id"]

// The same Minecraft version of common, its code and resources are compiled into this loader's jar
val common = sc.node.sibling("common")!!.project
evaluationDependsOn(common.path)
val commonMain = common.extensions.getByType<SourceSetContainer>()["main"]

tasks.compileJava { source(commonMain.java) }
tasks.named<Jar>("sourcesJar") { from(commonMain.allSource) }
tasks.javadoc { source(commonMain.java) }

legacyForge {
    version = "${sc.current.version}-${sc.properties["deps.forge"]}"

    runs {
        configureEach {
            gameDirectory = file("../../run") // forge/run, shared between all versions
        }
        register("client") {
            client()
        }
        register("server") {
            server()
            programArgument("--nogui")
        }
    }

    mods {
        register(modId) {
            sourceSet(sourceSets.main.get())
        }
    }
}

dependencies {
    compileOnly(common)
    annotationProcessor("org.spongepowered:mixin:0.8.5:processor")
}

mixin {
    add(sourceSets.main.get(), "$modId.refmap.json")
    config("$modId.mixins.json")
}

// Forge only loads mixins that are listed in the jar manifest.
tasks.jar {
    manifest.attributes("MixinConfigs" to "$modId.mixins.json")
}

tasks.named("createMinecraftArtifacts") {
    dependsOn("stonecutterGenerate")
    usesService(StonecutterTaskMutexService.create(gradle, name))
}

tasks.processResources {
    from(commonMain.resources)

    val props = mapOf("mod_name" to sc.properties["mod.name"])
    inputs.properties(props)
    filesMatching("pack.mcmeta") { expand(props) }
}

publishing {
    publications.register<MavenPublication>("mavenJava") {
        groupId = sc.properties["mod.group"]
        artifactId = base.archivesName.get()
        artifact(tasks.named("reobfJar"))
    }
    repositories {
        System.getenv("local_maven")?.let { maven("file://$it") }
    }
}
