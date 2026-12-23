# Black Symbiotes (Forge 1.18.2)

A Minecraft Forge 1.18.2 mod prototype featuring hostile black symbiotes.

## Current gameplay
- A Symbiote Nest block can be placed from the Decorations creative tab.
- Hitting the nest releases a symbiote. It hunts nearby non-creative, non-spectator players and bonds on contact.
- Bonding grants Strength, Speed, Jump Boost and Resistance for 30 minutes.
- The **Symbiote Tendril** item is available in the Combat creative tab. While bonded, right-click it to trigger a short burst of enhanced Strength, Speed and Regeneration. Cooldown: 25 seconds.
- Symbiotes emit dark ink particles while moving.

## Build
Requires Java 17 and Gradle. From the project root run:

```bash
gradle build
```

The compiled JAR is written to `build/libs/`. A GitHub Actions workflow builds the project on pushes and pull requests and uploads the JAR as an artifact.

## Current limitations / next steps
This is still an early gameplay prototype. Natural generation inside abandoned mineshafts, custom black-liquid player/entity models, animations, sounds and a full symbiote ability set are not implemented yet. The item model currently expects a texture at `assets/blacksymbiotes/textures/item/symbiote_claw.png`; a custom texture still needs to be added. The project has not yet been confirmed by a successful CI build.
