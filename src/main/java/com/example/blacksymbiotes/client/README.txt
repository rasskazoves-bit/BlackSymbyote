Client rendering status:
- The bonded-player render layer is implemented in SymbiotePlayerLayer.java and registered for both default and slim player models.
- The layer uses the generated symbiote_player.png texture and skips model parts covered by equipped armor.
- SymbioteRenderer is still a placeholder that renders the nest block as the entity; an organic animated entity model is not implemented.
- Visual correctness has not yet been confirmed in a running Minecraft Forge 1.18.2 client.
