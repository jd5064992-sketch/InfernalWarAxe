# Infernal Waraxe

A Minecraft Java 1.21.11 Fabric mod project for a legendary fire-forged battleaxe.

## Weapon concept

- 25 attack damage and 1.6 attack speed (combat attribute implementation still to be completed and tested).
- Long, spear-length wooden haft; black double-headed axe head with crimson and ember-orange accents.
- Repeated aerial leaps while held, stopping below the world's build ceiling.
- Right-click slam and an entity-only shockwave intended to defeat nearby mobs without breaking blocks.
- Shield-piercing attacks and shield disable are planned; this initial scaffold does not yet implement the required combat mixin.

## Build

Requires Java 21, Gradle, Fabric Loom, Fabric Loader and Fabric API for Minecraft 1.21.11.

```sh
gradle build
```

The JAR should appear in `build/libs/`.

## Current development status

This is an initial source scaffold, not a tested or release-ready mod. Dependency versions and Yarn names need verification against the current Fabric 1.21.11 toolchain. The in-game item texture PNG, custom 3D model, client slam animation, accurate delayed ground-impact timing, combat attributes, shield bypass mixin, and multiplayer/gameplay tests remain to be completed.

The SVG in `artwork/` is concept artwork and is not used as the Minecraft item texture.
