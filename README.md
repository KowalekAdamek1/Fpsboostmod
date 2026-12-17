# FPS OVERDRIVE

Client-side Fabric mod project targeting Minecraft **1.21.11** and **Java 21**.

## Current foundation
- Right Shift opens a custom dark/purple FPS OVERDRIVE screen.
- MAX. OPTIMIZE detects logical CPU threads and the JVM memory limit, selects a conservative LOW/BALANCED/EXTREME tier, and applies available vanilla options.
- Manual LOW, BALANCED and EXTREME profiles.
- SCAN DEVICE shows the local hardware estimate. No hardware data is uploaded.
- GitHub Actions builds the remapped mod JAR and uploads it as an artifact.

## Build
Requires JDK 21 and Gradle 9.2.1:

```bash
gradle build
```

The distributable JAR is in `build/libs/`.

## Important scope note
This is the initial working foundation, not yet a replacement for Sodium. The hardware scan currently uses CPU thread count and the JVM memory limit as reliable baseline signals; GPU model detection and deeper benchmarking are planned. Per-sound controls and deeper renderer/chunk optimizations are not yet implemented in this initial build.
