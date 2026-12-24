package com.example.blacksymbiotes.client;

import com.example.blacksymbiotes.BlackSymbiotes;
import com.example.blacksymbiotes.network.ActivateInvisibilityMessage;
import com.example.blacksymbiotes.network.SymbioteNetwork;
import com.example.blacksymbiotes.network.WebActionMessage;
import com.example.blacksymbiotes.network.WallClimbMessage;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.client.ClientRegistry;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(modid = BlackSymbiotes.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class SymbioteKeyBindings {
    private static final KeyMapping INVISIBILITY = new KeyMapping(
        "key.blacksymbiotes.invisibility", GLFW.GLFW_KEY_V, "key.categories.blacksymbiotes");
    private static final KeyMapping WEB_MODE = new KeyMapping(
        "key.blacksymbiotes.web_mode", GLFW.GLFW_KEY_G, "key.categories.blacksymbiotes");
    private static final KeyMapping WEB_SHOOT = new KeyMapping(
        "key.blacksymbiotes.web_shoot", GLFW.GLFW_KEY_R, "key.categories.blacksymbiotes");
    private static final KeyMapping WALL_CLIMB = new KeyMapping(
        "key.blacksymbiotes.wall_climb", GLFW.GLFW_KEY_LEFT_ALT, "key.categories.blacksymbiotes");
    private static boolean wallClimbWasHeld;

    private SymbioteKeyBindings() {}

    @SubscribeEvent
    public static void registerKeys(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            ClientRegistry.registerKeyBinding(INVISIBILITY);
            ClientRegistry.registerKeyBinding(WEB_MODE);
            ClientRegistry.registerKeyBinding(WEB_SHOOT);
            ClientRegistry.registerKeyBinding(WALL_CLIMB);
        });
    }

    @Mod.EventBusSubscriber(modid = BlackSymbiotes.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
    public static class ClientTickEvents {
        @SubscribeEvent
        public static void onClientTick(TickEvent.ClientTickEvent event) {
            if (event.phase != TickEvent.Phase.END) return;
            while (INVISIBILITY.consumeClick()) {
                SymbioteNetwork.CHANNEL.sendToServer(new ActivateInvisibilityMessage());
            }
            while (WEB_MODE.consumeClick()) {
                SymbioteNetwork.CHANNEL.sendToServer(new WebActionMessage(WebActionMessage.TOGGLE_MODE));
            }
            while (WEB_SHOOT.consumeClick()) {
                SymbioteNetwork.CHANNEL.sendToServer(new WebActionMessage(WebActionMessage.FIRE));
            }
            boolean wallClimbHeld = WALL_CLIMB.isDown();
            if (wallClimbHeld != wallClimbWasHeld) {
                wallClimbWasHeld = wallClimbHeld;
                SymbioteNetwork.CHANNEL.sendToServer(new WallClimbMessage(wallClimbHeld));
            }
        }
    }
}
