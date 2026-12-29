plugins {
    id("java")
    id("net.minecraftforge.gradle") version "7.0.42"
    id("net.minecraftforge.renamer") version "1.2.0"
    id("maven-publish")
}

val modId = sc.properties["mod.id"]

val common = sc.node.sibling("common")!!.project
evaluationDependsOn(common.path)
val commonMain = common.extensions.getByType<SourceSetContainer>()["main"]

tasks.compileJava { source(commonMain.java) }
tasks.named<Jar>("sourcesJar") { from(commonMain.allSource) }
tasks.javadoc { source(commonMain.java) }

minecraft {
    mappings("official", sc.current.version)

    runs {
        configureEach {
            workingDir.set(file("../../run"))
            args("-mixin.config=$modId.mixins.json")
        }
        register("client")
        register("server") { args("--nogui") }
    }
}

repositories {
    minecraft.mavenizer(this)
    maven(fg.forgeMaven)
    maven(fg.minecraftLibsMaven)
    mavenCentral()
}

dependencies {
    implementation(minecraft.dependency("net.minecraftforge:forge:${sc.current.version}-${sc.properties["deps.forge"]}"))
    compileOnly(common)
    annotationProcessor("org.spongepowered:mixin:0.8.5:processor")
}

renamer.mappings.from(minecraft.dependency.toSrgFile)

renamer.enableMixinRefmaps {
    config("$modId.mixins.json")
    refMap = "$modId.refmap.json"
}

tasks.jar {
    archiveClassifier = "unobfuscated"
    manifest.attributes("MixinConfigs" to "$modId.mixins.json")
}

renamer.classes(tasks.jar) {
    archiveClassifier = ""
    mappings(renamer.mixin.generatedMappings)
}

tasks.assemble { dependsOn("renameJar") }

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
        artifact(tasks.named("renameJar"))
    }
    repositories {
        System.getenv("local_maven")?.let { maven("file://$it") }
    }
}
