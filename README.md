# Elytra Target HUD

Client-side Fabric mod for Minecraft Java Edition 1.21.4.

## Controls

- **Right Shift** — toggle the HUD.
- **O** — open the settings screen.

## Features

- Detects the nearest loaded player currently gliding with an Elytra.
- Configurable target scan range, theme, HUD position, own-flight readout, and short route estimate.
- **Fake Player preview** displays a clearly marked sample target inside the HUD. It is local display data only: it does not spawn a player entity, send packets, or join a server.
- Settings persist in `config/elytratargethud.json`.
- Turkish and English translations.

## Compatibility

- Minecraft Java Edition 1.21.4
- Fabric Loader 0.16.10+
- Fabric API 0.119.4+1.21.4
- Java 21

## Build

Use Gradle 8.12 and JDK 21:

```bash
gradle --no-daemon clean build
```

The JAR is written to `build/libs/`.

## Estimate limitations

The flight route preview extrapolates the current velocity vector in a straight line. It is an estimate, not a full flight-physics simulation; it does not model steering, collisions, drag, or boosts.
