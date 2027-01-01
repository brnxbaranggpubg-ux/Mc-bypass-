# Elytra Target HUD

A client-side Fabric mod for Minecraft Java Edition 1.21.4.

## Features

- Detects the nearest loaded player currently gliding with an Elytra.
- Displays the player's name and distance, with an adjustable scan range.
- Animated dark HUD with Cyan, Purple, and Red accent themes.
- Four HUD anchor positions: top-left, top-right, bottom-left, bottom-right.
- Optional own-flight readout: current speed and altitude.
- Short own-flight position estimate based on the current velocity vector.
- Settings are saved to `config/elytratargethud.json`.
- Turkish and English translations.

## Controls

- **Right Shift** — toggle the HUD.
- **O** — open settings.

## Compatibility

- Minecraft: Java Edition 1.21.4
- Fabric Loader: 0.16.10+
- Java: 21
- Fabric API: 0.119.4+1.21.4

## Build

Use Gradle 8.12 and JDK 21:

```bash
gradle --no-daemon clean build
```

The mod JAR is written to `build/libs/`.

## Scope and estimate limitations

This is a client-side information HUD. It does not automate attacks, aiming, item use, firework use, packet manipulation, or anti-cheat evasion.

The own-flight route estimate extrapolates the current velocity in a straight line. It is an estimate, not a physics-perfect prediction: it does not model future steering, drag, gravity changes, collisions, chunk loading, or boosts.
