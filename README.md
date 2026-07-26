# Slashblade-Murasame

A SlashBlade: Resharped addon.

## NeoForge 1.21.1 port

This branch contains the NeoForge 1.21.1 port of Slashblade-Murasame.

- Minecraft 1.21.1
- NeoForge 21.1.228
- Java 21
- SlashBlade: Resharped 2.0.3-1.21.1

Build on Windows with:

```powershell
.\gradlew.bat build
```

## 1.1.3 multiplayer and runtime hardening

- Locks runtime compatibility to Minecraft 1.21.1 and removes unused mixin and player-animation declarations.
- Corrects the 1.21.1 shrine structure path, empty-stone blockstate, and awakened-blade identity marker.
- Preserves the existing shrine NBT, sound files, and localized subtitle coverage.
