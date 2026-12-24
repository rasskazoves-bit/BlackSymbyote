package com.example.blacksymbiotes;

import com.example.blacksymbiotes.entity.SymbioteEntity;
import com.example.blacksymbiotes.network.SymbioteNetwork;
import com.example.blacksymbiotes.registry.ModBlocks;
import com.example.blacksymbiotes.registry.ModEntities;
import com.example.blacksymbiotes.registry.ModItems;
import com.example.blacksymbiotes.world.SymbioteWorldgen;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(BlackSymbiotes.MODID)
public class BlackSymbiotes {
    public static final String MODID = "blacksymbiotes";

    public BlackSymbiotes() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ModBlocks.BLOCKS.register(bus);
        ModItems.ITEMS.register(bus);
        ModEntities.ENTITIES.register(bus);
        SymbioteWorldgen.register(bus);
        MinecraftForge.EVENT_BUS.addListener(SymbioteWorldgen::onBiomeLoading);
        SymbioteNetwork.register();
    }

    @Mod.EventBusSubscriber(modid = MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = net.minecraftforge.api.distmarker.Dist.CLIENT)
    public static class ClientModEvents {
        @SubscribeEvent
        public static void addPlayerLayers(net.minecraftforge.client.event.EntityRenderersEvent.AddLayers event) {
            net.minecraft.client.renderer.entity.player.PlayerRenderer defaultRenderer = event.getSkin("default");
            net.minecraft.client.renderer.entity.player.PlayerRenderer slimRenderer = event.getSkin("slim");
            if (defaultRenderer != null) {
                defaultRenderer.addLayer(new com.example.blacksymbiotes.client.SymbiotePlayerLayer(defaultRenderer));
            }
            if (slimRenderer != null) {
                slimRenderer.addLayer(new com.example.blacksymbiotes.client.SymbiotePlayerLayer(slimRenderer));
            }
        }

        @SubscribeEvent
        public static void registerLayerDefinitions(net.minecraftforge.client.event.EntityRenderersEvent.RegisterLayerDefinitions event) {
            event.registerLayerDefinition(com.example.blacksymbiotes.client.SymbioteModel.LAYER_LOCATION,
                com.example.blacksymbiotes.client.SymbioteModel::createBodyLayer);
        }

        @SubscribeEvent
        public static void registerRenderers(net.minecraftforge.client.event.EntityRenderersEvent.RegisterRenderers event) {
            event.registerEntityRenderer(ModEntities.SYMBIOTE.get(), com.example.blacksymbiotes.client.SymbioteRenderer::new);
        }
    }

    @Mod.EventBusSubscriber(modid = MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static class ModEvents {
        @SubscribeEvent
        public static void registerAttributes(EntityAttributeCreationEvent event) {
            event.put(ModEntities.SYMBIOTE.get(), SymbioteEntity.createAttributes().build());
        }
    }
}
