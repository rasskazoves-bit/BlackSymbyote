package com.example.blacksymbiotes.network;

import com.example.blacksymbiotes.client.SymbioteTendrilRenderer;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Sends the currently selected tendril target to the bonded player's client. */
public class SyncTendrilTargetMessage {
    private final int targetEntityId;

    public SyncTendrilTargetMessage(int targetEntityId) {
        this.targetEntityId = targetEntityId;
    }

    public static void encode(SyncTendrilTargetMessage message, FriendlyByteBuf buffer) {
        buffer.writeVarInt(message.targetEntityId);
    }

    public static SyncTendrilTargetMessage decode(FriendlyByteBuf buffer) {
        return new SyncTendrilTargetMessage(buffer.readVarInt());
    }

    public static void handle(SyncTendrilTargetMessage message,
                              Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
            () -> () -> SymbioteTendrilRenderer.setTargetEntityId(message.targetEntityId)));
        context.setPacketHandled(true);
    }
}
