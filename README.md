# Infernal Waraxe

A Minecraft Java **1.21.11 Fabric** mod project for a legendary fire-forged battleaxe.

## Planned weapon

- **Name:** Infernal Waraxe
- **Attack damage:** 25
- **Attack speed:** 1.6
- **Appearance:** spear-length dark wooden haft, black double-headed axe blade, glowing crimson and ember-orange details.
- **Infernal Leap:** repeated upward jumps while the axe is held, capped by the world's build height.
- **Cataclysm Slam:** right-click to perform a ground slam.
- **Infernal Shockwave:** an expanding area attack that damages hostile mobs without breaking blocks.
- **Shield Breaker:** bypasses blocking shields and applies a shield disable cooldown.

## Build

Requirements:
- Java 21 or the Java version required by the selected Minecraft 1.21.11 toolchain.
- Gradle (the Gradle wrapper is intended to be added before release).
- Fabric Loader and Fabric API for Minecraft 1.21.11.

Run:

```sh
gradle build
```

The built mod JAR will be in `build/libs/`.

## Project status

This repository is the initial source project. It is not yet a tested release: dependency versions, client rendering, the final PNG item texture, animation polish, and in-game balancing still need a full build-and-game test. The SVG artwork in `artwork/` is a visual source/concept, not a Minecraft PNG texture.

## Gameplay safety

The shockwave is designed to affect entities only. It must not destroy terrain or modify blocks.
