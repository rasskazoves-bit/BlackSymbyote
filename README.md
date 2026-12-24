# Black Symbiotes (Forge 1.18.2)

An early Minecraft Forge 1.18.2 mod prototype featuring hostile black symbiotes.

## Implemented in code
- Symbiote Nest block; hitting it releases a living symbiote.
- A world-generation feature attempts nest placement inside vanilla abandoned mineshaft pieces (including mesa mineshafts).
- The symbiote hunts nearby players and bonds on contact.
- Bonding grants permanent Strength, Speed, Jump Boost and Resistance effects.
- Bonding doubles maximum health; the symbiote detaches when the extra health pool is exhausted.
- A dead symbiote drops a Symbiote Nest item; the entity has 8 health points (4 hearts).
- Invisibility uses V (8 seconds; 25-second cooldown), validated on the server.
- Autonomous tendrils select nearby remembered attackers from all directions, focus one target at a time, deal damage and knock it back.
- The selected tendril target is synchronized to the bonded player's client; three thin black strands are rendered toward it.
- A grayscale-black player overlay with large white eyes and a dark organic standalone symbiote model are registered.

## Web abilities
Only bonded players can use web abilities. No ability item is required.
- G: switch between Binding and Flight web modes.
- R: shoot the selected web type.
- Binding mode: ray-targets a living entity up to 40 blocks away and applies strong Slowness and a brief immobilizing Jump effect for 5 seconds.
- Flight mode: anchors to a solid block up to 40 blocks away and repeatedly pulls the player toward it. The pull stops near the anchor, on excessive distance, or when the bond ends.
- V: Invisibility (8 seconds; 25-second cooldown).
All abilities are server-validated. Key bindings can be changed in Minecraft's Controls menu.

## Not implemented / still requiring in-game verification
- Wall-climbing ability with its own key.
- Preventing durability loss for armor, weapons and tools while bonded.
- Actual Forge client verification of natural nest placement, model/texture appearance, tendril rendering, web immobilization and grapple movement.
- Wall-climbing ability with its own key.
- Preventing durability loss for armor, weapons and tools while bonded.
- Actual Forge client verification of natural nest placement, model/texture appearance, tendril rendering, web immobilization and grapple movement.

## Build
Requires Java 17 and Gradle 7.5.1. ForgeGradle 5.1.77 targets Minecraft Forge 1.18.2-40.2.21.
Run `gradle build`; the JAR is written to `build/libs/`. GitHub Actions builds and uploads the distributable JAR. Textures are generated from Base64 source files during resource processing.

## Testing note
CI compilation and JAR packaging do not replace a Minecraft Forge 1.18.2 client/server test. Gameplay and visual behavior listed above remain subject to in-game verification.
