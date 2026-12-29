# Death Locator

**Death Locator** is a server plugin that shows your cordinates at death messages when you die.
 
<img src="img/preview.png">

> Works with vanilla clients.

## Installation

- Go to [Releases](https://github.com/carloshmfs/DeathLocator/releases) and download version and target you need
- Move the `.jar` file in the server `./mods` folder

## Building

The project uses Stonecutter for managing the multi versions differences across multiple different loaders.

For compiling and building for all for every version and loader run:
```sh
./gradlew build
```

For building individual loaders, aka. nodes, use:
```sh
# 1.20.1 version as example
# for building forge
./gradlew :forge:1.20.1:build

# for building fabric
./gradlew :fabric:1.20.1:build
```

## Development

Stonecutter works with an active project, or version, and a VCS version. The active project is what you're currently
working on, your local project changes, and the VCS is what it is saved to the version source control (eg. git).

This will change the conditions and rewrites made by stonecutter, locally.

So for changing the active project run:
```sh
# for example, changing to 1.21.4
./gradlew "Set active project to 1.21.4"
```

And then reseting to the VCS version with:
```sh
./gradlew "Reset active project"
```

The available versions/projects, are seted up on ```stonecutter.gradle.kts``` and the VCS on ```settings.gradle.kts```.

There's also a task for running the preprocessor for checking errors that can be run with:
```sh
./gradlew "Refresh active project"
```

### Mind Note

For contributing and developing, follow the flow below:
```
set active version → code → test → reset back to vcs → commit
```

> Try to keep the VCS version always as the latest mc version that the project supports.

### References

* https://stonecutter.kikugie.dev/wiki/v2/reference/
* https://docs.fabricmc.net/develop/
* https://wiki.fabricmc.net/tutorial:mixin_introduction
* https://github.com/SpongePowered/Mixin/wiki
* https://docs.minecraftforge.net
* https://github.com/neoforged/ModDevGradle/blob/main/LEGACY.md
