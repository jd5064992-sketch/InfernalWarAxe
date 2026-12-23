# Infernal Waraxe

A Minecraft Java 1.21.11 Fabric mod adding a legendary fire-forged battleaxe.

## Weapon
- 25 attack damage and 1.6 attack speed.
- Custom 3D axe model with a long haft, dark metal head, and crimson/ember pixel texture.
- Repeated upward boosts while held, stopping below the dimension build ceiling.
- Right-click to dive toward the ground and release an expanding 18-block shockwave.
- The shockwave defeats mobs it reaches, throws fiery particles, and never edits or destroys blocks.
- Melee hits disable an actively raised player shield before the normal hit is processed.

## Crafting
The weapon recipe uses netherite, blaze rods, a magma block and a netherite sword. It is also listed in the Combat creative tab.

## Build
Use Java 21 and Gradle with Fabric Loom, Fabric Loader and Fabric API for Minecraft 1.21.11.

```sh
gradle build
```

The mod JAR is output to `build/libs/`.

## Testing status
The implementation and assets are committed, but a clean Gradle build and in-game test still need to be run against the exact Minecraft 1.21.11 Fabric installation. The shockwave uses entity-only damage; it does not break blocks.
