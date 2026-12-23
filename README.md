# Black Symbiotes (Forge 1.18.2)

An early Minecraft Forge 1.18.2 mod prototype featuring hostile black symbiotes.

## Implemented prototype features
- A Symbiote Nest block can be placed from the Decorations creative tab.
- Hitting the nest releases a symbiote.
- The symbiote hunts nearby non-creative, non-spectator players and bonds on contact.
- Bonding marks the player as bonded and grants Strength, Speed, Jump Boost and Resistance with infinite duration.
- A dead symbiote drops a Symbiote Nest item.
- The standalone symbiote has 8 health points (4 hearts).
- The Symbiote Tendril item is available in the Combat creative tab. While bonded, right-clicking it triggers a temporary burst of enhanced Strength, Speed and Regeneration. Cooldown: 25 seconds.
- Symbiotes emit dark ink particles.

## Build
Requires Java 17 and Gradle 7.5.1. From the project root run:

```bash
gradle build
```

The compiled JAR is written to `build/libs/`. GitHub Actions builds the project on pushes and pull requests and uploads the JAR as an artifact.

## Not implemented yet
- Natural nest generation in abandoned mineshafts.
- Ten-second black-screen bonding transition.
- Custom black liquid player overlay and large white eyes.
- Extra player health pool and detachment/death logic when that pool is depleted.
- Web projectile that wraps and immobilizes enemies.
- The Symbiote Tendril ability also grants 8 seconds of invisibility.
- Autonomous radial tendril attacks with knockback and damage.
- Thin animated thread-like tendril rendering.
- Full custom entity model and animations.

## Notes
The current CI workflow confirms Gradle compilation and artifact upload. It does not replace an in-game test on a Minecraft Forge 1.18.2 client. The nest and claw textures are generated from Base64 source files during resource processing.
