# Black Symbiotes

Minecraft Forge mod for **1.18.2** (Java 17).

Black alien symbiotes hide as dormant nests, awaken when struck, hunt nearby players and bond on contact.

## Current prototype features
- Registered symbiote nest block and item.
- Striking a nest spawns a symbiote entity and removes the nest.
- Symbiote seeks the nearest unbonded player and bonds on contact.
- Bond currently grants Strength, Speed and Jump Boost for 10 minutes.

## Build
1. Install JDK 17.
2. Run `./gradlew genIntellijRuns` (or `gradlew genIntellijRuns` on Windows).
3. Run `./gradlew build`.
4. The mod JAR is generated in `build/libs/`.

Minecraft: 1.18.2  
Forge: 40.2.21

## Work in progress
This is an early gameplay prototype, not a finished release. Natural generation in abandoned mineshafts, custom black entity/player rendering, liquid-like animation, tendrils, full ability set and multiplayer persistence still need implementation and testing.
