# Black Symbiotes (Forge 1.18.2)

An early Minecraft Forge 1.18.2 mod prototype featuring hostile black symbiotes.

## Implemented in code
- A Symbiote Nest block can be placed from the Decorations creative tab.
- Hitting the nest releases a symbiote.
- A world-generation feature attempts nest placement inside vanilla abandoned mineshaft pieces (including mesa mineshafts), on open floor positions.
- The symbiote hunts nearby non-creative, non-spectator players and bonds on contact.
- Bonding grants Strength, Speed, Jump Boost and Resistance with infinite duration.
- Bonded players have those four passive effects restored if removed, and the bonded state/effects are restored after death and respawn.
- Bonding doubles the player's maximum health and fills the additional health pool; when health falls to the original maximum, the symbiote detaches and its bond effects/health bonus are removed. A bonded player respawns with the full health pool.
- A dead symbiote drops a Symbiote Nest item.
- The standalone symbiote has 8 health points (4 hearts).
- Bonded players can activate Invisibility with a dedicated V key binding (8 seconds; 25-second cooldown). The ability is handled and validated on the server; no ability item is required.
- Symbiotes emit dark ink particles.
- Autonomous background tendrils can target attackers in all 360 degrees. They remember entities that hit the bonded player or were hit by the player, prioritize the nearest valid target, and attack only one target at a time. They deal damage and knock the target back; no item or activation key is needed.
- The selected tendril target is synchronized to the bonded player's client. Three thin, irregular black strands are rendered from the player's torso to that target while it remains valid.
- A client player render layer applies a grayscale-black symbiote texture with large white eyes to exposed player model parts; armor-covered parts are left to the armor renderer.
- Free-roaming symbiotes use a low, irregular, multi-lobed organic model with subtle movement and enlarged white eyes. The body is tinted neutral black rather than purple.

## Not implemented yet
- Ten-second black-screen bonding transition and liquid-drip transition animation.
- Web ability with a dedicated key binding and a projectile that wraps and immobilizes enemies.
- Wall-climbing ability with its own key binding.
- In-game verification of the new continuous tendril rendering; it currently requires a Forge client test.

## Controls
- V: Invisibility (only while bonded). Controls can be changed in Minecraft's Controls menu.
- Every additional activated symbiote ability will receive its own independent key binding; abilities will not be implemented as inventory items.

## Build
Requires Java 17 and Gradle 7.5.1. ForgeGradle 5.1.77 targets Minecraft Forge 1.18.2-40.2.21.

From the project root run:

```bash
gradle build
```

The compiled JAR is written to `build/libs/`. GitHub Actions builds the project on pushes and pull requests and uploads the JAR as an artifact. Nest, player and standalone symbiote textures are generated from Base64 source files during resource processing.

## Testing note
The current CI workflow confirms Gradle compilation and artifact upload. It does not replace an in-game test on a Minecraft Forge 1.18.2 client. Player overlay appearance, armor interaction, key input, natural nest placement, tendril line rendering and gameplay behavior still require client testing.
