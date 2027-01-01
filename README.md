# Elytra Target HUD

A client-side Fabric mod for Minecraft Java Edition 1.21.4.

## Current module

**Elytra Target** detects the nearest loaded player who is currently gliding with an Elytra and displays a compact animated HUD panel with that player's name and distance.

- Flat, dark rectangular HUD (no Liquid Glass or blur).
- Smooth slide-in / fade-out animation.
- Small animated scan indicator.
- Client-side visual display only; no automated actions.
- Only one module is included in this initial version.

## Compatibility

- Minecraft: Java Edition 1.21.4
- Fabric Loader: 0.16.10+
- Java: 21
- Fabric API: 0.119.4+1.21.4

## Build

Use Gradle 8.12 and JDK 21:

```bash
gradle build
```

The mod JAR is written to `build/libs/`.

## Scope

This project contains a visual HUD only. It does not implement anti-cheat bypasses, packet manipulation, aiming, attacks, or gameplay automation.
