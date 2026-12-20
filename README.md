# AutoStunSlam

A client-side information HUD for Minecraft 26.2.

## HUD

- Current FPS
- Player coordinates (X, Y, Z)
- Current biome
- View direction (yaw and pitch)

Press **H** to toggle the HUD. The key can be rebound in Minecraft's Controls menu under the Miscellaneous category.

This project contains no combat automation, attack handling, inventory switching, or combo tracking.

## Build

The project uses Gradle 9.5.1, Fabric Loom 1.17.11, Java 25, Minecraft 26.2, and Fabric API 0.155.2+26.2.

Run:

```bash
gradle build
```

The mod JAR is created in `build/libs/`.
