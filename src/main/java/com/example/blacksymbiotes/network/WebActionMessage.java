package com.example.blacksymbiotes.network;

import com.example.blacksymbiotes.combat.SymbioteWebHandler;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Client requests one of the two server-validated web actions. */
public class WebActionMessage {
    public static final int TOGGLE_MODE = 0;
    public static final int FIRE = 1;
    private final int action;

    public WebActionMessage(int action) {
        this.action = action;
    }

    public static void encode(WebActionMessage message, FriendlyByteBuf buffer) {
        buffer.writeByte(message.action);
    }

    public static WebActionMessage decode(FriendlyByteBuf buffer) {
        return new WebActionMessage(buffer.readUnsignedByte());
    }

    public static void handle(WebActionMessage message, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player == null || !player.isAlive()) return;
            if (message.action == TOGGLE_MODE) {
                SymbioteWebHandler.toggleMode(player);
            } else if (message.action == FIRE) {
                SymbioteWebHandler.fire(player);
            }
        });
        context.setPacketHandled(true);
    }
}
