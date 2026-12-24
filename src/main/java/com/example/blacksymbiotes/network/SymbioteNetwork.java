package com.example.blacksymbiotes.network;

import com.example.blacksymbiotes.BlackSymbiotes;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

public final class SymbioteNetwork {
    private static final String PROTOCOL_VERSION = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
        new ResourceLocation(BlackSymbiotes.MODID, "main"),
        () -> PROTOCOL_VERSION,
        PROTOCOL_VERSION::equals,
        PROTOCOL_VERSION::equals
    );

    private SymbioteNetwork() {}

    public static void register() {
        CHANNEL.registerMessage(0, ActivateInvisibilityMessage.class,
            ActivateInvisibilityMessage::encode,
            ActivateInvisibilityMessage::decode,
            ActivateInvisibilityMessage::handle);
        CHANNEL.registerMessage(1, SyncTendrilTargetMessage.class,
            SyncTendrilTargetMessage::encode,
            SyncTendrilTargetMessage::decode,
            SyncTendrilTargetMessage::handle);
        CHANNEL.registerMessage(2, WebActionMessage.class,
            WebActionMessage::encode,
            WebActionMessage::decode,
            WebActionMessage::handle);
        CHANNEL.registerMessage(3, WallClimbMessage.class,
            WallClimbMessage::encode,
            WallClimbMessage::decode,
            WallClimbMessage::handle);
    }
}
