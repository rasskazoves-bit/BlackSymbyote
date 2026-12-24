package com.example.blacksymbiotes.network;

import com.example.blacksymbiotes.combat.SymbioteWallClimbHandler;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Updates the held state of the wall-climb key; movement remains server-authoritative. */
public class WallClimbMessage {
    private final boolean held;

    public WallClimbMessage(boolean held) {
        this.held = held;
    }

    public static void encode(WallClimbMessage message, FriendlyByteBuf buffer) {
        buffer.writeBoolean(message.held);
    }

    public static WallClimbMessage decode(FriendlyByteBuf buffer) {
        return new WallClimbMessage(buffer.readBoolean());
    }

    public static void handle(WallClimbMessage message, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player != null) {
                SymbioteWallClimbHandler.setClimbHeld(player,
                    message.held && player.isAlive()
                        && player.getPersistentData().getBoolean("BlackSymbiotes_Bonded"));
            }
        });
        context.setPacketHandled(true);
    }
}
