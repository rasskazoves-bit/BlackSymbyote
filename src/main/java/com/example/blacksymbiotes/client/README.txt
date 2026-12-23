Client rendering and controls status:
- The bonded-player render layer is implemented for both default and slim player models.
- The layer uses the generated grayscale-black symbiote_player.png texture with neutral black shading and light eyes; it skips model parts covered by equipped armor.
- SymbioteKeyBindings registers a dedicated V key for invisibility; the client sends a server packet and the server validates bonded state and cooldown before applying the effect.
- Free-roaming symbiotes use a low, irregular, multi-lobed organic model with subtle independent lobe movement and enlarged white eyes. The body uses neutral black tinting with no purple color component.
- The standalone entity model and player overlay compile in CI, but their appearance still requires confirmation in a running Minecraft Forge 1.18.2 client.
- Autonomous tendrils run server-side in the background, remember entities that hit the bonded player or were hit by the player, and select the nearest valid target from any direction. Only one target is attacked at a time; full continuous thin-thread rendering is not implemented yet.
- No activated symbiote ability is implemented as an inventory item. Additional activated abilities will use independent key bindings.
