Client rendering and controls status:
- The bonded-player render layer is implemented for both default and slim player models.
- The layer uses the generated symbiote_player.png texture and skips model parts covered by equipped armor.
- SymbioteKeyBindings registers a dedicated V key for invisibility; the client sends a server packet and the server validates bonded state and cooldown before applying the effect.
- SymbioteRenderer is still a placeholder that renders the nest block as the entity; an organic animated entity model is not implemented.
- Visual correctness and key behavior have not yet been confirmed in a running Minecraft Forge 1.18.2 client.
- Autonomous tendrils run server-side in the background, track one recent combat target at a time, and retaliate against entities that hit the bonded player or were hit by the player. Their full continuous thread rendering is not implemented yet.\n
