stonecutter active "1.21.4"

// Applied to every version of common, fabric and forge
stonecutter parameters {
    // Selects the matching sections of `stonecutter.properties.toml`
    properties {
        tags(current.project, branch.id)
    }

    // Enables `//? if fabric {` and `//? if forge {`.
    // Both are false in common, which is shared between the loaders.
    constants {
        match(branch.id, "fabric", "forge")
    }

    val javaVersion = if (current.parsed >= "1.20.5") 21 else 17
    val modName = properties["mod.name"]
    val modAuthor = properties["mod.author"]
    val modVersion = properties["mod.version"]
    val minecraft = current.version
    val branchName = branch.id

    project.version = modVersion

    project.pluginManager.withPlugin("java") {
        project.extensions.configure<BasePluginExtension> {
            archivesName = "$modName-$branchName-$minecraft"
        }

        project.extensions.configure<JavaPluginExtension> {
            toolchain.languageVersion = JavaLanguageVersion.of(javaVersion)
            withSourcesJar()
            withJavadocJar()
        }

        project.tasks.withType<JavaCompile>().configureEach {
            options.encoding = "UTF-8"
            options.release = javaVersion
        }

        project.tasks.withType<Jar>().configureEach {
            from(rootProject.file("LICENSE")) { rename { "${it}_$modName" } }
            manifest.attributes(
                "Specification-Title" to modName,
                "Specification-Vendor" to modAuthor,
                "Specification-Version" to modVersion,
                "Implementation-Title" to "$modName-$branchName",
                "Implementation-Vendor" to modAuthor,
                "Implementation-Version" to modVersion,
                "Built-On-Minecraft" to minecraft,
            )
        }

        // Avoids publishing metadata that includes mapped dependencies
        project.tasks.withType<GenerateModuleMetadata>().configureEach {
            enabled = false
        }
    }
}
